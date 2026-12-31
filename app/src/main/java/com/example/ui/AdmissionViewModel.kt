package com.example.ui

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.BookmarkEntity
import com.example.data.local.ContactEntity
import com.example.data.local.NoticeEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.ReminderEntity
import com.example.data.local.TransportEntity
import com.example.data.local.UniversityEntity
import com.example.data.model.AdmissionNotice
import com.example.data.model.EmergencyContact
import com.example.data.model.ThemeMode
import com.example.data.model.TransportRoute
import com.example.data.model.UniversityCampus
import com.example.data.model.UserProfile
import com.example.data.remote.FirestoreRepository
import com.example.data.remote.LiveWebSyncService
import com.example.notifications.NotificationHelper
import com.example.notifications.ReminderScheduler
import com.example.utils.DateUtils
import com.example.utils.PdfExportResult
import com.example.utils.PdfNoticeExporter
import com.example.utils.isSuperAdminUser
import com.example.utils.resolveUserEmail
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private const val TAG = "AdmissionVM"

data class AuthUiState(
    val user: FirebaseUser? = null,
    val isAdmin: Boolean = false,
    val statusMessage: String? = null
)

data class WebSyncState(
    val syncing: Boolean = false,
    val cloudConnected: Boolean = false,
    val lastMessage: String? = null,
    val discoveredCount: Int = 0
)

fun isNoticeExpired(notice: AdmissionNotice): Boolean =
    notice.status.equals("CLOSED", ignoreCase = true) ||
        (DateUtils.daysUntil(notice.applicationDeadline) ?: 0L) < 0L

private data class NoticeFilter(
    val query: String,
    val category: String,
    val bookmarkedOnly: Boolean,
    val statusFilter: String
)

class AdmissionViewModel(
    private val appContext: Context,
    private val database: AppDatabase,
    private val firestoreRepo: FirestoreRepository,
    private val liveWebSync: LiveWebSyncService,
    private val prefs: PreferencesManager
) : ViewModel() {

    private val dao = database.admissionDao()
    private val auth = Firebase.auth
    private var adminUsersJob: Job? = null
    private val authSyncMutex = Mutex()

    val themeMode: StateFlow<ThemeMode> = prefs.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), ThemeMode.SYSTEM)

    val autoSyncEnabled: StateFlow<Boolean> = prefs.autoSyncEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), true)

    val notificationsEnabled: StateFlow<Boolean> = prefs.notificationsEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), true)

    val lastSyncMillis: StateFlow<Long> = prefs.lastSyncMillis
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0L)

    val notices: StateFlow<List<AdmissionNotice>> = dao.observeNotices()
        .map { list -> list.map { it.toDomain() } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val universities: StateFlow<List<UniversityCampus>> = dao.observeUniversities()
        .map { list -> list.map { it.toDomain() } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val transportRoutes: StateFlow<List<TransportRoute>> = dao.observeTransportRoutes()
        .map { list -> list.map { it.toDomain() } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val emergencyContacts: StateFlow<List<EmergencyContact>> = dao.observeContacts()
        .map { list -> list.map { it.toDomain() } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val bookmarkedIds: StateFlow<Set<String>> = dao.observeBookmarks()
        .map { list -> list.map { it.noticeId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val reminders: StateFlow<List<ReminderEntity>> = dao.observeReminders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("ALL")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _onlyBookmarked = MutableStateFlow(false)
    val onlyBookmarked: StateFlow<Boolean> = _onlyBookmarked.asStateFlow()

    private val _statusFilter = MutableStateFlow("ACTIVE")
    val statusFilter: StateFlow<String> = _statusFilter.asStateFlow()

    private val noticeFilter = combine(
        _searchQuery,
        _selectedCategory,
        _onlyBookmarked,
        _statusFilter
    ) { query, cat, bookmarkedOnly, status ->
        NoticeFilter(query, cat, bookmarkedOnly, status)
    }

    val filteredNotices: StateFlow<List<AdmissionNotice>> = combine(
        notices,
        bookmarkedIds,
        noticeFilter
    ) { all, bookmarks, filter ->
        val q = filter.query.trim().lowercase()
        val matched = all.filter { item ->
            val expired = isNoticeExpired(item)
            val matchesStatus = when (filter.statusFilter) {
                "ACTIVE" -> !expired
                "CLOSED" -> expired
                else -> true
            }
            val matchesBookmarked = !filter.bookmarkedOnly || item.id in bookmarks
            val matchesCategory = filter.category == "ALL" ||
                item.category.equals(filter.category, ignoreCase = true)
            val matchesQuery = q.isBlank() ||
                item.title.lowercase().contains(q) ||
                item.universityName.lowercase().contains(q) ||
                item.universityShort.lowercase().contains(q) ||
                item.unit.lowercase().contains(q) ||
                item.summary.lowercase().contains(q)
            matchesStatus && matchesBookmarked && matchesCategory && matchesQuery
        }
        if (filter.statusFilter == "CLOSED") {
            matched.sortedByDescending { it.applicationDeadline }
        } else {
            matched.sortedWith(
                compareBy<AdmissionNotice> { isNoticeExpired(it) }
                    .thenBy { item ->
                        if (isNoticeExpired(item)) {
                            Long.MAX_VALUE
                        } else {
                            DateUtils.daysUntil(item.applicationDeadline) ?: 9998L
                        }
                    }
                    .thenByDescending { it.applicationDeadline }
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _authState = MutableStateFlow(
        AuthUiState(
            user = auth.currentUser,
            isAdmin = isSuperAdminUser(auth.currentUser)
        )
    )
    val authState: StateFlow<AuthUiState> = _authState.asStateFlow()

    private val _syncState = MutableStateFlow(WebSyncState())
    val syncState: StateFlow<WebSyncState> = _syncState.asStateFlow()

    private val _managedUsers = MutableStateFlow<List<UserProfile>>(emptyList())
    val managedUsers: StateFlow<List<UserProfile>> = _managedUsers.asStateFlow()

    private val _uiBannerMessage = MutableStateFlow<String?>(null)
    val uiBannerMessage: StateFlow<String?> = _uiBannerMessage.asStateFlow()

    private val _exportedPdf = MutableStateFlow<PdfExportResult?>(null)
    val exportedPdf: StateFlow<PdfExportResult?> = _exportedPdf.asStateFlow()

    private val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val user = firebaseAuth.currentUser
        if (user != null) {
            val isSuperAdmin = isSuperAdminUser(user)
            _authState.value = _authState.value.copy(
                user = user,
                isAdmin = isSuperAdmin || _authState.value.isAdmin
            )
            refreshUserAndAdminStatus()
        } else {
            adminUsersJob?.cancel()
            adminUsersJob = null
            _managedUsers.value = emptyList()
            _authState.value = AuthUiState(user = null, isAdmin = false, statusMessage = null)
        }
    }

    init {
        viewModelScope.launch {
            database.ensureSeeded()
            startFirestoreCatalogSync()
        }
        auth.addAuthStateListener(authListener)
    }

    private fun startFirestoreCatalogSync() {
        viewModelScope.launch {
            firestoreRepo.observeNotices()
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    Log.w(TAG, "Cloud notices sync paused (offline fallback active): ${error.message}")
                    _syncState.value = _syncState.value.copy(cloudConnected = false)
                }
                .collect { cloudList ->
                    _syncState.value = _syncState.value.copy(cloudConnected = true)
                    if (cloudList.isNotEmpty()) {
                        dao.upsertNotices(cloudList.map { NoticeEntity.fromDomain(it) })
                    }
                }
        }
        viewModelScope.launch {
            firestoreRepo.observeUniversities()
                .catch { error ->
                    if (error is CancellationException && generateSequence<Throwable>(error) { it.cause }.none { it is FirebaseFirestoreException }) throw error
                }
                .collect { list ->
                    if (list.isNotEmpty()) dao.upsertUniversities(list.map { UniversityEntity.fromDomain(it) })
                }
        }
        viewModelScope.launch {
            firestoreRepo.observeTransportRoutes()
                .catch { error ->
                    if (error is CancellationException && generateSequence<Throwable>(error) { it.cause }.none { it is FirebaseFirestoreException }) throw error
                }
                .collect { list ->
                    if (list.isNotEmpty()) dao.upsertTransportRoutes(list.map { TransportEntity.fromDomain(it) })
                }
        }
        viewModelScope.launch {
            firestoreRepo.observeEmergencyContacts()
                .catch { error ->
                    if (error is CancellationException && generateSequence<Throwable>(error) { it.cause }.none { it is FirebaseFirestoreException }) throw error
                }
                .collect { list ->
                    if (list.isNotEmpty()) dao.upsertContacts(list.map { ContactEntity.fromDomain(it) })
                }
        }
    }

    fun refreshUserAndAdminStatus() {
        viewModelScope.launch {
            authSyncMutex.withLock {
                val user = auth.currentUser
                if (user == null) {
                    adminUsersJob?.cancel()
                    adminUsersJob = null
                    _managedUsers.value = emptyList()
                    _authState.value = AuthUiState(user = null, isAdmin = false, statusMessage = null)
                    return@withLock
                }
                val profileResult = firestoreRepo.upsertUserProfileOnSignIn()
                val isAdmin = firestoreRepo.checkIsAdmin()
                val email = resolveUserEmail(user)
                val statusMsg = when {
                    isAdmin && profileResult.isFailure ->
                        "সুপার এডমিন সক্রিয় ($email)"
                    isAdmin ->
                        "সুপার এডমিন যাচাইকৃত ($email)"
                    profileResult.isFailure ->
                        profileResult.exceptionOrNull()?.localizedMessage
                    else -> null
                }
                _authState.value = _authState.value.copy(
                    user = auth.currentUser ?: user,
                    isAdmin = isAdmin,
                    statusMessage = statusMsg
                )
                if (isAdmin) {
                    startAdminUsersListener()
                } else {
                    adminUsersJob?.cancel()
                    adminUsersJob = null
                    _managedUsers.value = emptyList()
                }
            }
        }
    }

    private fun startAdminUsersListener() {
        adminUsersJob?.cancel()
        adminUsersJob = viewModelScope.launch {
            firestoreRepo.observeAllUsers()
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    Log.w(TAG, "Admin users list error: ${error.message}")
                }
                .collect { users ->
                    _managedUsers.value = users
                }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun toggleOnlyBookmarked() {
        _onlyBookmarked.value = !_onlyBookmarked.value
    }

    fun setOnlyBookmarked(enabled: Boolean) {
        _onlyBookmarked.value = enabled
    }

    fun selectStatusFilter(status: String) {
        _statusFilter.value = status
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefs.setThemeMode(mode) }
    }

    fun setAutoSync(enabled: Boolean) {
        viewModelScope.launch { prefs.setAutoSyncEnabled(enabled) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefs.setNotificationsEnabled(enabled) }
    }

    fun toggleBookmark(notice: AdmissionNotice) {
        viewModelScope.launch {
            val isCurrentlyBookmarked = notice.id in bookmarkedIds.value
            if (isCurrentlyBookmarked) {
                dao.deleteBookmark(notice.id)
            } else {
                dao.upsertBookmark(BookmarkEntity(noticeId = notice.id))
            }
            if (auth.currentUser != null) {
                firestoreRepo.syncBookmarkToCloud(notice, !isCurrentlyBookmarked)
            }
        }
    }

    fun setReminder(notice: AdmissionNotice, daysBefore: Int) {
        viewModelScope.launch {
            val entity = ReminderScheduler.schedule(appContext, notice, daysBefore)
            dao.upsertReminder(entity)
            _uiBannerMessage.value = "${notice.universityShort}-এর রিমাইন্ডার সেট হয়েছে ($daysBefore দিন আগে)"
        }
    }

    fun removeReminder(noticeId: String) {
        viewModelScope.launch {
            ReminderScheduler.cancelAlarm(appContext, noticeId)
            dao.deleteReminder(noticeId)
            _uiBannerMessage.value = "রিমাইন্ডার বাতিল হয়েছে"
        }
    }

    fun exportNoticePdf(notice: AdmissionNotice) {
        viewModelScope.launch {
            val result = PdfNoticeExporter.exportNoticePdf(appContext, notice)
            result.onSuccess { exported ->
                _exportedPdf.value = exported
                _uiBannerMessage.value = "PDF সংরক্ষিত: ${exported.displayPath}"
            }.onFailure { err ->
                _uiBannerMessage.value = "PDF তৈরি ব্যর্থ: ${err.localizedMessage}"
            }
        }
    }

    fun clearExportedPdf() {
        _exportedPdf.value = null
    }

    fun clearBannerMessage() {
        _uiBannerMessage.value = null
    }

    fun syncFromWebsites(publishToCloudIfAdmin: Boolean = false) {
        if (_syncState.value.syncing) return
        viewModelScope.launch {
            _syncState.value = _syncState.value.copy(syncing = true, lastMessage = null)
            val result = liveWebSync.syncFromAdmissionWebsites()
            result.onSuccess { fetched ->
                val existingIds = dao.observeNotices().first().map { it.id }.toSet()
                val newOnes = fetched.filter { it.id !in existingIds }
                if (fetched.isNotEmpty()) {
                    dao.upsertNotices(fetched.map { NoticeEntity.fromDomain(it) })
                    if (publishToCloudIfAdmin && _authState.value.isAdmin) {
                        fetched.forEach { firestoreRepo.upsertNotice(it) }
                    }
                    if (newOnes.isNotEmpty() && notificationsEnabled.value) {
                        val first = newOnes.first()
                        NotificationHelper.showNotification(
                            context = appContext,
                            channelId = NotificationHelper.CHANNEL_ALERTS,
                            notificationId = first.id.hashCode(),
                            title = "নতুন ভর্তি বিজ্ঞপ্তি: ${first.universityShort}",
                            body = "${first.title} — শেষ তারিখ: ${first.applicationDeadline}"
                        )
                    }
                }
                prefs.updateLastSyncMillis()
                val msg = if (fetched.isEmpty()) {
                    "সব তথ্য হালনাগাদ আছে।"
                } else {
                    "${fetched.size}টি বিজ্ঞপ্তি সিঙ্ক হয়েছে (${newOnes.size}টি নতুন)।"
                }
                _syncState.value = _syncState.value.copy(
                    syncing = false,
                    lastMessage = msg,
                    discoveredCount = newOnes.size
                )
                _uiBannerMessage.value = msg
            }.onFailure { err ->
                val msg = err.localizedMessage ?: "লাইভ সিঙ্ক অফলাইনে পাওয়া যায়নি।"
                _syncState.value = _syncState.value.copy(syncing = false, lastMessage = msg)
                _uiBannerMessage.value = msg
            }
        }
    }

    // --- Super Admin Cloud CRUD ---

    fun seedCloudCatalogFromLocal() {
        viewModelScope.launch {
            if (!_authState.value.isAdmin) return@launch
            _syncState.value = _syncState.value.copy(syncing = true)
            var count = 0
            notices.value.forEach { if (firestoreRepo.upsertNotice(it).isSuccess) count++ }
            universities.value.forEach { firestoreRepo.upsertUniversity(it) }
            transportRoutes.value.forEach { firestoreRepo.upsertTransportRoute(it) }
            emergencyContacts.value.forEach { firestoreRepo.upsertEmergencyContact(it) }
            _syncState.value = _syncState.value.copy(syncing = false)
            _uiBannerMessage.value = "ক্লাউড সিঙ্ক সম্পন্ন ($count টি নোটিশ প্রকাশিত)।"
        }
    }

    fun adminSaveNotice(notice: AdmissionNotice) {
        viewModelScope.launch {
            val id = notice.id.ifBlank { "${notice.universityShort.lowercase().replace(Regex("[^a-z0-9]"), "_")}_${System.currentTimeMillis()}" }
            val withId = notice.copy(id = id)
            val res = firestoreRepo.upsertNotice(withId)
            res.onSuccess {
                dao.upsertNotices(listOf(NoticeEntity.fromDomain(withId)))
                if (notificationsEnabled.value) {
                    NotificationHelper.showNotification(
                        context = appContext,
                        channelId = NotificationHelper.CHANNEL_ALERTS,
                        notificationId = id.hashCode(),
                        title = "নোটিশ আপডেট: ${withId.universityShort}",
                        body = "${withId.title} • শেষ তারিখ: ${withId.applicationDeadline}"
                    )
                }
                _uiBannerMessage.value = "নোটিশ প্রকাশিত হয়েছে।"
            }.onFailure {
                _uiBannerMessage.value = "সংরক্ষণ ব্যর্থ: ${it.localizedMessage}"
            }
        }
    }

    fun adminDeleteNotice(noticeId: String) {
        viewModelScope.launch {
            firestoreRepo.deleteNotice(noticeId).onSuccess {
                dao.deleteNoticeById(noticeId)
                _uiBannerMessage.value = "নোটিশ মুছে ফেলা হয়েছে।"
            }.onFailure {
                _uiBannerMessage.value = "মুছে ফেলা ব্যর্থ: ${it.localizedMessage}"
            }
        }
    }

    fun adminSaveUniversity(campus: UniversityCampus) {
        viewModelScope.launch {
            val id = campus.id.ifBlank { campus.shortName.lowercase().replace(Regex("[^a-z0-9]"), "_") }
            val withId = campus.copy(id = id)
            firestoreRepo.upsertUniversity(withId).onSuccess {
                dao.upsertUniversities(listOf(UniversityEntity.fromDomain(withId)))
                _uiBannerMessage.value = "ক্যাম্পাস সংরক্ষিত হয়েছে।"
            }.onFailure {
                _uiBannerMessage.value = "সংরক্ষণ ব্যর্থ: ${it.localizedMessage}"
            }
        }
    }

    fun adminDeleteUniversity(id: String) {
        viewModelScope.launch {
            firestoreRepo.deleteUniversity(id).onSuccess {
                dao.deleteUniversityById(id)
                _uiBannerMessage.value = "ক্যাম্পাস মুছে ফেলা হয়েছে।"
            }.onFailure {
                _uiBannerMessage.value = "মুছে ফেলা ব্যর্থ: ${it.localizedMessage}"
            }
        }
    }

    fun adminSaveTransportRoute(route: TransportRoute) {
        viewModelScope.launch {
            val id = route.id.ifBlank { "route_${System.currentTimeMillis()}" }
            val withId = route.copy(id = id)
            firestoreRepo.upsertTransportRoute(withId).onSuccess {
                dao.upsertTransportRoutes(listOf(TransportEntity.fromDomain(withId)))
                _uiBannerMessage.value = "রুট সংরক্ষিত হয়েছে।"
            }.onFailure {
                _uiBannerMessage.value = "সংরক্ষণ ব্যর্থ: ${it.localizedMessage}"
            }
        }
    }

    fun adminDeleteTransportRoute(id: String) {
        viewModelScope.launch {
            firestoreRepo.deleteTransportRoute(id).onSuccess {
                dao.deleteTransportById(id)
                _uiBannerMessage.value = "রুট মুছে ফেলা হয়েছে।"
            }.onFailure {
                _uiBannerMessage.value = "মুছে ফেলা ব্যর্থ: ${it.localizedMessage}"
            }
        }
    }

    fun adminSaveContact(contact: EmergencyContact) {
        viewModelScope.launch {
            val id = contact.id.ifBlank { "contact_${System.currentTimeMillis()}" }
            val withId = contact.copy(id = id)
            firestoreRepo.upsertEmergencyContact(withId).onSuccess {
                dao.upsertContacts(listOf(ContactEntity.fromDomain(withId)))
                _uiBannerMessage.value = "যোগাযোগ সংরক্ষিত হয়েছে।"
            }.onFailure {
                _uiBannerMessage.value = "সংরক্ষণ ব্যর্থ: ${it.localizedMessage}"
            }
        }
    }

    fun adminDeleteContact(id: String) {
        viewModelScope.launch {
            firestoreRepo.deleteEmergencyContact(id).onSuccess {
                dao.deleteContactById(id)
                _uiBannerMessage.value = "যোগাযোগ মুছে ফেলা হয়েছে।"
            }.onFailure {
                _uiBannerMessage.value = "মুছে ফেলা ব্যর্থ: ${it.localizedMessage}"
            }
        }
    }

    fun adminUpdateUser(uid: String, role: String, banned: Boolean) {
        viewModelScope.launch {
            firestoreRepo.updateUserManagement(uid, role, banned).onSuccess {
                _uiBannerMessage.value = "ব্যবহারকারীর অনুমতি হালনাগাদ হয়েছে।"
            }.onFailure {
                _uiBannerMessage.value = "হালনাগাদ ব্যর্থ: ${it.localizedMessage}"
            }
        }
    }

    fun adminDeleteUser(uid: String) {
        viewModelScope.launch {
            firestoreRepo.deleteUserProfile(uid).onSuccess {
                _uiBannerMessage.value = "ব্যবহারকারীর প্রোফাইল মুছে ফেলা হয়েছে।"
            }.onFailure {
                _uiBannerMessage.value = "মুছে ফেলা ব্যর্থ: ${it.localizedMessage}"
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        auth.removeAuthStateListener(authListener)
        adminUsersJob?.cancel()
    }
}

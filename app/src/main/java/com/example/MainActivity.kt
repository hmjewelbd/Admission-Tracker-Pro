package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DirectionsTransit
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.DirectionsTransit
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesManager
import com.example.data.model.AdmissionNotice
import com.example.data.model.ThemeMode
import com.example.data.remote.FirestoreRepository
import com.example.data.remote.LiveWebSyncService
import com.example.data.remote.configureAppCheck
import com.example.notifications.NotificationHelper
import com.example.sync.AdmissionSyncJobService
import com.example.ui.AdmissionViewModel
import com.example.ui.isNoticeExpired
import com.example.ui.screens.AdminAndSettingsScreen
import com.example.ui.screens.CampusMapScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.NoticeDetailSheet
import com.example.ui.screens.NoticesScreen
import com.example.ui.screens.TransitAndContactsScreen
import com.example.ui.theme.AdmissionTrackerTheme
import com.example.utils.MapAndShareHelper
import com.example.utils.PdfNoticeExporter

object Routes {
    const val DASHBOARD = "dashboard"
    const val NOTICES = "notices"
    const val CAMPUS_MAP = "campus_map"
    const val TRANSIT_CONTACTS = "transit_contacts"
    const val ADMIN_SETTINGS = "admin_settings"
}

private data class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val APP_TABS = listOf(
    NavTab(Routes.DASHBOARD, "হোম", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    NavTab(Routes.NOTICES, "নোটিশ", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    NavTab(Routes.CAMPUS_MAP, "ম্যাপ", Icons.Filled.Map, Icons.Outlined.Map),
    NavTab(Routes.TRANSIT_CONTACTS, "যাতায়াত", Icons.Filled.DirectionsTransit, Icons.Outlined.DirectionsTransit),
    NavTab(Routes.ADMIN_SETTINGS, "সেটিংস", Icons.Filled.AdminPanelSettings, Icons.Outlined.AdminPanelSettings)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Configure App Check with launch intent before rendering UI or creating ViewModels
        configureAppCheck(this, intent)
        NotificationHelper.ensureChannels(this)
        AdmissionSyncJobService.schedulePeriodicSync(this)

        enableEdgeToEdge()
        setContent {
            AdmissionTrackerApp()
        }
    }
}

@Composable
fun AdmissionTrackerApp() {
    val viewModel: AdmissionViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                AdmissionViewModel(
                    appContext = app.applicationContext,
                    database = AppDatabase.getInstance(app),
                    firestoreRepo = FirestoreRepository(app),
                    liveWebSync = LiveWebSyncService(),
                    prefs = PreferencesManager(app)
                )
            }
        }
    )

    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val autoSyncEnabled by viewModel.autoSyncEnabled.collectAsStateWithLifecycle()
    val notificationsEnabled by viewModel.notificationsEnabled.collectAsStateWithLifecycle()
    val lastSyncMillis by viewModel.lastSyncMillis.collectAsStateWithLifecycle()
    val notices by viewModel.notices.collectAsStateWithLifecycle()
    val filteredNotices by viewModel.filteredNotices.collectAsStateWithLifecycle()
    val universities by viewModel.universities.collectAsStateWithLifecycle()
    val transportRoutes by viewModel.transportRoutes.collectAsStateWithLifecycle()
    val emergencyContacts by viewModel.emergencyContacts.collectAsStateWithLifecycle()
    val bookmarkedIds by viewModel.bookmarkedIds.collectAsStateWithLifecycle()
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val onlyBookmarked by viewModel.onlyBookmarked.collectAsStateWithLifecycle()
    val statusFilter by viewModel.statusFilter.collectAsStateWithLifecycle()
    val syncState by viewModel.syncState.collectAsStateWithLifecycle()
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val managedUsers by viewModel.managedUsers.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.uiBannerMessage.collectAsStateWithLifecycle()
    val exportedPdf by viewModel.exportedPdf.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Routes.DASHBOARD
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedNotice by remember { mutableStateOf<AdmissionNotice?>(null) }

    LaunchedEffect(bannerMessage) {
        val msg = bannerMessage ?: return@LaunchedEffect
        val pdf = exportedPdf
        if (pdf != null) {
            val res = snackbarHostState.showSnackbar(
                message = msg,
                actionLabel = "PDF খুলুন",
                duration = SnackbarDuration.Long
            )
            if (res == SnackbarResult.ActionPerformed) {
                PdfNoticeExporter.openPdfUri(context, pdf.shareUri)
            }
            viewModel.clearExportedPdf()
        } else {
            snackbarHostState.showSnackbar(msg)
        }
        viewModel.clearBannerMessage()
    }

    AdmissionTrackerTheme(themeMode = themeMode) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 700.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar {
                            APP_TABS.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(tab.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag("nav_${tab.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail {
                            APP_TABS.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(tab.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) }
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = Routes.DASHBOARD,
                            modifier = Modifier.widthIn(max = 760.dp)
                        ) {
                            composable(Routes.DASHBOARD) {
                                DashboardScreen(
                                    notices = notices,
                                    bookmarkedIds = bookmarkedIds,
                                    reminders = reminders,
                                    syncState = syncState,
                                    lastSyncMillis = lastSyncMillis,
                                    themeMode = themeMode,
                                    onToggleTheme = {
                                        val next = if (themeMode == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
                                        viewModel.setThemeMode(next)
                                    },
                                    onSyncNow = { viewModel.syncFromWebsites(authState.isAdmin) },
                                    onOpenNoticesFilter = { bookmarked, status ->
                                        viewModel.setOnlyBookmarked(bookmarked)
                                        viewModel.selectStatusFilter(status)
                                        navController.navigate(Routes.NOTICES) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    onNoticeClick = { selectedNotice = it },
                                    onToggleBookmark = { viewModel.toggleBookmark(it) },
                                    onToggleReminder = { selectedNotice = it },
                                    onCancelReminder = { viewModel.removeReminder(it) },
                                    onExportPdf = { viewModel.exportNoticePdf(it) },
                                    onShareNotice = { MapAndShareHelper.shareNotice(context, it) }
                                )
                            }

                            composable(Routes.NOTICES) {
                                val activeCount = remember(notices) {
                                    notices.count { !isNoticeExpired(it) }
                                }
                                val closedCount = notices.size - activeCount
                                NoticesScreen(
                                    notices = filteredNotices,
                                    bookmarkedIds = bookmarkedIds,
                                    reminders = reminders,
                                    searchQuery = searchQuery,
                                    selectedCategory = selectedCategory,
                                    onlyBookmarked = onlyBookmarked,
                                    statusFilter = statusFilter,
                                    activeCount = activeCount,
                                    closedCount = closedCount,
                                    onSearchChange = viewModel::updateSearchQuery,
                                    onSelectCategory = viewModel::selectCategory,
                                    onToggleOnlyBookmarked = viewModel::toggleOnlyBookmarked,
                                    onSelectStatusFilter = viewModel::selectStatusFilter,
                                    onNoticeClick = { selectedNotice = it },
                                    onToggleBookmark = { viewModel.toggleBookmark(it) },
                                    onRequestReminder = { selectedNotice = it },
                                    onExportPdf = { viewModel.exportNoticePdf(it) },
                                    onShareNotice = { MapAndShareHelper.shareNotice(context, it) }
                                )
                            }

                            composable(Routes.CAMPUS_MAP) {
                                CampusMapScreen(universities = universities)
                            }

                            composable(Routes.TRANSIT_CONTACTS) {
                                TransitAndContactsScreen(
                                    routes = transportRoutes,
                                    contacts = emergencyContacts
                                )
                            }

                            composable(Routes.ADMIN_SETTINGS) {
                                AdminAndSettingsScreen(
                                    themeMode = themeMode,
                                    autoSyncEnabled = autoSyncEnabled,
                                    notificationsEnabled = notificationsEnabled,
                                    lastSyncMillis = lastSyncMillis,
                                    syncState = syncState,
                                    authState = authState,
                                    notices = notices,
                                    universities = universities,
                                    routes = transportRoutes,
                                    contacts = emergencyContacts,
                                    managedUsers = managedUsers,
                                    onThemeModeChange = viewModel::setThemeMode,
                                    onAutoSyncChange = viewModel::setAutoSync,
                                    onNotificationsChange = viewModel::setNotificationsEnabled,
                                    onSyncWebNow = viewModel::syncFromWebsites,
                                    onAuthRefresh = viewModel::refreshUserAndAdminStatus,
                                    onSeedCloudCatalog = viewModel::seedCloudCatalogFromLocal,
                                    onSaveNotice = viewModel::adminSaveNotice,
                                    onDeleteNotice = viewModel::adminDeleteNotice,
                                    onSaveUniversity = viewModel::adminSaveUniversity,
                                    onDeleteUniversity = viewModel::adminDeleteUniversity,
                                    onSaveRoute = viewModel::adminSaveTransportRoute,
                                    onDeleteRoute = viewModel::adminDeleteTransportRoute,
                                    onSaveContact = viewModel::adminSaveContact,
                                    onDeleteContact = viewModel::adminDeleteContact,
                                    onUpdateUser = viewModel::adminUpdateUser,
                                    onDeleteUser = viewModel::adminDeleteUser
                                )
                            }
                        }
                    }
                }
            }

            val detail = selectedNotice
            if (detail != null) {
                NoticeDetailSheet(
                    notice = detail,
                    isBookmarked = detail.id in bookmarkedIds,
                    hasReminder = reminders.any { it.noticeId == detail.id },
                    onDismiss = { selectedNotice = null },
                    onToggleBookmark = { viewModel.toggleBookmark(detail) },
                    onSetReminder = { days -> viewModel.setReminder(detail, days) },
                    onCancelReminder = { viewModel.removeReminder(detail.id) },
                    onExportPdf = { viewModel.exportNoticePdf(detail) },
                    onShare = { MapAndShareHelper.shareNotice(context, detail) }
                )
            }
        }
    }
}

package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.model.AdmissionNotice
import com.example.data.model.EmergencyContact
import com.example.data.model.ThemeMode
import com.example.data.model.TransportRoute
import com.example.data.model.UniversityCampus
import com.example.data.model.UserProfile
import com.example.ui.AuthUiState
import com.example.ui.WebSyncState
import com.example.ui.components.GoogleSignInButton
import com.example.utils.DateUtils
import com.example.utils.SUPER_ADMIN_EMAIL
import com.example.utils.attemptAutoSignIn
import com.example.utils.resolveUserEmail
import com.example.utils.signOutGoogle
import com.example.utils.switchGoogleAccount

@Composable
fun AdminAndSettingsScreen(
    themeMode: ThemeMode,
    autoSyncEnabled: Boolean,
    notificationsEnabled: Boolean,
    lastSyncMillis: Long,
    syncState: WebSyncState,
    authState: AuthUiState,
    notices: List<AdmissionNotice>,
    universities: List<UniversityCampus>,
    routes: List<TransportRoute>,
    contacts: List<EmergencyContact>,
    managedUsers: List<UserProfile>,
    onThemeModeChange: (ThemeMode) -> Unit,
    onAutoSyncChange: (Boolean) -> Unit,
    onNotificationsChange: (Boolean) -> Unit,
    onSyncWebNow: (publishToCloud: Boolean) -> Unit,
    onAuthRefresh: () -> Unit,
    onSeedCloudCatalog: () -> Unit,
    onSaveNotice: (AdmissionNotice) -> Unit,
    onDeleteNotice: (String) -> Unit,
    onSaveUniversity: (UniversityCampus) -> Unit,
    onDeleteUniversity: (String) -> Unit,
    onSaveRoute: (TransportRoute) -> Unit,
    onDeleteRoute: (String) -> Unit,
    onSaveContact: (EmergencyContact) -> Unit,
    onDeleteContact: (String) -> Unit,
    onUpdateUser: (uid: String, role: String, banned: Boolean) -> Unit,
    onDeleteUser: (uid: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var authError by remember { mutableStateOf<String?>(null) }
    var isSwitchingAccount by remember { mutableStateOf(false) }
    var adminTab by remember { mutableIntStateOf(0) } // 0=Notices, 1=Campuses, 2=Transit, 3=Contacts, 4=Users

    LaunchedEffect(Unit) {
        if (authState.user == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    authError = null
                    onAuthRefresh()
                },
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    var editingNotice by remember { mutableStateOf<AdmissionNotice?>(null) }
    var showNoticeDialog by remember { mutableStateOf(false) }

    var editingCampus by remember { mutableStateOf<UniversityCampus?>(null) }
    var showCampusDialog by remember { mutableStateOf(false) }

    var editingRoute by remember { mutableStateOf<TransportRoute?>(null) }
    var showRouteDialog by remember { mutableStateOf(false) }

    var editingContact by remember { mutableStateOf<EmergencyContact?>(null) }
    var showContactDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "অ্যাপ সেটিংস ও ডার্ক মোড",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        ThemeMode.entries.forEachIndexed { idx, mode ->
                            SegmentedButton(
                                selected = themeMode == mode,
                                onClick = { onThemeModeChange(mode) },
                                shape = SegmentedButtonDefaults.itemShape(idx, ThemeMode.entries.size),
                                modifier = Modifier.testTag("theme_mode_${mode.name.lowercase()}")
                            ) {
                                Text(
                                    when (mode) {
                                        ThemeMode.SYSTEM -> "System"
                                        ThemeMode.LIGHT -> "Light"
                                        ThemeMode.DARK -> "Dark"
                                    }
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("নোটিশ অ্যালার্ট (Push Alerts)", style = MaterialTheme.typography.titleSmall)
                            Text("নতুন বিজ্ঞপ্তি ও ডেডলাইন রিমাইন্ডার", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = notificationsEnabled, onCheckedChange = onNotificationsChange)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("অটো-সিঙ্ক (Auto Web Sync)", style = MaterialTheme.typography.titleSmall)
                            Text("admission-calendar.com ও অফলাইন ক্যাশ", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = autoSyncEnabled, onCheckedChange = onAutoSyncChange)
                    }

                    HorizontalDivider()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("সর্বশেষ আপডেট", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(DateUtils.formatTimestamp(lastSyncMillis), style = MaterialTheme.typography.labelLarge)
                        }
                        Button(
                            onClick = { onSyncWebNow(authState.isAdmin) },
                            enabled = !syncState.syncing,
                            modifier = Modifier.testTag("settings_sync_web_btn")
                        ) {
                            if (syncState.syncing) {
                                CircularProgressIndicator(Modifier.size(16.dp), MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Outlined.Refresh, null, Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(6.dp))
                            Text("Sync Now")
                        }
                    }
                }
            }
        }

        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.AdminPanelSettings, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "সুপার এডমিন ও ক্লাউড অ্যাকাউন্ট",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (authState.user == null) {
                        Text(
                            text = "সাধারণ শিক্ষার্থীদের লগইনের প্রয়োজন নেই। তথ্য পরিবর্তন, সংযোজন ও ইউজার ম্যানেজমেন্টের জন্য সুপার এডমিন ($SUPER_ADMIN_EMAIL) গুগল দিয়ে সাইন-ইন করুন।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        GoogleSignInButton(
                            onAuthSuccess = {
                                authError = null
                                onAuthRefresh()
                            },
                            onAuthError = { msg -> authError = msg },
                            onAuthCancelled = {
                                authError = "সাইন-ইন বাতিল করা হয়েছে। আবার চেষ্টা করতে বাটনে ট্যাপ করুন।"
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (authError != null) {
                            Text(
                                text = authError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    } else {
                        val resolvedEmail = resolveUserEmail(authState.user)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = authState.user.displayName?.takeIf { it.isNotBlank() }
                                        ?: resolvedEmail.substringBefore("@").ifBlank { "Signed In" },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = resolvedEmail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(4.dp))
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = if (authState.isAdmin) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = if (authState.isAdmin) "Super Admin Verified" else "Student Sync Account",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (authState.isAdmin) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onAuthRefresh() },
                                    modifier = Modifier.testTag("refresh_auth_button")
                                ) {
                                    Icon(Icons.Outlined.Refresh, contentDescription = "Verify admin status")
                                }
                                IconButton(
                                    onClick = {
                                        authError = null
                                        signOutGoogle(credentialManager, scope) {
                                            onAuthRefresh()
                                        }
                                    },
                                    modifier = Modifier.testTag("sign_out_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = "Sign out")
                                }
                            }
                        }

                        if (!authState.isAdmin) {
                            Text(
                                text = "সুপার এডমিন প্যানেল খুলতে $SUPER_ADMIN_EMAIL অ্যাকাউন্ট দিয়ে সাইন-ইন করুন।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(
                                onClick = {
                                    isSwitchingAccount = true
                                    authError = null
                                    switchGoogleAccount(
                                        context = context,
                                        credentialManager = credentialManager,
                                        onAuthSuccess = {
                                            isSwitchingAccount = false
                                            onAuthRefresh()
                                        },
                                        onAuthError = { msg ->
                                            isSwitchingAccount = false
                                            authError = msg
                                        },
                                        scope = scope,
                                        onAuthCancelled = {
                                            isSwitchingAccount = false
                                            authError = "অ্যাকাউন্ট পরিবর্তন বাতিল হয়েছে।"
                                        }
                                    )
                                },
                                enabled = !isSwitchingAccount,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("switch_google_account_button")
                            ) {
                                if (isSwitchingAccount) {
                                    CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Outlined.SwapHoriz, null, Modifier.size(18.dp))
                                }
                                Spacer(Modifier.width(8.dp))
                                Text("অন্য Google অ্যাকাউন্টে লগইন করুন")
                            }
                        }

                        if (authError != null) {
                            Text(
                                text = authError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }

        if (authState.isAdmin) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "সুপার এডমিন কন্ট্রোল প্যানেল",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedButton(onClick = onSeedCloudCatalog) {
                            Icon(Icons.Outlined.CloudUpload, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Sync All to Cloud")
                        }
                    }

                    val tabs = listOf("Notices", "Campuses", "Transit", "Contacts", "Users")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(tabs.size) { index ->
                            FilterChip(
                                selected = adminTab == index,
                                onClick = { adminTab = index },
                                label = { Text(tabs[index]) },
                                modifier = Modifier.testTag("admin_tab_${tabs[index].lowercase()}")
                            )
                        }
                    }

                    if (adminTab in 0..3) {
                        Button(
                            onClick = {
                                when (adminTab) {
                                    0 -> { editingNotice = null; showNoticeDialog = true }
                                    1 -> { editingCampus = null; showCampusDialog = true }
                                    2 -> { editingRoute = null; showRouteDialog = true }
                                    3 -> { editingContact = null; showContactDialog = true }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Outlined.Add, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Add New ${tabs[adminTab].dropLast(1)}")
                        }
                    }
                }
            }

            when (adminTab) {
                0 -> items(notices, key = { "adm_n_${it.id}" }) { notice ->
                    AdminItemRow(
                        title = "${notice.universityShort}: ${notice.title}",
                        subtitle = "Deadline: ${notice.applicationDeadline} • ${notice.status}",
                        onEdit = { editingNotice = notice; showNoticeDialog = true },
                        onDelete = { onDeleteNotice(notice.id) }
                    )
                }
                1 -> items(universities, key = { "adm_u_${it.id}" }) { campus ->
                    AdminItemRow(
                        title = "${campus.shortName} — ${campus.name}",
                        subtitle = "${campus.city} • ${campus.departments.size} depts",
                        onEdit = { editingCampus = campus; showCampusDialog = true },
                        onDelete = { onDeleteUniversity(campus.id) }
                    )
                }
                2 -> items(routes, key = { "adm_t_${it.id}" }) { route ->
                    AdminItemRow(
                        title = "${route.mode}: ${route.destinationCity}",
                        subtitle = "${route.carrierName} • ${route.fareRange}",
                        onEdit = { editingRoute = route; showRouteDialog = true },
                        onDelete = { onDeleteRoute(route.id) }
                    )
                }
                3 -> items(contacts, key = { "adm_c_${it.id}" }) { contact ->
                    AdminItemRow(
                        title = contact.title,
                        subtitle = "${contact.phone} • ${contact.email}",
                        onEdit = { editingContact = contact; showContactDialog = true },
                        onDelete = { onDeleteContact(contact.id) }
                    )
                }
                4 -> items(managedUsers, key = { "adm_usr_${it.uid}" }) { user ->
                    val isSelf = user.uid == authState.user?.uid
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(user.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(user.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = "Role: ${user.role} • ${if (user.banned) "Blocked" else "Active"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (user.banned) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                )
                            }
                            if (!isSelf) {
                                Row {
                                    IconButton(
                                        onClick = {
                                            val nextRole = if (user.role == "ADMIN") "USER" else "ADMIN"
                                            onUpdateUser(user.uid, nextRole, user.banned)
                                        }
                                    ) {
                                        Icon(Icons.Outlined.Shield, contentDescription = "Toggle Admin Role")
                                    }
                                    IconButton(
                                        onClick = { onUpdateUser(user.uid, user.role, !user.banned) }
                                    ) {
                                        Icon(
                                            Icons.Outlined.Block,
                                            contentDescription = "Toggle Ban",
                                            tint = if (user.banned) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { onDeleteUser(user.uid) }) {
                                        Icon(Icons.Outlined.Delete, contentDescription = "Delete User", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNoticeDialog) {
        NoticeEditDialog(
            initial = editingNotice,
            onDismiss = { showNoticeDialog = false },
            onSave = {
                onSaveNotice(it)
                showNoticeDialog = false
            }
        )
    }
    if (showCampusDialog) {
        CampusEditDialog(
            initial = editingCampus,
            onDismiss = { showCampusDialog = false },
            onSave = {
                onSaveUniversity(it)
                showCampusDialog = false
            }
        )
    }
    if (showRouteDialog) {
        TransportEditDialog(
            initial = editingRoute,
            onDismiss = { showRouteDialog = false },
            onSave = {
                onSaveRoute(it)
                showRouteDialog = false
            }
        )
    }
    if (showContactDialog) {
        ContactEditDialog(
            initial = editingContact,
            onDismiss = { showContactDialog = false },
            onSave = {
                onSaveContact(it)
                showContactDialog = false
            }
        )
    }
}

@Composable
private fun AdminItemRow(
    title: String,
    subtitle: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Outlined.Edit, contentDescription = "Edit")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

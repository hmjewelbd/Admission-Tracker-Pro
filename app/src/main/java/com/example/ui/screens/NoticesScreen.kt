package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.OpenInBrowser
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ReminderEntity
import com.example.data.model.AdmissionCategory
import com.example.data.model.AdmissionNotice
import com.example.notifications.NotificationHelper
import com.example.ui.components.DeadlinePill
import com.example.ui.components.EmptyStateView
import com.example.ui.components.NoticeCard
import com.example.utils.MapAndShareHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoticesScreen(
    notices: List<AdmissionNotice>,
    bookmarkedIds: Set<String>,
    reminders: List<ReminderEntity>,
    searchQuery: String,
    selectedCategory: String,
    onlyBookmarked: Boolean,
    statusFilter: String,
    activeCount: Int,
    closedCount: Int,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (String) -> Unit,
    onToggleOnlyBookmarked: () -> Unit,
    onSelectStatusFilter: (String) -> Unit,
    onNoticeClick: (AdmissionNotice) -> Unit,
    onToggleBookmark: (AdmissionNotice) -> Unit,
    onRequestReminder: (AdmissionNotice) -> Unit,
    onExportPdf: (AdmissionNotice) -> Unit,
    onShareNotice: (AdmissionNotice) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("বিশ্ববিদ্যালয় বা ইউনিট খুঁজুন") },
                leadingIcon = {
                    Icon(imageVector = Icons.Outlined.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(imageVector = Icons.Outlined.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("notices_search_input")
            )

            Spacer(modifier = Modifier.height(10.dp))
            val statusOptions = listOf(
                Triple("ACTIVE", "চলমান ($activeCount)", "status_active"),
                Triple("CLOSED", "মেয়াদোত্তীর্ণ ($closedCount)", "status_closed"),
                Triple("ALL", "সব (${activeCount + closedCount})", "status_all")
            )
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                statusOptions.forEachIndexed { index, (key, label, tag) ->
                    SegmentedButton(
                        selected = statusFilter == key,
                        onClick = { onSelectStatusFilter(key) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = statusOptions.size
                        ),
                        icon = {},
                        modifier = Modifier.testTag(tag),
                        label = {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = onlyBookmarked,
                        onClick = onToggleOnlyBookmarked,
                        label = { Text("বুকমার্ক (${bookmarkedIds.size})") },
                        leadingIcon = {
                            Icon(
                                imageVector = if (onlyBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        modifier = Modifier.testTag("filter_bookmarked")
                    )
                }
                item {
                    FilterChip(
                        selected = selectedCategory == "ALL",
                        onClick = { onSelectCategory("ALL") },
                        label = { Text("সবগুলো") },
                        modifier = Modifier.testTag("filter_all")
                    )
                }
                items(AdmissionCategory.entries) { category ->
                    FilterChip(
                        selected = selectedCategory == category.name,
                        onClick = { onSelectCategory(category.name) },
                        label = { Text(category.labelBn) },
                        modifier = Modifier.testTag("filter_${category.name.lowercase()}")
                    )
                }
            }
        }

        if (notices.isEmpty()) {
            EmptyStateView(
                icon = Icons.Outlined.Search,
                title = "কোনো বিজ্ঞপ্তি পাওয়া যায়নি"
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(notices, key = { it.id }) { notice ->
                    NoticeCard(
                        notice = notice,
                        isBookmarked = notice.id in bookmarkedIds,
                        hasReminder = reminders.any { it.noticeId == notice.id },
                        onClick = { onNoticeClick(notice) },
                        onToggleBookmark = { onToggleBookmark(notice) },
                        onToggleReminder = { onRequestReminder(notice) },
                        onExportPdf = { onExportPdf(notice) },
                        onShare = { onShareNotice(notice) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoticeDetailSheet(
    notice: AdmissionNotice,
    isBookmarked: Boolean,
    hasReminder: Boolean,
    onDismiss: () -> Unit,
    onToggleBookmark: () -> Unit,
    onSetReminder: (Int) -> Unit,
    onCancelReminder: () -> Unit,
    onExportPdf: () -> Unit,
    onShare: () -> Unit
) {
    val context = LocalContext.current
    var showReminderPicker by remember { mutableStateOf(false) }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            showReminderPicker = true
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DeadlinePill(notice.applicationDeadline, notice.status)
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Toggle bookmark",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = notice.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${notice.universityName} (${notice.universityShort})",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(12.dp))

            DetailRow("ইউনিট", notice.unit)
            DetailRow("আবেদনের শুরু", notice.applicationStart.ifBlank { "চলমান" })
            DetailRow("আবেদনের শেষ তারিখ", notice.applicationDeadline)
            DetailRow("ভর্তি পরীক্ষার তারিখ", notice.examDate)
            if (notice.applicationFee.isNotBlank()) DetailRow("আবেদন ফি", notice.applicationFee)
            if (notice.eligibility.isNotBlank()) DetailRow("যোগ্যতা", notice.eligibility)
            if (notice.summary.isNotBlank()) DetailRow("সারসংক্ষেপ", notice.summary)

            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onExportPdf,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sheet_pdf_button")
                ) {
                    Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("PDF")
                }
                OutlinedButton(
                    onClick = onShare,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sheet_share_button")
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        if (hasReminder) {
                            onCancelReminder()
                        } else if (NotificationHelper.hasNotificationPermission(context) ||
                            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
                        ) {
                            showReminderPicker = true
                        } else {
                            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sheet_reminder_button")
                ) {
                    Icon(Icons.Outlined.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (hasReminder) "Cancel Alert" else "Set Reminder")
                }

                if (notice.officialUrl.isNotBlank()) {
                    OutlinedButton(
                        onClick = { MapAndShareHelper.openUrl(context, notice.officialUrl) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sheet_portal_button")
                    ) {
                        Icon(Icons.Outlined.OpenInBrowser, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Portal")
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showReminderPicker) {
        AlertDialog(
            onDismissRequest = { showReminderPicker = false },
            title = { Text("রিমাইন্ডার") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1, 3, 7).forEach { days ->
                        OutlinedButton(
                            onClick = {
                                onSetReminder(days)
                                showReminderPicker = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("$days দিন আগে")
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showReminderPicker = false }) { Text("বাতিল") }
            }
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 5.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

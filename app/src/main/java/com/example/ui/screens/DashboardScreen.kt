package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.ReminderEntity
import com.example.data.model.AdmissionNotice
import com.example.data.model.ThemeMode
import com.example.ui.WebSyncState
import com.example.ui.components.DeadlinePill
import com.example.ui.components.NoticeCard
import com.example.utils.DateUtils

@Composable
fun DashboardScreen(
    notices: List<AdmissionNotice>,
    bookmarkedIds: Set<String>,
    reminders: List<ReminderEntity>,
    syncState: WebSyncState,
    lastSyncMillis: Long,
    themeMode: ThemeMode,
    onToggleTheme: () -> Unit,
    onSyncNow: () -> Unit,
    onOpenNoticesFilter: (bookmarkedOnly: Boolean) -> Unit,
    onNoticeClick: (AdmissionNotice) -> Unit,
    onToggleBookmark: (AdmissionNotice) -> Unit,
    onToggleReminder: (AdmissionNotice) -> Unit,
    onCancelReminder: (String) -> Unit,
    onExportPdf: (AdmissionNotice) -> Unit,
    onShareNotice: (AdmissionNotice) -> Unit,
    modifier: Modifier = Modifier
) {
    val upcomingSorted = notices.sortedBy {
        DateUtils.daysUntil(it.applicationDeadline)?.let { d -> if (d < 0) 9999L else d } ?: 9998L
    }
    val nextSpotlight = upcomingSorted.firstOrNull {
        (DateUtils.daysUntil(it.applicationDeadline) ?: -1L) >= 0L
    } ?: upcomingSorted.firstOrNull()

    val openCount = notices.count { (DateUtils.daysUntil(it.applicationDeadline) ?: -1L) >= 0L }
    val urgentCount = notices.count {
        val d = DateUtils.daysUntil(it.applicationDeadline)
        d != null && d in 0L..7L
    }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_campus)
    } else {
        null
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                shape = MaterialTheme.shapes.extraLarge,
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                ) {
                    AsyncImage(
                        model = R.drawable.img_hero_campus,
                        contentDescription = "University admission campus banner",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xCC064E3B),
                                        Color(0xE60B1120)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.16f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (syncState.cloudConnected) Icons.Outlined.CloudDone else Icons.Outlined.CloudOff,
                                        contentDescription = null,
                                        tint = Color(0xFFA7F3D0),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (syncState.cloudConnected) "Cloud Synced" else "Offline Mode Ready",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }

                            Row {
                                IconButton(
                                    onClick = onToggleTheme,
                                    modifier = Modifier.testTag("dashboard_theme_toggle")
                                ) {
                                    Icon(
                                        imageVector = if (themeMode == ThemeMode.DARK) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                        contentDescription = "Toggle dark mode",
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                IconButton(
                                    onClick = onSyncNow,
                                    modifier = Modifier.testTag("dashboard_sync_button")
                                ) {
                                    if (syncState.syncing) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            color = Color.White,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Outlined.Refresh,
                                            contentDescription = "Sync from admission-calendar.com",
                                            tint = Color.White,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Column {
                            Text(
                                text = "Admission Tracker Pro",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Last update: ${DateUtils.formatTimestamp(lastSyncMillis)} • ${notices.size} circulars cached",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFD1FAE5)
                            )
                        }
                    }
                }
            }
        }

        if (nextSpotlight != null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("spotlight_card")
                        .clickable { onNoticeClick(nextSpotlight) },
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.Timer,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "নিকটতম ডেডলাইন (Next Deadline)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            DeadlinePill(nextSpotlight.applicationDeadline, nextSpotlight.status)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${nextSpotlight.universityShort} — ${nextSpotlight.title}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Deadline: ${nextSpotlight.applicationDeadline}  |  Exam: ${nextSpotlight.examDate}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricTile(
                    icon = Icons.Outlined.EventAvailable,
                    label = "আবেদন চলছে",
                    value = "$openCount",
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = { onOpenNoticesFilter(false) },
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    icon = Icons.Outlined.Schedule,
                    label = "৭ দিনে শেষ",
                    value = "$urgentCount",
                    tint = MaterialTheme.colorScheme.tertiary,
                    onClick = { onOpenNoticesFilter(false) },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricTile(
                    icon = Icons.Outlined.Bookmark,
                    label = "বুকমার্ক",
                    value = "${bookmarkedIds.size}",
                    tint = MaterialTheme.colorScheme.secondary,
                    onClick = { onOpenNoticesFilter(true) },
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    icon = Icons.Outlined.NotificationsActive,
                    label = "রিমাইন্ডার",
                    value = "${reminders.size}",
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = { onOpenNoticesFilter(false) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (reminders.isNotEmpty()) {
            item {
                Text(
                    text = "সক্রিয় রিমাইন্ডার (Active Reminders)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(reminders, key = { it.noticeId }) { reminder ->
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .clip(MaterialTheme.shapes.medium)
                                .clickable { onCancelReminder(reminder.noticeId) }
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                Text(
                                    text = "${reminder.universityShort} • ${reminder.daysBefore}d alert",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Text(
                                    text = DateUtils.formatTimestamp(reminder.triggerAtMillis),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "আসন্ন ভর্তি সূচি (Upcoming Deadlines)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "সব দেখুন",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clickable { onOpenNoticesFilter(false) }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }
        }

        items(upcomingSorted.take(5), key = { it.id }) { notice ->
            NoticeCard(
                notice = notice,
                isBookmarked = notice.id in bookmarkedIds,
                hasReminder = reminders.any { it.noticeId == notice.id },
                onClick = { onNoticeClick(notice) },
                onToggleBookmark = { onToggleBookmark(notice) },
                onToggleReminder = { onToggleReminder(notice) },
                onExportPdf = { onExportPdf(notice) },
                onShare = { onShareNotice(notice) }
            )
        }
    }
}

@Composable
private fun MetricTile(
    icon: ImageVector,
    label: String,
    value: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = tint.copy(alpha = 0.14f),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

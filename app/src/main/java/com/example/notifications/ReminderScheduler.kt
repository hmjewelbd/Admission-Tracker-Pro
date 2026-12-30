package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.AppDatabase
import com.example.data.local.ReminderEntity
import com.example.data.model.AdmissionNotice
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object ReminderScheduler {
    const val EXTRA_NOTICE_ID = "extra_notice_id"
    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_BODY = "extra_body"

    fun computeTriggerTimeMillis(deadlineIso: String, daysBefore: Int): Long {
        val now = System.currentTimeMillis()
        val parsed = runCatching {
            SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }.parse(deadlineIso.trim())
        }.getOrNull()

        if (parsed != null) {
            val cal = Calendar.getInstance().apply {
                time = parsed
                add(Calendar.DAY_OF_YEAR, -daysBefore)
                set(Calendar.HOUR_OF_DAY, 9)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            if (cal.timeInMillis > now + 5_000L) {
                return cal.timeInMillis
            }
        }
        // If deadline is already within window, schedule shortly so reminder still alerts the student
        return now + 60_000L
    }

    fun schedule(context: Context, notice: AdmissionNotice, daysBefore: Int): ReminderEntity {
        val triggerAt = computeTriggerTimeMillis(notice.applicationDeadline, daysBefore)
        val reminder = ReminderEntity(
            noticeId = notice.id,
            title = notice.title,
            universityShort = notice.universityShort,
            triggerAtMillis = triggerAt,
            daysBefore = daysBefore,
            enabled = true
        )
        scheduleAlarm(context, reminder)
        return reminder
    }

    fun scheduleAlarm(context: Context, reminder: ReminderEntity) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            putExtra(EXTRA_NOTICE_ID, reminder.noticeId)
            putExtra(EXTRA_TITLE, "${reminder.universityShort} Deadline Reminder")
            putExtra(EXTRA_BODY, "${reminder.title} — ${reminder.daysBefore} day(s) before deadline.")
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminder.noticeId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val trigger = maxOf(reminder.triggerAtMillis, System.currentTimeMillis() + 5_000L)
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pendingIntent)
    }

    fun cancelAlarm(context: Context, noticeId: String) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val intent = Intent(context, ReminderBroadcastReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            noticeId.hashCode(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }
}

class ReminderBroadcastReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val noticeId = intent.getStringExtra(ReminderScheduler.EXTRA_NOTICE_ID) ?: return
        val title = intent.getStringExtra(ReminderScheduler.EXTRA_TITLE) ?: "Admission Deadline"
        val body = intent.getStringExtra(ReminderScheduler.EXTRA_BODY) ?: "Check upcoming university admission deadline."
        NotificationHelper.showNotification(
            context = context,
            channelId = NotificationHelper.CHANNEL_REMINDERS,
            notificationId = noticeId.hashCode(),
            title = title,
            body = body
        )
    }
}

class BootRescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val reminders = AppDatabase.getInstance(context).admissionDao().getEnabledReminders()
                val now = System.currentTimeMillis()
                reminders.filter { it.triggerAtMillis > now }.forEach {
                    ReminderScheduler.scheduleAlarm(context, it)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}

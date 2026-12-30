package com.example.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object DateUtils {

    fun daysUntil(dateString: String): Long? {
        val trimmed = dateString.trim()
        if (trimmed.isBlank()) return null
        val parsed = runCatching {
            SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }.parse(trimmed)
        }.getOrNull() ?: return null

        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val target = Calendar.getInstance().apply {
            time = parsed
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        return TimeUnit.MILLISECONDS.toDays(target - today)
    }

    fun formatDeadlineBadge(days: Long?): String = when {
        days == null -> "Date TBA"
        days < 0 -> "Closed"
        days == 0L -> "Ends Today"
        days == 1L -> "1 Day Left"
        else -> "$days Days Left"
    }

    fun formatTimestamp(millis: Long): String {
        if (millis <= 0L) return "Offline Seed"
        return SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(Date(millis))
    }
}

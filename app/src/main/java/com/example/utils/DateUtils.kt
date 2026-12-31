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
        days == null -> "তারিখ অঘোষিত"
        days < 0 -> "মেয়াদোত্তীর্ণ"
        days == 0L -> "আজ শেষ"
        days == 1L -> "১ দিন বাকি"
        else -> "$days দিন বাকি"
    }

    fun formatTimestamp(millis: Long): String {
        if (millis <= 0L) return "অফলাইন তথ্য"
        return SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(Date(millis))
    }
}

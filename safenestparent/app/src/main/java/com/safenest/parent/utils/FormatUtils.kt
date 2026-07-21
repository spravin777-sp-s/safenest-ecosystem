package com.safenest.parent.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object FormatUtils {

    private val timeOnlyFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val dateDashFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val dateDisplayFormat = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
    private val dayOfWeekFormat = SimpleDateFormat("EEE", Locale.getDefault())
    private val fullDateTimeFormat = SimpleDateFormat("MMM d, yyyy · HH:mm", Locale.getDefault())
    private val monthDayFormat = SimpleDateFormat("MMM d", Locale.getDefault())

    fun formatDuration(seconds: Int): String {
        return when {
            seconds < 60 -> "${seconds}s"
            seconds < 3600 -> "${seconds / 60}m ${seconds % 60}s"
            else -> "${seconds / 3600}h ${(seconds % 3600) / 60}m"
        }
    }

    fun formatRelativeTime(timestamp: Long): String {
        if (timestamp <= 0L) return "Unknown"
        val diff = System.currentTimeMillis() - timestamp
        return when {
            diff < 60_000 -> "Just now"
            diff < 3600_000 -> "${diff / 60_000}m ago"
            diff < 86400_000 -> "${diff / 3600_000}h ago"
            diff < 172800_000 -> "Yesterday"
            else -> monthDayFormat.format(Date(timestamp))
        }
    }

    fun formatTimeOnly(timestamp: Long): String =
        timeOnlyFormat.format(Date(timestamp))

    fun formatDate(timestamp: Long): String =
        dateDashFormat.format(Date(timestamp))

    fun formatDateDisplay(timestamp: Long): String =
        dateDisplayFormat.format(Date(timestamp))

    fun formatCallDuration(seconds: Int): String {
        return if (seconds < 60) "${seconds}s" else "${seconds / 60}min ${seconds % 60}s"
    }

    fun formatBytes(bytes: Long): String {
        return when {
            bytes < 1024 -> "${bytes} B"
            bytes < 1024 * 1024 -> "%.1f KB".format(bytes / 1024.0)
            bytes < 1024 * 1024 * 1024 -> "%.1f MB".format(bytes / (1024.0 * 1024.0))
            else -> "%.1f GB".format(bytes / (1024.0 * 1024.0 * 1024.0))
        }
    }

    fun formatPercentage(value: Float): String = "${(value * 100).toInt()}%"

    fun getStartOfDay(timestamp: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = timestamp
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun getEndOfDay(timestamp: Long = System.currentTimeMillis()): Long {
        return getStartOfDay(timestamp) + 86400_000L - 1
    }

    fun getDaysAgo(days: Int): Long {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -days)
        return getStartOfDay(cal.timeInMillis)
    }

    fun formatDayOfWeek(timestamp: Long): String =
        dayOfWeekFormat.format(Date(timestamp))

    fun formatFullDateTime(timestamp: Long): String =
        fullDateTimeFormat.format(Date(timestamp))
}
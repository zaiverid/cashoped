package com.cashoped.utils

import java.text.DateFormat
import java.util.Date
import java.util.Locale

object DateFormatter {

    fun formatDate(timestampMs: Long, locale: Locale = Locale.getDefault()): String {
        return DateFormat.getDateInstance(DateFormat.MEDIUM, locale).format(Date(timestampMs))
    }

    fun formatDateTime(timestampMs: Long, locale: Locale = Locale.getDefault()): String {
        return DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, locale)
            .format(Date(timestampMs))
    }

    fun formatRemainingCountdown(remainingMs: Long): String {
        val totalSeconds = (remainingMs.coerceAtLeast(0L) / 1000L)
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}

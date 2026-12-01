package com.breathewise.app.repository

import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object TimeFormatting {
    private val hourFormatter get() = DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())
    private val dayHourFormatter get() = DateTimeFormatter.ofPattern("EEE HH:mm", Locale.getDefault())
    private val updatedFormatter get() = DateTimeFormatter.ofPattern("MMM d, HH:mm", Locale.getDefault())

    fun parseIsoLocalDateTime(iso: String?): LocalDateTime? {
        if (iso.isNullOrBlank()) return null
        return runCatching { LocalDateTime.parse(iso) }.getOrNull()
    }

    fun formatHourLabel(iso: String): String {
        val dt = parseIsoLocalDateTime(iso) ?: return iso.takeLast(5)
        return dt.format(hourFormatter)
    }

    fun formatDayHourLabel(iso: String): String {
        val dt = parseIsoLocalDateTime(iso) ?: return iso
        return dt.format(dayHourFormatter)
    }

    fun formatEpochMillis(epochMillis: Long): String {
        return Instant.ofEpochMilli(epochMillis)
            .atZone(ZoneId.systemDefault())
            .format(updatedFormatter)
    }
}

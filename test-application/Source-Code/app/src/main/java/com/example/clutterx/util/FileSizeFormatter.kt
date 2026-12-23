package com.example.clutterx.util

import java.util.Locale
import kotlin.math.abs

/**
 * Pure Kotlin helper for formatting byte sizes into human-readable labels.
 * Uses SI (base-1000) units by default to match Android system storage settings.
 */
object FileSizeFormatter {
    private val siUnits = arrayOf("B", "KB", "MB", "GB", "TB", "PB")
    private val binaryUnits = arrayOf("B", "KiB", "MiB", "GiB", "TiB", "PiB")

    fun formatBytes(
        bytes: Long,
        useBinaryUnits: Boolean = false,
        locale: Locale = Locale.US
    ): String {
        if (bytes <= 0L) return "0 B"

        val base = if (useBinaryUnits) 1024.0 else 1000.0
        val units = if (useBinaryUnits) binaryUnits else siUnits

        var value = bytes.toDouble()
        var unitIndex = 0
        while (value >= base && unitIndex < units.lastIndex) {
            value /= base
            unitIndex++
        }

        return if (unitIndex == 0) {
            "$bytes ${units[0]}"
        } else {
            val formatted = if (value >= 100.0 || abs(value - value.toInt()) < 0.05) {
                String.format(locale, "%.0f", value)
            } else {
                String.format(locale, "%.1f", value)
            }
            "$formatted ${units[unitIndex]}"
        }
    }

    fun formatDuration(durationMillis: Long?): String? {
        if (durationMillis == null || durationMillis < 0L) return null
        val totalSeconds = durationMillis / 1000L
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return if (hours > 0L) {
            String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%d:%02d", minutes, seconds)
        }
    }
}

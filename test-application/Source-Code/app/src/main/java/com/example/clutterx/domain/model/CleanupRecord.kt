package com.example.clutterx.domain.model

import com.example.clutterx.util.FileSizeFormatter

/**
 * Persisted record of a user-confirmed cleanup operation.
 */
data class CleanupRecord(
    val id: String,
    val timestampEpochMillis: Long,
    val itemsDeleted: Int,
    val bytesRecovered: Long
) {
    val formattedBytesRecovered: String
        get() = FileSizeFormatter.formatBytes(bytesRecovered)
}

/**
 * Snapshot of overall device storage reported by Android StatFs.
 * Used for context alongside ClutterX's accessible-media total.
 */
data class DeviceStorageInfo(
    val totalBytes: Long,
    val availableBytes: Long
) {
    val usedBytes: Long
        get() = (totalBytes - availableBytes).coerceAtLeast(0L)

    val usedFraction: Float
        get() = if (totalBytes <= 0L) 0f else (usedBytes.toDouble() / totalBytes.toDouble()).toFloat().coerceIn(0f, 1f)

    val formattedTotal: String
        get() = FileSizeFormatter.formatBytes(totalBytes)

    val formattedAvailable: String
        get() = FileSizeFormatter.formatBytes(availableBytes)
}

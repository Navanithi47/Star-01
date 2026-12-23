package com.example.clutterx.domain.model

import com.example.clutterx.util.FileSizeFormatter

/**
 * Summary snapshot produced by a real device media scan.
 */
data class ScanSummary(
    val scannedAtEpochMillis: Long = 0L,
    val totalItemsScanned: Int = 0,
    val totalBytesScanned: Long = 0L,
    val recoverableBytes: Long = 0L,
    val duplicateGroupCount: Int = 0,
    val breakdown: StorageBreakdown = StorageBreakdown.Empty,
    val scanDurationMillis: Long = 0L,
    val isPartialAccess: Boolean = false
) {
    val hasScanData: Boolean
        get() = scannedAtEpochMillis > 0L

    val formattedTotalScanned: String
        get() = FileSizeFormatter.formatBytes(totalBytesScanned)

    val formattedRecoverable: String
        get() = FileSizeFormatter.formatBytes(recoverableBytes)

    companion object {
        val Empty = ScanSummary()
    }
}

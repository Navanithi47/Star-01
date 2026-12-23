package com.example.clutterx.ui.model

import com.example.clutterx.domain.model.MediaCategory
import com.example.clutterx.domain.model.MediaItem
import com.example.clutterx.domain.model.ScanSummary
import com.example.clutterx.domain.repository.ScanProgress
import com.example.clutterx.util.FileSizeFormatter

/**
 * UI state for the Home dashboard (Prompt 9/10).
 * Values are derived only from real scan results; no fabricated counts.
 */
data class HomeUiState(
    val isScanning: Boolean = false,
    val scanProgress: ScanProgress? = null,
    val summary: ScanSummary? = null,
    val photoCount: Int = 0,
    val videoCount: Int = 0,
    val errorMessage: String? = null,
    val permissionDenied: Boolean = false
) {
    val hasScan: Boolean = summary?.hasScanData == true
    val isEmptyLibrary: Boolean = hasScan && (summary?.totalItemsScanned ?: 0) == 0

    val totalScannedBytes: Long = summary?.totalBytesScanned ?: 0L
    val totalScannedFormatted: String = FileSizeFormatter.formatBytes(totalScannedBytes)

    val lastScanTimeMillis: Long? = summary?.scannedAtEpochMillis?.takeIf { it > 0L }

    val categoryCards: List<CategoryCardUi> = buildCategoryCards(summary)
}

data class CategoryCardUi(
    val category: MediaCategory,
    val title: String = category.displayName,
    val subtitle: String,
    val sizeLabel: String,
    val count: Int?,
    val bytes: Long?,
    val fractionOfTotal: Float?,
    val isImplemented: Boolean,
    val isComingSoon: Boolean = !isImplemented
)

data class ScanResultsUiState(
    val isScanning: Boolean = false,
    val scanProgress: ScanProgress? = null,
    val summary: ScanSummary? = null,
    val items: List<MediaItem> = emptyList(),
    val errorMessage: String? = null,
    val permissionDenied: Boolean = false
) {
    val hasScan: Boolean = summary?.hasScanData == true
    val isEmpty: Boolean = hasScan && items.isEmpty()
}

private fun buildCategoryCards(summary: ScanSummary?): List<CategoryCardUi> {
    val breakdown = summary?.breakdown
    val total = breakdown?.totalBytes?.takeIf { it > 0L } ?: 0L

    fun card(category: MediaCategory, implemented: Boolean): CategoryCardUi {
        val bytes = breakdown?.bytesFor(category)
        val count = breakdown?.countFor(category)
        val hasData = summary?.hasScanData == true
        val subtitle = when {
            !implemented && !hasData -> "Coming soon"
            !implemented && hasData && (count ?: 0) == 0 -> "Coming soon • no metadata candidates detected"
            !implemented && hasData -> "Coming soon • ${count ?: 0} metadata candidate(s)"
            hasData -> "${count ?: 0} item(s)"
            else -> "Scan to see results"
        }
        val sizeLabel = when {
            !hasData -> "-"
            bytes == null -> "-"
            else -> FileSizeFormatter.formatBytes(bytes)
        }
        val fraction = if (hasData && total > 0L && bytes != null) {
            (bytes.toDouble() / total.toDouble()).toFloat().coerceIn(0f, 1f)
        } else {
            null
        }
        return CategoryCardUi(
            category = category,
            title = category.displayName,
            subtitle = subtitle,
            sizeLabel = sizeLabel,
            count = if (hasData) count else null,
            bytes = if (hasData) bytes else null,
            fractionOfTotal = fraction,
            isImplemented = implemented
        )
    }

    // Category detectors/review flows are not fully implemented yet (Prompts 11-20).
    // Breakdown counts/sizes come from real metadata classification when a scan exists.
    return listOf(
        card(MediaCategory.DUPLICATE_PHOTOS, implemented = false),
        card(MediaCategory.BLURRY_IMAGES, implemented = false),
        card(MediaCategory.SCREENSHOTS, implemented = false),
        card(MediaCategory.LARGE_VIDEOS, implemented = false),
        card(MediaCategory.OLD_MEDIA, implemented = false)
    )
}

package com.example.clutterx.domain.model

import com.example.clutterx.util.FileSizeFormatter

/**
 * Platform-independent representation of a device media item discovered by MediaStore.
 * Stores [contentUri] as a String so Android framework types stay out of UI state.
 */
data class MediaItem(
    val id: Long,
    val contentUri: String,
    val displayName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val dateAddedEpochSeconds: Long,
    val dateModifiedEpochSeconds: Long,
    val durationMillis: Long? = null,
    val widthPx: Int? = null,
    val heightPx: Int? = null,
    val relativePath: String? = null,
    val bucketName: String? = null,
    val categories: Set<MediaCategory> = emptySet()
) {
    val isImage: Boolean
        get() = mimeType.startsWith("image/", ignoreCase = true)

    val isVideo: Boolean
        get() = mimeType.startsWith("video/", ignoreCase = true)

    val isClutterCandidate: Boolean
        get() = categories.isNotEmpty()

    val formattedSize: String
        get() = FileSizeFormatter.formatBytes(sizeBytes)

    val formattedDuration: String?
        get() = FileSizeFormatter.formatDuration(durationMillis)

    val dimensionsLabel: String?
        get() = if (widthPx != null && heightPx != null && widthPx > 0 && heightPx > 0) {
            "${widthPx} x ${heightPx}"
        } else {
            null
        }

    val pixelCount: Long?
        get() = if (widthPx != null && heightPx != null && widthPx > 0 && heightPx > 0) {
            widthPx.toLong() * heightPx.toLong()
        } else {
            null
        }

    fun hasCategory(category: MediaCategory): Boolean = category in categories
}

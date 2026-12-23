package com.example.clutterx.media

import com.example.clutterx.domain.classification.ClassificationThresholds
import com.example.clutterx.domain.classification.MediaCategoryClassifier
import com.example.clutterx.domain.model.MediaItem

/**
 * Platform-independent representation of a single MediaStore cursor row.
 */
data class RawMediaRow(
    val id: Long,
    val contentUri: String,
    val displayName: String?,
    val mimeType: String?,
    val sizeBytes: Long,
    val dateAddedEpochSeconds: Long,
    val dateModifiedEpochSeconds: Long,
    val durationMillis: Long? = null,
    val widthPx: Int? = null,
    val heightPx: Int? = null,
    val relativePath: String? = null,
    val bucketName: String? = null,
    val isVideo: Boolean = false
)

/**
 * Validates, filters out hidden/private app paths, and maps MediaStore rows to [MediaItem].
 */
object MediaRowMapper {
    private val restrictedPrefixes = listOf(
        "android/data",
        "android/obb",
        "android/media/.hidden"
    )

    /**
     * Returns true if [relativePath] points to a hidden dot-directory or restricted app folder.
     */
    fun isRestrictedPath(relativePath: String?): Boolean {
        if (relativePath.isNullOrBlank()) return false
        val normalized = relativePath
            .replace('\\', '/')
            .trim()
            .trimStart('/')
            .lowercase()

        if (restrictedPrefixes.any { prefix ->
                normalized == prefix || normalized.startsWith("$prefix/")
            }
        ) {
            return true
        }

        return normalized
            .split('/')
            .filter { it.isNotEmpty() }
            .any { segment -> segment.startsWith('.') }
    }

    /**
     * Maps a raw row into a domain [MediaItem], returning null for invalid, zero-byte,
     * deleted/inaccessible, or restricted-directory entries.
     */
    fun mapToMediaItem(
        row: RawMediaRow,
        nowEpochSeconds: Long,
        thresholds: ClassificationThresholds = ClassificationThresholds()
    ): MediaItem? {
        if (row.id <= 0L) return null
        if (row.contentUri.isBlank()) return null
        if (row.sizeBytes <= 0L) return null
        if (isRestrictedPath(row.relativePath)) return null

        val safeMime = row.mimeType?.takeIf { it.isNotBlank() }
            ?: if (row.isVideo) "video/*" else "image/*"
        val safeName = row.displayName?.takeIf { it.isNotBlank() }
            ?: if (row.isVideo) "Video_${row.id}" else "Image_${row.id}"

        val item = MediaItem(
            id = row.id,
            contentUri = row.contentUri,
            displayName = safeName,
            mimeType = safeMime,
            sizeBytes = row.sizeBytes,
            dateAddedEpochSeconds = row.dateAddedEpochSeconds.coerceAtLeast(0L),
            dateModifiedEpochSeconds = row.dateModifiedEpochSeconds.coerceAtLeast(0L),
            durationMillis = row.durationMillis?.takeIf { it > 0L },
            widthPx = row.widthPx?.takeIf { it > 0 },
            heightPx = row.heightPx?.takeIf { it > 0 },
            relativePath = row.relativePath?.takeIf { it.isNotBlank() },
            bucketName = row.bucketName?.takeIf { it.isNotBlank() }
        )

        val categories = MediaCategoryClassifier.classify(
            item = item,
            nowEpochSeconds = nowEpochSeconds,
            thresholds = thresholds
        )
        return item.copy(categories = categories)
    }
}

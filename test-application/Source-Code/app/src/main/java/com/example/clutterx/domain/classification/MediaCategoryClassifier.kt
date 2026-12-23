package com.example.clutterx.domain.classification

import com.example.clutterx.domain.model.MediaCategory
import com.example.clutterx.domain.model.MediaItem

/**
 * Pure Kotlin classifier assigning ClutterX categories from real metadata and optional
 * on-device analysis signals. Never invents blur or duplicate flags when analysis has not run.
 */
object MediaCategoryClassifier {
    private const val SECONDS_PER_DAY = 86_400L
    private val screenshotPathSegments = listOf("screenshots", "screen_shots", "screen shots")
    private val screenshotNamePrefixes = listOf("screenshot", "screen_shot", "screen shot")
    private val cameraFolders = listOf("dcim/camera", "camera")

    fun classify(
        item: MediaItem,
        nowEpochSeconds: Long,
        thresholds: ClassificationThresholds = ClassificationThresholds(),
        isDuplicate: Boolean = false,
        blurScore: Float? = null
    ): Set<MediaCategory> {
        val result = linkedSetOf<MediaCategory>()

        if (isDuplicate && item.isImage) {
            result += MediaCategory.DUPLICATE_PHOTOS
        }

        if (blurScore != null && item.isImage && blurScore < thresholds.blurScoreThreshold) {
            result += MediaCategory.BLURRY_IMAGES
        }

        if (isScreenshot(item)) {
            result += MediaCategory.SCREENSHOTS
        }

        if (isLargeVideo(item, thresholds)) {
            result += MediaCategory.LARGE_VIDEOS
        }

        if (isOldMedia(item, nowEpochSeconds, thresholds)) {
            result += MediaCategory.OLD_MEDIA
        }

        return result
    }

    /**
     * Conservative multi-signal screenshot detection:
     * - Must be an image MIME type.
     * - Strong signal: relativePath or bucketName contains a Screenshots folder.
     * - Fallback signal: filename starts with "Screenshot" / "Screen_Shot" AND is not inside
     *   a Camera folder AND (is PNG/WebP or has no camera-typical JPEG-only path).
     *
     * Limitation: OEMs that save screenshots into non-standard folders with custom names
     * (e.g. "Capture_01.jpg" in DCIM) may not be classified as screenshots.
     */
    fun isScreenshot(item: MediaItem): Boolean {
        if (!item.isImage) return false

        val pathLower = item.relativePath?.replace('\\', '/')?.lowercase().orEmpty()
        val bucketLower = item.bucketName?.lowercase().orEmpty()
        val nameLower = item.displayName.lowercase()

        val inScreenshotFolder = screenshotPathSegments.any { seg ->
            seg in pathLower || bucketLower == seg || seg in bucketLower
        }
        if (inScreenshotFolder) return true

        val hasScreenshotPrefix = screenshotNamePrefixes.any { prefix ->
            nameLower.startsWith(prefix)
        }
        if (!hasScreenshotPrefix) return false

        val inCameraFolder = cameraFolders.any { cam ->
            cam in pathLower || bucketLower == cam
        }
        if (inCameraFolder) return false

        val isScreenshotFormat = item.mimeType.equals("image/png", ignoreCase = true) ||
            item.mimeType.equals("image/webp", ignoreCase = true)
        return isScreenshotFormat || pathLower.isEmpty()
    }

    fun isLargeVideo(
        item: MediaItem,
        thresholds: ClassificationThresholds = ClassificationThresholds()
    ): Boolean = item.isVideo && item.sizeBytes >= thresholds.largeVideoMinBytes

    /**
     * Uses `dateModifiedEpochSeconds` (falling back to `dateAddedEpochSeconds` if modified is
     * missing). Items with unknown/zero or future timestamps are excluded from Old Media.
     */
    fun isOldMedia(
        item: MediaItem,
        nowEpochSeconds: Long,
        thresholds: ClassificationThresholds = ClassificationThresholds()
    ): Boolean {
        val effectiveTimestamp = effectiveTimestampSeconds(item) ?: return false
        if (nowEpochSeconds <= effectiveTimestamp) return false

        val ageSeconds = nowEpochSeconds - effectiveTimestamp
        val thresholdSeconds = thresholds.oldMediaMinAgeDays.coerceAtLeast(1).toLong() * SECONDS_PER_DAY
        return ageSeconds >= thresholdSeconds
    }

    fun effectiveTimestampSeconds(item: MediaItem): Long? {
        val candidate = when {
            item.dateModifiedEpochSeconds > 0L -> item.dateModifiedEpochSeconds
            item.dateAddedEpochSeconds > 0L -> item.dateAddedEpochSeconds
            else -> 0L
        }
        return candidate.takeIf { it > 0L }
    }
}

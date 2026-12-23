package com.example.clutterx.domain.classification

import com.example.clutterx.domain.model.MediaCategory
import com.example.clutterx.domain.model.MediaItem

/**
 * Pure Kotlin classifier assigning ClutterX categories from real metadata and optional
 * analysis signals. Never invents blur or duplicate flags when analysis has not run.
 */
object MediaCategoryClassifier {
    private const val SECONDS_PER_DAY = 86_400L
    private val screenshotKeywords = listOf("screenshot", "screen_shot", "screen shot")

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

    fun isScreenshot(item: MediaItem): Boolean {
        if (!item.isImage) return false
        val candidates = listOfNotNull(item.displayName, item.relativePath, item.bucketName)
        return candidates.any { value ->
            val normalized = value.lowercase()
            screenshotKeywords.any { keyword -> keyword in normalized }
        }
    }

    fun isLargeVideo(
        item: MediaItem,
        thresholds: ClassificationThresholds = ClassificationThresholds()
    ): Boolean = item.isVideo && item.sizeBytes >= thresholds.largeVideoMinBytes

    fun isOldMedia(
        item: MediaItem,
        nowEpochSeconds: Long,
        thresholds: ClassificationThresholds = ClassificationThresholds()
    ): Boolean {
        if (item.dateModifiedEpochSeconds <= 0L || nowEpochSeconds <= item.dateModifiedEpochSeconds) {
            return false
        }
        val ageSeconds = nowEpochSeconds - item.dateModifiedEpochSeconds
        val thresholdSeconds = thresholds.oldMediaMinAgeDays.coerceAtLeast(1).toLong() * SECONDS_PER_DAY
        return ageSeconds >= thresholdSeconds
    }
}

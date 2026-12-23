package com.example.clutterx.domain.classification

/**
 * Configurable thresholds used to classify media items on-device.
 */
data class ClassificationThresholds(
    val largeVideoMinBytes: Long = DEFAULT_LARGE_VIDEO_MIN_BYTES,
    val oldMediaMinAgeDays: Int = DEFAULT_OLD_MEDIA_MIN_AGE_DAYS,
    val blurScoreThreshold: Float = DEFAULT_BLUR_SCORE_THRESHOLD
) {
    companion object {
        const val DEFAULT_LARGE_VIDEO_MIN_BYTES: Long = 50L * 1000L * 1000L // 50 MB (SI)
        const val DEFAULT_OLD_MEDIA_MIN_AGE_DAYS: Int = 180
        const val DEFAULT_BLUR_SCORE_THRESHOLD: Float = 0.45f
    }
}

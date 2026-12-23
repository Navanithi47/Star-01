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
        const val MB_100: Long = 100L * 1000L * 1000L
        const val MB_250: Long = 250L * 1000L * 1000L
        const val MB_500: Long = 500L * 1000L * 1000L

        const val DAYS_6_MONTHS: Int = 180
        const val DAYS_1_YEAR: Int = 365
        const val DAYS_2_YEARS: Int = 730

        const val DEFAULT_LARGE_VIDEO_MIN_BYTES: Long = MB_100
        const val DEFAULT_OLD_MEDIA_MIN_AGE_DAYS: Int = DAYS_1_YEAR
        const val DEFAULT_BLUR_SCORE_THRESHOLD: Float = 0.45f
    }
}

package com.example.clutterx.domain.model

/**
 * ClutterX cleanup categories. Pure Kotlin — no Android framework dependencies.
 */
enum class MediaCategory(
    val displayName: String,
    val description: String
) {
    DUPLICATE_PHOTOS(
        displayName = "Duplicate Photos",
        description = "Exact or near-identical photos grouped so you can keep the best shot."
    ),
    BLURRY_IMAGES(
        displayName = "Blurry Images",
        description = "Low-sharpness photos flagged for manual review."
    ),
    SCREENSHOTS(
        displayName = "Screenshots",
        description = "Captured screen images that are often temporary."
    ),
    LARGE_VIDEOS(
        displayName = "Large Videos",
        description = "Videos above your configured size threshold."
    ),
    OLD_MEDIA(
        displayName = "Old Media",
        description = "Photos and videos older than your configured age threshold."
    )
}

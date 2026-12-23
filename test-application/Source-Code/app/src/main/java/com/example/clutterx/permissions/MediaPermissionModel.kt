package com.example.clutterx.permissions

/**
 * Pure Kotlin model of ClutterX's photo/video permission state across Android versions.
 */
enum class MediaAccessState {
    NOT_REQUESTED,
    GRANTED,
    LIMITED,
    DENIED,
    PERMANENTLY_DENIED
}

/**
 * Snapshot of granted permissions and rationale state used for deterministic resolution and tests.
 */
data class MediaPermissionSnapshot(
    val sdkInt: Int,
    val hasImages: Boolean = false,
    val hasVideos: Boolean = false,
    val hasVisualUserSelected: Boolean = false,
    val hasLegacyStorage: Boolean = false,
    val shouldShowRationale: Boolean = false,
    val hasRequestedBefore: Boolean = false
)

/**
 * Version-aware Android media permission resolver.
 * Uses only photo/video permissions; never requests unrelated permissions or all-files access.
 */
object MediaPermissionResolver {
    const val SDK_ANDROID_13 = 33
    const val SDK_ANDROID_14 = 34

    const val PERMISSION_READ_EXTERNAL_STORAGE = "android.permission.READ_EXTERNAL_STORAGE"
    const val PERMISSION_READ_MEDIA_IMAGES = "android.permission.READ_MEDIA_IMAGES"
    const val PERMISSION_READ_MEDIA_VIDEO = "android.permission.READ_MEDIA_VIDEO"
    const val PERMISSION_READ_MEDIA_VISUAL_USER_SELECTED =
        "android.permission.READ_MEDIA_VISUAL_USER_SELECTED"

    fun requiredPermissions(sdkInt: Int): List<String> = when {
        sdkInt >= SDK_ANDROID_14 -> listOf(
            PERMISSION_READ_MEDIA_IMAGES,
            PERMISSION_READ_MEDIA_VIDEO,
            PERMISSION_READ_MEDIA_VISUAL_USER_SELECTED
        )

        sdkInt >= SDK_ANDROID_13 -> listOf(
            PERMISSION_READ_MEDIA_IMAGES,
            PERMISSION_READ_MEDIA_VIDEO
        )

        else -> listOf(PERMISSION_READ_EXTERNAL_STORAGE)
    }

    fun resolveState(snapshot: MediaPermissionSnapshot): MediaAccessState {
        when {
            snapshot.sdkInt >= SDK_ANDROID_14 -> {
                if (snapshot.hasImages && snapshot.hasVideos) {
                    return MediaAccessState.GRANTED
                }
                if (snapshot.hasVisualUserSelected || snapshot.hasImages || snapshot.hasVideos) {
                    return MediaAccessState.LIMITED
                }
            }

            snapshot.sdkInt >= SDK_ANDROID_13 -> {
                if (snapshot.hasImages && snapshot.hasVideos) {
                    return MediaAccessState.GRANTED
                }
                if (snapshot.hasImages || snapshot.hasVideos) {
                    return MediaAccessState.LIMITED
                }
            }

            else -> {
                if (snapshot.hasLegacyStorage) {
                    return MediaAccessState.GRANTED
                }
            }
        }

        return when {
            snapshot.shouldShowRationale -> MediaAccessState.DENIED
            snapshot.hasRequestedBefore -> MediaAccessState.PERMANENTLY_DENIED
            else -> MediaAccessState.NOT_REQUESTED
        }
    }

    fun grantedSummary(snapshot: MediaPermissionSnapshot): String = when {
        snapshot.sdkInt >= SDK_ANDROID_14 && snapshot.hasImages && snapshot.hasVideos ->
            "Full access to photos and videos"

        snapshot.sdkInt >= SDK_ANDROID_14 && snapshot.hasVisualUserSelected ->
            "Limited access to selected photos and videos"

        snapshot.sdkInt >= SDK_ANDROID_13 && snapshot.hasImages && snapshot.hasVideos ->
            "Full access to photos and videos"

        snapshot.sdkInt >= SDK_ANDROID_13 && snapshot.hasImages ->
            "Limited access to photos only"

        snapshot.sdkInt >= SDK_ANDROID_13 && snapshot.hasVideos ->
            "Limited access to videos only"

        snapshot.sdkInt < SDK_ANDROID_13 && snapshot.hasLegacyStorage ->
            "Access to device photos and videos"

        else -> "No media access granted"
    }
}

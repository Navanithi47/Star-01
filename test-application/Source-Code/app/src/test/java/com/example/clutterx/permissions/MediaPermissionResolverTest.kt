package com.example.clutterx.permissions

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MediaPermissionResolverTest {
    @Test
    fun requestsOnlyMediaPermissionsPerAndroidVersion() {
        val api34 = MediaPermissionResolver.requiredPermissions(34)
        assertEquals(
            listOf(
                MediaPermissionResolver.PERMISSION_READ_MEDIA_IMAGES,
                MediaPermissionResolver.PERMISSION_READ_MEDIA_VIDEO,
                MediaPermissionResolver.PERMISSION_READ_MEDIA_VISUAL_USER_SELECTED
            ),
            api34
        )

        val api33 = MediaPermissionResolver.requiredPermissions(33)
        assertEquals(
            listOf(
                MediaPermissionResolver.PERMISSION_READ_MEDIA_IMAGES,
                MediaPermissionResolver.PERMISSION_READ_MEDIA_VIDEO
            ),
            api33
        )

        val api30 = MediaPermissionResolver.requiredPermissions(30)
        assertEquals(
            listOf(MediaPermissionResolver.PERMISSION_READ_EXTERNAL_STORAGE),
            api30
        )

        // Never request all-files access or unrelated permissions.
        val all = api34 + api33 + api30
        assertFalse(all.any { it.contains("MANAGE_EXTERNAL_STORAGE") })
        assertFalse(all.any { it.contains("CONTACTS") || it.contains("LOCATION") || it.contains("RECORD_AUDIO") })
    }

    @Test
    fun resolvesGrantedLimitedDeniedAndPermanentlyDeniedOnApi34() {
        val initial = MediaPermissionSnapshot(sdkInt = 34)
        assertEquals(MediaAccessState.NOT_REQUESTED, MediaPermissionResolver.resolveState(initial))

        val full = MediaPermissionSnapshot(sdkInt = 34, hasImages = true, hasVideos = true)
        assertEquals(MediaAccessState.GRANTED, MediaPermissionResolver.resolveState(full))
        assertTrue(MediaPermissionResolver.grantedSummary(full).contains("Full access"))

        val limited = MediaPermissionSnapshot(sdkInt = 34, hasVisualUserSelected = true)
        assertEquals(MediaAccessState.LIMITED, MediaPermissionResolver.resolveState(limited))
        assertTrue(MediaPermissionResolver.grantedSummary(limited).contains("Limited access"))

        val denied = MediaPermissionSnapshot(sdkInt = 34, shouldShowRationale = true, hasRequestedBefore = true)
        assertEquals(MediaAccessState.DENIED, MediaPermissionResolver.resolveState(denied))

        val permanent = MediaPermissionSnapshot(sdkInt = 34, shouldShowRationale = false, hasRequestedBefore = true)
        assertEquals(MediaAccessState.PERMANENTLY_DENIED, MediaPermissionResolver.resolveState(permanent))
    }

    @Test
    fun resolvesPartialTypeAccessAsLimitedOnApi33() {
        val imagesOnly = MediaPermissionSnapshot(sdkInt = 33, hasImages = true, hasVideos = false)
        assertEquals(MediaAccessState.LIMITED, MediaPermissionResolver.resolveState(imagesOnly))
        assertEquals("Limited access to photos only", MediaPermissionResolver.grantedSummary(imagesOnly))

        val videosOnly = MediaPermissionSnapshot(sdkInt = 33, hasImages = false, hasVideos = true)
        assertEquals(MediaAccessState.LIMITED, MediaPermissionResolver.resolveState(videosOnly))
        assertEquals("Limited access to videos only", MediaPermissionResolver.grantedSummary(videosOnly))

        val both = MediaPermissionSnapshot(sdkInt = 33, hasImages = true, hasVideos = true)
        assertEquals(MediaAccessState.GRANTED, MediaPermissionResolver.resolveState(both))
    }

    @Test
    fun resolvesLegacyStoragePermissionOnApi26To32() {
        val granted = MediaPermissionSnapshot(sdkInt = 31, hasLegacyStorage = true)
        assertEquals(MediaAccessState.GRANTED, MediaPermissionResolver.resolveState(granted))

        val denied = MediaPermissionSnapshot(sdkInt = 31, shouldShowRationale = true, hasRequestedBefore = true)
        assertEquals(MediaAccessState.DENIED, MediaPermissionResolver.resolveState(denied))

        val permanent = MediaPermissionSnapshot(sdkInt = 31, shouldShowRationale = false, hasRequestedBefore = true)
        assertEquals(MediaAccessState.PERMANENTLY_DENIED, MediaPermissionResolver.resolveState(permanent))
    }
}

package com.example.clutterx.media

import com.example.clutterx.domain.model.MediaCategory
import com.example.clutterx.domain.repository.ScanProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MediaRowMapperTest {
    private val nowSeconds = 1_735_000_000L

    private fun validRow(
        id: Long = 42L,
        name: String? = "Screenshot_20261223.png",
        mime: String? = "image/png",
        size: Long = 1_250_000L,
        relativePath: String? = "Pictures/Screenshots/",
        width: Int? = 1080,
        height: Int? = 2400,
        duration: Long? = null,
        isVideo: Boolean = false
    ) = RawMediaRow(
        id = id,
        contentUri = "content://media/external/images/media/$id",
        displayName = name,
        mimeType = mime,
        sizeBytes = size,
        dateAddedEpochSeconds = nowSeconds - 1000L,
        dateModifiedEpochSeconds = nowSeconds - 1000L,
        durationMillis = duration,
        widthPx = width,
        heightPx = height,
        relativePath = relativePath,
        bucketName = "Screenshots",
        isVideo = isVideo
    )

    @Test
    fun filtersHiddenAndPrivateAppDirectories() {
        assertTrue(MediaRowMapper.isRestrictedPath("Android/data/com.example.other/files/"))
        assertTrue(MediaRowMapper.isRestrictedPath("android/obb/com.game/"))
        assertTrue(MediaRowMapper.isRestrictedPath("DCIM/.thumbnails/"))
        assertTrue(MediaRowMapper.isRestrictedPath("Pictures/.hidden/"))
        assertFalse(MediaRowMapper.isRestrictedPath("DCIM/Camera/"))
        assertFalse(MediaRowMapper.isRestrictedPath("Pictures/Screenshots/"))
        assertFalse(MediaRowMapper.isRestrictedPath(null))
    }

    @Test
    fun mapsValidRowsAndSkipsInaccessibleOrZeroByteItems() {
        val mapped = MediaRowMapper.mapToMediaItem(validRow(), nowSeconds)
        assertNotNull(mapped)
        assertEquals("Screenshot_20261223.png", mapped!!.displayName)
        assertTrue(MediaCategory.SCREENSHOTS in mapped.categories)
        assertEquals("1080 x 2400", mapped.dimensionsLabel)

        assertNull(MediaRowMapper.mapToMediaItem(validRow(id = 0L), nowSeconds))
        assertNull(MediaRowMapper.mapToMediaItem(validRow(size = 0L), nowSeconds))
        assertNull(MediaRowMapper.mapToMediaItem(validRow(size = -50L), nowSeconds))
        assertNull(
            MediaRowMapper.mapToMediaItem(
                validRow(relativePath = "DCIM/.thumbnails/"),
                nowSeconds
            )
        )
    }

    @Test
    fun fallsBackGracefullyForMissingMetadata() {
        val video = MediaRowMapper.mapToMediaItem(
            validRow(
                id = 7L,
                name = null,
                mime = null,
                size = 60_000_000L,
                relativePath = "Movies/",
                width = 0,
                height = -1,
                duration = 12_500L,
                isVideo = true
            ),
            nowSeconds
        )
        assertNotNull(video)
        assertEquals("Video_7", video!!.displayName)
        assertEquals("video/*", video.mimeType)
        assertNull(video.dimensionsLabel)
        assertEquals(12_500L, video.durationMillis)
        assertTrue(MediaCategory.LARGE_VIDEOS in video.categories)
    }

    @Test
    fun scanProgressComputesSafeFractions() {
        assertNull(ScanProgress("Scanning", processedItems = 10, totalItems = null).fraction)
        assertNull(ScanProgress("Scanning", processedItems = 10, totalItems = 0).fraction)
        assertEquals(0.5f, ScanProgress("Scanning", processedItems = 50, totalItems = 100).fraction!!, 0.001f)
        assertEquals(1f, ScanProgress("Scanning", processedItems = 120, totalItems = 100).fraction!!, 0.001f)
    }
}

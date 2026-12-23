package com.example.clutterx.domain

import com.example.clutterx.domain.classification.ClassificationThresholds
import com.example.clutterx.domain.classification.MediaCategoryClassifier
import com.example.clutterx.domain.model.MediaCategory
import com.example.clutterx.domain.model.MediaItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MediaCategoryClassifierTest {
    private val now = 1_735_000_000L
    private val day = 86_400L

    private fun media(
        name: String = "IMG_001.jpg",
        mime: String = "image/jpeg",
        size: Long = 2_000_000L,
        modified: Long = now - (10 * day),
        relativePath: String? = "DCIM/Camera/",
        bucket: String? = "Camera"
    ) = MediaItem(
        id = 10L,
        contentUri = "content://media/external/file/10",
        displayName = name,
        mimeType = mime,
        sizeBytes = size,
        dateAddedEpochSeconds = modified,
        dateModifiedEpochSeconds = modified,
        relativePath = relativePath,
        bucketName = bucket
    )

    @Test
    fun detectsScreenshotsFromNameOrPath() {
        val fromPath = media(name = "capture.png", mime = "image/png", relativePath = "Pictures/Screenshots/")
        val fromNamePng = media(name = "Screenshot_20261223.png", mime = "image/png", relativePath = "Pictures/", bucket = "Pictures")
        val cameraPhotoNamedScreenshot = media(name = "Screenshot_trip.jpg", mime = "image/jpeg", relativePath = "DCIM/Camera/", bucket = "Camera")
        val videoNamedScreenshot = media(name = "Screenshot_clip.mp4", mime = "video/mp4")

        assertTrue(MediaCategoryClassifier.isScreenshot(fromPath))
        assertTrue(MediaCategoryClassifier.isScreenshot(fromNamePng))
        assertFalse(MediaCategoryClassifier.isScreenshot(cameraPhotoNamedScreenshot))
        assertFalse(MediaCategoryClassifier.isScreenshot(videoNamedScreenshot))
    }

    @Test
    fun detectsLargeVideoAtThresholdBoundary() {
        val thresholds = ClassificationThresholds(largeVideoMinBytes = 50_000_000L)
        val below = media(name = "clip.mp4", mime = "video/mp4", size = 49_999_999L)
        val exact = media(name = "movie.mp4", mime = "video/mp4", size = 50_000_000L)
        val imageBig = media(name = "raw.dng", mime = "image/x-adobe-dng", size = 80_000_000L)

        assertFalse(MediaCategoryClassifier.isLargeVideo(below, thresholds))
        assertTrue(MediaCategoryClassifier.isLargeVideo(exact, thresholds))
        assertFalse(MediaCategoryClassifier.isLargeVideo(imageBig, thresholds))
    }

    @Test
    fun detectsOldMediaAndIgnoresFutureTimestamps() {
        val thresholds = ClassificationThresholds(oldMediaMinAgeDays = 180)
        val recent = media(modified = now - (179 * day))
        val old = media(modified = now - (180 * day))
        val future = media(modified = now + (5 * day))

        assertFalse(MediaCategoryClassifier.isOldMedia(recent, now, thresholds))
        assertTrue(MediaCategoryClassifier.isOldMedia(old, now, thresholds))
        assertFalse(MediaCategoryClassifier.isOldMedia(future, now, thresholds))
    }

    @Test
    fun classifiesCombinedFlagsWithoutInventingBlurOrDuplicates() {
        val oldScreenshot = media(
            name = "Screen_Shot_old.png",
            mime = "image/png",
            modified = now - (200 * day)
        )
        val withoutAnalysis = MediaCategoryClassifier.classify(oldScreenshot, now)
        assertEquals(
            setOf(MediaCategory.SCREENSHOTS, MediaCategory.OLD_MEDIA),
            withoutAnalysis
        )

        val withAnalysis = MediaCategoryClassifier.classify(
            item = oldScreenshot,
            nowEpochSeconds = now,
            isDuplicate = true,
            blurScore = 0.25f
        )
        assertEquals(
            setOf(
                MediaCategory.DUPLICATE_PHOTOS,
                MediaCategory.BLURRY_IMAGES,
                MediaCategory.SCREENSHOTS,
                MediaCategory.OLD_MEDIA
            ),
            withAnalysis
        )
    }
}

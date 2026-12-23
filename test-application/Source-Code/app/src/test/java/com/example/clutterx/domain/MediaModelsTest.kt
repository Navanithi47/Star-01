package com.example.clutterx.domain

import com.example.clutterx.domain.model.CleanupSelection
import com.example.clutterx.domain.model.DuplicateGroup
import com.example.clutterx.domain.model.MediaCategory
import com.example.clutterx.domain.model.MediaItem
import com.example.clutterx.domain.model.ScanSummary
import com.example.clutterx.domain.model.StorageBreakdown
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MediaModelsTest {
    private fun item(
        id: Long,
        mime: String = "image/jpeg",
        size: Long = 1_000_000L,
        width: Int? = 1920,
        height: Int? = 1080,
        categories: Set<MediaCategory> = emptySet()
    ) = MediaItem(
        id = id,
        contentUri = "content://media/external/images/media/$id",
        displayName = "file_$id.jpg",
        mimeType = mime,
        sizeBytes = size,
        dateAddedEpochSeconds = 1_700_000_000L,
        dateModifiedEpochSeconds = 1_700_000_000L,
        widthPx = width,
        heightPx = height,
        categories = categories
    )

    @Test
    fun mediaItemHelpersComputeMediaTypeAndDimensions() {
        val photo = item(id = 1L, mime = "image/png", size = 2_500_000L)
        assertTrue(photo.isImage)
        assertFalse(photo.isVideo)
        assertEquals("1920 x 1080", photo.dimensionsLabel)
        assertEquals(2_073_600L, photo.pixelCount)
        assertEquals("2.5 MB", photo.formattedSize)

        val videoNoDims = item(id = 2L, mime = "video/mp4", width = null, height = null)
        assertTrue(videoNoDims.isVideo)
        assertNull(videoNoDims.dimensionsLabel)
        assertNull(videoNoDims.pixelCount)
    }

    @Test
    fun duplicateGroupCalculatesRecoverableBytesOnlyWithValidKeep() {
        val a = item(id = 1L, size = 3_000_000L)
        val b = item(id = 2L, size = 2_000_000L)
        val c = item(id = 3L, size = 1_500_000L)

        val noKeep = DuplicateGroup(id = "g1", items = listOf(a, b, c), recommendedKeepId = null)
        assertEquals(6_500_000L, noKeep.totalBytes)
        assertEquals(0L, noKeep.recoverableBytes)

        val withKeep = DuplicateGroup(id = "g1", items = listOf(a, b, c), recommendedKeepId = 1L)
        assertEquals(3_500_000L, withKeep.recoverableBytes)
        assertEquals(listOf(b, c), withKeep.extraItems)
    }

    @Test
    fun storageBreakdownAggregatesCountsBytesAndFractions() {
        val items = listOf(
            item(id = 1L, size = 2_000_000L, categories = setOf(MediaCategory.SCREENSHOTS)),
            item(
                id = 2L,
                size = 6_000_000L,
                categories = setOf(MediaCategory.SCREENSHOTS, MediaCategory.OLD_MEDIA)
            ),
            item(id = 3L, size = 2_000_000L, categories = emptySet())
        )
        val breakdown = StorageBreakdown.fromItems(items)
        assertEquals(10_000_000L, breakdown.totalBytes)
        assertEquals(2, breakdown.countFor(MediaCategory.SCREENSHOTS))
        assertEquals(8_000_000L, breakdown.bytesFor(MediaCategory.SCREENSHOTS))
        assertEquals(0.8f, breakdown.fractionFor(MediaCategory.SCREENSHOTS), 0.001f)
        assertEquals(0f, breakdown.fractionFor(MediaCategory.LARGE_VIDEOS), 0.001f)
        assertEquals(0f, StorageBreakdown.Empty.fractionFor(MediaCategory.SCREENSHOTS), 0.001f)
    }

    @Test
    fun cleanupSelectionSupportsImmutableToggleSelectAndSizeCalculation() {
        val items = listOf(item(id = 1L, size = 1_000_000L), item(id = 2L, size = 4_000_000L))
        var selection = CleanupSelection()
        assertTrue(selection.isEmpty)

        selection = selection.toggle(1L).toggle(2L)
        assertEquals(2, selection.selectedCount)
        assertEquals(5_000_000L, selection.selectedBytesFrom(items))
        assertEquals("5 MB", selection.formattedSelectedSizeFrom(items))

        selection = selection.toggle(1L)
        assertFalse(selection.isSelected(1L))
        assertTrue(selection.isSelected(2L))
        assertEquals(4_000_000L, selection.selectedBytesFrom(items))

        selection = selection.clear()
        assertTrue(selection.isEmpty)
        assertFalse(ScanSummary.Empty.hasScanData)
    }
}

package com.example.clutterx.domain

import com.example.clutterx.domain.model.MediaCategory
import com.example.clutterx.domain.model.MediaItem
import com.example.clutterx.domain.model.StorageBreakdown
import org.junit.Assert.assertEquals
import org.junit.Test

class StorageBreakdownTest {
    private fun item(id: Long, size: Long, categories: Set<MediaCategory>): MediaItem = MediaItem(
        id = id,
        contentUri = "content://media/$id",
        displayName = "f$id",
        mimeType = "image/jpeg",
        sizeBytes = size,
        dateAddedEpochSeconds = 1L,
        dateModifiedEpochSeconds = 1L,
        categories = categories
    )

    @Test
    fun emptyItemsProduceEmptyBreakdown() {
        val breakdown = StorageBreakdown.fromItems(emptyList())
        assertEquals(0L, breakdown.totalBytes)
        assertEquals(0L, breakdown.bytesFor(MediaCategory.SCREENSHOTS))
        assertEquals(0, breakdown.countFor(MediaCategory.SCREENSHOTS))
        assertEquals(0f, breakdown.fractionFor(MediaCategory.SCREENSHOTS))
    }

    @Test
    fun totalsAndCountsAreAggregatedByCategory() {
        val items = listOf(
            item(1, 1_500_000L, setOf(MediaCategory.SCREENSHOTS, MediaCategory.OLD_MEDIA)),
            item(2, 500_000L, setOf(MediaCategory.SCREENSHOTS)),
            item(3, 2_000_000L, setOf(MediaCategory.LARGE_VIDEOS))
        )

        val breakdown = StorageBreakdown.fromItems(items)

        assertEquals(4_000_000L, breakdown.totalBytes)
        assertEquals(2_000_000L, breakdown.bytesFor(MediaCategory.SCREENSHOTS))
        assertEquals(2, breakdown.countFor(MediaCategory.SCREENSHOTS))
        assertEquals(1_500_000L, breakdown.bytesFor(MediaCategory.OLD_MEDIA))
        assertEquals(1, breakdown.countFor(MediaCategory.OLD_MEDIA))
        assertEquals(2_000_000L, breakdown.bytesFor(MediaCategory.LARGE_VIDEOS))
        assertEquals(0L, breakdown.bytesFor(MediaCategory.DUPLICATE_PHOTOS))
    }

    @Test
    fun fractionIsClampedAndSafeForZeroTotal() {
        val breakdown = StorageBreakdown(
            totalBytes = 1000L,
            bytesByCategory = mapOf(MediaCategory.SCREENSHOTS to 250L)
        )
        assertEquals(0.25f, breakdown.fractionFor(MediaCategory.SCREENSHOTS))
        assertEquals(0f, StorageBreakdown.Empty.fractionFor(MediaCategory.SCREENSHOTS))
    }
}

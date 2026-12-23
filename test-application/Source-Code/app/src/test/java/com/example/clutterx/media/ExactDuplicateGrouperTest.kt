package com.example.clutterx.media

import com.example.clutterx.domain.model.MediaItem
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.IOException
import java.io.InputStream

class ExactDuplicateGrouperTest {
    private fun photo(
        id: Long,
        name: String,
        size: Long,
        width: Int = 1080,
        height: Int = 1920,
        dateAdded: Long = 1_700_000_000L
    ) = MediaItem(
        id = id,
        contentUri = "content://media/external/images/media/$id",
        displayName = name,
        mimeType = "image/jpeg",
        sizeBytes = size,
        dateAddedEpochSeconds = dateAdded,
        dateModifiedEpochSeconds = dateAdded,
        widthPx = width,
        heightPx = height
    )

    @Test
    fun groupsSameContentFilesWithDifferentNames() = runBlocking {
        val bytes = "identical-photo-payload".encodeToByteArray()
        val a = photo(1L, "IMG_001.jpg", bytes.size.toLong(), width = 800, height = 600, dateAdded = 200L)
        val b = photo(2L, "Copy_IMG_001.jpg", bytes.size.toLong(), width = 1920, height = 1080, dateAdded = 300L)

        val grouper = ExactDuplicateGrouper(
            streamOpener = { ByteArrayInputStream(bytes) }
        )

        val result = grouper.findExactDuplicates(listOf(a, b))
        assertEquals(1, result.groups.size)
        val group = result.groups.first()
        assertEquals(2, group.items.size)
        // Recommends keeping higher resolution item (b), never deletes automatically
        assertEquals(2L, group.recommendedKeepId)
        assertEquals(bytes.size.toLong(), group.recoverableBytes)
    }

    @Test
    fun separatesDifferentFilesWithEqualSizes() = runBlocking {
        val payloadA = "AAAA_1234".encodeToByteArray()
        val payloadB = "BBBB_1234".encodeToByteArray()
        assertEquals(payloadA.size, payloadB.size)

        val a = photo(1L, "a.jpg", payloadA.size.toLong())
        val b = photo(2L, "b.jpg", payloadB.size.toLong())

        val grouper = ExactDuplicateGrouper(
            streamOpener = { item ->
                if (item.id == 1L) ByteArrayInputStream(payloadA) else ByteArrayInputStream(payloadB)
            }
        )

        val result = grouper.findExactDuplicates(listOf(a, b))
        assertTrue(result.groups.isEmpty())
        assertEquals(0, result.failedReads)
    }

    @Test
    fun handlesInterruptedReadsGracefullyAndReportsError() = runBlocking {
        val payload = "valid-bytes-123".encodeToByteArray()
        val a = photo(1L, "a.jpg", payload.size.toLong())
        val b = photo(2L, "b.jpg", payload.size.toLong())
        val broken = photo(3L, "broken.jpg", payload.size.toLong())

        val failingStream = object : InputStream() {
            override fun read(): Int = throw IOException("Interrupted read")
        }

        val grouper = ExactDuplicateGrouper(
            streamOpener = { item ->
                when (item.id) {
                    1L, 2L -> ByteArrayInputStream(payload)
                    else -> failingStream
                }
            }
        )

        val result = grouper.findExactDuplicates(listOf(a, b, broken))
        assertEquals(1, result.groups.size)
        assertEquals(1, result.failedReads)
        assertNotNull(result.errorMessage)
    }
}

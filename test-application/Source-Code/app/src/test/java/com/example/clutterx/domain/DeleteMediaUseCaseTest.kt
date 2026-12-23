package com.example.clutterx.domain

import com.example.clutterx.domain.model.MediaItem
import com.example.clutterx.domain.usecase.DeleteMediaUseCase
import com.example.clutterx.domain.usecase.DeletionOutcome
import com.example.clutterx.domain.usecase.MediaDeletionGateway
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DeleteMediaUseCaseTest {
    private fun item(id: Long, size: Long) = MediaItem(
        id = id,
        contentUri = "content://media/external/images/media/$id",
        displayName = "photo_$id.jpg",
        mimeType = "image/jpeg",
        sizeBytes = size,
        dateAddedEpochSeconds = 1_700_000_000L,
        dateModifiedEpochSeconds = 1_700_000_000L
    )

    @Test
    fun reportsStaleUrisAndPartialFailuresSeparately() = runBlocking {
        val gateway = object : MediaDeletionGateway {
            override suspend fun itemExists(contentUri: String): Boolean =
                !contentUri.endsWith("/2")

            override suspend fun deleteDirect(items: List<MediaItem>): DeletionOutcome {
                val deleted = items.filter { it.id == 1L }.map { it.id }.toSet()
                val failed = items.filter { it.id == 3L }.map { it.id }.toSet()
                return DeletionOutcome(
                    deletedIds = deleted,
                    failedIds = failed,
                    reclaimedBytes = items.filter { it.id in deleted }.sumOf { it.sizeBytes },
                    message = "Partial"
                )
            }
        }

        val useCase = DeleteMediaUseCase(gateway)
        val batch = useCase.validateSelection(
            listOf(
                item(1L, 2_000_000L),
                item(2L, 3_000_000L), // stale / already deleted
                item(3L, 4_000_000L)  // fails to delete
            )
        )

        assertEquals(2, batch.validItems.size)
        assertEquals(setOf(2L), batch.staleIds)
        assertEquals(6_000_000L, batch.totalBytes)

        val outcome = useCase.executeValidatedDeletion(batch)
        assertEquals(setOf(1L), outcome.deletedIds)
        assertEquals(setOf(2L), outcome.skippedIds)
        assertEquals(setOf(3L), outcome.failedIds)
        assertEquals(2_000_000L, outcome.reclaimedBytes)
        assertTrue(outcome.formattedReclaimedSize == "2 MB")
    }
}

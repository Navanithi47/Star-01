package com.example.clutterx.domain.usecase

import com.example.clutterx.domain.model.MediaItem
import com.example.clutterx.util.FileSizeFormatter

/**
 * Validated pre-deletion plan produced before any system confirmation or delete call.
 */
data class ValidatedDeleteBatch(
    val validItems: List<MediaItem>,
    val staleIds: Set<Long>
) {
    val totalBytes: Long
        get() = validItems.sumOf { it.sizeBytes.coerceAtLeast(0L) }

    val formattedTotalSize: String
        get() = FileSizeFormatter.formatBytes(totalBytes)
}

/**
 * Detailed outcome of a user-approved deletion workflow.
 */
data class DeletionOutcome(
    val deletedIds: Set<Long> = emptySet(),
    val skippedIds: Set<Long> = emptySet(),
    val failedIds: Set<Long> = emptySet(),
    val reclaimedBytes: Long = 0L,
    val message: String = ""
) {
    val formattedReclaimedSize: String
        get() = FileSizeFormatter.formatBytes(reclaimedBytes)
}

/**
 * Platform gateway abstraction for validating URIs and executing system-confirmed deletion.
 */
interface MediaDeletionGateway {
    suspend fun itemExists(contentUri: String): Boolean
    suspend fun deleteDirect(items: List<MediaItem>): DeletionOutcome
}

/**
 * Centralized deletion use case:
 * - Re-validates every selected URI before deletion.
 * - Separates deleted, skipped (stale), and failed items honestly.
 * - Never deletes silently or claims success before confirmation.
 */
class DeleteMediaUseCase(
    private val gateway: MediaDeletionGateway
) {
    suspend fun validateSelection(items: List<MediaItem>): ValidatedDeleteBatch {
        if (items.isEmpty()) {
            return ValidatedDeleteBatch(validItems = emptyList(), staleIds = emptySet())
        }
        val valid = mutableListOf<MediaItem>()
        val stale = linkedSetOf<Long>()

        for (item in items) {
            if (item.contentUri.isBlank() || !gateway.itemExists(item.contentUri)) {
                stale += item.id
            } else {
                valid += item
            }
        }
        return ValidatedDeleteBatch(validItems = valid, staleIds = stale)
    }

    suspend fun executeValidatedDeletion(batch: ValidatedDeleteBatch): DeletionOutcome {
        if (batch.validItems.isEmpty()) {
            return DeletionOutcome(
                skippedIds = batch.staleIds,
                message = if (batch.staleIds.isNotEmpty()) {
                    "Selected items were already removed or unavailable."
                } else {
                    "No items selected for deletion."
                }
            )
        }
        val result = gateway.deleteDirect(batch.validItems)
        return result.copy(skippedIds = result.skippedIds + batch.staleIds)
    }
}

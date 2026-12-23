package com.example.clutterx.domain.repository

import com.example.clutterx.domain.model.DuplicateGroup
import com.example.clutterx.domain.model.MediaItem
import com.example.clutterx.domain.model.ScanSummary
import kotlinx.coroutines.flow.Flow

/**
 * Snapshot returned by a completed on-device media scan.
 */
data class MediaScanResult(
    val items: List<MediaItem>,
    val duplicateGroups: List<DuplicateGroup>,
    val summary: ScanSummary
)

/**
 * Result of a user-approved, system-confirmed media deletion request.
 */
sealed class DeleteResult {
    data class Success(val deletedIds: Set<Long>, val reclaimedBytes: Long) : DeleteResult()
    data class RequiresConfirmation(val pendingIds: Set<Long>) : DeleteResult()
    data object Cancelled : DeleteResult()
    data class Failure(val message: String, val cause: Throwable? = null) : DeleteResult()
}

/**
 * Repository boundary between MVVM ViewModels and Android media implementations (`data/` / `media/`).
 * No fake or hard-coded scan results are provided in production code.
 */
interface MediaRepository {
    fun observeLastScan(): Flow<MediaScanResult?>
    suspend fun scanDeviceMedia(isPartialAccess: Boolean = false): MediaScanResult
    suspend fun deleteApprovedItems(items: List<MediaItem>): DeleteResult
}

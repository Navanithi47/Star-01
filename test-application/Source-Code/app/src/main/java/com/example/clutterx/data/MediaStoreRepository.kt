package com.example.clutterx.data

import com.example.clutterx.domain.classification.ClassificationThresholds
import com.example.clutterx.domain.model.MediaItem
import com.example.clutterx.domain.model.ScanSummary
import com.example.clutterx.domain.model.StorageBreakdown
import com.example.clutterx.domain.repository.DeleteResult
import com.example.clutterx.domain.repository.MediaRepository
import com.example.clutterx.domain.repository.MediaScanResult
import com.example.clutterx.domain.repository.PreferencesRepository
import com.example.clutterx.domain.repository.ScanProgress
import com.example.clutterx.media.MediaStoreScanner
import com.example.clutterx.util.DefaultDispatcherProvider
import com.example.clutterx.util.DispatcherProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/**
 * Production MediaStore-backed implementation of [MediaRepository].
 * Executes scanning off the main thread, publishes chunked progress, supports cancellation,
 * and never invents fake scan results.
 */
class MediaStoreRepository(
    private val scanner: MediaStoreScanner,
    private val preferencesRepository: PreferencesRepository? = null,
    private val dispatchers: DispatcherProvider = DefaultDispatcherProvider(),
    private val clockMillis: () -> Long = { System.currentTimeMillis() }
) : MediaRepository {
    private val _scanProgress = MutableStateFlow<ScanProgress?>(null)
    private val _lastScan = MutableStateFlow<MediaScanResult?>(null)

    override fun observeScanProgress(): Flow<ScanProgress?> = _scanProgress.asStateFlow()

    override fun observeLastScan(): Flow<MediaScanResult?> = _lastScan.asStateFlow()

    override suspend fun scanDeviceMedia(isPartialAccess: Boolean): MediaScanResult =
        withContext(dispatchers.io) {
            val startedAtMillis = clockMillis()
            val thresholds = preferencesRepository?.observeThresholds()?.first()
                ?: ClassificationThresholds()

            _scanProgress.value = ScanProgress(
                phase = "Preparing scan",
                processedItems = 0,
                totalItems = null,
                isRunning = true
            )

            try {
                val output = scanner.scanVisibleMedia(
                    nowEpochSeconds = startedAtMillis / 1000L,
                    thresholds = thresholds,
                    onProgress = { progress -> _scanProgress.value = progress }
                )

                val finishedAtMillis = clockMillis()
                val breakdown = StorageBreakdown.fromItems(output.items)
                val summary = ScanSummary(
                    scannedAtEpochMillis = finishedAtMillis,
                    totalItemsScanned = output.items.size,
                    totalBytesScanned = breakdown.totalBytes,
                    recoverableBytes = 0L, // Computed once duplicate/blur review rules approve candidates
                    duplicateGroupCount = 0,
                    breakdown = breakdown,
                    scanDurationMillis = (finishedAtMillis - startedAtMillis).coerceAtLeast(0L),
                    isPartialAccess = isPartialAccess
                )

                val result = MediaScanResult(
                    items = output.items,
                    duplicateGroups = emptyList(),
                    summary = summary
                )
                _lastScan.value = result
                result
            } catch (cancelled: CancellationException) {
                throw cancelled
            } finally {
                _scanProgress.value = null
            }
        }

    override suspend fun deleteApprovedItems(items: List<MediaItem>): DeleteResult {
        if (items.isEmpty()) return DeleteResult.Cancelled
        // System-confirmed deletion via MediaStore.createDeleteRequest is wired in the deletion milestone.
        return DeleteResult.RequiresConfirmation(pendingIds = items.mapTo(linkedSetOf()) { it.id })
    }
}

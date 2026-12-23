package com.example.clutterx.data

import com.example.clutterx.domain.classification.ClassificationThresholds
import com.example.clutterx.domain.classification.MediaCategoryClassifier
import com.example.clutterx.domain.model.MediaCategory
import com.example.clutterx.domain.model.MediaItem
import com.example.clutterx.domain.model.ScanSummary
import com.example.clutterx.domain.model.StorageBreakdown
import com.example.clutterx.domain.repository.DeleteResult
import com.example.clutterx.domain.repository.MediaRepository
import com.example.clutterx.domain.repository.MediaScanResult
import com.example.clutterx.domain.repository.PreferencesRepository
import com.example.clutterx.domain.repository.ScanProgress
import com.example.clutterx.media.BlurCandidateAnalyzer
import com.example.clutterx.media.ExactDuplicateGrouper
import com.example.clutterx.media.MediaStoreScanner
import com.example.clutterx.media.SafFolderScanner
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
 * Executes scanning, exact duplicate hashing, and blur candidate detection off the main thread,
 * publishes live progress, supports cancellation, and never invents fake scan results.
 */
class MediaStoreRepository(
    private val scanner: MediaStoreScanner,
    private val safFolderScanner: SafFolderScanner? = null,
    private val duplicateGrouper: ExactDuplicateGrouper? = null,
    private val blurAnalyzer: BlurCandidateAnalyzer? = null,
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

                val safUris = preferencesRepository?.observeSafFolderUris()?.first().orEmpty()
                val safItems = if (safFolderScanner != null && safUris.isNotEmpty()) {
                    _scanProgress.value = ScanProgress(
                        phase = "Scanning selected folders",
                        processedItems = output.items.size,
                        totalItems = null,
                        isRunning = true
                    )
                    safFolderScanner.scanGrantedTrees(
                        treeUriStrings = safUris,
                        nowEpochSeconds = startedAtMillis / 1000L,
                        thresholds = thresholds
                    )
                } else {
                    emptyList()
                }

                val combinedItems = (output.items + safItems).distinctBy { it.contentUri }

                val duplicateResult = duplicateGrouper?.findExactDuplicates(combinedItems) { processed, total, name ->
                    _scanProgress.value = ScanProgress(
                        phase = "Checking exact duplicates",
                        processedItems = processed,
                        totalItems = total,
                        currentItemName = name,
                        isRunning = true
                    )
                }

                val duplicateIds = duplicateResult?.groups
                    ?.flatMap { group -> group.items.map { it.id } }
                    ?.toSet()
                    ?: emptySet()

                val blurScores = blurAnalyzer?.scoreImages(combinedItems) { processed, total, name ->
                    _scanProgress.value = ScanProgress(
                        phase = "Checking blurry candidates",
                        processedItems = processed,
                        totalItems = total,
                        currentItemName = name,
                        isRunning = true
                    )
                } ?: emptyMap()

                val nowSeconds = startedAtMillis / 1000L
                val enrichedItems = combinedItems.map { item ->
                    val updatedCategories = MediaCategoryClassifier.classify(
                        item = item,
                        nowEpochSeconds = nowSeconds,
                        thresholds = thresholds,
                        isDuplicate = item.id in duplicateIds,
                        blurScore = blurScores[item.id]
                    )
                    item.copy(categories = updatedCategories)
                }

                val itemsById = enrichedItems.associateBy { it.id }
                val enrichedGroups = duplicateResult?.groups?.map { group ->
                    group.copy(items = group.items.mapNotNull { itemsById[it.id] })
                }?.filter { it.items.size >= 2 } ?: emptyList()

                val finishedAtMillis = clockMillis()
                val breakdown = StorageBreakdown.fromItems(enrichedItems)
                val recoverableBytes = enrichedGroups
                    .sumOf { it.recoverableBytes }
                    .coerceIn(0L, breakdown.totalBytes)

                val summary = ScanSummary(
                    scannedAtEpochMillis = finishedAtMillis,
                    totalItemsScanned = enrichedItems.size,
                    totalBytesScanned = breakdown.totalBytes,
                    recoverableBytes = recoverableBytes,
                    duplicateGroupCount = enrichedGroups.size,
                    breakdown = breakdown,
                    scanDurationMillis = (finishedAtMillis - startedAtMillis).coerceAtLeast(0L),
                    isPartialAccess = isPartialAccess
                )

                val result = MediaScanResult(
                    items = enrichedItems,
                    duplicateGroups = enrichedGroups,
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
        return DeleteResult.RequiresConfirmation(pendingIds = items.mapTo(linkedSetOf()) { it.id })
    }

    fun updateCachedScanAfterDeletion(deletedIds: Set<Long>) {
        val current = _lastScan.value ?: return
        val remaining = current.items.filterNot { it.id in deletedIds }
        val remainingIds = remaining.mapTo(hashSetOf()) { it.id }
        val remainingGroups = current.duplicateGroups
            .mapNotNull { group ->
                val kept = group.items.filter { it.id in remainingIds }
                if (kept.size < 2) null else group.copy(items = kept)
            }
        val breakdown = StorageBreakdown.fromItems(remaining)
        val updatedSummary = current.summary.copy(
            totalItemsScanned = remaining.size,
            totalBytesScanned = breakdown.totalBytes,
            recoverableBytes = remainingGroups.sumOf { it.recoverableBytes }.coerceIn(0L, breakdown.totalBytes),
            duplicateGroupCount = remainingGroups.size,
            breakdown = breakdown
        )
        _lastScan.value = current.copy(
            items = remaining,
            duplicateGroups = remainingGroups,
            summary = updatedSummary
        )
    }
}

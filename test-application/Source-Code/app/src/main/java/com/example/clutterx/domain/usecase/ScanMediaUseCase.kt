package com.example.clutterx.domain.usecase

import com.example.clutterx.domain.model.DuplicateGroup
import com.example.clutterx.domain.model.MediaItem
import com.example.clutterx.domain.model.ScanSummary
import com.example.clutterx.domain.model.StorageBreakdown
import com.example.clutterx.domain.repository.MediaRepository
import com.example.clutterx.domain.repository.MediaScanResult
import com.example.clutterx.domain.repository.ScanProgress
import com.example.clutterx.util.DefaultDispatcherProvider
import com.example.clutterx.util.DispatcherProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext

/**
 * Outcome returned by [ScanMediaUseCase.execute].
 */
sealed interface ScanOutcome {
    data class Success(val result: MediaScanResult) : ScanOutcome
    data class EmptyLibrary(val summary: ScanSummary) : ScanOutcome
    data object AlreadyScanning : ScanOutcome
    data class PermissionRevoked(val message: String) : ScanOutcome
    data class Failed(
        val message: String,
        val recoverable: Boolean = true,
        val cause: Throwable? = null
    ) : ScanOutcome
}

/**
 * Pure aggregation helper that deduplicates items (protecting against shifting MediaStore
 * pages or disappearing rows), computes category breakdowns, and caps totals safely.
 */
object ScanAggregator {
    fun aggregate(
        items: List<MediaItem>,
        duplicateGroups: List<DuplicateGroup>,
        scannedAtEpochMillis: Long,
        scanDurationMillis: Long,
        isPartialAccess: Boolean
    ): MediaScanResult {
        val uniqueValidItems = items
            .asSequence()
            .filter { it.id > 0L && it.sizeBytes > 0L && it.contentUri.isNotBlank() }
            .distinctBy { it.id }
            .toList()

        val validIds = uniqueValidItems.mapTo(hashSetOf()) { it.id }
        val sanitizedGroups = duplicateGroups
            .mapNotNull { group ->
                val remaining = group.items.filter { it.id in validIds }.distinctBy { it.id }
                if (remaining.size < 2) {
                    null
                } else {
                    val keepId = group.recommendedKeepId?.takeIf { id -> remaining.any { it.id == id } }
                    group.copy(items = remaining, recommendedKeepId = keepId)
                }
            }

        val breakdown = StorageBreakdown.fromItems(uniqueValidItems)
        val rawRecoverable = sanitizedGroups.sumOf { it.recoverableBytes }
        val safeRecoverable = rawRecoverable.coerceIn(0L, breakdown.totalBytes)

        val summary = ScanSummary(
            scannedAtEpochMillis = scannedAtEpochMillis,
            totalItemsScanned = uniqueValidItems.size,
            totalBytesScanned = breakdown.totalBytes,
            recoverableBytes = safeRecoverable,
            duplicateGroupCount = sanitizedGroups.size,
            breakdown = breakdown,
            scanDurationMillis = scanDurationMillis.coerceAtLeast(0L),
            isPartialAccess = isPartialAccess
        )

        return MediaScanResult(
            items = uniqueValidItems,
            duplicateGroups = sanitizedGroups,
            summary = summary
        )
    }
}

/**
 * Coordinates image/video MediaStore scanning via [MediaRepository], prevents duplicate
 * concurrent scans, handles empty libraries/failures/permission changes, and supports
 * cancellation with safe retry.
 */
class ScanMediaUseCase(
    private val mediaRepository: MediaRepository,
    private val dispatchers: DispatcherProvider = DefaultDispatcherProvider(),
    private val clockMillis: () -> Long = { System.currentTimeMillis() }
) {
    private val scanMutex = Mutex()

    @Volatile
    private var activeJob: Job? = null

    val isScanning: Boolean
        get() = scanMutex.isLocked

    fun observeProgress(): Flow<ScanProgress?> = mediaRepository.observeScanProgress()

    fun cancelActiveScan() {
        activeJob?.cancel()
    }

    suspend fun execute(isPartialAccess: Boolean = false): ScanOutcome {
        if (!scanMutex.tryLock()) {
            return ScanOutcome.AlreadyScanning
        }

        activeJob = currentCoroutineContext()[Job]
        val startedAtMillis = clockMillis()

        return try {
            withContext(dispatchers.io) {
                val rawResult = mediaRepository.scanDeviceMedia(isPartialAccess = isPartialAccess)
                val finishedAtMillis = clockMillis()
                val aggregated = ScanAggregator.aggregate(
                    items = rawResult.items,
                    duplicateGroups = rawResult.duplicateGroups,
                    scannedAtEpochMillis = finishedAtMillis,
                    scanDurationMillis = (finishedAtMillis - startedAtMillis).coerceAtLeast(0L),
                    isPartialAccess = isPartialAccess
                )

                if (aggregated.items.isEmpty()) {
                    ScanOutcome.EmptyLibrary(aggregated.summary)
                } else {
                    ScanOutcome.Success(aggregated)
                }
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: SecurityException) {
            ScanOutcome.PermissionRevoked(
                message = "Media access was changed or revoked during the scan. Please review permissions and try again."
            )
        } catch (error: Throwable) {
            ScanOutcome.Failed(
                message = error.message?.takeIf { it.isNotBlank() }
                    ?: "Could not finish scanning device media.",
                recoverable = true,
                cause = error
            )
        } finally {
            activeJob = null
            scanMutex.unlock()
        }
    }
}

package com.example.clutterx.domain

import com.example.clutterx.domain.model.DuplicateGroup
import com.example.clutterx.domain.model.MediaCategory
import com.example.clutterx.domain.model.MediaItem
import com.example.clutterx.domain.model.ScanSummary
import com.example.clutterx.domain.repository.DeleteResult
import com.example.clutterx.domain.repository.MediaRepository
import com.example.clutterx.domain.repository.MediaScanResult
import com.example.clutterx.domain.repository.ScanProgress
import com.example.clutterx.domain.usecase.ScanAggregator
import com.example.clutterx.domain.usecase.ScanMediaUseCase
import com.example.clutterx.domain.usecase.ScanOutcome
import com.example.clutterx.util.DispatcherProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScanMediaUseCaseTest {
    private val testDispatchers = object : DispatcherProvider {
        override val main: CoroutineDispatcher = Dispatchers.Unconfined
        override val io: CoroutineDispatcher = Dispatchers.Unconfined
        override val default: CoroutineDispatcher = Dispatchers.Unconfined
    }

    private fun sampleItem(
        id: Long,
        size: Long = 1_000_000L,
        categories: Set<MediaCategory> = emptySet()
    ) = MediaItem(
        id = id,
        contentUri = "content://media/external/images/media/$id",
        displayName = "item_$id.jpg",
        mimeType = "image/jpeg",
        sizeBytes = size,
        dateAddedEpochSeconds = 1_700_000_000L,
        dateModifiedEpochSeconds = 1_700_000_000L,
        categories = categories
    )

    private class TestMediaRepository(
        private val onScan: suspend (Boolean) -> MediaScanResult
    ) : MediaRepository {
        val progress = MutableStateFlow<ScanProgress?>(null)
        val lastScan = MutableStateFlow<MediaScanResult?>(null)

        override fun observeScanProgress(): Flow<ScanProgress?> = progress
        override fun observeLastScan(): Flow<MediaScanResult?> = lastScan

        override suspend fun scanDeviceMedia(isPartialAccess: Boolean): MediaScanResult {
            val res = onScan(isPartialAccess)
            lastScan.value = res
            return res
        }

        override suspend fun deleteApprovedItems(items: List<MediaItem>): DeleteResult =
            DeleteResult.Cancelled
    }

    @Test
    fun aggregatorDeduplicatesItemsAndFiltersDisappearingRows() {
        val a = sampleItem(id = 1L, size = 3_000_000L, categories = setOf(MediaCategory.DUPLICATE_PHOTOS))
        val aDupRow = sampleItem(id = 1L, size = 3_000_000L, categories = setOf(MediaCategory.DUPLICATE_PHOTOS))
        val b = sampleItem(id = 2L, size = 2_000_000L, categories = setOf(MediaCategory.DUPLICATE_PHOTOS))
        val vanished = sampleItem(id = 3L, size = 0L)

        val group = DuplicateGroup(id = "g1", items = listOf(a, b, vanished), recommendedKeepId = 1L)

        val result = ScanAggregator.aggregate(
            items = listOf(a, aDupRow, b, vanished),
            duplicateGroups = listOf(group),
            scannedAtEpochMillis = 5000L,
            scanDurationMillis = 250L,
            isPartialAccess = false
        )

        assertEquals(2, result.items.size)
        assertEquals(5_000_000L, result.summary.totalBytesScanned)
        assertEquals(1, result.summary.duplicateGroupCount)
        assertEquals(2_000_000L, result.summary.recoverableBytes)
        assertEquals(2, result.summary.breakdown.countFor(MediaCategory.DUPLICATE_PHOTOS))
    }

    @Test
    fun emptyLibraryReturnsEmptyLibraryOutcome() = runBlocking {
        val repo = TestMediaRepository {
            MediaScanResult(emptyList(), emptyList(), ScanSummary.Empty)
        }
        val useCase = ScanMediaUseCase(repo, testDispatchers, clockMillis = { 1234L })

        val outcome = useCase.execute(isPartialAccess = true)
        assertTrue(outcome is ScanOutcome.EmptyLibrary)
        val summary = (outcome as ScanOutcome.EmptyLibrary).summary
        assertEquals(0, summary.totalItemsScanned)
        assertTrue(summary.isPartialAccess)
        assertTrue(summary.hasScanData)
        assertFalse(useCase.isScanning)
    }

    @Test
    fun preventsDuplicateSimultaneousScans() = runBlocking {
        val gate = CompletableDeferred<Unit>()
        val started = CompletableDeferred<Unit>()
        val repo = TestMediaRepository {
            started.complete(Unit)
            gate.await()
            MediaScanResult(listOf(sampleItem(1L)), emptyList(), ScanSummary.Empty)
        }
        val useCase = ScanMediaUseCase(repo, testDispatchers)

        val first = async { useCase.execute() }
        started.await()

        val second = useCase.execute()
        assertEquals(ScanOutcome.AlreadyScanning, second)

        gate.complete(Unit)
        assertTrue(first.await() is ScanOutcome.Success)
        assertFalse(useCase.isScanning)
    }

    @Test
    fun supportsCancellationAndSafeRetry() = runBlocking {
        var attempt = 0
        val startedFirst = CompletableDeferred<Unit>()
        val neverCompletes = CompletableDeferred<Unit>()

        val repo = TestMediaRepository {
            attempt++
            if (attempt == 1) {
                startedFirst.complete(Unit)
                neverCompletes.await()
                error("unreachable")
            } else {
                MediaScanResult(listOf(sampleItem(9L, size = 4_000_000L)), emptyList(), ScanSummary.Empty)
            }
        }
        val useCase = ScanMediaUseCase(repo, testDispatchers)

        val firstJob = async { useCase.execute() }
        startedFirst.await()
        useCase.cancelActiveScan()

        var sawCancellation = false
        try {
            firstJob.await()
        } catch (_: CancellationException) {
            sawCancellation = true
        }
        assertTrue(sawCancellation)
        assertFalse(useCase.isScanning)

        val retryOutcome = useCase.execute()
        assertTrue(retryOutcome is ScanOutcome.Success)
        assertEquals(1, (retryOutcome as ScanOutcome.Success).result.items.size)
    }

    @Test
    fun handlesPermissionRevocationAndQueryFailuresGracefully() = runBlocking {
        var failWithSecurity = true
        val repo = TestMediaRepository {
            if (failWithSecurity) {
                throw SecurityException("Revoked")
            } else {
                throw IllegalStateException("MediaStore failed")
            }
        }
        val useCase = ScanMediaUseCase(repo, testDispatchers)

        val revoked = useCase.execute()
        assertTrue(revoked is ScanOutcome.PermissionRevoked)
        assertFalse(useCase.isScanning)

        failWithSecurity = false
        val failed = useCase.execute()
        assertTrue(failed is ScanOutcome.Failed)
        assertTrue((failed as ScanOutcome.Failed).recoverable)
        assertEquals("MediaStore failed", failed.message)
        assertFalse(useCase.isScanning)
    }
}

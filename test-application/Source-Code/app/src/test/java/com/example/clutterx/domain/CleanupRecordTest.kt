package com.example.clutterx.domain

import com.example.clutterx.domain.model.CleanupRecord
import com.example.clutterx.domain.model.DeviceStorageInfo
import org.junit.Assert.assertEquals
import org.junit.Test

class CleanupRecordTest {
    @Test
    fun deviceStorageInfoComputesUsedBytesAndFractionSafely() {
        val info = DeviceStorageInfo(totalBytes = 100_000_000_000L, availableBytes = 25_000_000_000L)
        assertEquals(75_000_000_000L, info.usedBytes)
        assertEquals(0.75f, info.usedFraction, 0.001f)
        assertEquals("100 GB", info.formattedTotal)
        assertEquals("25 GB", info.formattedAvailable)

        val empty = DeviceStorageInfo(totalBytes = 0L, availableBytes = 0L)
        assertEquals(0f, empty.usedFraction, 0.001f)
    }

    @Test
    fun cleanupRecordFormatsRecoveredBytes() {
        val record = CleanupRecord(
            id = "r1",
            timestampEpochMillis = 1_735_000_000_000L,
            itemsDeleted = 4,
            bytesRecovered = 12_500_000L
        )
        assertEquals("12.5 MB", record.formattedBytesRecovered)
    }
}

package com.example.clutterx.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FileSizeFormatterTest {
    @Test
    fun formatBytesHandlesZeroAndNegative() {
        assertEquals("0 B", FileSizeFormatter.formatBytes(0L))
        assertEquals("0 B", FileSizeFormatter.formatBytes(-128L))
    }

    @Test
    fun formatBytesUsesSiUnitsByDefault() {
        assertEquals("512 B", FileSizeFormatter.formatBytes(512L))
        assertEquals("1.5 KB", FileSizeFormatter.formatBytes(1_500L))
        assertEquals("50 MB", FileSizeFormatter.formatBytes(50_000_000L))
        assertEquals("2.4 GB", FileSizeFormatter.formatBytes(2_400_000_000L))
    }

    @Test
    fun formatBytesSupportsBinaryUnits() {
        assertEquals("1 KiB", FileSizeFormatter.formatBytes(1024L, useBinaryUnits = true))
        assertEquals("1.5 MiB", FileSizeFormatter.formatBytes(1_572_864L, useBinaryUnits = true))
    }

    @Test
    fun formatDurationFormatsMinutesAndHours() {
        assertNull(FileSizeFormatter.formatDuration(null))
        assertNull(FileSizeFormatter.formatDuration(-10L))
        assertEquals("0:05", FileSizeFormatter.formatDuration(5_000L))
        assertEquals("2:34", FileSizeFormatter.formatDuration(154_000L))
        assertEquals("1:01:05", FileSizeFormatter.formatDuration(3_665_000L))
    }
}

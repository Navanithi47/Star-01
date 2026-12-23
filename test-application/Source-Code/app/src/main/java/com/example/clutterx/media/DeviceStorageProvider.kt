package com.example.clutterx.media

import android.os.Environment
import android.os.StatFs
import com.example.clutterx.domain.model.DeviceStorageInfo

/**
 * Reads overall device storage capacity and free space using Android [StatFs].
 */
object DeviceStorageProvider {
    fun readDataStorage(): DeviceStorageInfo? = runCatching {
        val stat = StatFs(Environment.getDataDirectory().path)
        DeviceStorageInfo(
            totalBytes = stat.totalBytes.coerceAtLeast(0L),
            availableBytes = stat.availableBytes.coerceAtLeast(0L)
        )
    }.getOrNull()
}

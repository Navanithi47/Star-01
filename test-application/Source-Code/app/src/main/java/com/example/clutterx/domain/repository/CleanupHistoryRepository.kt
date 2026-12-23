package com.example.clutterx.domain.repository

import com.example.clutterx.domain.model.CleanupRecord
import kotlinx.coroutines.flow.Flow

interface CleanupHistoryRepository {
    fun observeHistory(): Flow<List<CleanupRecord>>
    suspend fun recordCleanup(itemsDeleted: Int, bytesRecovered: Long, timestampEpochMillis: Long = System.currentTimeMillis())
    suspend fun clearHistory()
}

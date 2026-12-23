package com.example.clutterx.data

import android.content.Context
import android.content.SharedPreferences
import com.example.clutterx.domain.model.CleanupRecord
import com.example.clutterx.domain.repository.CleanupHistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Pure JSON codec for [CleanupRecord] lists so serialization can be unit-tested cleanly.
 */
object CleanupHistoryJsonCodec {
    fun encode(records: List<CleanupRecord>): String {
        val array = JSONArray()
        for (record in records) {
            val obj = JSONObject()
            obj.put("id", record.id)
            obj.put("timestampEpochMillis", record.timestampEpochMillis)
            obj.put("itemsDeleted", record.itemsDeleted)
            obj.put("bytesRecovered", record.bytesRecovered)
            array.put(obj)
        }
        return array.toString()
    }

    fun decode(raw: String?): List<CleanupRecord> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val items = obj.optInt("itemsDeleted", 0)
                    val bytes = obj.optLong("bytesRecovered", 0L)
                    if (items <= 0 && bytes <= 0L) continue
                    add(
                        CleanupRecord(
                            id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                            timestampEpochMillis = obj.optLong("timestampEpochMillis", 0L),
                            itemsDeleted = items,
                            bytesRecovered = bytes.coerceAtLeast(0L)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}

/**
 * Offline-first [CleanupHistoryRepository] backed by [SharedPreferences].
 */
class SharedPrefsCleanupHistoryRepository(
    context: Context,
    prefsName: String = PREFS_NAME
) : CleanupHistoryRepository {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(prefsName, Context.MODE_PRIVATE)

    private val _history = MutableStateFlow(
        CleanupHistoryJsonCodec.decode(prefs.getString(KEY_HISTORY_JSON, null))
    )

    override fun observeHistory(): Flow<List<CleanupRecord>> = _history.asStateFlow()

    override suspend fun recordCleanup(
        itemsDeleted: Int,
        bytesRecovered: Long,
        timestampEpochMillis: Long
    ) {
        if (itemsDeleted <= 0 && bytesRecovered <= 0L) return
        val newEntry = CleanupRecord(
            id = UUID.randomUUID().toString(),
            timestampEpochMillis = timestampEpochMillis,
            itemsDeleted = itemsDeleted.coerceAtLeast(0),
            bytesRecovered = bytesRecovered.coerceAtLeast(0L)
        )
        val updated = (listOf(newEntry) + _history.value).take(MAX_RECORDS)
        prefs.edit().putString(KEY_HISTORY_JSON, CleanupHistoryJsonCodec.encode(updated)).apply()
        _history.value = updated
    }

    override suspend fun clearHistory() {
        prefs.edit().remove(KEY_HISTORY_JSON).apply()
        _history.value = emptyList()
    }

    companion object {
        private const val PREFS_NAME = "clutterx_cleanup_history"
        private const val KEY_HISTORY_JSON = "cleanup_records_json"
        private const val MAX_RECORDS = 100
    }
}

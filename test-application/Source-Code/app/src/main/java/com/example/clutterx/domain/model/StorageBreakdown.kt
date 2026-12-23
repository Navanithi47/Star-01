package com.example.clutterx.domain.model

/**
 * Aggregated storage size and item count across ClutterX categories.
 */
data class StorageBreakdown(
    val totalBytes: Long = 0L,
    val bytesByCategory: Map<MediaCategory, Long> = emptyMap(),
    val countByCategory: Map<MediaCategory, Int> = emptyMap()
) {
    fun bytesFor(category: MediaCategory): Long =
        bytesByCategory[category]?.coerceAtLeast(0L) ?: 0L

    fun countFor(category: MediaCategory): Int =
        countByCategory[category]?.coerceAtLeast(0) ?: 0

    fun fractionFor(category: MediaCategory): Float {
        if (totalBytes <= 0L) return 0f
        return (bytesFor(category).toDouble() / totalBytes.toDouble())
            .toFloat()
            .coerceIn(0f, 1f)
    }

    companion object {
        val Empty = StorageBreakdown()

        fun fromItems(items: List<MediaItem>): StorageBreakdown {
            if (items.isEmpty()) return Empty
            val total = items.sumOf { it.sizeBytes.coerceAtLeast(0L) }
            val bytes = mutableMapOf<MediaCategory, Long>()
            val counts = mutableMapOf<MediaCategory, Int>()
            for (item in items) {
                val safeSize = item.sizeBytes.coerceAtLeast(0L)
                for (category in item.categories) {
                    bytes[category] = (bytes[category] ?: 0L) + safeSize
                    counts[category] = (counts[category] ?: 0) + 1
                }
            }
            return StorageBreakdown(
                totalBytes = total,
                bytesByCategory = bytes.toMap(),
                countByCategory = counts.toMap()
            )
        }
    }
}

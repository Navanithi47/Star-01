package com.example.clutterx.domain.model

import com.example.clutterx.util.FileSizeFormatter

/**
 * Group of exact or visually similar media items with an optional recommended item to keep.
 */
data class DuplicateGroup(
    val id: String,
    val items: List<MediaItem>,
    val recommendedKeepId: Long? = null
) {
    val totalBytes: Long
        get() = items.sumOf { it.sizeBytes.coerceAtLeast(0L) }

    val extraItems: List<MediaItem>
        get() = if (items.size <= 1 || recommendedKeepId == null) {
            emptyList()
        } else {
            items.filterNot { it.id == recommendedKeepId }
        }

    val recoverableBytes: Long
        get() {
            if (items.size <= 1) return 0L
            val keepId = recommendedKeepId ?: return 0L
            if (items.none { it.id == keepId }) return 0L
            return items
                .filterNot { it.id == keepId }
                .sumOf { it.sizeBytes.coerceAtLeast(0L) }
        }

    val formattedRecoverableSize: String
        get() = FileSizeFormatter.formatBytes(recoverableBytes)
}

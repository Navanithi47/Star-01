package com.example.clutterx.domain.model

import com.example.clutterx.util.FileSizeFormatter

/**
 * Immutable user-approved cleanup selection. ClutterX never deletes items automatically;
 * only IDs explicitly selected here are submitted for system-confirmed deletion.
 */
data class CleanupSelection(
    val selectedIds: Set<Long> = emptySet()
) {
    val selectedCount: Int
        get() = selectedIds.size

    val isEmpty: Boolean
        get() = selectedIds.isEmpty()

    fun isSelected(mediaId: Long): Boolean = mediaId in selectedIds

    fun toggle(mediaId: Long): CleanupSelection = copy(
        selectedIds = if (mediaId in selectedIds) {
            selectedIds - mediaId
        } else {
            selectedIds + mediaId
        }
    )

    fun selectAll(ids: Collection<Long>): CleanupSelection = copy(
        selectedIds = selectedIds + ids
    )

    fun deselectAll(ids: Collection<Long>): CleanupSelection = copy(
        selectedIds = selectedIds - ids.toSet()
    )

    fun clear(): CleanupSelection = CleanupSelection()

    fun selectedItemsFrom(items: List<MediaItem>): List<MediaItem> =
        items.filter { it.id in selectedIds }

    fun selectedBytesFrom(items: List<MediaItem>): Long =
        items
            .filter { it.id in selectedIds }
            .sumOf { it.sizeBytes.coerceAtLeast(0L) }

    fun formattedSelectedSizeFrom(items: List<MediaItem>): String =
        FileSizeFormatter.formatBytes(selectedBytesFrom(items))
}

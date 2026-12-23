package com.example.clutterx.ui.viewmodel

import android.app.PendingIntent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.clutterx.data.MediaStoreRepository
import com.example.clutterx.domain.model.CleanupRecord
import com.example.clutterx.domain.model.CleanupSelection
import com.example.clutterx.domain.model.DuplicateGroup
import com.example.clutterx.domain.model.MediaItem
import com.example.clutterx.domain.repository.CleanupHistoryRepository
import com.example.clutterx.domain.repository.MediaRepository
import com.example.clutterx.domain.usecase.DeleteMediaUseCase
import com.example.clutterx.domain.usecase.DeletionOutcome
import com.example.clutterx.domain.usecase.ValidatedDeleteBatch
import com.example.clutterx.media.AndroidMediaDeleter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CleanupUiState(
    val allScannedItems: List<MediaItem> = emptyList(),
    val duplicateGroups: List<DuplicateGroup> = emptyList(),
    val selection: CleanupSelection = CleanupSelection(),
    val groupKeepOverrides: Map<String, Long> = emptyMap(),
    val isValidating: Boolean = false,
    val isDeleting: Boolean = false,
    val pendingBatch: ValidatedDeleteBatch? = null,
    val lastOutcome: DeletionOutcome? = null,
    val cleanupHistory: List<CleanupRecord> = emptyList(),
    val guardMessage: String? = null
) {
    val selectedItems: List<MediaItem>
        get() = selection.selectedItemsFrom(allScannedItems)

    val selectedBytes: Long
        get() = selection.selectedBytesFrom(allScannedItems)

    val selectedFormattedSize: String
        get() = selection.formattedSelectedSizeFrom(allScannedItems)
}

/**
 * Coordinates user-approved selection across review screens and safe, system-confirmed deletion.
 * Selection survives rotation and is revalidated whenever underlying scan items change.
 */
class CleanupViewModel(
    private val mediaRepository: MediaRepository,
    private val deleteMediaUseCase: DeleteMediaUseCase,
    private val mediaDeleter: AndroidMediaDeleter,
    private val mediaStoreRepository: MediaStoreRepository? = null,
    private val cleanupHistoryRepository: CleanupHistoryRepository? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(CleanupUiState())
    val uiState: StateFlow<CleanupUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            mediaRepository.observeLastScan().collect { result ->
                val items = result?.items.orEmpty()
                val groups = result?.duplicateGroups.orEmpty()
                val validIds = items.mapTo(hashSetOf()) { it.id }

                _uiState.update { state ->
                    val prunedSelection = CleanupSelection(
                        selectedIds = state.selection.selectedIds.intersect(validIds)
                    )
                    state.copy(
                        allScannedItems = items,
                        duplicateGroups = groups,
                        selection = prunedSelection
                    )
                }
            }
        }
        cleanupHistoryRepository?.let { repo ->
            viewModelScope.launch {
                repo.observeHistory().collect { records ->
                    _uiState.update { it.copy(cleanupHistory = records) }
                }
            }
        }
    }

    fun toggleItem(id: Long) {
        _uiState.update { state ->
            state.copy(
                selection = state.selection.toggle(id),
                guardMessage = null
            )
        }
    }

    fun toggleDuplicateItem(group: DuplicateGroup, itemId: Long) {
        _uiState.update { state ->
            val current = state.selection
            if (current.isSelected(itemId)) {
                state.copy(selection = current.toggle(itemId), guardMessage = null)
            } else {
                val otherSelected = group.items.count { it.id != itemId && current.isSelected(it.id) }
                if (otherSelected + 1 >= group.items.size) {
                    state.copy(
                        guardMessage = "At least one copy in a duplicate group must remain unselected."
                    )
                } else {
                    state.copy(selection = current.toggle(itemId), guardMessage = null)
                }
            }
        }
    }

    fun setDuplicateKeepChoice(group: DuplicateGroup, keepId: Long) {
        _uiState.update { state ->
            val updatedSelection = if (state.selection.isSelected(keepId)) {
                state.selection.toggle(keepId)
            } else {
                state.selection
            }
            state.copy(
                groupKeepOverrides = state.groupKeepOverrides + (group.id to keepId),
                selection = updatedSelection,
                guardMessage = null
            )
        }
    }

    fun selectVisibleGroup(ids: Collection<Long>) {
        _uiState.update { state ->
            state.copy(selection = state.selection.selectAll(ids), guardMessage = null)
        }
    }

    fun deselectVisibleGroup(ids: Collection<Long>) {
        _uiState.update { state ->
            state.copy(selection = state.selection.deselectAll(ids), guardMessage = null)
        }
    }

    fun clearSelection() {
        _uiState.update { it.copy(selection = CleanupSelection(), guardMessage = null) }
    }

    fun clearGuardMessage() {
        _uiState.update { it.copy(guardMessage = null) }
    }

    fun clearOutcome() {
        _uiState.update { it.copy(lastOutcome = null, pendingBatch = null) }
    }

    fun prepareAndLaunchDeletion(
        onLaunchSystemConfirmation: (PendingIntent) -> Unit
    ) {
        val selected = _uiState.value.selectedItems
        if (selected.isEmpty() || _uiState.value.isValidating || _uiState.value.isDeleting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isValidating = true, guardMessage = null, lastOutcome = null) }
            val batch = deleteMediaUseCase.validateSelection(selected)

            if (batch.validItems.isEmpty()) {
                val outcome = deleteMediaUseCase.executeValidatedDeletion(batch)
                mediaStoreRepository?.updateCachedScanAfterDeletion(batch.staleIds)
                _uiState.update {
                    it.copy(
                        isValidating = false,
                        selection = CleanupSelection(),
                        lastOutcome = outcome
                    )
                }
                return@launch
            }

            val mediaStoreItems = batch.validItems.filterNot { mediaDeleter.isSafDocumentUri(it.contentUri) }
            val pendingIntent = mediaDeleter.createMediaStoreDeleteIntent(mediaStoreItems)

            if (pendingIntent != null) {
                _uiState.update { it.copy(isValidating = false, pendingBatch = batch) }
                onLaunchSystemConfirmation(pendingIntent)
            } else {
                // API 26-29 or SAF-only batch after explicit in-app confirmation
                _uiState.update { it.copy(isValidating = false, isDeleting = true, pendingBatch = batch) }
                val outcome = deleteMediaUseCase.executeValidatedDeletion(batch)
                val removedIds = outcome.deletedIds + outcome.skippedIds
                mediaStoreRepository?.updateCachedScanAfterDeletion(removedIds)
                if (outcome.deletedIds.isNotEmpty()) {
                    cleanupHistoryRepository?.recordCleanup(
                        itemsDeleted = outcome.deletedIds.size,
                        bytesRecovered = outcome.reclaimedBytes
                    )
                }
                _uiState.update {
                    it.copy(
                        isDeleting = false,
                        pendingBatch = null,
                        selection = CleanupSelection(),
                        lastOutcome = outcome
                    )
                }
            }
        }
    }

    fun onSystemDeleteResult(confirmedByUser: Boolean) {
        val batch = _uiState.value.pendingBatch ?: return
        viewModelScope.launch {
            if (!confirmedByUser) {
                _uiState.update {
                    it.copy(
                        isDeleting = false,
                        pendingBatch = null,
                        lastOutcome = DeletionOutcome(
                            skippedIds = batch.validItems.map { item -> item.id }.toSet() + batch.staleIds,
                            message = "System deletion was cancelled. No files were removed."
                        )
                    )
                }
                return@launch
            }

            _uiState.update { it.copy(isDeleting = true) }
            val safItems = batch.validItems.filter { mediaDeleter.isSafDocumentUri(it.contentUri) }
            val mediaStoreItems = batch.validItems.filterNot { mediaDeleter.isSafDocumentUri(it.contentUri) }

            val safOutcome = if (safItems.isNotEmpty()) {
                mediaDeleter.deleteDirect(safItems)
            } else {
                DeletionOutcome()
            }

            // Re-query MediaStore items after system confirmation instead of assuming all succeeded.
            val msDeleted = linkedSetOf<Long>()
            val msFailed = linkedSetOf<Long>()
            var msReclaimed = 0L
            for (item in mediaStoreItems) {
                if (!mediaDeleter.itemExists(item.contentUri)) {
                    msDeleted += item.id
                    msReclaimed += item.sizeBytes.coerceAtLeast(0L)
                } else {
                    msFailed += item.id
                }
            }

            val allDeleted = msDeleted + safOutcome.deletedIds
            val allSkipped = batch.staleIds + safOutcome.skippedIds
            val allFailed = msFailed + safOutcome.failedIds
            val totalReclaimed = msReclaimed + safOutcome.reclaimedBytes

            mediaStoreRepository?.updateCachedScanAfterDeletion(allDeleted + allSkipped)
            if (allDeleted.isNotEmpty()) {
                cleanupHistoryRepository?.recordCleanup(
                    itemsDeleted = allDeleted.size,
                    bytesRecovered = totalReclaimed
                )
            }

            val summary = buildString {
                append("Deleted ${allDeleted.size} item(s)")
                if (allSkipped.isNotEmpty()) append(", skipped ${allSkipped.size} stale")
                if (allFailed.isNotEmpty()) append(", failed ${allFailed.size}")
                append(".")
            }

            _uiState.update {
                it.copy(
                    isDeleting = false,
                    pendingBatch = null,
                    selection = CleanupSelection(),
                    lastOutcome = DeletionOutcome(
                        deletedIds = allDeleted,
                        skippedIds = allSkipped,
                        failedIds = allFailed,
                        reclaimedBytes = totalReclaimed,
                        message = summary
                    )
                )
            }
        }
    }
}

class CleanupViewModelFactory(
    private val mediaRepository: MediaRepository,
    private val deleteMediaUseCase: DeleteMediaUseCase,
    private val mediaDeleter: AndroidMediaDeleter,
    private val mediaStoreRepository: MediaStoreRepository? = null,
    private val cleanupHistoryRepository: CleanupHistoryRepository? = null
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CleanupViewModel::class.java)) {
            return CleanupViewModel(
                mediaRepository = mediaRepository,
                deleteMediaUseCase = deleteMediaUseCase,
                mediaDeleter = mediaDeleter,
                mediaStoreRepository = mediaStoreRepository,
                cleanupHistoryRepository = cleanupHistoryRepository
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

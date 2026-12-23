package com.example.clutterx.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.clutterx.domain.model.MediaItem
import com.example.clutterx.domain.repository.MediaRepository
import com.example.clutterx.domain.repository.ScanProgress
import com.example.clutterx.domain.usecase.ScanMediaUseCase
import com.example.clutterx.domain.usecase.ScanOutcome
import com.example.clutterx.ui.model.HomeUiState
import com.example.clutterx.ui.model.ScanResultsUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Shared scan/dashboard ViewModel.
 * Keeps UI responsive by running scans via [ScanMediaUseCase] (IO) and exposing progress.
 */
class ScanViewModel(
    private val scanMediaUseCase: ScanMediaUseCase,
    private val mediaRepository: MediaRepository
) : ViewModel() {

    private val _homeUiState = MutableStateFlow(HomeUiState())
    val homeUiState: StateFlow<HomeUiState> = _homeUiState.asStateFlow()

    private val _resultsUiState = MutableStateFlow(ScanResultsUiState())
    val resultsUiState: StateFlow<ScanResultsUiState> = _resultsUiState.asStateFlow()

    private var lastItems: List<MediaItem> = emptyList()
    private var scanJob: Job? = null

    init {
        viewModelScope.launch {
            mediaRepository.observeScanProgress().collect { progress ->
                applyProgress(progress)
            }
        }
        viewModelScope.launch {
            mediaRepository.observeLastScan().collect { result ->
                if (result != null) {
                    lastItems = result.items
                    applyResult(result.items, result.summary, isPartialAccess = result.summary.isPartialAccess)
                }
            }
        }
    }

    fun startScan(isPartialAccess: Boolean = false) {
        if (_homeUiState.value.isScanning) return
        scanJob = viewModelScope.launch {
            _homeUiState.update { it.copy(isScanning = true, errorMessage = null, permissionDenied = false) }
            _resultsUiState.update { it.copy(isScanning = true, errorMessage = null, permissionDenied = false) }
            try {
                when (val outcome = scanMediaUseCase.execute(isPartialAccess = isPartialAccess)) {
                    is ScanOutcome.Success -> {
                        lastItems = outcome.result.items
                        applyResult(outcome.result.items, outcome.result.summary, isPartialAccess)
                    }

                    is ScanOutcome.EmptyLibrary -> {
                        lastItems = emptyList()
                        applyResult(emptyList(), outcome.summary, isPartialAccess)
                    }

                    ScanOutcome.AlreadyScanning -> {
                        // Progress flow will reflect the active scan.
                    }

                    is ScanOutcome.PermissionRevoked -> {
                        _homeUiState.update {
                            it.copy(
                                isScanning = false,
                                scanProgress = null,
                                errorMessage = outcome.message,
                                permissionDenied = true
                            )
                        }
                        _resultsUiState.update {
                            it.copy(
                                isScanning = false,
                                scanProgress = null,
                                errorMessage = outcome.message,
                                permissionDenied = true
                            )
                        }
                    }

                    is ScanOutcome.Failed -> {
                        _homeUiState.update {
                            it.copy(
                                isScanning = false,
                                scanProgress = null,
                                errorMessage = outcome.message,
                                permissionDenied = false
                            )
                        }
                        _resultsUiState.update {
                            it.copy(
                                isScanning = false,
                                scanProgress = null,
                                errorMessage = outcome.message,
                                permissionDenied = false
                            )
                        }
                    }
                }
            } catch (_: CancellationException) {
                _homeUiState.update { it.copy(isScanning = false, scanProgress = null, errorMessage = "Scan cancelled.") }
                _resultsUiState.update { it.copy(isScanning = false, scanProgress = null, errorMessage = "Scan cancelled.") }
            } finally {
                _homeUiState.update { it.copy(isScanning = false) }
                _resultsUiState.update { it.copy(isScanning = false) }
            }
        }
    }

    fun cancelScan() {
        scanMediaUseCase.cancelActiveScan()
        scanJob?.cancel()
        _homeUiState.update { it.copy(isScanning = false, scanProgress = null) }
        _resultsUiState.update { it.copy(isScanning = false, scanProgress = null) }
    }

    fun clearError() {
        _homeUiState.update { it.copy(errorMessage = null) }
        _resultsUiState.update { it.copy(errorMessage = null) }
    }

    private fun applyProgress(progress: ScanProgress?) {
        _homeUiState.update { it.copy(scanProgress = progress, isScanning = progress?.isRunning == true || it.isScanning) }
        _resultsUiState.update { it.copy(scanProgress = progress, isScanning = progress?.isRunning == true || it.isScanning) }
    }

    private fun applyResult(items: List<MediaItem>, summary: com.example.clutterx.domain.model.ScanSummary, isPartialAccess: Boolean) {
        val photoCount = items.count { it.isImage }
        val videoCount = items.count { it.isVideo }
        val safeSummary = if (summary.isPartialAccess == isPartialAccess) summary else summary.copy(isPartialAccess = isPartialAccess)

        _homeUiState.update {
            it.copy(
                summary = safeSummary,
                photoCount = photoCount,
                videoCount = videoCount,
                errorMessage = null,
                permissionDenied = false,
                scanProgress = null,
                isScanning = false
            )
        }
        _resultsUiState.update {
            it.copy(
                summary = safeSummary,
                items = items,
                errorMessage = null,
                permissionDenied = false,
                scanProgress = null,
                isScanning = false
            )
        }
    }
}

class ScanViewModelFactory(
    private val scanMediaUseCase: ScanMediaUseCase,
    private val mediaRepository: MediaRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ScanViewModel::class.java)) {
            return ScanViewModel(scanMediaUseCase, mediaRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

package com.example.clutterx.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.clutterx.domain.classification.ClassificationThresholds
import com.example.clutterx.domain.model.ThemePreference
import com.example.clutterx.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val thresholds: ClassificationThresholds = ClassificationThresholds(),
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val onboardingCompleted: Boolean = false,
    val safFolderUris: Set<String> = emptySet()
)

class SettingsViewModel(
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        preferencesRepository.observeThresholds(),
        preferencesRepository.observeThemePreference(),
        preferencesRepository.observeOnboardingCompleted(),
        preferencesRepository.observeSafFolderUris()
    ) { thresholds, theme, onboardingDone, safUris ->
        SettingsUiState(
            thresholds = thresholds,
            themePreference = theme,
            onboardingCompleted = onboardingDone,
            safFolderUris = safUris
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = SettingsUiState()
    )

    fun setLargeVideoMinBytes(bytes: Long) {
        viewModelScope.launch {
            preferencesRepository.updateThresholds(
                uiState.value.thresholds.copy(largeVideoMinBytes = bytes)
            )
        }
    }

    fun setOldMediaMinAgeDays(days: Int) {
        viewModelScope.launch {
            preferencesRepository.updateThresholds(
                uiState.value.thresholds.copy(oldMediaMinAgeDays = days)
            )
        }
    }

    fun setThemePreference(theme: ThemePreference) {
        viewModelScope.launch {
            preferencesRepository.updateThemePreference(theme)
        }
    }

    fun markOnboardingCompleted() {
        viewModelScope.launch {
            preferencesRepository.setOnboardingCompleted(true)
        }
    }

    fun addSafFolderUri(uri: String) {
        viewModelScope.launch {
            preferencesRepository.addSafFolderUri(uri)
        }
    }

    fun removeSafFolderUri(uri: String) {
        viewModelScope.launch {
            preferencesRepository.removeSafFolderUri(uri)
        }
    }
}

class SettingsViewModelFactory(
    private val preferencesRepository: PreferencesRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
            return SettingsViewModel(preferencesRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

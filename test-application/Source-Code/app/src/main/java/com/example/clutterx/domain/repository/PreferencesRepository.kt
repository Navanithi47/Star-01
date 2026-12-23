package com.example.clutterx.domain.repository

import com.example.clutterx.domain.classification.ClassificationThresholds
import com.example.clutterx.domain.model.ThemePreference
import kotlinx.coroutines.flow.Flow

/**
 * Repository boundary for user-configurable scan preferences, theme, onboarding state,
 * and optional user-granted SAF folder tree URIs.
 */
interface PreferencesRepository {
    fun observeThresholds(): Flow<ClassificationThresholds>
    suspend fun updateThresholds(thresholds: ClassificationThresholds)

    fun observeThemePreference(): Flow<ThemePreference>
    suspend fun updateThemePreference(theme: ThemePreference)

    fun observeOnboardingCompleted(): Flow<Boolean>
    suspend fun setOnboardingCompleted(completed: Boolean)

    fun observeSafFolderUris(): Flow<Set<String>>
    suspend fun addSafFolderUri(uri: String)
    suspend fun removeSafFolderUri(uri: String)
}

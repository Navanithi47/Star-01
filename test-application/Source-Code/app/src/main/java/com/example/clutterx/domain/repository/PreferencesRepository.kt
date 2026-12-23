package com.example.clutterx.domain.repository

import com.example.clutterx.domain.classification.ClassificationThresholds
import kotlinx.coroutines.flow.Flow

/**
 * Repository boundary for user-configurable scan preferences and onboarding state.
 */
interface PreferencesRepository {
    fun observeThresholds(): Flow<ClassificationThresholds>
    suspend fun updateThresholds(thresholds: ClassificationThresholds)
    fun observeOnboardingCompleted(): Flow<Boolean>
    suspend fun setOnboardingCompleted(completed: Boolean)
}

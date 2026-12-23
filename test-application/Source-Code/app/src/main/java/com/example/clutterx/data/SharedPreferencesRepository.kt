package com.example.clutterx.data

import android.content.Context
import android.content.SharedPreferences
import com.example.clutterx.domain.classification.ClassificationThresholds
import com.example.clutterx.domain.model.ThemePreference
import com.example.clutterx.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Offline-first [PreferencesRepository] backed by [SharedPreferences].
 * Stores only user preferences and explicitly granted SAF tree URIs; never stores secrets.
 */
class SharedPreferencesRepository(
    context: Context,
    prefsName: String = PREFS_NAME
) : PreferencesRepository {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(prefsName, Context.MODE_PRIVATE)

    private val _thresholds = MutableStateFlow(readThresholds())
    private val _theme = MutableStateFlow(readTheme())
    private val _onboardingCompleted = MutableStateFlow(
        prefs.getBoolean(KEY_ONBOARDING_COMPLETED, false)
    )
    private val _safUris = MutableStateFlow(
        prefs.getStringSet(KEY_SAF_TREE_URIS, emptySet())?.toSet() ?: emptySet()
    )

    override fun observeThresholds(): Flow<ClassificationThresholds> = _thresholds.asStateFlow()

    override suspend fun updateThresholds(thresholds: ClassificationThresholds) {
        prefs.edit()
            .putLong(KEY_LARGE_VIDEO_MIN_BYTES, thresholds.largeVideoMinBytes)
            .putInt(KEY_OLD_MEDIA_MIN_AGE_DAYS, thresholds.oldMediaMinAgeDays)
            .putFloat(KEY_BLUR_SCORE_THRESHOLD, thresholds.blurScoreThreshold)
            .apply()
        _thresholds.value = thresholds
    }

    override fun observeThemePreference(): Flow<ThemePreference> = _theme.asStateFlow()

    override suspend fun updateThemePreference(theme: ThemePreference) {
        prefs.edit().putString(KEY_THEME, theme.name).apply()
        _theme.value = theme
    }

    override fun observeOnboardingCompleted(): Flow<Boolean> = _onboardingCompleted.asStateFlow()

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETED, completed).apply()
        _onboardingCompleted.value = completed
    }

    override fun observeSafFolderUris(): Flow<Set<String>> = _safUris.asStateFlow()

    override suspend fun addSafFolderUri(uri: String) {
        val updated = _safUris.value + uri
        prefs.edit().putStringSet(KEY_SAF_TREE_URIS, updated).apply()
        _safUris.value = updated
    }

    override suspend fun removeSafFolderUri(uri: String) {
        val updated = _safUris.value - uri
        prefs.edit().putStringSet(KEY_SAF_TREE_URIS, updated).apply()
        _safUris.value = updated
    }

    private fun readThresholds(): ClassificationThresholds = ClassificationThresholds(
        largeVideoMinBytes = prefs.getLong(
            KEY_LARGE_VIDEO_MIN_BYTES,
            ClassificationThresholds.DEFAULT_LARGE_VIDEO_MIN_BYTES
        ),
        oldMediaMinAgeDays = prefs.getInt(
            KEY_OLD_MEDIA_MIN_AGE_DAYS,
            ClassificationThresholds.DEFAULT_OLD_MEDIA_MIN_AGE_DAYS
        ),
        blurScoreThreshold = prefs.getFloat(
            KEY_BLUR_SCORE_THRESHOLD,
            ClassificationThresholds.DEFAULT_BLUR_SCORE_THRESHOLD
        )
    )

    private fun readTheme(): ThemePreference {
        val raw = prefs.getString(KEY_THEME, ThemePreference.SYSTEM.name)
        return ThemePreference.entries.firstOrNull { it.name == raw } ?: ThemePreference.SYSTEM
    }

    companion object {
        private const val PREFS_NAME = "clutterx_preferences"
        private const val KEY_LARGE_VIDEO_MIN_BYTES = "large_video_min_bytes"
        private const val KEY_OLD_MEDIA_MIN_AGE_DAYS = "old_media_min_age_days"
        private const val KEY_BLUR_SCORE_THRESHOLD = "blur_score_threshold"
        private const val KEY_THEME = "theme_preference"
        private const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
        private const val KEY_SAF_TREE_URIS = "saf_tree_uris"
    }
}

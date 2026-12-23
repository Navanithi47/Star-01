package com.example.clutterx.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.clutterx.domain.model.MediaCategory

/**
 * Type-safe navigation destinations for ClutterX.
 */
sealed class ClutterXDestination(val route: String) {
    data object Onboarding : ClutterXDestination("onboarding")
    data object Home : ClutterXDestination("home")
    data object ScanResults : ClutterXDestination("scan_results")

    data object CategoryDetails : ClutterXDestination("category_details/{$ARG_CATEGORY}") {
        const val ARG_CATEGORY = "categoryName"

        fun createRoute(category: MediaCategory): String = "category_details/${category.name}"

        fun parseCategory(raw: String?): MediaCategory? =
            raw?.let { name -> MediaCategory.entries.firstOrNull { it.name == name } }
    }

    data object DuplicateReview : ClutterXDestination("duplicate_review")
    data object LargeVideos : ClutterXDestination("large_videos")
    data object CleanupReview : ClutterXDestination("cleanup_review")
    data object Settings : ClutterXDestination("settings")
    data object AboutPrivacy : ClutterXDestination("about_privacy")
}

/**
 * Main destinations displayed in the bottom NavigationBar.
 * Secondary and focused review screens hide the bottom bar to keep navigation uncluttered.
 */
enum class TopLevelDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    HOME(
        route = ClutterXDestination.Home.route,
        label = "Home",
        icon = Icons.Filled.Home
    ),
    RESULTS(
        route = ClutterXDestination.ScanResults.route,
        label = "Results",
        icon = Icons.Filled.Search
    ),
    SETTINGS(
        route = ClutterXDestination.Settings.route,
        label = "Settings",
        icon = Icons.Filled.Settings
    );

    companion object {
        fun isTopLevel(route: String?): Boolean = entries.any { it.route == route }
    }
}

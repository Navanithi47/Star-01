package com.example.clutterx.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.clutterx.ui.screens.AboutPrivacyScreen
import com.example.clutterx.ui.screens.CategoryDetailsScreen
import com.example.clutterx.ui.screens.CleanupReviewScreen
import com.example.clutterx.ui.screens.DuplicateReviewScreen
import com.example.clutterx.ui.screens.HomeScreen
import com.example.clutterx.ui.screens.LargeVideosScreen
import com.example.clutterx.ui.screens.OnboardingScreen
import com.example.clutterx.ui.screens.ScanResultsScreen
import com.example.clutterx.ui.screens.SettingsScreen
import com.example.clutterx.ui.viewmodel.CleanupViewModel
import com.example.clutterx.ui.viewmodel.ScanViewModel
import com.example.clutterx.ui.viewmodel.SettingsViewModel

@Composable
fun ClutterXNavHost(
    navController: NavHostController,
    scanViewModel: ScanViewModel,
    cleanupViewModel: CleanupViewModel,
    settingsViewModel: SettingsViewModel,
    startDestination: String = ClutterXDestination.Home.route,
    modifier: Modifier = Modifier
) {
    val settingsState by settingsViewModel.uiState.collectAsState()

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(route = ClutterXDestination.Onboarding.route) {
            OnboardingScreen(
                onContinue = {
                    settingsViewModel.markOnboardingCompleted()
                    navController.navigate(ClutterXDestination.Home.route) {
                        popUpTo(ClutterXDestination.Onboarding.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onOpenPrivacy = {
                    navController.navigate(ClutterXDestination.AboutPrivacy.route)
                },
                onNavigateBack = if (navController.previousBackStackEntry != null) {
                    { navController.popBackStack() }
                } else {
                    null
                }
            )
        }

        composable(route = ClutterXDestination.Home.route) {
            HomeScreen(
                viewModel = scanViewModel,
                onOpenScanResults = {
                    navController.navigate(ClutterXDestination.ScanResults.route) {
                        popUpTo(ClutterXDestination.Home.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onOpenDuplicateReview = {
                    navController.navigate(ClutterXDestination.DuplicateReview.route)
                },
                onOpenLargeVideos = {
                    navController.navigate(ClutterXDestination.LargeVideos.route)
                },
                onOpenOnboarding = {
                    navController.navigate(ClutterXDestination.Onboarding.route)
                }
            )
        }

        composable(route = ClutterXDestination.ScanResults.route) {
            ScanResultsScreen(
                viewModel = scanViewModel,
                onOpenCategory = { category ->
                    navController.navigate(ClutterXDestination.CategoryDetails.createRoute(category))
                },
                onOpenDuplicateReview = {
                    navController.navigate(ClutterXDestination.DuplicateReview.route)
                },
                onOpenLargeVideos = {
                    navController.navigate(ClutterXDestination.LargeVideos.route)
                }
            )
        }

        composable(
            route = ClutterXDestination.CategoryDetails.route,
            arguments = listOf(
                navArgument(ClutterXDestination.CategoryDetails.ARG_CATEGORY) {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val rawCategory = backStackEntry.arguments?.getString(
                ClutterXDestination.CategoryDetails.ARG_CATEGORY
            )
            val category = ClutterXDestination.CategoryDetails.parseCategory(rawCategory)
            CategoryDetailsScreen(
                category = category,
                cleanupViewModel = cleanupViewModel,
                onReviewCleanup = {
                    navController.navigate(ClutterXDestination.CleanupReview.route)
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(route = ClutterXDestination.DuplicateReview.route) {
            DuplicateReviewScreen(
                cleanupViewModel = cleanupViewModel,
                onReviewCleanup = {
                    navController.navigate(ClutterXDestination.CleanupReview.route)
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(route = ClutterXDestination.LargeVideos.route) {
            LargeVideosScreen(
                cleanupViewModel = cleanupViewModel,
                initialThresholdBytes = settingsState.thresholds.largeVideoMinBytes,
                onReviewCleanup = {
                    navController.navigate(ClutterXDestination.CleanupReview.route)
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(route = ClutterXDestination.CleanupReview.route) {
            CleanupReviewScreen(
                cleanupViewModel = cleanupViewModel,
                onDone = {
                    navController.navigate(ClutterXDestination.Home.route) {
                        popUpTo(ClutterXDestination.Home.route) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(route = ClutterXDestination.Settings.route) {
            SettingsScreen(
                settingsViewModel = settingsViewModel,
                onOpenAboutPrivacy = {
                    navController.navigate(ClutterXDestination.AboutPrivacy.route)
                },
                onOpenOnboarding = {
                    navController.navigate(ClutterXDestination.Onboarding.route)
                }
            )
        }

        composable(route = ClutterXDestination.AboutPrivacy.route) {
            AboutPrivacyScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}

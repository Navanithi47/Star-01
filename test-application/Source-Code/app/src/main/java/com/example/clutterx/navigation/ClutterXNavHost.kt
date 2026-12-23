package com.example.clutterx.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.clutterx.ui.screens.AboutPrivacyScreen
import com.example.clutterx.ui.screens.CategoryDetailsScreen
import com.example.clutterx.ui.screens.DuplicateReviewScreen
import com.example.clutterx.ui.screens.HomeScreen
import com.example.clutterx.ui.screens.LargeVideosScreen
import com.example.clutterx.ui.screens.OnboardingScreen
import com.example.clutterx.ui.screens.ScanResultsScreen
import com.example.clutterx.ui.screens.SettingsScreen
import com.example.clutterx.ui.viewmodel.ScanViewModel

@Composable
fun ClutterXNavHost(
    navController: NavHostController,
    scanViewModel: ScanViewModel,
    startDestination: String = ClutterXDestination.Home.route,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(route = ClutterXDestination.Onboarding.route) {
            OnboardingScreen(
                onContinue = {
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
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(route = ClutterXDestination.DuplicateReview.route) {
            DuplicateReviewScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(route = ClutterXDestination.LargeVideos.route) {
            LargeVideosScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(route = ClutterXDestination.Settings.route) {
            SettingsScreen(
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

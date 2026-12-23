package com.example.clutterx.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.clutterx.ClutterXApplication
import com.example.clutterx.domain.model.ThemePreference
import com.example.clutterx.navigation.ClutterXDestination
import com.example.clutterx.navigation.ClutterXNavHost
import com.example.clutterx.navigation.TopLevelDestination
import com.example.clutterx.ui.theme.ClutterXTheme
import com.example.clutterx.ui.viewmodel.CleanupViewModel
import com.example.clutterx.ui.viewmodel.CleanupViewModelFactory
import com.example.clutterx.ui.viewmodel.ScanViewModel
import com.example.clutterx.ui.viewmodel.ScanViewModelFactory
import com.example.clutterx.ui.viewmodel.SettingsViewModel
import com.example.clutterx.ui.viewmodel.SettingsViewModelFactory

/**
 * Root Compose entry point for ClutterX.
 * Displays the bottom NavigationBar only on main top-level destinations.
 */
@Composable
fun ClutterXApp() {
    val app = LocalContext.current.applicationContext as ClutterXApplication
    val container = app.container

    val scanViewModel: ScanViewModel = viewModel(
        factory = ScanViewModelFactory(
            scanMediaUseCase = container.scanMediaUseCase,
            mediaRepository = container.mediaRepository
        )
    )
    val cleanupViewModel: CleanupViewModel = viewModel(
        factory = CleanupViewModelFactory(
            mediaRepository = container.mediaRepository,
            deleteMediaUseCase = container.deleteMediaUseCase,
            mediaDeleter = container.mediaDeleter,
            mediaStoreRepository = container.mediaStoreRepository,
            cleanupHistoryRepository = container.cleanupHistoryRepository
        )
    )
    val settingsViewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModelFactory(
            preferencesRepository = container.preferencesRepository
        )
    )

    val settingsState by settingsViewModel.uiState.collectAsState()
    val useDarkTheme = when (settingsState.themePreference) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }

    ClutterXTheme(darkTheme = useDarkTheme) {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination
        val showBottomBar = TopLevelDestination.isTopLevel(currentDestination?.route)

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar {
                        TopLevelDestination.entries.forEach { destination ->
                            val selected = currentDestination?.hierarchy?.any {
                                it.route == destination.route
                            } == true

                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(destination.route) {
                                        popUpTo(ClutterXDestination.Home.route) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = destination.icon,
                                        contentDescription = destination.label
                                    )
                                },
                                label = { Text(text = destination.label) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            ClutterXNavHost(
                navController = navController,
                scanViewModel = scanViewModel,
                cleanupViewModel = cleanupViewModel,
                settingsViewModel = settingsViewModel,
                modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
            )
        }
    }
}

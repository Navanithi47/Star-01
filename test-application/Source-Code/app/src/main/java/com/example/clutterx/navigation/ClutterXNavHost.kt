package com.example.clutterx.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.clutterx.ui.screens.HomePlaceholderScreen

@Composable
fun ClutterXNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = ClutterXDestination.Home.route,
        modifier = modifier
    ) {
        composable(route = ClutterXDestination.Home.route) {
            HomePlaceholderScreen()
        }
    }
}

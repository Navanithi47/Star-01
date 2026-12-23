package com.example.clutterx.navigation

/**
 * Type-safe navigation destinations for ClutterX.
 * Additional screens will be added in the navigation milestone.
 */
sealed class ClutterXDestination(val route: String) {
    data object Home : ClutterXDestination("home")
}

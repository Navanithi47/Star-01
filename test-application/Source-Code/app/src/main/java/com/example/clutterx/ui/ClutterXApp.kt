package com.example.clutterx.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.clutterx.navigation.ClutterXNavHost
import com.example.clutterx.ui.theme.ClutterXTheme

/**
 * Root Compose entry point for ClutterX.
 */
@Composable
fun ClutterXApp() {
    ClutterXTheme {
        val navController = rememberNavController()
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            ClutterXNavHost(
                navController = navController,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

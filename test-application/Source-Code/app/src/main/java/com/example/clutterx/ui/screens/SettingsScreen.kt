package com.example.clutterx.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.clutterx.ui.components.CategoryTile
import com.example.clutterx.ui.components.ClutterXScreenContainer
import com.example.clutterx.ui.components.ClutterXStateShell
import com.example.clutterx.ui.components.ClutterXTopBar
import com.example.clutterx.ui.components.ScreenContentState
import com.example.clutterx.ui.theme.ClutterXSpacing

@Composable
fun SettingsScreen(
    onOpenAboutPrivacy: () -> Unit,
    onOpenOnboarding: () -> Unit,
    onNavigateBack: (() -> Unit)? = null,
    state: ScreenContentState = ScreenContentState.Ready
) {
    Scaffold(
        topBar = {
            ClutterXTopBar(
                title = "Settings",
                subtitle = "Preferences & privacy",
                onNavigateBack = onNavigateBack
            )
        }
    ) { innerPadding ->
        ClutterXScreenContainer(modifier = Modifier.padding(innerPadding)) {
            ClutterXStateShell(state = state) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = ClutterXSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(ClutterXSpacing.md)
                ) {
                    CategoryTile(
                        title = "About & Privacy",
                        subtitle = "On-device processing, permissions, and app version",
                        sizeLabel = "0.1.0",
                        onClick = onOpenAboutPrivacy
                    )

                    CategoryTile(
                        title = "Permissions Setup",
                        subtitle = "Review the onboarding permission screen (placeholder)",
                        sizeLabel = "—",
                        onClick = onOpenOnboarding
                    )
                }
            }
        }
    }
}

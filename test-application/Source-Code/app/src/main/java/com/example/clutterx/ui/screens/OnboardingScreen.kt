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
import com.example.clutterx.ui.components.ClutterXScreenContainer
import com.example.clutterx.ui.components.ClutterXStateShell
import com.example.clutterx.ui.components.ClutterXTopBar
import com.example.clutterx.ui.components.PermissionExplanationCard
import com.example.clutterx.ui.components.ScreenContentState
import com.example.clutterx.ui.theme.ClutterXSpacing

@Composable
fun OnboardingScreen(
    onContinue: () -> Unit,
    onNavigateBack: (() -> Unit)? = null,
    state: ScreenContentState = ScreenContentState.Ready
) {
    Scaffold(
        topBar = {
            ClutterXTopBar(
                title = "Welcome to ClutterX",
                subtitle = "Privacy-first setup",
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
                    verticalArrangement = Arrangement.spacedBy(ClutterXSpacing.lg)
                ) {
                    PermissionExplanationCard(
                        title = "Media access (placeholder)",
                        description = "ClutterX will request permission to inspect photos and videos on your device so it can surface duplicates, blurry shots, screenshots, large videos, and older media. Permission requests are not wired up yet.",
                        statusBadge = "Placeholder — Not Connected",
                        primaryActionLabel = "Continue to Home",
                        onPrimaryAction = onContinue
                    )
                }
            }
        }
    }
}

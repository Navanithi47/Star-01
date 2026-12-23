package com.example.clutterx.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.clutterx.ui.components.ClutterXScreenContainer
import com.example.clutterx.ui.components.ClutterXStateShell
import com.example.clutterx.ui.components.ClutterXTopBar
import com.example.clutterx.ui.components.ScreenContentState

@Composable
fun DuplicateReviewScreen(
    onNavigateBack: () -> Unit,
    state: ScreenContentState = ScreenContentState.Empty(
        title = "No duplicate groups yet",
        message = "Placeholder screen — duplicate photo detection and side-by-side comparison will appear here once on-device analysis is implemented. No files are ever deleted automatically."
    )
) {
    Scaffold(
        topBar = {
            ClutterXTopBar(
                title = "Duplicate Review",
                subtitle = "Placeholder view",
                onNavigateBack = onNavigateBack
            )
        }
    ) { innerPadding ->
        ClutterXScreenContainer(modifier = Modifier.padding(innerPadding)) {
            ClutterXStateShell(state = state) {}
        }
    }
}

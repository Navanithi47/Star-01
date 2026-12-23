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
fun LargeVideosScreen(
    onNavigateBack: () -> Unit,
    state: ScreenContentState = ScreenContentState.Empty(
        title = "Large videos: Coming soon",
        message = "Large-video detection and review are not connected yet. When implemented, ClutterX will list real videos above your chosen threshold with size/date/duration and will never select or delete anything automatically."
    )
) {
    Scaffold(
        topBar = {
            ClutterXTopBar(
                title = "Large Videos",
                subtitle = "Not implemented yet",
                onNavigateBack = onNavigateBack
            )
        }
    ) { innerPadding ->
        ClutterXScreenContainer(modifier = Modifier.padding(innerPadding)) {
            ClutterXStateShell(state = state) {}
        }
    }
}

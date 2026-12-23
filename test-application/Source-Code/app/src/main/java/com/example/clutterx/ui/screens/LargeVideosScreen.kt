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
        title = "No large videos loaded yet",
        message = "Placeholder screen — videos exceeding your size threshold will be listed here once MediaStore scanning is implemented."
    )
) {
    Scaffold(
        topBar = {
            ClutterXTopBar(
                title = "Large Videos",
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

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
        title = "Duplicate review: Coming soon",
        message = "Exact duplicate detection and the review flow are not connected yet. When implemented, ClutterX will group only confirmed duplicates, show sizes/dates, and require your explicit confirmation before any deletion. No files are selected or deleted automatically."
    )
) {
    Scaffold(
        topBar = {
            ClutterXTopBar(
                title = "Duplicate Review",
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

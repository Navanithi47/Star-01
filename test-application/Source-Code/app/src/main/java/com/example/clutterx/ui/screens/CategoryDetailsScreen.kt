package com.example.clutterx.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.clutterx.domain.model.MediaCategory
import com.example.clutterx.ui.components.ClutterXScreenContainer
import com.example.clutterx.ui.components.ClutterXStateShell
import com.example.clutterx.ui.components.ClutterXTopBar
import com.example.clutterx.ui.components.ScreenContentState

@Composable
fun CategoryDetailsScreen(
    category: MediaCategory?,
    onNavigateBack: () -> Unit,
    state: ScreenContentState? = null
) {
    val resolvedState = state ?: if (category == null) {
        ScreenContentState.Error(
            title = "Category unavailable",
            message = "The requested media category could not be resolved."
        )
    } else {
        ScreenContentState.Empty(
            title = "${category.displayName}: Coming soon",
            message = "${category.description}\n\nThis category's full detector/review flow is not implemented yet. ClutterX will only show real, reviewable results here once the detector is connected. No files are selected or deleted automatically."
        )
    }

    Scaffold(
        topBar = {
            ClutterXTopBar(
                title = category?.displayName ?: "Category Details",
                subtitle = "Not implemented yet",
                onNavigateBack = onNavigateBack
            )
        }
    ) { innerPadding ->
        ClutterXScreenContainer(modifier = Modifier.padding(innerPadding)) {
            ClutterXStateShell(state = resolvedState) {}
        }
    }
}

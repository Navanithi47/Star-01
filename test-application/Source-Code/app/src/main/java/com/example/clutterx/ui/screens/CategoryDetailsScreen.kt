package com.example.clutterx.ui.screens

import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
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
            title = "No items loaded yet",
            message = "${category.description}\n\nPlaceholder screen — real device media will appear here after scanning is implemented."
        )
    }

    Scaffold(
        topBar = {
            ClutterXTopBar(
                title = category?.displayName ?: "Category Details",
                subtitle = "Placeholder view",
                onNavigateBack = onNavigateBack
            )
        }
    ) { innerPadding ->
        ClutterXScreenContainer(modifier = Modifier.padding(innerPadding)) {
            ClutterXStateShell(state = resolvedState) {}
        }
    }
}

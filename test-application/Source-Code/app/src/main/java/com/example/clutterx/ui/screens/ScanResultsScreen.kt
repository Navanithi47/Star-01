package com.example.clutterx.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.clutterx.domain.model.MediaCategory
import com.example.clutterx.ui.components.CategoryTile
import com.example.clutterx.ui.components.ClutterXScreenContainer
import com.example.clutterx.ui.components.ClutterXStateShell
import com.example.clutterx.ui.components.ClutterXTopBar
import com.example.clutterx.ui.components.ScreenContentState
import com.example.clutterx.ui.theme.ClutterXSpacing

@Composable
fun ScanResultsScreen(
    onOpenCategory: (MediaCategory) -> Unit,
    onOpenDuplicateReview: () -> Unit,
    onOpenLargeVideos: () -> Unit,
    onNavigateBack: (() -> Unit)? = null,
    state: ScreenContentState = ScreenContentState.Ready
) {
    Scaffold(
        topBar = {
            ClutterXTopBar(
                title = "Scan Results",
                subtitle = "Placeholder — no scan run yet",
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
                    Text(
                        text = "Categories below are navigation placeholders until on-device MediaStore scanning is implemented.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    MediaCategory.entries.forEach { category ->
                        CategoryTile(
                            title = category.displayName,
                            subtitle = category.description,
                            sizeLabel = "—",
                            onClick = {
                                when (category) {
                                    MediaCategory.DUPLICATE_PHOTOS -> onOpenDuplicateReview()
                                    MediaCategory.LARGE_VIDEOS -> onOpenLargeVideos()
                                    else -> onOpenCategory(category)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

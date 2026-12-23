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
import androidx.compose.ui.res.stringResource
import com.example.clutterx.R
import com.example.clutterx.ui.components.CategoryTile
import com.example.clutterx.ui.components.ClutterXScreenContainer
import com.example.clutterx.ui.components.ClutterXStateShell
import com.example.clutterx.ui.components.ClutterXTopBar
import com.example.clutterx.ui.components.EmptyStateView
import com.example.clutterx.ui.components.ScreenContentState
import com.example.clutterx.ui.theme.ClutterXSpacing

@Composable
fun HomeScreen(
    onOpenScanResults: () -> Unit,
    onOpenDuplicateReview: () -> Unit,
    onOpenLargeVideos: () -> Unit,
    onOpenOnboarding: () -> Unit,
    state: ScreenContentState = ScreenContentState.Ready
) {
    Scaffold(
        topBar = {
            ClutterXTopBar(
                title = stringResource(R.string.app_name),
                subtitle = stringResource(R.string.app_tagline)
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
                    EmptyStateView(
                        title = "No device scan yet",
                        message = "Placeholder view: scanning is not connected yet, so no sample storage numbers are shown as real device data.",
                        primaryActionLabel = "Open Scan Results",
                        onPrimaryAction = onOpenScanResults,
                        secondaryActionLabel = "View Onboarding",
                        onSecondaryAction = onOpenOnboarding
                    )

                    CategoryTile(
                        title = "Duplicate Review",
                        subtitle = "Placeholder — duplicate analysis not connected",
                        sizeLabel = "—",
                        onClick = onOpenDuplicateReview
                    )

                    CategoryTile(
                        title = "Large Videos",
                        subtitle = "Placeholder — MediaStore scan not connected",
                        sizeLabel = "—",
                        onClick = onOpenLargeVideos
                    )
                }
            }
        }
    }
}

package com.example.clutterx.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.clutterx.R
import com.example.clutterx.ui.components.ClutterXScreenContainer
import com.example.clutterx.ui.components.ClutterXStateShell
import com.example.clutterx.ui.components.ClutterXTopBar
import com.example.clutterx.ui.components.ScreenContentState
import com.example.clutterx.ui.theme.ClutterXSpacing

@Composable
fun AboutPrivacyScreen(
    onNavigateBack: () -> Unit,
    state: ScreenContentState = ScreenContentState.Ready
) {
    Scaffold(
        topBar = {
            ClutterXTopBar(
                title = "About & Privacy",
                subtitle = "Version 0.1.0",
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
                    PrivacyInfoCard(
                        title = stringResource(R.string.app_name),
                        body = "${stringResource(R.string.app_tagline)}\nClutterX helps you review duplicate photos, blurry images, screenshots, large videos, and older media."
                    )
                    PrivacyInfoCard(
                        title = "On-device only",
                        body = "Scanning and analysis run locally on your Android device. Personal photos and videos are never uploaded."
                    )
                    PrivacyInfoCard(
                        title = "You stay in control",
                        body = "ClutterX never deletes files automatically and always keeps Android's system confirmation before media is removed."
                    )
                }
            }
        }
    }
}

@Composable
private fun PrivacyInfoCard(
    title: String,
    body: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(ClutterXSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(ClutterXSpacing.xs)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

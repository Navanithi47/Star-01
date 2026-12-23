package com.example.clutterx.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.clutterx.R
import com.example.clutterx.domain.model.MediaCategory
import com.example.clutterx.ui.components.CategoryTile
import com.example.clutterx.ui.components.ClutterXPrimaryButton
import com.example.clutterx.ui.components.ClutterXScreenContainer
import com.example.clutterx.ui.components.ClutterXSecondaryButton
import com.example.clutterx.ui.components.ClutterXTopBar
import com.example.clutterx.ui.components.EmptyStateView
import com.example.clutterx.ui.components.LoadingStateView
import com.example.clutterx.ui.components.StorageProgressBar
import com.example.clutterx.ui.model.HomeUiState
import com.example.clutterx.ui.theme.ClutterXSpacing
import com.example.clutterx.ui.viewmodel.ScanViewModel
import com.example.clutterx.util.FileSizeFormatter
import java.text.DateFormat
import java.util.Date

@Composable
fun HomeScreen(
    viewModel: ScanViewModel,
    onOpenScanResults: () -> Unit,
    onOpenDuplicateReview: () -> Unit,
    onOpenLargeVideos: () -> Unit,
    onOpenOnboarding: () -> Unit
) {
    val state by viewModel.homeUiState.collectAsState()
    HomeScreenContent(
        state = state,
        onStartScan = { viewModel.startScan(isPartialAccess = false) },
        onCancelScan = viewModel::cancelScan,
        onOpenScanResults = onOpenScanResults,
        onOpenDuplicateReview = onOpenDuplicateReview,
        onOpenLargeVideos = onOpenLargeVideos,
        onOpenOnboarding = onOpenOnboarding,
        onRetry = { viewModel.clearError(); viewModel.startScan(isPartialAccess = false) }
    )
}

@Composable
fun HomeScreenContent(
    state: HomeUiState,
    onStartScan: () -> Unit,
    onCancelScan: () -> Unit,
    onOpenScanResults: () -> Unit,
    onOpenDuplicateReview: () -> Unit,
    onOpenLargeVideos: () -> Unit,
    onOpenOnboarding: () -> Unit,
    onRetry: () -> Unit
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = ClutterXSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(ClutterXSpacing.md)
            ) {
                if (state.isScanning) {
                    val progress = state.scanProgress
                    LoadingStateView(
                        message = progress?.phase ?: "Scanning device media…",
                        detail = progress?.let {
                            val count = if (it.totalItems != null) {
                                "${it.processedItems} / ${it.totalItems} items"
                            } else {
                                "${it.processedItems} items processed"
                            }
                            val name = it.currentItemName?.let { n -> " • $n" } ?: ""
                            count + name
                        } ?: "Reading photos and videos you allowed ClutterX to access.",
                        progress = progress?.fraction,
                        cancelLabel = "Cancel scan",
                        onCancel = onCancelScan
                    )
                }

                when {
                    state.permissionDenied -> {
                        EmptyStateView(
                            title = "Media access needed",
                            message = state.errorMessage
                                ?: "ClutterX needs photo and video access to scan your device. Access stays on-device.",
                            primaryActionLabel = "Review permissions",
                            onPrimaryAction = onOpenOnboarding,
                            secondaryActionLabel = "Try again",
                            onSecondaryAction = onRetry
                        )
                    }

                    state.errorMessage != null && !state.hasScan -> {
                        EmptyStateView(
                            icon = Icons.Filled.Info,
                            title = "Could not scan media",
                            message = state.errorMessage,
                            primaryActionLabel = "Try again",
                            onPrimaryAction = onRetry,
                            secondaryActionLabel = "Open permissions",
                            onSecondaryAction = onOpenOnboarding
                        )
                    }

                    !state.hasScan -> {
                        EmptyStateView(
                            icon = Icons.Filled.Refresh,
                            title = "No device scan yet",
                            message = "Scan your allowed photos and videos to see total media size, counts, and category breakdowns. Nothing is deleted automatically.",
                            primaryActionLabel = "Scan now",
                            onPrimaryAction = onStartScan,
                            secondaryActionLabel = "Check permissions",
                            onSecondaryAction = onOpenOnboarding
                        )
                    }

                    state.isEmptyLibrary -> {
                        EmptyStateView(
                            icon = Icons.Filled.Info,
                            title = "No photos or videos found",
                            message = "ClutterX didn’t find media it can access on this device (or in your current permission selection).",
                            primaryActionLabel = "Scan again",
                            onPrimaryAction = onStartScan,
                            secondaryActionLabel = "Review permissions",
                            onSecondaryAction = onOpenOnboarding
                        )
                    }

                    else -> {
                        DashboardSummaryCard(state = state, onRescan = onStartScan, onOpenScanResults = onOpenScanResults)

                        if (state.errorMessage != null) {
                            ErrorBanner(message = state.errorMessage, onRetry = onRetry)
                        }

                        Text(
                            text = "Categories",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        state.categoryCards.forEach { card ->
                            val onClick = when (card.category) {
                                MediaCategory.DUPLICATE_PHOTOS -> onOpenDuplicateReview
                                MediaCategory.LARGE_VIDEOS -> onOpenLargeVideos
                                else -> onOpenScanResults
                            }
                            CategoryTile(
                                title = card.title,
                                subtitle = card.subtitle,
                                sizeLabel = card.sizeLabel,
                                onClick = onClick,
                                fractionOfTotal = card.fractionOfTotal
                            )
                        }

                        Text(
                            text = "Totals show the size of media ClutterX can currently access, not your phone’s full used/free storage. Scanning does not delete anything.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardSummaryCard(
    state: HomeUiState,
    onRescan: () -> Unit,
    onOpenScanResults: () -> Unit
) {
    val lastScan = state.lastScanTimeMillis?.let {
        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(it))
    } ?: "Never"

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large
    ) {
        Column(modifier = Modifier.padding(ClutterXSpacing.lg), verticalArrangement = Arrangement.spacedBy(ClutterXSpacing.sm)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                Text(
                    text = "Media ClutterX can access",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = state.totalScannedFormatted,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )

            StorageProgressBar(
                label = "Scanned media total",
                valueLabel = state.totalScannedFormatted,
                progress = if (state.totalScannedBytes > 0L) 1f else 0f,
                supportingLabel = "This is scanned media size only. It is not your phone’s used/free storage and nothing has been freed."
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(ClutterXSpacing.md)) {
                StatBlock(label = "Photos", value = state.photoCount.toString(), modifier = Modifier.weight(1f))
                StatBlock(label = "Videos", value = state.videoCount.toString(), modifier = Modifier.weight(1f))
            }

            Text(
                text = "Last scan: $lastScan",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(horizontalArrangement = Arrangement.spacedBy(ClutterXSpacing.sm)) {
                ClutterXPrimaryButton(text = "Scan again", onClick = onRescan, modifier = Modifier.weight(1f))
                ClutterXSecondaryButton(text = "View results", onClick = onOpenScanResults, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun StatBlock(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(text = value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ErrorBanner(message: String, onRetry: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(ClutterXSpacing.md), verticalArrangement = Arrangement.spacedBy(ClutterXSpacing.sm)) {
            Text(text = message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onErrorContainer)
            ClutterXSecondaryButton(text = "Retry", onClick = onRetry)
        }
    }
}

package com.example.clutterx.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.clutterx.domain.model.MediaCategory
import com.example.clutterx.ui.components.CategoryTile
import com.example.clutterx.ui.components.ClutterXPrimaryButton
import com.example.clutterx.ui.components.ClutterXScreenContainer
import com.example.clutterx.ui.components.ClutterXSecondaryButton
import com.example.clutterx.ui.components.ClutterXTopBar
import com.example.clutterx.ui.components.EmptyStateView
import com.example.clutterx.ui.components.LoadingStateView
import com.example.clutterx.ui.components.StorageProgressBar
import com.example.clutterx.ui.model.ScanResultsUiState
import com.example.clutterx.ui.theme.ClutterXSpacing
import com.example.clutterx.ui.viewmodel.ScanViewModel
import com.example.clutterx.util.FileSizeFormatter

@Composable
fun ScanResultsScreen(
    viewModel: ScanViewModel,
    onOpenCategory: (MediaCategory) -> Unit,
    onOpenDuplicateReview: () -> Unit,
    onOpenLargeVideos: () -> Unit,
    onNavigateBack: (() -> Unit)? = null
) {
    val state by viewModel.resultsUiState.collectAsState()
    ScanResultsScreenContent(
        state = state,
        onStartScan = { viewModel.startScan(isPartialAccess = false) },
        onCancelScan = viewModel::cancelScan,
        onOpenCategory = onOpenCategory,
        onOpenDuplicateReview = onOpenDuplicateReview,
        onOpenLargeVideos = onOpenLargeVideos,
        onNavigateBack = onNavigateBack
    )
}

@Composable
fun ScanResultsScreenContent(
    state: ScanResultsUiState,
    onStartScan: () -> Unit,
    onCancelScan: () -> Unit,
    onOpenCategory: (MediaCategory) -> Unit,
    onOpenDuplicateReview: () -> Unit,
    onOpenLargeVideos: () -> Unit,
    onNavigateBack: (() -> Unit)? = null
) {
    Scaffold(
        topBar = {
            ClutterXTopBar(
                title = "Scan Results",
                subtitle = if (state.hasScan) "From your latest on-device scan" else "No scan yet",
                onNavigateBack = onNavigateBack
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
                            val count = if (it.totalItems != null) "${it.processedItems} / ${it.totalItems} items" else "${it.processedItems} items processed"
                            val name = it.currentItemName?.let { n -> " • $n" } ?: ""
                            count + name
                        },
                        progress = progress?.fraction,
                        cancelLabel = "Cancel scan",
                        onCancel = onCancelScan
                    )
                }

                when {
                    state.permissionDenied -> {
                        EmptyStateView(
                            title = "Media access needed",
                            message = state.errorMessage ?: "Media permission was revoked. Allow photo/video access to scan.",
                            primaryActionLabel = "Try again",
                            onPrimaryAction = onStartScan
                        )
                    }

                    state.errorMessage != null && !state.hasScan -> {
                        EmptyStateView(
                            title = "Scan failed",
                            message = state.errorMessage,
                            primaryActionLabel = "Try again",
                            onPrimaryAction = onStartScan
                        )
                    }

                    !state.hasScan -> {
                        EmptyStateView(
                            title = "No scan results yet",
                            message = "Run a scan to see real category totals from the photos and videos ClutterX can access.",
                            primaryActionLabel = "Scan now",
                            onPrimaryAction = onStartScan
                        )
                    }

                    state.isEmpty -> {
                        EmptyStateView(
                            title = "No media found",
                            message = "The last scan found no accessible photos or videos.",
                            primaryActionLabel = "Scan again",
                            onPrimaryAction = onStartScan
                        )
                    }

                    else -> {
                        val summary = state.summary
                        val total = summary?.totalBytesScanned ?: 0L
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = MaterialTheme.shapes.large
                        ) {
                            Column(
                                modifier = Modifier.padding(ClutterXSpacing.lg),
                                verticalArrangement = Arrangement.spacedBy(ClutterXSpacing.sm)
                            ) {
                                Text(
                                    text = "Scanned media (accessible only)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = FileSizeFormatter.formatBytes(total),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                StorageProgressBar(
                                    label = "Total scanned media",
                                    valueLabel = FileSizeFormatter.formatBytes(total),
                                    progress = if (total > 0L) 1f else 0f,
                                    supportingLabel = "Size of photos/videos ClutterX can access. Not your phone’s full storage and not freed space."
                                )
                                Text(
                                    text = "${summary?.totalItemsScanned ?: 0} items • ${state.items.count { it.isImage }} photos • ${state.items.count { it.isVideo }} videos",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(ClutterXSpacing.sm)) {
                                    ClutterXPrimaryButton(text = "Scan again", onClick = onStartScan, modifier = Modifier.weight(1f))
                                    ClutterXSecondaryButton(text = "Refresh", onClick = onStartScan, modifier = Modifier.weight(1f))
                                }
                            }
                        }

                        Text(
                            text = "Category breakdown (real counts/sizes where available; detectors marked Coming soon are not implemented yet).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        val breakdown = summary?.breakdown
                        MediaCategory.entries.forEach { category ->
                            val bytes = breakdown?.bytesFor(category) ?: 0L
                            val count = breakdown?.countFor(category) ?: 0
                            val implemented = false // duplicate/blur/screenshot/large/old detectors not fully implemented
                            val subtitle = when {
                                !implemented && count == 0 -> "Coming soon • no metadata candidates detected"
                                !implemented -> "Coming soon • $count metadata candidate(s)"
                                else -> "$count item(s)"
                            }
                            CategoryTile(
                                title = category.displayName,
                                subtitle = subtitle,
                                sizeLabel = if (state.hasScan) FileSizeFormatter.formatBytes(bytes) else "-",
                                fractionOfTotal = if (total > 0L) (bytes.toFloat() / total.toFloat()).coerceIn(0f, 1f) else null,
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
}

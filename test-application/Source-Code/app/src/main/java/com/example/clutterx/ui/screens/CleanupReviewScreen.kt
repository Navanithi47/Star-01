package com.example.clutterx.ui.screens

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.clutterx.ui.components.ClutterXConfirmationDialog
import com.example.clutterx.ui.components.ClutterXDestructiveButton
import com.example.clutterx.ui.components.ClutterXPrimaryButton
import com.example.clutterx.ui.components.ClutterXScreenContainer
import com.example.clutterx.ui.components.ClutterXTopBar
import com.example.clutterx.ui.components.EmptyStateView
import com.example.clutterx.ui.components.LoadingStateView
import com.example.clutterx.ui.components.MediaThumbnail
import com.example.clutterx.ui.theme.ClutterXSpacing
import com.example.clutterx.ui.theme.ClutterXThemeTokens
import com.example.clutterx.ui.viewmodel.CleanupViewModel

@Composable
fun CleanupReviewScreen(
    cleanupViewModel: CleanupViewModel,
    onDone: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val state by cleanupViewModel.uiState.collectAsState()
    var showConfirmDialog by remember { mutableStateOf(false) }

    val deleteLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        cleanupViewModel.onSystemDeleteResult(result.resultCode == Activity.RESULT_OK)
    }

    if (showConfirmDialog) {
        ClutterXConfirmationDialog(
            title = "Delete ${state.selection.selectedCount} item(s)?",
            message = "You are about to remove ${state.selection.selectedCount} selected file(s) (${state.selectedFormattedSize}). Android or your storage provider will ask for confirmation when required. Deleted files cannot be undone from ClutterX.",
            confirmLabel = "Continue",
            isDestructive = true,
            onConfirm = {
                showConfirmDialog = false
                cleanupViewModel.prepareAndLaunchDeletion { pendingIntent ->
                    deleteLauncher.launch(
                        IntentSenderRequest.Builder(pendingIntent.intentSender).build()
                    )
                }
            },
            onDismiss = { showConfirmDialog = false }
        )
    }

    Scaffold(
        topBar = {
            ClutterXTopBar(
                title = "Cleanup Review",
                subtitle = if (state.lastOutcome != null) {
                    "Cleanup summary"
                } else {
                    "${state.selection.selectedCount} item(s) • ${state.selectedFormattedSize}"
                },
                onNavigateBack = onNavigateBack
            )
        }
    ) { innerPadding ->
        ClutterXScreenContainer(modifier = Modifier.padding(innerPadding)) {
            when {
                state.isValidating || state.isDeleting -> {
                    LoadingStateView(
                        message = if (state.isValidating) {
                            "Verifying selected files…"
                        } else {
                            "Confirming removal…"
                        }
                    )
                }

                state.lastOutcome != null -> {
                    val outcome = state.lastOutcome!!
                    val semantic = ClutterXThemeTokens.semanticColors
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = ClutterXSpacing.lg),
                        verticalArrangement = Arrangement.spacedBy(ClutterXSpacing.md)
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                        ) {
                            Column(
                                modifier = Modifier.padding(ClutterXSpacing.lg),
                                verticalArrangement = Arrangement.spacedBy(ClutterXSpacing.sm)
                            ) {
                                Text(
                                    text = "Confirmed Cleanup Result",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = outcome.message,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Surface(
                                    color = semantic.successContainer,
                                    shape = MaterialTheme.shapes.medium
                                ) {
                                    Text(
                                        text = "Confirmed reclaimed: ${outcome.formattedReclaimedSize} • Deleted: ${outcome.deletedIds.size} • Skipped stale: ${outcome.skippedIds.size} • Failed: ${outcome.failedIds.size}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = semantic.onSuccessContainer,
                                        modifier = Modifier.padding(ClutterXSpacing.md)
                                    )
                                }
                            }
                        }
                        ClutterXPrimaryButton(
                            text = "Back to Home",
                            onClick = {
                                cleanupViewModel.clearOutcome()
                                onDone()
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                state.selectedItems.isEmpty() -> {
                    EmptyStateView(
                        title = "Nothing selected for cleanup",
                        message = "Select photos or videos from Duplicates, Screenshots, Blurry Candidates, Large Videos, or Old Media to review them here."
                    )
                }

                else -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Spacer(modifier = Modifier.height(ClutterXSpacing.sm))
                        Text(
                            text = "Potential space to recover: ${state.selectedFormattedSize}. Review every file below before confirming.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(ClutterXSpacing.md))

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(ClutterXSpacing.sm)
                        ) {
                            items(state.selectedItems, key = { it.id }) { item ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = MaterialTheme.shapes.medium,
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(ClutterXSpacing.md),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        MediaThumbnail(
                                            contentUri = item.contentUri,
                                            isVideo = item.isVideo,
                                            contentDescription = item.displayName,
                                            modifier = Modifier.size(48.dp)
                                        )
                                        Spacer(modifier = Modifier.width(ClutterXSpacing.md))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.displayName,
                                                style = MaterialTheme.typography.titleSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            val cats = if (item.categories.isEmpty()) "Selected media"
                                            else item.categories.joinToString { it.displayName }
                                            Text(
                                                text = "${item.formattedSize} • $cats",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        TextButton(onClick = { cleanupViewModel.toggleItem(item.id) }) {
                                            Text("Remove")
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(ClutterXSpacing.md))
                        ClutterXDestructiveButton(
                            text = "Delete ${state.selection.selectedCount} Selected (${state.selectedFormattedSize})",
                            onClick = { showConfirmDialog = true },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(ClutterXSpacing.lg))
                    }
                }
            }
        }
    }
}

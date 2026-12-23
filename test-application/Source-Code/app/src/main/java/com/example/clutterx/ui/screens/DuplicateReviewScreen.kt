package com.example.clutterx.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.clutterx.domain.model.DuplicateGroup
import com.example.clutterx.domain.model.MediaItem
import com.example.clutterx.ui.components.ClutterXPrimaryButton
import com.example.clutterx.ui.components.ClutterXScreenContainer
import com.example.clutterx.ui.components.ClutterXTopBar
import com.example.clutterx.ui.components.EmptyStateView
import com.example.clutterx.ui.components.MediaThumbnail
import com.example.clutterx.ui.theme.ClutterXSpacing
import com.example.clutterx.ui.theme.ClutterXThemeTokens
import com.example.clutterx.ui.viewmodel.CleanupViewModel
import java.text.DateFormat
import java.util.Date

@Composable
fun DuplicateReviewScreen(
    cleanupViewModel: CleanupViewModel,
    onReviewCleanup: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val state by cleanupViewModel.uiState.collectAsState()
    val context = LocalContext.current
    val semantic = ClutterXThemeTokens.semanticColors

    Scaffold(
        topBar = {
            ClutterXTopBar(
                title = "Duplicate Review",
                subtitle = if (state.duplicateGroups.isEmpty()) {
                    "Exact SHA-256 matches"
                } else {
                    "${state.duplicateGroups.size} group(s) found"
                },
                onNavigateBack = onNavigateBack
            )
        },
        bottomBar = {
            if (state.selection.selectedCount > 0) {
                Surface(tonalElevation = 4.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(ClutterXSpacing.lg),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${state.selection.selectedCount} selected",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${state.selectedFormattedSize} potential recovery",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        ClutterXPrimaryButton(
                            text = "Review Cleanup",
                            onClick = onReviewCleanup
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        ClutterXScreenContainer(modifier = Modifier.padding(innerPadding)) {
            if (state.duplicateGroups.isEmpty()) {
                EmptyStateView(
                    title = "No exact duplicates found",
                    message = "Run a scan from Home to check photos for exact SHA-256 matches. ClutterX never deletes duplicates automatically."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(ClutterXSpacing.md)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(ClutterXSpacing.sm))
                        Text(
                            text = "Each group keeps at least one copy unselected. \"Recommended keep\" is based on higher resolution and earlier date—you make the final choice.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!state.guardMessage.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(ClutterXSpacing.sm))
                            Surface(
                                color = semantic.warningContainer,
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Text(
                                    text = state.guardMessage!!,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = semantic.onWarningContainer,
                                    modifier = Modifier.padding(ClutterXSpacing.md)
                                )
                            }
                        }
                    }

                    items(state.duplicateGroups, key = { it.id }) { group ->
                        DuplicateGroupCard(
                            group = group,
                            keepId = state.groupKeepOverrides[group.id] ?: group.recommendedKeepId,
                            isSelected = { id -> state.selection.isSelected(id) },
                            onToggleItem = { id -> cleanupViewModel.toggleDuplicateItem(group, id) },
                            onChooseKeep = { id -> cleanupViewModel.setDuplicateKeepChoice(group, id) },
                            onPreviewItem = { item ->
                                runCatching {
                                    val intent = Intent(Intent.ACTION_VIEW).apply {
                                        setDataAndType(Uri.parse(item.contentUri), item.mimeType)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(intent)
                                }
                            }
                        )
                    }

                    item { Spacer(modifier = Modifier.height(ClutterXSpacing.xl)) }
                }
            }
        }
    }
}

@Composable
private fun DuplicateGroupCard(
    group: DuplicateGroup,
    keepId: Long?,
    isSelected: (Long) -> Boolean,
    onToggleItem: (Long) -> Unit,
    onChooseKeep: (Long) -> Unit,
    onPreviewItem: (MediaItem) -> Unit
) {
    val semantic = ClutterXThemeTokens.semanticColors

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${group.items.size} identical copies",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Up to ${group.formattedRecoverableSize}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            group.items.forEach { item ->
                val selected = isSelected(item.id)
                val isKeep = item.id == keepId
                val dateLabel = if (item.dateModifiedEpochSeconds > 0L) {
                    DateFormat.getDateInstance(DateFormat.MEDIUM)
                        .format(Date(item.dateModifiedEpochSeconds * 1000L))
                } else {
                    "Unknown date"
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleItem(item.id) }
                        .padding(vertical = ClutterXSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = selected,
                        onCheckedChange = { onToggleItem(item.id) }
                    )
                    MediaThumbnail(
                        contentUri = item.contentUri,
                        isVideo = item.isVideo,
                        contentDescription = item.displayName,
                        modifier = Modifier
                            .size(56.dp)
                            .clickable { onPreviewItem(item) }
                    )
                    Spacer(modifier = Modifier.width(ClutterXSpacing.md))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.displayName,
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = buildString {
                                append(item.formattedSize)
                                append(" • ")
                                append(dateLabel)
                                item.dimensionsLabel?.let { append(" • $it") }
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(ClutterXSpacing.xs),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isKeep) {
                                Surface(
                                    color = semantic.successContainer,
                                    shape = MaterialTheme.shapes.small
                                ) {
                                    Text(
                                        text = "Recommended keep",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = semantic.onSuccessContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            } else {
                                AssistChip(
                                    onClick = { onChooseKeep(item.id) },
                                    label = { Text("Keep this") }
                                )
                            }
                            TextButton(onClick = { onPreviewItem(item) }) {
                                Text("Preview")
                            }
                        }
                    }
                }
            }
        }
    }
}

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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.clutterx.domain.classification.ClassificationThresholds
import com.example.clutterx.domain.model.MediaItem
import com.example.clutterx.ui.components.ClutterXPrimaryButton
import com.example.clutterx.ui.components.ClutterXScreenContainer
import com.example.clutterx.ui.components.ClutterXTopBar
import com.example.clutterx.ui.components.EmptyStateView
import com.example.clutterx.ui.components.MediaThumbnail
import com.example.clutterx.ui.theme.ClutterXSpacing
import com.example.clutterx.ui.viewmodel.CleanupViewModel
import com.example.clutterx.util.FileSizeFormatter
import java.text.DateFormat
import java.util.Date

private enum class VideoSortOrder(val label: String) {
    LARGEST("Largest"),
    LONGEST("Duration"),
    OLDEST("Oldest")
}

@Composable
fun LargeVideosScreen(
    cleanupViewModel: CleanupViewModel,
    initialThresholdBytes: Long = ClassificationThresholds.DEFAULT_LARGE_VIDEO_MIN_BYTES,
    onReviewCleanup: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val state by cleanupViewModel.uiState.collectAsState()
    val context = LocalContext.current

    var thresholdBytes by rememberSaveable { mutableStateOf(initialThresholdBytes) }
    var sortOrder by rememberSaveable { mutableStateOf(VideoSortOrder.LARGEST) }

    val videos = remember(state.allScannedItems, thresholdBytes, sortOrder) {
        val filtered = state.allScannedItems.filter { it.isVideo && it.sizeBytes >= thresholdBytes }
        when (sortOrder) {
            VideoSortOrder.LARGEST -> filtered.sortedByDescending { it.sizeBytes }
            VideoSortOrder.LONGEST -> filtered.sortedByDescending { it.durationMillis ?: 0L }
            VideoSortOrder.OLDEST -> filtered.sortedBy { it.dateModifiedEpochSeconds }
        }
    }

    val totalBytes = remember(videos) { videos.sumOf { it.sizeBytes.coerceAtLeast(0L) } }

    Scaffold(
        topBar = {
            ClutterXTopBar(
                title = "Large Videos",
                subtitle = if (videos.isNotEmpty()) {
                    "${videos.size} video(s) • ${FileSizeFormatter.formatBytes(totalBytes)}"
                } else {
                    "Videos ≥ ${FileSizeFormatter.formatBytes(thresholdBytes)}"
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
            Column(modifier = Modifier.fillMaxSize()) {
                Spacer(modifier = Modifier.height(ClutterXSpacing.sm))

                Row(horizontalArrangement = Arrangement.spacedBy(ClutterXSpacing.xs)) {
                    listOf(
                        ClassificationThresholds.MB_100 to "100 MB+",
                        ClassificationThresholds.MB_250 to "250 MB+",
                        ClassificationThresholds.MB_500 to "500 MB+"
                    ).forEach { (bytes, label) ->
                        FilterChip(
                            selected = thresholdBytes == bytes,
                            onClick = { thresholdBytes = bytes },
                            label = { Text(label) }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(ClutterXSpacing.xs)) {
                    VideoSortOrder.entries.forEach { order ->
                        FilterChip(
                            selected = sortOrder == order,
                            onClick = { sortOrder = order },
                            label = { Text(order.label) }
                        )
                    }
                }

                if (videos.isEmpty()) {
                    EmptyStateView(
                        title = "No large videos found",
                        message = "No videos at or above ${FileSizeFormatter.formatBytes(thresholdBytes)} were found in the current scan."
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(ClutterXSpacing.sm)
                    ) {
                        items(videos, key = { it.id }) { video ->
                            LargeVideoRow(
                                item = video,
                                selected = state.selection.isSelected(video.id),
                                onToggle = { cleanupViewModel.toggleItem(video.id) },
                                onOpen = {
                                    runCatching {
                                        val intent = Intent(Intent.ACTION_VIEW).apply {
                                            setDataAndType(Uri.parse(video.contentUri), video.mimeType)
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
}

@Composable
private fun LargeVideoRow(
    item: MediaItem,
    selected: Boolean,
    onToggle: () -> Unit,
    onOpen: () -> Unit
) {
    val dateLabel = if (item.dateModifiedEpochSeconds > 0L) {
        DateFormat.getDateInstance(DateFormat.MEDIUM)
            .format(Date(item.dateModifiedEpochSeconds * 1000L))
    } else {
        "Unknown date"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
        )
    ) {
        Row(
            modifier = Modifier.padding(ClutterXSpacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = selected, onCheckedChange = { onToggle() })
            MediaThumbnail(
                contentUri = item.contentUri,
                isVideo = true,
                contentDescription = item.displayName,
                modifier = Modifier
                    .size(64.dp)
                    .clickable(onClick = onOpen)
            )
            Spacer(modifier = Modifier.width(ClutterXSpacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = buildString {
                        append(item.formattedSize)
                        item.formattedDuration?.let { append(" • $it") }
                        item.dimensionsLabel?.let { append(" • $it") }
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(onClick = onOpen) {
                Text("Open")
            }
        }
    }
}

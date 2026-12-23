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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import com.example.clutterx.domain.classification.MediaCategoryClassifier
import com.example.clutterx.domain.model.MediaCategory
import com.example.clutterx.domain.model.MediaItem
import com.example.clutterx.ui.components.ClutterXPrimaryButton
import com.example.clutterx.ui.components.ClutterXScreenContainer
import com.example.clutterx.ui.components.ClutterXTopBar
import com.example.clutterx.ui.components.EmptyStateView
import com.example.clutterx.ui.components.MediaThumbnail
import com.example.clutterx.ui.theme.ClutterXSpacing
import com.example.clutterx.ui.theme.ClutterXThemeTokens
import com.example.clutterx.ui.viewmodel.CleanupViewModel
import com.example.clutterx.util.FileSizeFormatter
import java.text.DateFormat
import java.util.Date

private enum class CategorySortOrder(val label: String) {
    LARGEST("Largest"),
    OLDEST("Oldest"),
    NEWEST("Newest")
}

@Composable
fun CategoryDetailsScreen(
    category: MediaCategory?,
    cleanupViewModel: CleanupViewModel,
    onReviewCleanup: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val state by cleanupViewModel.uiState.collectAsState()
    val context = LocalContext.current
    val semantic = ClutterXThemeTokens.semanticColors

    var sortOrder by rememberSaveable { mutableStateOf(CategorySortOrder.LARGEST) }
    var isGridMode by rememberSaveable { mutableStateOf(category == MediaCategory.SCREENSHOTS) }
    var oldAgeDaysFilter by rememberSaveable {
        mutableStateOf(ClassificationThresholds.DEFAULT_OLD_MEDIA_MIN_AGE_DAYS)
    }

    val categoryItems = remember(state.allScannedItems, category, sortOrder, oldAgeDaysFilter) {
        if (category == null) {
            emptyList()
        } else {
            val base = if (category == MediaCategory.OLD_MEDIA) {
                val nowSec = System.currentTimeMillis() / 1000L
                val threshold = ClassificationThresholds(oldMediaMinAgeDays = oldAgeDaysFilter)
                state.allScannedItems.filter {
                    MediaCategoryClassifier.isOldMedia(it, nowSec, threshold)
                }
            } else {
                state.allScannedItems.filter { it.hasCategory(category) }
            }

            when (sortOrder) {
                CategorySortOrder.LARGEST -> base.sortedByDescending { it.sizeBytes }
                CategorySortOrder.OLDEST -> base.sortedBy {
                    MediaCategoryClassifier.effectiveTimestampSeconds(it) ?: Long.MAX_VALUE
                }
                CategorySortOrder.NEWEST -> base.sortedByDescending {
                    MediaCategoryClassifier.effectiveTimestampSeconds(it) ?: 0L
                }
            }
        }
    }

    val categoryBytes = remember(categoryItems) { categoryItems.sumOf { it.sizeBytes.coerceAtLeast(0L) } }

    Scaffold(
        topBar = {
            ClutterXTopBar(
                title = category?.displayName ?: "Category Details",
                subtitle = if (categoryItems.isNotEmpty()) {
                    "${categoryItems.size} item(s) • ${FileSizeFormatter.formatBytes(categoryBytes)}"
                } else {
                    "No items in category"
                },
                onNavigateBack = onNavigateBack,
                actions = {
                    if (category == MediaCategory.SCREENSHOTS && categoryItems.isNotEmpty()) {
                        TextButton(onClick = { isGridMode = !isGridMode }) {
                            Text(if (isGridMode) "List" else "Grid")
                        }
                    }
                }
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
            if (category == null) {
                EmptyStateView(
                    title = "Category unavailable",
                    message = "The requested media category could not be resolved."
                )
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Category-specific guidance banner
                    val bannerText = when (category) {
                        MediaCategory.BLURRY_IMAGES ->
                            "Possible blurry photos: flagged by on-device sharpness heuristic. Review each photo before selecting it."
                        MediaCategory.OLD_MEDIA ->
                            "Important: Older photos and videos may still be meaningful memories. Filtered using date modified; items without valid dates are excluded."
                        MediaCategory.SCREENSHOTS ->
                            "Detected from screenshot folders and image metadata. Nothing is selected until you choose it."
                        else -> category.description
                    }

                    Spacer(modifier = Modifier.height(ClutterXSpacing.sm))
                    Surface(
                        color = if (category == MediaCategory.OLD_MEDIA) {
                            semantic.warningContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = bannerText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (category == MediaCategory.OLD_MEDIA) {
                                semantic.onWarningContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.padding(ClutterXSpacing.md)
                        )
                    }

                    if (category == MediaCategory.OLD_MEDIA) {
                        Spacer(modifier = Modifier.height(ClutterXSpacing.sm))
                        Row(horizontalArrangement = Arrangement.spacedBy(ClutterXSpacing.sm)) {
                            listOf(
                                ClassificationThresholds.DAYS_6_MONTHS to "6 months+",
                                ClassificationThresholds.DAYS_1_YEAR to "1 year+",
                                ClassificationThresholds.DAYS_2_YEARS to "2 years+"
                            ).forEach { (days, label) ->
                                FilterChip(
                                    selected = oldAgeDaysFilter == days,
                                    onClick = { oldAgeDaysFilter = days },
                                    label = { Text(label) }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(ClutterXSpacing.sm))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(ClutterXSpacing.xs)) {
                            CategorySortOrder.entries.forEach { order ->
                                FilterChip(
                                    selected = sortOrder == order,
                                    onClick = { sortOrder = order },
                                    label = { Text(order.label) }
                                )
                            }
                        }
                        if (categoryItems.isNotEmpty()) {
                            val allSelected = categoryItems.all { state.selection.isSelected(it.id) }
                            TextButton(
                                onClick = {
                                    val ids = categoryItems.map { it.id }
                                    if (allSelected) {
                                        cleanupViewModel.deselectVisibleGroup(ids)
                                    } else {
                                        cleanupViewModel.selectVisibleGroup(ids)
                                    }
                                }
                            ) {
                                Text(if (allSelected) "Deselect all" else "Select visible")
                            }
                        }
                    }

                    if (categoryItems.isEmpty()) {
                        EmptyStateView(
                            title = when (category) {
                                MediaCategory.BLURRY_IMAGES -> "No likely blurry images found"
                                MediaCategory.SCREENSHOTS -> "No screenshots found"
                                MediaCategory.OLD_MEDIA -> "No older media found for this filter"
                                else -> "No items found"
                            },
                            message = "Scan your device from Home or adjust your filter criteria."
                        )
                    } else if (isGridMode) {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 148.dp),
                            verticalArrangement = Arrangement.spacedBy(ClutterXSpacing.sm),
                            horizontalArrangement = Arrangement.spacedBy(ClutterXSpacing.sm),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(categoryItems, key = { it.id }) { item ->
                                val selected = state.selection.isSelected(item.id)
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { cleanupViewModel.toggleItem(item.id) },
                                    shape = MaterialTheme.shapes.medium,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                    )
                                ) {
                                    Column(modifier = Modifier.padding(ClutterXSpacing.sm)) {
                                        MediaThumbnail(
                                            contentUri = item.contentUri,
                                            isVideo = item.isVideo,
                                            contentDescription = item.displayName,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(110.dp)
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Checkbox(
                                                checked = selected,
                                                onCheckedChange = { cleanupViewModel.toggleItem(item.id) }
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = item.formattedSize,
                                                    style = MaterialTheme.typography.labelLarge
                                                )
                                                Text(
                                                    text = item.displayName,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(ClutterXSpacing.sm)
                        ) {
                            items(categoryItems, key = { it.id }) { item ->
                                CategoryMediaRow(
                                    item = item,
                                    selected = state.selection.isSelected(item.id),
                                    onToggle = { cleanupViewModel.toggleItem(item.id) },
                                    onPreview = {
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
    }
}

@Composable
private fun CategoryMediaRow(
    item: MediaItem,
    selected: Boolean,
    onToggle: () -> Unit,
    onPreview: () -> Unit
) {
    val dateLabel = MediaCategoryClassifier.effectiveTimestampSeconds(item)?.let { sec ->
        DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(sec * 1000L))
    } ?: "Unknown date"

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
                isVideo = item.isVideo,
                contentDescription = item.displayName,
                modifier = Modifier
                    .size(56.dp)
                    .clickable(onClick = onPreview)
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
                        append(" • ")
                        append(dateLabel)
                        item.dimensionsLabel?.let { append(" • $it") }
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            TextButton(onClick = onPreview) {
                Text("Open")
            }
        }
    }
}

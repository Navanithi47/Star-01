package com.example.clutterx.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.clutterx.domain.classification.ClassificationThresholds
import com.example.clutterx.domain.model.ThemePreference
import com.example.clutterx.ui.components.CategoryTile
import com.example.clutterx.ui.components.ClutterXScreenContainer
import com.example.clutterx.ui.components.ClutterXSecondaryButton
import com.example.clutterx.ui.components.ClutterXTopBar
import com.example.clutterx.ui.theme.ClutterXSpacing
import com.example.clutterx.ui.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    settingsViewModel: SettingsViewModel,
    onOpenAboutPrivacy: () -> Unit,
    onOpenOnboarding: () -> Unit,
    onNavigateBack: (() -> Unit)? = null
) {
    val state by settingsViewModel.uiState.collectAsState()
    val context = LocalContext.current

    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { treeUri ->
        if (treeUri != null) {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or
                Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            runCatching {
                context.contentResolver.takePersistableUriPermission(treeUri, flags)
            }
            settingsViewModel.addSafFolderUri(treeUri.toString())
        }
    }

    Scaffold(
        topBar = {
            ClutterXTopBar(
                title = "Settings",
                subtitle = "Preferences, folders & privacy",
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
                SettingsSectionCard(title = "Appearance") {
                    Row(horizontalArrangement = Arrangement.spacedBy(ClutterXSpacing.xs)) {
                        ThemePreference.entries.forEach { pref ->
                            FilterChip(
                                selected = state.themePreference == pref,
                                onClick = { settingsViewModel.setThemePreference(pref) },
                                label = { Text(pref.label) }
                            )
                        }
                    }
                }

                SettingsSectionCard(title = "Large video threshold") {
                    Row(horizontalArrangement = Arrangement.spacedBy(ClutterXSpacing.xs)) {
                        listOf(
                            ClassificationThresholds.MB_100 to "100 MB",
                            ClassificationThresholds.MB_250 to "250 MB",
                            ClassificationThresholds.MB_500 to "500 MB"
                        ).forEach { (bytes, label) ->
                            FilterChip(
                                selected = state.thresholds.largeVideoMinBytes == bytes,
                                onClick = { settingsViewModel.setLargeVideoMinBytes(bytes) },
                                label = { Text(label) }
                            )
                        }
                    }
                }

                SettingsSectionCard(title = "Old media age filter") {
                    Row(horizontalArrangement = Arrangement.spacedBy(ClutterXSpacing.xs)) {
                        listOf(
                            ClassificationThresholds.DAYS_6_MONTHS to "6 months",
                            ClassificationThresholds.DAYS_1_YEAR to "1 year",
                            ClassificationThresholds.DAYS_2_YEARS to "2 years"
                        ).forEach { (days, label) ->
                            FilterChip(
                                selected = state.thresholds.oldMediaMinAgeDays == days,
                                onClick = { settingsViewModel.setOldMediaMinAgeDays(days) },
                                label = { Text(label) }
                            )
                        }
                    }
                }

                SettingsSectionCard(title = "Optional selected folders (SAF)") {
                    Text(
                        text = "Android restricts access to other apps' private folders. You can optionally grant access to a specific folder via Android's folder picker and remove it anytime.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(ClutterXSpacing.sm))
                    ClutterXSecondaryButton(
                        text = "Add folder via Storage Access Framework",
                        onClick = { folderPickerLauncher.launch(null) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    state.safFolderUris.forEach { uriString ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = ClutterXSpacing.xs),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = Uri.parse(uriString).lastPathSegment ?: uriString,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = {
                                    runCatching {
                                        context.contentResolver.releasePersistableUriPermission(
                                            Uri.parse(uriString),
                                            Intent.FLAG_GRANT_READ_URI_PERMISSION or
                                                Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                                        )
                                    }
                                    settingsViewModel.removeSafFolderUri(uriString)
                                }
                            ) {
                                Text("Remove")
                            }
                        }
                    }
                }

                CategoryTile(
                    title = "About & Privacy",
                    subtitle = "On-device analysis, no uploads, no analytics or ads",
                    sizeLabel = "0.1.0",
                    onClick = onOpenAboutPrivacy
                )

                CategoryTile(
                    title = "Media Permissions",
                    subtitle = "Review granted, limited, or denied photo/video permissions",
                    sizeLabel = "Manage",
                    onClick = onOpenOnboarding
                )
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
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
            content()
        }
    }
}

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
import androidx.compose.ui.unit.dp
import com.example.clutterx.permissions.MediaAccessState
import com.example.clutterx.permissions.MediaPermissionResolver
import com.example.clutterx.permissions.rememberMediaPermissionController
import com.example.clutterx.ui.components.ClutterXPrimaryButton
import com.example.clutterx.ui.components.ClutterXScreenContainer
import com.example.clutterx.ui.components.ClutterXSecondaryButton
import com.example.clutterx.ui.components.ClutterXStateShell
import com.example.clutterx.ui.components.ClutterXTopBar
import com.example.clutterx.ui.components.PermissionExplanationCard
import com.example.clutterx.ui.components.ScreenContentState
import com.example.clutterx.ui.theme.ClutterXSpacing

@Composable
fun OnboardingScreen(
    onContinue: () -> Unit,
    onOpenPrivacy: (() -> Unit)? = null,
    onNavigateBack: (() -> Unit)? = null,
    state: ScreenContentState = ScreenContentState.Ready
) {
    val permissionController = rememberMediaPermissionController()
    val accessState = permissionController.accessState
    val grantedSummary = MediaPermissionResolver.grantedSummary(permissionController.snapshot)

    Scaffold(
        topBar = {
            ClutterXTopBar(
                title = "Welcome to ClutterX",
                subtitle = "Privacy-first media access",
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
                    OnboardingHeaderCard()

                    when (accessState) {
                        MediaAccessState.NOT_REQUESTED -> {
                            PermissionExplanationCard(
                                title = "Allow access to photos and videos",
                                description = "ClutterX needs access to your photos and videos to find duplicates, blurry shots, screenshots, large videos, and older media for your review.",
                                privacyNote = "No contacts, location, microphone, or all-files access is requested. All checks stay on your device.",
                                primaryActionLabel = "Allow access",
                                onPrimaryAction = permissionController.requestPermissions,
                                secondaryActionLabel = "Not now",
                                onSecondaryAction = onContinue
                            )
                        }

                        MediaAccessState.GRANTED -> {
                            PermissionExplanationCard(
                                title = "Media access granted",
                                description = "$grantedSummary. You are ready to review storage once scanning runs.",
                                statusBadge = "Full Access",
                                primaryActionLabel = "Continue to Home",
                                onPrimaryAction = onContinue
                            )
                        }

                        MediaAccessState.LIMITED -> {
                            PermissionExplanationCard(
                                title = "Limited media access",
                                description = "$grantedSummary. ClutterX can only inspect the media you allowed, so duplicates or large files outside your selection will not appear.",
                                statusBadge = "Limited Access",
                                privacyNote = "You can add more photos/videos anytime or switch to full access in system settings.",
                                primaryActionLabel = "Manage access",
                                onPrimaryAction = permissionController.requestPermissions,
                                secondaryActionLabel = "Open settings",
                                onSecondaryAction = permissionController.openAppSettings
                            )
                            ClutterXPrimaryButton(
                                text = "Continue with limited access",
                                onClick = onContinue,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        MediaAccessState.DENIED -> {
                            PermissionExplanationCard(
                                title = "Permission needed to scan media",
                                description = "Without photo and video access, ClutterX cannot detect duplicates, screenshots, or large videos on your device.",
                                statusBadge = "Access Denied",
                                primaryActionLabel = "Try again",
                                onPrimaryAction = permissionController.requestPermissions,
                                secondaryActionLabel = "Continue for now",
                                onSecondaryAction = onContinue
                            )
                        }

                        MediaAccessState.PERMANENTLY_DENIED -> {
                            PermissionExplanationCard(
                                title = "Enable access in System Settings",
                                description = "Media permission was denied permanently. Open Android app settings and allow Photos and videos so ClutterX can inspect your media library.",
                                statusBadge = "Action Needed",
                                primaryActionLabel = "Open settings",
                                onPrimaryAction = permissionController.openAppSettings,
                                secondaryActionLabel = "Continue for now",
                                onSecondaryAction = onContinue
                            )
                        }
                    }

                    if (accessState == MediaAccessState.NOT_REQUESTED && onOpenPrivacy != null) {
                        ClutterXSecondaryButton(
                            text = "How ClutterX protects privacy",
                            onClick = onOpenPrivacy,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingHeaderCard() {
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
                text = "Why ClutterX asks for media access",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "ClutterX reads only photos and videos visible through Android's MediaStore. It never uploads files, never inspects private app folders, and always requires your confirmation before deleting anything.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

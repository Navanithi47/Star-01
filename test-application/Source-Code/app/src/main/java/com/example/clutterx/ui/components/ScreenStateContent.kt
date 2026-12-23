package com.example.clutterx.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/**
 * Standard UI state contract ensuring every screen clearly handles loading, empty, error,
 * and populated content states without hiding errors or fabricating data.
 */
sealed interface ScreenContentState {
    data class Loading(
        val message: String,
        val detail: String? = null,
        val progress: Float? = null,
        val onCancel: (() -> Unit)? = null
    ) : ScreenContentState

    data class Empty(
        val title: String,
        val message: String,
        val primaryActionLabel: String? = null,
        val onPrimaryAction: (() -> Unit)? = null,
        val secondaryActionLabel: String? = null,
        val onSecondaryAction: (() -> Unit)? = null
    ) : ScreenContentState

    data class Error(
        val title: String,
        val message: String,
        val retryLabel: String = "Try again",
        val onRetry: (() -> Unit)? = null
    ) : ScreenContentState

    data object Ready : ScreenContentState
}

@Composable
fun ClutterXStateShell(
    state: ScreenContentState,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    when (state) {
        is ScreenContentState.Loading -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                LoadingStateView(
                    message = state.message,
                    detail = state.detail,
                    progress = state.progress,
                    cancelLabel = if (state.onCancel != null) "Cancel" else null,
                    onCancel = state.onCancel
                )
            }
        }

        is ScreenContentState.Empty -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                EmptyStateView(
                    title = state.title,
                    message = state.message,
                    primaryActionLabel = state.primaryActionLabel,
                    onPrimaryAction = state.onPrimaryAction,
                    secondaryActionLabel = state.secondaryActionLabel,
                    onSecondaryAction = state.onSecondaryAction
                )
            }
        }

        is ScreenContentState.Error -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                EmptyStateView(
                    title = state.title,
                    message = state.message,
                    icon = Icons.Filled.Warning,
                    primaryActionLabel = if (state.onRetry != null) state.retryLabel else null,
                    onPrimaryAction = state.onRetry
                )
            }
        }

        ScreenContentState.Ready -> content()
    }
}

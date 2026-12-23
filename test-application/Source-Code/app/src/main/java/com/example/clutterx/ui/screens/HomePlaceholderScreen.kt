package com.example.clutterx.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.clutterx.R
import com.example.clutterx.ui.components.ClutterXScreenContainer
import com.example.clutterx.ui.components.EmptyStateView
import com.example.clutterx.ui.theme.ClutterXTheme

/**
 * Initial root placeholder screen using the ClutterX design system.
 * Displays no fabricated storage or scan data.
 */
@Composable
fun HomePlaceholderScreen(modifier: Modifier = Modifier) {
    ClutterXScreenContainer(modifier = modifier) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            EmptyStateView(
                title = stringResource(R.string.app_name),
                message = "${stringResource(R.string.app_tagline)}\n\n${stringResource(R.string.home_placeholder_message)}"
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomePlaceholderScreenPreview() {
    ClutterXTheme {
        Surface {
            HomePlaceholderScreen()
        }
    }
}

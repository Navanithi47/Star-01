package com.example.clutterx.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.clutterx.ui.theme.ClutterXSpacing

/**
 * Responsive screen wrapper that adapts horizontal padding for compact vs. wider Android screens
 * and constrains readable content width on tablets and foldables.
 */
@Composable
fun ClutterXScreenContainer(
    modifier: Modifier = Modifier,
    maxContentWidthDp: Int = 680,
    content: @Composable (isExpandedWidth: Boolean) -> Unit
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isExpanded = maxWidth >= 600.dp
        val horizontalPadding = if (isExpanded) {
            ClutterXSpacing.expandedHorizontalPadding
        } else {
            ClutterXSpacing.compactHorizontalPadding
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = maxContentWidthDp.dp)
                .padding(horizontal = horizontalPadding)
        ) {
            content(isExpanded)
        }
    }
}

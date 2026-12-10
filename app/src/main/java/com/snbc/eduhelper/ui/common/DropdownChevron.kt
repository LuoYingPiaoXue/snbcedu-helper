package com.snbc.eduhelper.ui.common

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.ChevronForward
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter

/**
 * A chevron that points down, for the controls that open a list to pick from.
 *
 * Miuix ships no downward chevron, so its forward one is turned on its side.
 */
@Composable
fun DropdownChevron(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Icon(
        painter = rememberSymbolPainter(MiuixIcons.Symbol.ChevronForward),
        contentDescription = null,
        modifier = modifier
            .size(16.dp)
            .graphicsLayer { rotationZ = 90f },
        tint = tint
    )
}

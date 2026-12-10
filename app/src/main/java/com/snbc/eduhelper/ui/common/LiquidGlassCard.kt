package com.snbc.eduhelper.ui.common

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.glass.glassPress

/**
 * Content card on glass: the blurred backdrop under Miuix's popup material, with a rim stroke
 * and a shadow. Its tint keeps text legible over complex wallpapers.
 *
 * @param shape Silhouette of the card; [AppTokens.CardShape] unless it sits inside another card.
 * @param blurRadius Backdrop blur radius.
 * @param elevation Nominal elevation that picks a Miuix shadow preset; no shadow at or below zero.
 * @param onClick Makes the card pressable when non-null.
 * @param onLongClick Also calls this when the card is held down.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = AppTokens.CardShape,
    blurRadius: Dp = GlassSurfaces.CardBlurRadius,
    elevation: Dp = 4.dp,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressable = onClick != null || onLongClick != null
    Box(
        modifier = modifier
            .then(
                if (pressable) {
                    Modifier.glassPress(interactionSource)
                } else {
                    Modifier
                }
            )
            .liquidGlassCard(
                shape = shape,
                blurRadius = blurRadius,
                shadow = GlassSurfaces.shadow(elevation),
            )
            .then(
                when {
                    onLongClick != null -> Modifier.combinedClickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick ?: {},
                        onLongClick = onLongClick,
                    )

                    onClick != null -> Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick,
                    )

                    else -> Modifier
                }
            ),
        content = content
    )
}

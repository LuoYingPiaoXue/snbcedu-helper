package com.snbc.eduhelper.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import top.yukonga.miuix.kmp.theme.MiuixTheme

val LocalLiquidBackdrop = compositionLocalOf<LayerBackdrop?> { null }

@Composable
fun Modifier.liquidGlass(
    shape: Shape = RoundedCornerShape(16.dp),
    tint: Color = Color.Unspecified,
    tintAlpha: Float = 0.65f,
    blurRadius: Dp = 12.dp,
    borderWidth: Dp = 1.dp,
    borderColor: Color = Color.White.copy(alpha = 0.25f),
    hasLensRefraction: Boolean = false
): Modifier {
    val backdrop = LocalLiquidBackdrop.current
    val effectiveTint = if (tint != Color.Unspecified) {
        if (tint.alpha < 1.0f) tint else tint.copy(alpha = tintAlpha)
    } else {
        MiuixTheme.colorScheme.surface.copy(alpha = tintAlpha)
    }

    val baseModifier = this.clip(shape)

    return if (backdrop != null) {
        baseModifier
            .drawBackdrop(
                backdrop = backdrop,
                shape = { shape },
                effects = {
                    vibrancy()
                    blur(blurRadius.toPx())
                    if (hasLensRefraction) {
                        lens(refractionHeight = 8.dp.toPx(), refractionAmount = 16.dp.toPx())
                    }
                }
            )
            .background(effectiveTint)
            .border(
                width = borderWidth,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        borderColor.copy(alpha = borderColor.alpha.coerceAtLeast(0.35f)),
                        borderColor.copy(alpha = (borderColor.alpha * 0.4f).coerceAtLeast(0.1f))
                    )
                ),
                shape = shape
            )
    } else {
        baseModifier
            .background(effectiveTint)
            .border(
                width = borderWidth,
                color = borderColor,
                shape = shape
            )
    }
}

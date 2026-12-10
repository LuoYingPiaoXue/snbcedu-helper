package com.snbc.eduhelper.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snbc.eduhelper.ui.theme.AppThemeState
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.glassPress
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Glass pill with a short label, for status badges and chips.
 *
 * @param isHighlight Tints the glass with the primary colour; otherwise the glass stays clear.
 * @param tint Overrides the highlight tint with a colour of the caller's choosing.
 * @param fontSize Size of [text] and of [trailingText]; Miuix's footnote size by default.
 * @param elevation Nominal elevation that picks a Miuix shadow preset; no shadow at or below zero.
 * @param onClick Makes the pill pressable when non-null.
 */
@Composable
fun LiquidGlassCapsule(
    text: String,
    modifier: Modifier = Modifier,
    isHighlight: Boolean = true,
    tint: Color = Color.Unspecified,
    leadingDot: Boolean = false,
    leadingDotColor: Color? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    trailingText: String? = null,
    fontSize: TextUnit = 12.sp,
    shape: Shape = CircleShape,
    elevation: Dp = 0.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
    onClick: (() -> Unit)? = null
) {
    val isDark = AppThemeState.isDarkTheme()
    val primary = MiuixTheme.colorScheme.primary
    val interactionSource = remember { MutableInteractionSource() }

    // A tint meant for a light surface loses its legibility on a dark card, so it is brought
    // towards the foreground there.
    val accentText = if (MiuixTheme.isDynamicColor) primary else MiuixTheme.colorScheme.onTertiaryContainer
    val textColor = when {
        tint != Color.Unspecified -> if (isDark) lerp(tint, Color.White, 0.40f) else tint
        isHighlight -> accentText
        else -> MiuixTheme.colorScheme.onSurfaceVariantSummary
    }

    val glassTint = when {
        tint != Color.Unspecified -> tint.copy(alpha = if (isDark) 0.30f else 0.16f)
        isHighlight -> primary.copy(alpha = if (isDark) 0.30f else 0.14f)
        else -> if (isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.05f)
    }

    Box(
        modifier = modifier
            .then(
                if (onClick != null) {
                    Modifier.glassPress(interactionSource)
                } else {
                    Modifier
                }
            )
            .liquidGlassControl(
                shape = shape,
                tint = glassTint,
                shadow = GlassSurfaces.shadow(elevation),
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            )
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (leadingDot) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(leadingDotColor ?: textColor, CircleShape)
                )
            }
            leadingIcon?.invoke()
            Text(
                text = text,
                fontSize = fontSize,
                fontWeight = FontWeight.Medium,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!trailingText.isNullOrBlank()) {
                Text(
                    text = trailingText,
                    fontSize = fontSize,
                    fontWeight = FontWeight.Normal,
                    color = textColor.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            trailingIcon?.invoke()
        }
    }
}

package com.snbc.eduhelper.ui.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.ui.theme.AppThemeState
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.glassPress
import top.yukonga.miuix.kmp.theme.MiuixTheme

enum class LiquidGlassButtonStyle {
    Primary,
    Secondary,
    Neutral,
    Destructive
}

/** Glass tint of a button style. */
private fun LiquidGlassButtonStyle.tintColor(
    isDark: Boolean,
    primary: Color,
    error: Color,
): Color = when (this) {
    LiquidGlassButtonStyle.Primary -> primary.copy(alpha = if (isDark) 0.30f else 0.14f)
    LiquidGlassButtonStyle.Secondary, LiquidGlassButtonStyle.Neutral ->
        if (isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.05f)
    LiquidGlassButtonStyle.Destructive -> error.copy(alpha = if (isDark) 0.30f else 0.14f)
}

/** Text colour of a button style. */
private fun LiquidGlassButtonStyle.textColor(
    isDark: Boolean,
    error: Color,
    onErrorContainer: Color,
    onSurface: Color,
    onTertiaryContainer: Color,
): Color = when (this) {
    LiquidGlassButtonStyle.Primary -> onTertiaryContainer
    // The error red itself is too dark to read on a dark card.
    LiquidGlassButtonStyle.Destructive -> if (isDark) onErrorContainer else error
    LiquidGlassButtonStyle.Secondary, LiquidGlassButtonStyle.Neutral ->
        onSurface.copy(alpha = if (isDark) 0.92f else 0.85f)
}

/**
 * Tinted glass pill that scales down while pressed.
 *
 * @param style Picks the glass tint: primary and destructive are tinted by their colour,
 *   secondary and neutral sit on clear glass.
 * @param shape Silhouette of the pill; a full capsule unless it sits inside a card.
 */
@Composable
fun LiquidGlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: LiquidGlassButtonStyle = LiquidGlassButtonStyle.Primary,
    shape: Shape = CircleShape,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 7.dp),
    content: @Composable RowScope.() -> Unit
) {
    val isDark = AppThemeState.isDarkTheme()
    val colors = MiuixTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .glassPress(interactionSource, enabled = enabled)
            .liquidGlassControl(
                shape = shape,
                tint = style.tintColor(isDark, colors.primary, colors.error),
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            content = content
        )
    }
}

/** [LiquidGlassButton] with a text label and optional leading and trailing icons. */
@Composable
fun LiquidGlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: LiquidGlassButtonStyle = LiquidGlassButtonStyle.Primary,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    shape: Shape = CircleShape,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 7.dp)
) {
    val isDark = AppThemeState.isDarkTheme()
    val colors = MiuixTheme.colorScheme
    val accentText = if (MiuixTheme.isDynamicColor) colors.primary else colors.onTertiaryContainer
    val textColor = style.textColor(
        isDark = isDark,
        error = colors.error,
        onErrorContainer = colors.onErrorContainer,
        onSurface = colors.onSurface,
        onTertiaryContainer = accentText,
    )

    LiquidGlassButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        style = style,
        shape = shape,
        contentPadding = contentPadding
    ) {
        leadingIcon?.let {
            it()
            Spacer(modifier = Modifier.width(4.dp))
        }
        Text(
            text = text,
            fontSize = MiuixTheme.textStyles.body2.fontSize,
            fontWeight = FontWeight.Medium,
            color = if (enabled) textColor else textColor.copy(alpha = 0.4f)
        )
        trailingIcon?.let {
            Spacer(modifier = Modifier.width(4.dp))
            it()
        }
    }
}

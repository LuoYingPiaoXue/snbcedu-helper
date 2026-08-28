package com.snbc.eduhelper.ui.common

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snbc.eduhelper.ui.theme.AppThemeState
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

enum class LiquidGlassButtonStyle {
    Primary,
    Secondary,
    Neutral,
    Destructive
}

/**
 * Large LiquidGlass Container with Composite Tint Mask.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    maskColor: Color = Color.Unspecified,
    maskAlpha: Float? = null,
    blurRadius: Dp = 20.dp,
    borderWidth: Dp = 1.dp,
    borderColor: Color? = null,
    hasLensRefraction: Boolean = true,
    elevation: Dp = 8.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = AppThemeState.isDarkTheme()
    val resolvedMaskAlpha = maskAlpha ?: if (isDark) 0.58f else 0.68f
    val resolvedMaskColor = if (maskColor != Color.Unspecified) {
        if (maskColor.alpha < 1.0f) maskColor else maskColor.copy(alpha = resolvedMaskAlpha)
    } else {
        if (isDark) Color(0xFF14171E).copy(alpha = resolvedMaskAlpha) else Color.White.copy(alpha = resolvedMaskAlpha)
    }

    val resolvedBorderColor = borderColor ?: if (isDark) {
        Color.White.copy(alpha = 0.18f)
    } else {
        Color.White.copy(alpha = 0.55f)
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.98f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "LiquidGlassCardScale"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = elevation,
                shape = shape,
                spotColor = Color.Black.copy(alpha = if (isDark) 0.35f else 0.08f),
                ambientColor = Color.Black.copy(alpha = if (isDark) 0.20f else 0.04f)
            )
            .liquidGlass(
                shape = shape,
                tint = resolvedMaskColor,
                blurRadius = blurRadius,
                borderWidth = borderWidth,
                borderColor = resolvedBorderColor,
                hasLensRefraction = hasLensRefraction
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    )
                } else Modifier
            ),
        content = content
    )
}

/**
 * Interactive LiquidGlass Button with Spring Bouncy Feedback and Tint Highlight.
 */
@Composable
fun LiquidGlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: LiquidGlassButtonStyle = LiquidGlassButtonStyle.Primary,
    shape: Shape = RoundedCornerShape(12.dp),
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 7.dp),
    content: @Composable RowScope.() -> Unit
) {
    val isDark = AppThemeState.isDarkTheme()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.93f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "LiquidGlassButtonScale"
    )

    val (bgTint, borderTint) = when (style) {
        LiquidGlassButtonStyle.Primary -> {
            val bg = if (isDark) Color(0xFF1976D2).copy(alpha = 0.35f) else MiuixTheme.colorScheme.primary.copy(alpha = 0.14f)
            val border = if (isDark) Color(0xFF64B5F6).copy(alpha = 0.50f) else MiuixTheme.colorScheme.primary.copy(alpha = 0.35f)
            bg to border
        }
        LiquidGlassButtonStyle.Secondary, LiquidGlassButtonStyle.Neutral -> {
            val bg = if (isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.05f)
            val border = if (isDark) Color.White.copy(alpha = 0.20f) else Color.Black.copy(alpha = 0.12f)
            bg to border
        }
        LiquidGlassButtonStyle.Destructive -> {
            val bg = if (isDark) Color(0xFFD32F2F).copy(alpha = 0.24f) else Color(0xFFE53935).copy(alpha = 0.12f)
            val border = if (isDark) Color(0xFFEF5350).copy(alpha = 0.50f) else Color(0xFFE53935).copy(alpha = 0.35f)
            bg to border
        }
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .liquidGlass(
                shape = shape,
                tint = bgTint,
                blurRadius = 12.dp,
                borderWidth = 1.dp,
                borderColor = borderTint,
                hasLensRefraction = false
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

/**
 * Text-based convenience overload for LiquidGlassButton with high contrast typography.
 */
@Composable
fun LiquidGlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: LiquidGlassButtonStyle = LiquidGlassButtonStyle.Primary,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    shape: Shape = RoundedCornerShape(12.dp),
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
) {
    val isDark = AppThemeState.isDarkTheme()
    val textColor = when (style) {
        LiquidGlassButtonStyle.Primary -> {
            if (isDark) Color(0xFF90CAF9) else MiuixTheme.colorScheme.primary
        }
        LiquidGlassButtonStyle.Destructive -> {
            if (isDark) Color(0xFFFF8A80) else Color(0xFFD32F2F)
        }
        LiquidGlassButtonStyle.Secondary, LiquidGlassButtonStyle.Neutral -> {
            if (isDark) Color.White.copy(alpha = 0.95f) else MiuixTheme.colorScheme.onSurface.copy(alpha = 0.85f)
        }
    }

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
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (enabled) textColor else textColor.copy(alpha = 0.4f)
        )
        trailingIcon?.let {
            Spacer(modifier = Modifier.width(4.dp))
            it()
        }
    }
}

/**
 * Micro Circular/Rounded Glass Icon Button.
 */
@Composable
fun LiquidGlassIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: Dp = 32.dp,
    shape: Shape = CircleShape,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = AppThemeState.isDarkTheme()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.88f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "LiquidGlassIconBtnScale"
    )

    val bgTint = if (isDark) Color.White.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.50f)
    val borderTint = if (isDark) Color.White.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.45f)

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .liquidGlass(
                shape = shape,
                tint = bgTint,
                blurRadius = 10.dp,
                borderWidth = 1.dp,
                borderColor = borderTint,
                hasLensRefraction = false
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center,
        content = content
    )
}

/**
 * LiquidGlass Status / Week Capsule Pill with support for leading/trailing icons, dots, and clicks.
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
    shape: Shape = CircleShape,
    elevation: Dp = 0.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 9.dp, vertical = 4.dp),
    onClick: (() -> Unit)? = null
) {
    val isDark = AppThemeState.isDarkTheme()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.94f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "LiquidGlassCapsuleScale"
    )

    val textColor = if (tint != Color.Unspecified) {
        if (isDark && tint == MiuixTheme.colorScheme.primary) Color(0xFF90CAF9) else tint
    } else if (isHighlight) {
        if (isDark) Color(0xFF90CAF9) else MiuixTheme.colorScheme.primary
    } else {
        if (isDark) Color(0xFFE2E8F0) else Color(0xFF475569)
    }

    val bgTint = if (tint != Color.Unspecified) {
        if (isDark) tint.copy(alpha = 0.28f) else tint.copy(alpha = 0.14f)
    } else if (isHighlight) {
        if (isDark) Color(0xFF1976D2).copy(alpha = 0.35f) else MiuixTheme.colorScheme.primary.copy(alpha = 0.14f)
    } else {
        if (isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.05f)
    }

    val borderTint = if (tint != Color.Unspecified) {
        if (isDark) tint.copy(alpha = 0.50f) else tint.copy(alpha = 0.35f)
    } else if (isHighlight) {
        if (isDark) Color(0xFF64B5F6).copy(alpha = 0.50f) else MiuixTheme.colorScheme.primary.copy(alpha = 0.35f)
    } else {
        if (isDark) Color.White.copy(alpha = 0.20f) else Color.Black.copy(alpha = 0.12f)
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (elevation > 0.dp) {
                    Modifier.shadow(
                        elevation = elevation,
                        shape = shape,
                        spotColor = Color.Black.copy(alpha = if (isDark) 0.25f else 0.06f),
                        ambientColor = Color.Black.copy(alpha = if (isDark) 0.15f else 0.03f)
                    )
                } else Modifier
            )
            .clip(shape)
            .liquidGlass(
                shape = shape,
                tint = bgTint,
                blurRadius = 10.dp,
                borderWidth = 0.8.dp,
                borderColor = borderTint,
                hasLensRefraction = false
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    )
                } else Modifier
            )
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (leadingDot) {
                val dotColor = leadingDotColor ?: textColor
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }
            leadingIcon?.invoke()
            Text(
                text = text,
                fontSize = 11.sp,
                fontWeight = if (isHighlight) FontWeight.Bold else FontWeight.SemiBold,
                color = textColor
            )
            if (!trailingText.isNullOrBlank()) {
                Text(
                    text = trailingText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    color = textColor.copy(alpha = 0.85f)
                )
            }
            trailingIcon?.invoke()
        }
    }
}

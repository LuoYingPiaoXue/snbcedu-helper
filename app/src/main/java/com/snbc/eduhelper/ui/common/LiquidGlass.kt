package com.snbc.eduhelper.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.ui.theme.AppThemeState
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.glassPanel
import top.yukonga.miuix.kmp.material.EdgeStroke
import top.yukonga.miuix.kmp.material.GlassColorBlendMode
import top.yukonga.miuix.kmp.material.GlassColorLayer
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassEdgeStrokes
import top.yukonga.miuix.kmp.material.GlassMaterial
import top.yukonga.miuix.kmp.material.GlassMaterials
import top.yukonga.miuix.kmp.material.GlassShadow
import top.yukonga.miuix.kmp.material.GlassShadows
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.squircle.squircleSurface
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** Layer beneath the page content that glass surfaces sample. */
val LocalLiquidBackdrop = compositionLocalOf<Backdrop?> { null }

/** Layer combining all pages, top bars, and bottom dock, sampled by root-hosted sheets and dialogs. */
val LocalOverlayBackdrop = compositionLocalOf<Backdrop?> { null }

/**
 * Whether the page is laid over a wallpaper of the user's choosing rather than the theme's flat
 * surface. Text that sits straight on the page, with no card under it, needs a firmer colour and
 * a shadow there to stay readable.
 */
val LocalOnWallpaper = compositionLocalOf { false }

/**
 * Card surface: the blurred backdrop under Miuix's popup material, with a rim stroke and a
 * [shadow]. The material is the one Miuix uses for surfaces that carry text, and it keeps that
 * text legible over complex wallpapers.
 *
 * @param blurRadius Backdrop blur radius.
 * @param shadow Shadow the card casts; `null` removes it.
 */
@Composable
fun Modifier.liquidGlassCard(
    shape: Shape,
    blurRadius: Dp = GlassSurfaces.CardBlurRadius,
    shadow: GlassShadow? = GlassShadows.Low,
): Modifier {
    if (!LocalOnWallpaper.current) {
        val fillColor = MiuixTheme.colorScheme.surfaceContainer
        val radius = shape.squircleRadiusOrNull()
        return if (radius != null) {
            squircleSurface(color = fillColor, cornerRadius = radius)
        } else {
            clip(shape).background(fillColor)
        }
    }
    val isDark = AppThemeState.isDarkTheme()
    return liquidGlass(
        backdrop = LocalLiquidBackdrop.current,
        shape = shape.toGlassShape(),
        isDark = isDark,
        material = GlassSurfaces.card(isDark, blurRadius),
        stroke = GlassSurfaces.stroke(isDark),
        shadow = shadow,
        fallbackColor = MiuixTheme.colorScheme.surfaceContainer,
    )
}

/**
 * Tinted control surface: Miuix's thin glass carrying [tint], for buttons, chips and accents.
 *
 * @param tint Colour laid over the blurred backdrop; its alpha sets how much of the glass it covers.
 * @param blurRadius Backdrop blur radius.
 * @param shadow Shadow the control casts; `null`, the default, removes it.
 */
@Composable
fun Modifier.liquidGlassControl(
    shape: Shape,
    tint: Color,
    blurRadius: Dp = GlassSurfaces.ControlBlurRadius,
    shadow: GlassShadow? = null,
): Modifier {
    if (!LocalOnWallpaper.current) {
        val radius = shape.squircleRadiusOrNull()
        return if (radius != null) {
            squircleSurface(color = tint, cornerRadius = radius)
        } else {
            clip(shape).background(tint)
        }
    }
    val isDark = AppThemeState.isDarkTheme()
    return liquidGlass(
        backdrop = LocalLiquidBackdrop.current,
        shape = shape.toGlassShape(),
        isDark = isDark,
        material = GlassSurfaces.control(isDark, tint, blurRadius),
        stroke = GlassSurfaces.stroke(isDark, small = true),
        shadow = shadow,
        fallbackColor = GlassSurfaces.controlFallback(isDark),
    )
}

/**
 * Glass surface over [backdrop]: Miuix blurs what it samples, lays [material] over it, then draws
 * the rim [stroke] and [shadow]. Without a usable backdrop the surface is a flat [fallbackColor].
 *
 * `shading` stays off, as it does in Miuix's own text-bearing components: the refraction shader
 * colours a surface from the ambient backdrop, which would not hold text contrast over a wallpaper.
 *
 * Content is clipped to the silhouette: the glass itself does not clip what it holds, so without
 * this a row's press highlight would show past the rounded corners of its card.
 */
private fun Modifier.liquidGlass(
    backdrop: Backdrop?,
    shape: GlassShape,
    isDark: Boolean,
    material: GlassMaterial,
    stroke: EdgeStroke,
    shadow: GlassShadow?,
    fallbackColor: Color,
): Modifier = glassPanel(
        backdrop = backdrop,
        shape = shape,
        style = GlassDefaults.style(isDark),
        material = material,
        stroke = stroke,
        shadow = shadow,
        shading = false,
        fallback = Modifier.clip(shape).background(fallbackColor),
    )
    .clip(shape)

/** Miuix squircle corner radius for shared app token shapes. */
private fun Shape.squircleRadiusOrNull(): Dp? = when (this) {
    AppTokens.CardShape -> AppTokens.CardCornerRadius
    AppTokens.TileShape -> AppTokens.TileCornerRadius
    AppTokens.ControlShape -> AppTokens.ControlCornerRadius
    else -> null
}

/** Miuix silhouette for a Compose corner shape; a circle stays fully rounded. */
private fun Shape.toGlassShape(): GlassShape = when {
    this is GlassShape -> this
    this === CircleShape -> GlassShape(CornerSize(50), CornerSize(50), CornerSize(50), CornerSize(50))
    this is CornerBasedShape -> GlassShape(topStart, topEnd, bottomEnd, bottomStart)
    else -> GlassShape(0.dp)
}

/** Materials, strokes and shadows shared by the glass surfaces, modelled on Miuix's components. */
internal object GlassSurfaces {

    val CardBlurRadius: Dp = 20.dp
    val ControlBlurRadius: Dp = 12.dp

    // The light popup material already floors a surface at about 60% luminance. The dark one lets
    // a bright wallpaper lift a card to mid-grey, so its weakest layer becomes the app's dark mask.
    private val DarkCardMask = Color(0xFF14171E).copy(alpha = 0.40f)

    /** Miuix's popup material. */
    fun card(isDark: Boolean, blurRadius: Dp): GlassMaterial {
        val base = GlassMaterials.popupViewGlass(isDark)
        val body = if (isDark) {
            base.copy(first = GlassColorLayer(DarkCardMask, GlassColorBlendMode.SrcOver))
        } else {
            base
        }
        return body.copy(blurRadius = blurRadius)
    }

    /** Miuix's thin glass with the tint as its first colour layer. */
    fun control(isDark: Boolean, tint: Color, blurRadius: Dp): GlassMaterial =
        GlassMaterials.puredThinGlass(isDark).copy(
            blurRadius = blurRadius,
            first = GlassColorLayer(tint, GlassColorBlendMode.SrcOver),
        )

    /** Rim stroke; `small` is the tighter highlight Miuix gives its icon buttons. */
    fun stroke(isDark: Boolean, small: Boolean = false): EdgeStroke = if (small) {
        GlassEdgeStrokes.forTheme(
            isDark = isDark,
            light = GlassEdgeStrokes.SmallLight,
            dark = GlassEdgeStrokes.SmallDark,
        )
    } else {
        GlassEdgeStrokes.forTheme(isDark)
    }

    /** Nearest Miuix shadow preset for a nominal elevation; nothing at or below zero. */
    fun shadow(elevation: Dp): GlassShadow? = when {
        elevation <= 0.dp -> null
        elevation < 6.dp -> GlassShadows.Low
        elevation < 12.dp -> GlassShadows.Regular
        else -> GlassShadows.High
    }

    /** Flat fill for controls without a backdrop, matching Miuix's glass button fill. */
    fun controlFallback(isDark: Boolean): Color = if (isDark) Color(0xFF2C2C2C) else Color.White
}

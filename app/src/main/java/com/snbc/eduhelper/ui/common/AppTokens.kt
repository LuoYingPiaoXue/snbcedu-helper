package com.snbc.eduhelper.ui.common

import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.glass.GlassCardDefaults
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.material.GlassShape

/**
 * Spacing, shapes and text sizes the pages share. Each value is the one Miuix's own components
 * use, so a page laid out with them lines up with the components it is built from.
 */
object AppTokens {
    /** Space between a screen edge and the page's cards; the top bar's buttons sit at the same inset. */
    val PageMargin = GlassTopAppBarDefaults.HorizontalPadding

    /** Space between a card's edge and what it holds, as Miuix's list rows hold theirs. */
    val CardPadding = 16.dp

    /** Continuous-corner radius of a top-level card, as Miuix's glass card. */
    val CardCornerRadius: Dp = GlassCardDefaults.CornerRadius

    /** Continuous-corner radius of a nested or compact card, as Miuix's [top.yukonga.miuix.kmp.basic.Card]. */
    val TileCornerRadius: Dp = CardDefaults.CornerRadius

    /** Continuous-corner radius of a compact control: an icon tile or a small field. */
    val ControlCornerRadius: Dp = 12.dp

    /** Silhouette of a top-level card, as Miuix's glass card. */
    val CardShape: Shape = GlassShape(CardCornerRadius)

    /** Silhouette of a card nested inside another one, as Miuix's [top.yukonga.miuix.kmp.basic.Card]. */
    val TileShape: Shape = GlassShape(TileCornerRadius)

    /** Silhouette of a compact control: an icon tile or a small field. */
    val ControlShape: Shape = GlassShape(ControlCornerRadius)

    /** Line height for Miuix's `body2` text, which that style leaves to the font. */
    val BodyLineHeight: TextUnit = 20.sp
}

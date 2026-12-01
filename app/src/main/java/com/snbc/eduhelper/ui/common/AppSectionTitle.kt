package com.snbc.eduhelper.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Heading of a group of cards on a page, in the place Miuix puts it: its text lines up with what
 * the cards below hold, a page margin and a card's padding in from the screen edge.
 *
 * The text is Miuix's small title. Over a wallpaper of the user's choosing the theme's muted
 * colour for it gets lost, so there it darkens and casts a soft shadow instead.
 *
 * @param trailing Control at the end of the heading, such as the filter that picks what the group
 *   lists.
 */
@Composable
fun AppSectionTitle(
    text: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    val onWallpaper = LocalOnWallpaper.current
    val colors = MiuixTheme.colorScheme

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = AppTokens.PageMargin + AppTokens.CardPadding,
                end = if (trailing != null) AppTokens.PageMargin else AppTokens.PageMargin + AppTokens.CardPadding,
                top = 16.dp,
                bottom = 8.dp
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            style = MiuixTheme.textStyles.subtitle.copy(
                color = if (onWallpaper) colors.onSurface.copy(alpha = 0.72f) else colors.onBackgroundVariant,
                shadow = if (onWallpaper) {
                    Shadow(color = Color.Black.copy(alpha = 0.45f), blurRadius = 8f)
                } else {
                    null
                }
            )
        )
        trailing?.invoke()
    }
}

/**
 * A line of the page's own that sits straight on the page with no card under it, such as why a
 * list is empty: Miuix's summary text, made to hold up over a wallpaper the way [AppSectionTitle]
 * is.
 *
 * @param fontSize Size of the text; Miuix's `body2`.
 * @param fontWeight Weight of the text; the font's own.
 * @param textAlign Alignment of the text within its lines.
 */
@Composable
fun PageCaption(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = MiuixTheme.textStyles.body2.fontSize,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign? = null
) {
    val onWallpaper = LocalOnWallpaper.current
    val colors = MiuixTheme.colorScheme

    Text(
        text = text,
        modifier = modifier,
        fontSize = fontSize,
        fontWeight = fontWeight,
        lineHeight = AppTokens.BodyLineHeight,
        textAlign = textAlign,
        color = if (onWallpaper) colors.onSurface.copy(alpha = 0.72f) else colors.onSurfaceVariantSummary,
        style = MiuixTheme.textStyles.body2.copy(
            shadow = if (onWallpaper) {
                Shadow(color = Color.Black.copy(alpha = 0.45f), blurRadius = 8f)
            } else {
                null
            }
        )
    )
}

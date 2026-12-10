package com.snbc.eduhelper.ui.schedule

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import com.snbc.eduhelper.ui.common.LocalOnWallpaper
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * A text of the timetable laid straight on its page, such as its week, a day, or a period.
 *
 * Over the page's own colour it is drawn as given. Over a wallpaper, which it has nothing between
 * itself and, it takes a soft shadow that lifts it off the picture behind it.
 */
@Composable
internal fun BareText(
    text: String,
    color: Color,
    fontSize: TextUnit,
    modifier: Modifier = Modifier,
    fontWeight: FontWeight? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    softWrap: Boolean = true,
) {
    val onWallpaper = LocalOnWallpaper.current

    Text(
        text = text,
        modifier = modifier,
        color = color,
        fontSize = fontSize,
        fontWeight = fontWeight,
        lineHeight = lineHeight,
        letterSpacing = letterSpacing,
        textAlign = textAlign,
        maxLines = maxLines,
        softWrap = softWrap,
        style = MiuixTheme.textStyles.main.copy(
            shadow = if (onWallpaper) {
                Shadow(color = Color.Black.copy(alpha = 0.45f), blurRadius = 8f)
            } else {
                null
            }
        )
    )
}

/**
 * Colour of a text that comes second on the timetable's page: the semester under its week, a
 * date under its day, the times under a period's number.
 *
 * Over the page's own colour it is the theme's fainter one. Over a wallpaper that gives way to
 * the surface's own text colour, which holds up better against a picture.
 */
@Composable
internal fun secondaryTextColor(): Color {
    val onWallpaper = LocalOnWallpaper.current
    val colors = MiuixTheme.colorScheme

    return if (onWallpaper) colors.onSurface.copy(alpha = 0.72f) else colors.onSurfaceVariantSummary
}

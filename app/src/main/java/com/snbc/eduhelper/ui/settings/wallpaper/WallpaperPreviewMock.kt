package com.snbc.eduhelper.ui.settings.wallpaper

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.ui.common.AppTokens
import com.snbc.eduhelper.ui.common.LiquidGlassCapsule
import com.snbc.eduhelper.ui.common.LiquidGlassCard
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Location
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * The pieces of a miniature main page that the wallpaper preview draws over the wallpaper, each
 * standing for a part of the real page so the effect can be judged on it.
 */

/** The page's greeting and its date line. */
@Composable
internal fun PreviewHeader() {
    val colors = MiuixTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "下午好，同学",
                fontSize = MiuixTheme.textStyles.title2.fontSize,
                fontWeight = FontWeight.Medium,
                color = colors.onSurface
            )
            Text(
                text = "11月27日 星期五 · 第 12 周",
                fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                color = colors.onSurfaceVariantSummary
            )
        }
        LiquidGlassCapsule(text = "实时效果预览")
    }
}

/** The card that stands for the class in progress. */
@Composable
internal fun PreviewFocusCard() {
    val colors = MiuixTheme.colorScheme
    val ongoing = Color(0xFF10B981)

    LiquidGlassCard(
        shape = AppTokens.TileShape,
        blurRadius = 10.dp,
        elevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(ongoing, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "正在上课",
                        fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                        fontWeight = FontWeight.Medium,
                        color = ongoing
                    )
                }
                LiquidGlassCapsule(text = "第 3-4 节", tint = ongoing)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "高等数学 (下) · 微积分与微分方程",
                fontSize = MiuixTheme.textStyles.title4.fontSize,
                fontWeight = FontWeight.Medium,
                color = colors.onSurface
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Location),
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = colors.onSurfaceVariantSummary
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "一教 302 · 王教授 · 09:55 - 11:35",
                    fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                    color = colors.onSurface
                )
            }
        }
    }
}

/** A few days of the week and a stand-in for the floating dock. */
@Composable
internal fun PreviewFooter() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf("一", "二", "三", "四", "五").forEach { day ->
                val isToday = day == "三"
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(
                            if (isToday) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = day,
                        fontSize = MiuixTheme.textStyles.footnote2.fontSize,
                        fontWeight = if (isToday) FontWeight.Medium else FontWeight.Normal,
                        color = if (isToday) MiuixTheme.colorScheme.onPrimary else MiuixTheme.colorScheme.onSurface.copy(alpha = 0.70f)
                    )
                }
            }
        }

        // Stand-in for the capsule dock
        LiquidGlassCapsule(text = "•••  胶囊导航  •••", isHighlight = false)
    }
}

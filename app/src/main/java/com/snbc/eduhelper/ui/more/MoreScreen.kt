package com.snbc.eduhelper.ui.more

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snbc.eduhelper.ui.common.AppIcons
import com.snbc.eduhelper.ui.common.AppPage
import com.snbc.eduhelper.ui.common.AppTokens
import com.snbc.eduhelper.ui.common.LiquidGlassCard
import com.snbc.eduhelper.ui.common.isScrolledBack
import com.snbc.eduhelper.ui.common.liquidGlassControl
import com.snbc.eduhelper.ui.common.pageScroll
import com.snbc.eduhelper.ui.theme.AppThemeState
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Next
import top.yukonga.miuix.kmp.icon.symbol.Notes
import top.yukonga.miuix.kmp.symbol.SymbolWeights
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun MoreScreen(
    onNavigateToGrade: () -> Unit,
    onNavigateToElectricity: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val scrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()

    val open: () -> Unit = { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) }

    Box(modifier = modifier.fillMaxSize()) {
        AppPage(
            title = "更多",
            subtitle = "校园教务与扩展工具箱",
            scrollBehavior = scrollBehavior,
            isContentScrolled = isScrolledBack(listState)
        ) { innerPadding ->
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .pageScroll(scrollBehavior),
                overscrollEffect = null,
                contentPadding = PaddingValues(
                    top = innerPadding.calculateTopPadding(),
                    bottom = 96.dp
                )
            ) {
                item(key = "grade") {
                    FeatureCard(
                        iconPainter = rememberSymbolPainter(MiuixIcons.Symbol.Notes),
                        tint = MiuixTheme.colorScheme.primary,
                        title = "成绩查询",
                        summary = "单学期与历年成绩切换，学分及及格分析",
                        onClick = {
                            open()
                            onNavigateToGrade()
                        },
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                item(key = "electricity") {
                    FeatureCard(
                        iconPainter = rememberVectorPainter(AppIcons.Bolt),
                        tint = Color(0xFF10B981),
                        title = "宿舍电费查询",
                        summary = "电表余额、用电量与开关闸状态速查，支持房间号绑定与欠费告警",
                        onClick = {
                            open()
                            onNavigateToElectricity()
                        },
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            }
        }
    }
}

/**
 * A feature the page leads to: what it is called, what it does, and the tile that carries its icon.
 *
 * @param tint Colour of the icon, on a glass tile of the same colour.
 */
@Composable
private fun FeatureCard(
    iconPainter: Painter,
    tint: Color,
    title: String,
    summary: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = AppThemeState.isDarkTheme()
    val colors = MiuixTheme.colorScheme

    LiquidGlassCard(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppTokens.PageMargin)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppTokens.CardPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .liquidGlassControl(
                        shape = AppTokens.ControlShape,
                        tint = tint.copy(alpha = if (isDark) 0.30f else 0.14f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = iconPainter,
                    contentDescription = null,
                    modifier = Modifier.size(26.dp),
                    tint = if (isDark) lerp(tint, Color.White, 0.35f) else tint
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = MiuixTheme.textStyles.title4.fontSize,
                    fontWeight = FontWeight.Medium,
                    color = colors.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = summary,
                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                    lineHeight = 20.sp,
                    color = colors.onSurfaceVariantSummary
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                painter = rememberSymbolPainter(MiuixIcons.Symbol.Next, weight = SymbolWeights.Light),
                contentDescription = null,
                modifier = Modifier
                    .size(width = 10.dp, height = 16.dp)
                    .wrapContentSize(unbounded = true)
                    .size(width = 12.dp, height = 32.dp),
                tint = colors.onSurfaceVariantActions
            )
        }
    }
}

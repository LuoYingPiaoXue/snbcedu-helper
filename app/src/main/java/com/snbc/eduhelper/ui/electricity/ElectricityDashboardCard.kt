package com.snbc.eduhelper.ui.electricity

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snbc.eduhelper.data.model.DormElectricityInfo
import com.snbc.eduhelper.ui.common.AppTokens
import com.snbc.eduhelper.ui.common.LiquidGlassCapsule
import com.snbc.eduhelper.ui.common.liquidGlassCard
import com.snbc.eduhelper.ui.theme.AppThemeState
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.material.GlassShadows
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * What is left on the dorm's meter, and how that splits over its two accounts. The card's colour
 * follows the balance: red once it is in debt, orange when it runs low, green otherwise.
 */
@Composable
fun ElectricityDashboardCard(
    info: DormElectricityInfo,
    modifier: Modifier = Modifier
) {
    val isDark = AppThemeState.isDarkTheme()
    val colors = MiuixTheme.colorScheme

    // 三级余额状态判断：<= 0.0 (欠费红), 0.0 < x <= 5.0 (不足橙), > 5.0 (充足绿)
    val (balanceColor, badgeText) = when (info.balanceStatus) {
        DormElectricityInfo.BalanceStatus.DEBT -> Color(0xFFE53935) to "已欠费断电"
        DormElectricityInfo.BalanceStatus.LOW -> Color(0xFFF59E0B) to "余额不足"
        DormElectricityInfo.BalanceStatus.SUFFICIENT -> Color(0xFF10B981) to "余额充足"
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppTokens.PageMargin)
            .liquidGlassCard(
                shape = AppTokens.CardShape,
                shadow = GlassShadows.Regular.copy(
                    color = balanceColor.copy(alpha = if (isDark) 0.22f else 0.12f)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppTokens.CardPadding)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "剩余电费总额",
                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                    color = colors.onSurface.copy(alpha = 0.70f)
                )

                LiquidGlassCapsule(
                    text = badgeText,
                    tint = balanceColor,
                    leadingDot = true,
                    leadingDotColor = balanceColor
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Main Balance Number
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = info.formattedTotalBalance,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Medium,
                    color = balanceColor,
                    letterSpacing = (-0.5).sp
                )
                Text(
                    text = "元",
                    fontSize = MiuixTheme.textStyles.body1.fontSize,
                    fontWeight = FontWeight.Medium,
                    color = balanceColor,
                    modifier = Modifier.padding(bottom = 5.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // The two accounts the balance splits over.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = colors.onSurface.copy(alpha = if (isDark) 0.06f else 0.04f),
                        shape = AppTokens.ControlShape
                    )
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AccountBalance(
                    label = "基本账户",
                    balance = info.formattedBaseBalance,
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .height(24.dp)
                        .width(1.dp)
                        .background(colors.onSurface.copy(alpha = 0.10f))
                )

                AccountBalance(
                    label = "电补账户",
                    balance = info.formattedSubsidyBalance,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 16.dp)
                )
            }
        }
    }
}

/** One of the two accounts, with what is left on it. */
@Composable
private fun AccountBalance(
    label: String,
    balance: String,
    modifier: Modifier = Modifier
) {
    val colors = MiuixTheme.colorScheme
    Column(modifier = modifier) {
        Text(
            text = label,
            fontSize = MiuixTheme.textStyles.footnote2.fontSize,
            color = colors.onSurfaceVariantSummary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "$balance 元",
            fontSize = MiuixTheme.textStyles.body2.fontSize,
            fontWeight = FontWeight.Medium,
            color = colors.onSurface
        )
    }
}

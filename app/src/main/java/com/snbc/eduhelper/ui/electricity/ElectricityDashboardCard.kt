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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snbc.eduhelper.data.model.DormElectricityInfo
import com.snbc.eduhelper.ui.common.LiquidGlassCapsule
import com.snbc.eduhelper.ui.common.liquidGlass
import com.snbc.eduhelper.ui.theme.AppThemeState
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun ElectricityDashboardCard(
    info: DormElectricityInfo,
    modifier: Modifier = Modifier
) {
    val isDark = AppThemeState.isDarkTheme()
    val shape = RoundedCornerShape(20.dp)

    // 三级余额状态判断：<= 0.0 (欠费红), 0.0 < x <= 5.0 (不足橙), > 5.0 (充足绿)
    val (balanceColor, badgeBg, badgeText) = when (info.balanceStatus) {
        DormElectricityInfo.BalanceStatus.DEBT -> Triple(
            Color(0xFFE53935),
            Color(0xFFE53935).copy(alpha = 0.15f),
            "⚠️ 已欠费断电"
        )
        DormElectricityInfo.BalanceStatus.LOW -> Triple(
            Color(0xFFF59E0B),
            Color(0xFFF59E0B).copy(alpha = 0.15f),
            "⚡ 余额不足"
        )
        DormElectricityInfo.BalanceStatus.SUFFICIENT -> Triple(
            Color(0xFF10B981),
            Color(0xFF10B981).copy(alpha = 0.15f),
            "✨ 余额充足"
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = shape,
                spotColor = balanceColor.copy(alpha = if (isDark) 0.30f else 0.12f),
                ambientColor = balanceColor.copy(alpha = if (isDark) 0.15f else 0.05f)
            )
            .liquidGlass(
                shape = shape,
                tint = MiuixTheme.colorScheme.surface,
                tintAlpha = if (isDark) 0.55f else 0.50f,
                blurRadius = 16.dp,
                borderWidth = 1.dp,
                borderColor = Color.White.copy(alpha = if (isDark) 0.18f else 0.40f),
                hasLensRefraction = true
            )
            .clip(shape)
            .padding(20.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(text = "⚡", fontSize = 14.sp)
                    Text(
                        text = "剩余电费总额",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.70f)
                    )
                }

                LiquidGlassCapsule(
                    text = badgeText,
                    tint = balanceColor,
                    isHighlight = true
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
                    fontWeight = FontWeight.ExtraBold,
                    color = balanceColor,
                    letterSpacing = (-0.5).sp
                )
                Text(
                    text = "元",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = balanceColor,
                    modifier = Modifier.padding(bottom = 5.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Sub-Accounts Divider Box with Center Divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MiuixTheme.colorScheme.onSurface.copy(alpha = 0.04f))
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            text = "基本账户",
                            fontSize = 11.sp,
                            color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.50f)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${info.formattedBaseBalance} 元",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MiuixTheme.colorScheme.onSurface
                        )
                    }

                    Box(
                        modifier = Modifier
                            .height(24.dp)
                            .width(1.dp)
                            .background(MiuixTheme.colorScheme.onSurface.copy(alpha = 0.10f))
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 16.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            text = "电补账户",
                            fontSize = 11.sp,
                            color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.50f)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${info.formattedSubsidyBalance} 元",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MiuixTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

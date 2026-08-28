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
fun ElectricityStatusGrid(
    info: DormElectricityInfo,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Row 1: 累计用电量 & 瞬时功率
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ElectricityMetricCard(
                icon = "🔋",
                title = "累计用电量",
                value = "${info.formattedEnergyUsage} 度",
                subtitle = "当前电表示数",
                modifier = Modifier.weight(1f).height(104.dp)
            )

            ElectricityMetricCard(
                icon = "💡",
                title = "瞬时功率",
                value = info.formattedInstantPower,
                subtitle = "当前实时负载",
                modifier = Modifier.weight(1f).height(104.dp)
            )
        }

        // Row 2: 照明通道 & 空调通道
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ElectricityChannelCard(
                title = "照明供电",
                status = info.lightingChannelStatus,
                icon = "🔦",
                subtitle = "照明回路通道",
                modifier = Modifier.weight(1f).height(104.dp)
            )

            ElectricityChannelCard(
                title = "空调供电",
                status = info.airConditionChannelStatus,
                icon = "❄️",
                subtitle = "空调动力通道",
                modifier = Modifier.weight(1f).height(104.dp)
            )
        }

        // Row 3: 底部电表与设备通讯信息卡片
        ElectricityInfoFooterCard(info = info)
    }
}

@Composable
private fun ElectricityMetricCard(
    icon: String,
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val isDark = AppThemeState.isDarkTheme()
    val shape = RoundedCornerShape(18.dp)

    Box(
        modifier = modifier
            .shadow(
                elevation = 6.dp,
                shape = shape,
                spotColor = Color.Black.copy(alpha = if (isDark) 0.25f else 0.06f),
                ambientColor = Color.Black.copy(alpha = if (isDark) 0.15f else 0.03f)
            )
            .liquidGlass(
                shape = shape,
                tint = MiuixTheme.colorScheme.surface,
                tintAlpha = if (isDark) 0.55f else 0.50f,
                blurRadius = 14.dp,
                borderWidth = 1.dp,
                borderColor = Color.White.copy(alpha = if (isDark) 0.15f else 0.35f),
                hasLensRefraction = true
            )
            .clip(shape)
            .padding(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(text = icon, fontSize = 13.sp)
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                )
            }

            Text(
                text = value,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = MiuixTheme.colorScheme.onSurface,
                maxLines = 1
            )

            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.45f)
            )
        }
    }
}

@Composable
private fun ElectricityChannelCard(
    title: String,
    status: String,
    icon: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val isDark = AppThemeState.isDarkTheme()
    val shape = RoundedCornerShape(18.dp)
    val isNormal = status.contains("正常") || status.contains("开电")
    val statusColor = if (isNormal) {
        if (isDark) Color(0xFF34D399) else Color(0xFF059669)
    } else {
        if (isDark) Color(0xFFFF6B6B) else Color(0xFFE53935)
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = 6.dp,
                shape = shape,
                spotColor = Color.Black.copy(alpha = if (isDark) 0.25f else 0.06f),
                ambientColor = Color.Black.copy(alpha = if (isDark) 0.15f else 0.03f)
            )
            .liquidGlass(
                shape = shape,
                tint = MiuixTheme.colorScheme.surface,
                tintAlpha = if (isDark) 0.55f else 0.50f,
                blurRadius = 14.dp,
                borderWidth = 1.dp,
                borderColor = Color.White.copy(alpha = if (isDark) 0.15f else 0.35f),
                hasLensRefraction = true
            )
            .clip(shape)
            .padding(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(text = icon, fontSize = 13.sp)
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                )
            }

            LiquidGlassCapsule(
                text = status,
                tint = statusColor,
                leadingDot = true,
                leadingDotColor = statusColor,
                isHighlight = isNormal
            )

            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.45f)
            )
        }
    }
}

@Composable
private fun ElectricityInfoFooterCard(
    info: DormElectricityInfo,
    modifier: Modifier = Modifier
) {
    val isDark = AppThemeState.isDarkTheme()
    val shape = RoundedCornerShape(18.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 6.dp,
                shape = shape,
                spotColor = Color.Black.copy(alpha = if (isDark) 0.25f else 0.06f),
                ambientColor = Color.Black.copy(alpha = if (isDark) 0.15f else 0.03f)
            )
            .liquidGlass(
                shape = shape,
                tint = MiuixTheme.colorScheme.surface,
                tintAlpha = if (isDark) 0.55f else 0.50f,
                blurRadius = 14.dp,
                borderWidth = 1.dp,
                borderColor = Color.White.copy(alpha = if (isDark) 0.15f else 0.35f),
                hasLensRefraction = true
            )
            .clip(shape)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(text = "🏷️", fontSize = 11.sp)
                    Text(
                        text = "电表: ${info.meterNo.ifEmpty { "--" }}",
                        fontSize = 12.sp,
                        color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(text = "🏢", fontSize = 11.sp)
                    Text(
                        text = "集中器: ${info.concentratorNo.ifEmpty { "--" }}",
                        fontSize = 12.sp,
                        color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.5.dp)
                    .background(MiuixTheme.colorScheme.onSurface.copy(alpha = 0.06f))
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(text = "📡", fontSize = 11.sp)
                    Text(
                        text = "通讯状态: ${info.meterCommunicationStatus}",
                        fontSize = 12.sp,
                        color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(text = "🕒", fontSize = 11.sp)
                    Text(
                        text = info.communicationTime.ifEmpty { "刚刚" },
                        fontSize = 12.sp,
                        color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.50f)
                    )
                }
            }
        }
    }
}

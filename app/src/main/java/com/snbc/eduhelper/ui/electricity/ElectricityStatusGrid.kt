package com.snbc.eduhelper.ui.electricity

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.data.model.DormElectricityInfo
import com.snbc.eduhelper.ui.common.AppTokens
import com.snbc.eduhelper.ui.common.LiquidGlassCard
import com.snbc.eduhelper.ui.common.LiquidGlassCapsule
import com.snbc.eduhelper.ui.theme.AppThemeState
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * The meter's readings: how much has been used, how much is being drawn now, and whether each
 * circuit is switched on. Tiles come in pairs across the page.
 */
@Composable
fun ElectricityStatusGrid(
    info: DormElectricityInfo,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppTokens.PageMargin),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricTile(
                title = "累计用电量",
                value = "${info.formattedEnergyUsage} 度",
                footnote = "当前电表示数",
                modifier = Modifier.weight(1f)
            )
            MetricTile(
                title = "瞬时功率",
                value = info.formattedInstantPower,
                footnote = "当前实时负载",
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ChannelTile(
                title = "照明供电",
                status = info.lightingChannelStatus,
                footnote = "照明回路通道",
                modifier = Modifier.weight(1f)
            )
            ChannelTile(
                title = "空调供电",
                status = info.airConditionChannelStatus,
                footnote = "空调动力通道",
                modifier = Modifier.weight(1f)
            )
        }

        ElectricityInfoCard(info = info)
    }
}

/** A reading and what it measures. */
@Composable
private fun MetricTile(
    title: String,
    value: String,
    footnote: String,
    modifier: Modifier = Modifier
) {
    val colors = MiuixTheme.colorScheme
    LiquidGlassCard(
        shape = AppTokens.TileShape,
        elevation = 0.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                fontSize = MiuixTheme.textStyles.body2.fontSize,
                color = colors.onSurfaceVariantSummary
            )
            Text(
                text = value,
                fontSize = MiuixTheme.textStyles.title4.fontSize,
                fontWeight = FontWeight.Medium,
                color = colors.onSurface,
                maxLines = 1
            )
            Text(
                text = footnote,
                fontSize = MiuixTheme.textStyles.footnote2.fontSize,
                color = colors.onSurfaceVariantSummary
            )
        }
    }
}

/** One circuit, and whether the meter reports it switched on. */
@Composable
private fun ChannelTile(
    title: String,
    status: String,
    footnote: String,
    modifier: Modifier = Modifier
) {
    val isDark = AppThemeState.isDarkTheme()
    val colors = MiuixTheme.colorScheme
    val isNormal = status.contains("正常") || status.contains("开电")
    val statusColor = if (isNormal) {
        if (isDark) Color(0xFF34D399) else Color(0xFF059669)
    } else {
        if (isDark) Color(0xFFFF6B6B) else Color(0xFFE53935)
    }

    LiquidGlassCard(
        shape = AppTokens.TileShape,
        elevation = 0.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                fontSize = MiuixTheme.textStyles.body2.fontSize,
                color = colors.onSurfaceVariantSummary
            )
            LiquidGlassCapsule(
                text = status,
                tint = statusColor,
                leadingDot = true,
                leadingDotColor = statusColor
            )
            Text(
                text = footnote,
                fontSize = MiuixTheme.textStyles.footnote2.fontSize,
                color = colors.onSurfaceVariantSummary
            )
        }
    }
}

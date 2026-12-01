package com.snbc.eduhelper.ui.electricity

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.data.model.DormElectricityInfo
import com.snbc.eduhelper.ui.common.AppTokens
import com.snbc.eduhelper.ui.common.LiquidGlassCard
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Which meter and concentrator the readings came from, and when the meter last reported in.
 */
@Composable
internal fun ElectricityInfoCard(
    info: DormElectricityInfo,
    modifier: Modifier = Modifier
) {
    LiquidGlassCard(
        shape = AppTokens.TileShape,
        elevation = 0.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppTokens.CardPadding, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Reading(label = "电表", value = info.meterNo)
                Reading(label = "集中器", value = info.concentratorNo)
            }

            HorizontalDivider(modifier = Modifier.padding(horizontal = 8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Reading(label = "通讯状态", value = info.meterCommunicationStatus)
                Reading(
                    label = "通讯时间",
                    value = info.communicationTime.ifEmpty { "刚刚" },
                    emphasizeValue = false
                )
            }
        }
    }
}

/** A label and the value the meter gave for it. */
@Composable
private fun Reading(
    label: String,
    value: String,
    emphasizeValue: Boolean = true
) {
    val colors = MiuixTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "$label: ",
            fontSize = MiuixTheme.textStyles.footnote1.fontSize,
            color = colors.onSurfaceVariantSummary
        )
        Text(
            text = value.ifEmpty { "--" },
            fontSize = MiuixTheme.textStyles.footnote1.fontSize,
            fontWeight = if (emphasizeValue) FontWeight.Medium else FontWeight.Normal,
            color = if (emphasizeValue) colors.onSurface else colors.onSurfaceVariantSummary,
            maxLines = 1
        )
    }
}

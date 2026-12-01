package com.snbc.eduhelper.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.ui.common.SheetLead
import com.snbc.eduhelper.model.TimeSection
import com.snbc.eduhelper.ui.common.AppTokens
import com.snbc.eduhelper.ui.theme.AppThemeState
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Sets when one period of the day starts and when it ends.
 *
 * @param onSave Called with the start and end as `HH:mm` once they are valid.
 * @param onCancel Returns to the list of periods without saving.
 */
@Composable
fun SectionTimeEditor(
    section: TimeSection,
    onSave: (startTime: String, endTime: String) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    var startH by remember(section) { mutableIntStateOf(section.startTime.substringBefore(":").toIntOrNull() ?: 8) }
    var startM by remember(section) { mutableIntStateOf(section.startTime.substringAfter(":").toIntOrNull() ?: 30) }
    var endH by remember(section) { mutableIntStateOf(section.endTime.substringBefore(":").toIntOrNull() ?: 9) }
    var endM by remember(section) { mutableIntStateOf(section.endTime.substringAfter(":").toIntOrNull() ?: 20) }

    val isTimeValid = (endH * 60 + endM) > (startH * 60 + startM)

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        SheetLead(
            text = "设置第 ${section.section} 节的具体上下课时间：",
            modifier = Modifier.padding(top = 4.dp)
        )

        TimeAdjustRow(
            title = "上课时间",
            hour = startH,
            minute = startM,
            onHourChange = { startH = it.coerceIn(6, 23) },
            onMinuteChange = { startM = it.coerceIn(0, 59) }
        )

        Spacer(modifier = Modifier.height(10.dp))

        TimeAdjustRow(
            title = "下课时间",
            hour = endH,
            minute = endM,
            onHourChange = { endH = it.coerceIn(6, 23) },
            onMinuteChange = { endM = it.coerceIn(0, 59) }
        )

        if (!isTimeValid) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "下课时间必须晚于上课时间",
                fontSize = MiuixTheme.textStyles.body2.fontSize,
                fontWeight = FontWeight.Medium,
                color = MiuixTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextButton(
                text = "取消",
                onClick = onCancel,
                modifier = Modifier.weight(1f)
            )
            TextButton(
                text = "保存设置",
                onClick = {
                    if (isTimeValid) {
                        onSave("%02d:%02d".format(startH, startM), "%02d:%02d".format(endH, endM))
                    }
                },
                enabled = isTimeValid,
                modifier = Modifier.weight(1.5f),
                colors = ButtonDefaults.textButtonColorsPrimary()
            )
        }
    }
}

/** The time one bound of a period falls at, with a stepper for its hour and for its minute. */
@Composable
private fun TimeAdjustRow(
    title: String,
    hour: Int,
    minute: Int,
    onHourChange: (Int) -> Unit,
    onMinuteChange: (Int) -> Unit
) {
    val isDark = AppThemeState.isDarkTheme()
    val colors = MiuixTheme.colorScheme

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = colors.onSurface.copy(alpha = if (isDark) 0.08f else 0.05f),
                shape = AppTokens.ControlShape
            )
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = MiuixTheme.textStyles.body2.fontSize,
                fontWeight = FontWeight.Medium,
                color = colors.onSurface
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                ValueStepper(
                    value = "%02d".format(hour),
                    onMinus = { onHourChange(hour - 1) },
                    onPlus = { onHourChange(hour + 1) }
                )

                Text(
                    text = ":",
                    fontSize = MiuixTheme.textStyles.body1.fontSize,
                    fontWeight = FontWeight.Medium,
                    color = colors.primary,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                // Minutes step by five, as a timetable's do.
                ValueStepper(
                    value = "%02d".format(minute),
                    onMinus = { onMinuteChange(if (minute >= 5) minute - 5 else 0) },
                    onPlus = { onMinuteChange(if (minute <= 50) minute + 5 else 59) }
                )
            }
        }
    }
}

/** A number with a button on either side of it that steps it. */
@Composable
private fun ValueStepper(
    value: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        MiniStepButton(text = "−", onClick = onMinus)
        Text(
            text = value,
            fontSize = MiuixTheme.textStyles.body1.fontSize,
            fontWeight = FontWeight.Medium,
            color = MiuixTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 2.dp)
        )
        MiniStepButton(text = "+", onClick = onPlus)
    }
}

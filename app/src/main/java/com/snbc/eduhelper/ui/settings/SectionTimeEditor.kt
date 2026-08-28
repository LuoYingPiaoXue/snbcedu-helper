package com.snbc.eduhelper.ui.settings

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snbc.eduhelper.model.TimeSection
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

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

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "设置第 ${section.section} 节的具体上下课时间：",
            fontSize = 12.sp,
            color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 12.dp)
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

        val isTimeValid = (endH * 60 + endM) > (startH * 60 + startM)

        if (!isTimeValid) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "⚠️ 下课时间必须晚于上课时间",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = MiuixTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onCancel,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                    contentColor = MiuixTheme.colorScheme.onSurface
                )
            ) {
                Text("取消", fontWeight = FontWeight.Medium)
            }

            Button(
                onClick = {
                    if (isTimeValid) {
                        val s = "%02d:%02d".format(startH, startM)
                        val e = "%02d:%02d".format(endH, endM)
                        onSave(s, e)
                    }
                },
                enabled = isTimeValid,
                modifier = Modifier.weight(1.5f),
                colors = ButtonDefaults.buttonColorsPrimary()
            ) {
                Text("保存设置", fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun TimeAdjustRow(
    title: String,
    hour: Int,
    minute: Int,
    onHourChange: (Int) -> Unit,
    onMinuteChange: (Int) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MiuixTheme.colorScheme.onSurface.copy(alpha = 0.04f))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = MiuixTheme.colorScheme.onSurface
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                ValueStepper(
                    value = "%02d".format(hour),
                    onMinus = { onHourChange(hour - 1) },
                    onPlus = { onHourChange(hour + 1) }
                )

                Text(
                    text = " : ",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MiuixTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                ValueStepper(
                    value = "%02d".format(minute),
                    onMinus = { onMinuteChange(if (minute >= 5) minute - 5 else 0) },
                    onPlus = { onMinuteChange(if (minute <= 50) minute + 5 else 59) }
                )
            }
        }
    }
}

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
        MiniRoundBtn(text = "-", onClick = onMinus)
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MiuixTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 2.dp)
        )
        MiniRoundBtn(text = "+", onClick = onPlus)
    }
}

@Composable
private fun MiniRoundBtn(text: String, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(targetValue = if (pressed) 0.88f else 1.0f, label = "btn")

    Box(
        modifier = Modifier
            .size(26.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(CircleShape)
            .background(MiuixTheme.colorScheme.primary.copy(alpha = 0.12f))
            .clickable(interactionSource = interaction, indication = null) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MiuixTheme.colorScheme.primary
        )
    }
}

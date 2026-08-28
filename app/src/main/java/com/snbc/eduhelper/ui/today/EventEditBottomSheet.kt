package com.snbc.eduhelper.ui.today

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snbc.eduhelper.model.EventType
import com.snbc.eduhelper.model.ScheduleEvent
import com.snbc.eduhelper.ui.common.AppDatePickerDialog
import com.snbc.eduhelper.ui.common.AppTimePickerDialog
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowBottomSheet
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EventEditBottomSheet(
    isVisible: Boolean,
    event: ScheduleEvent?,
    onDismiss: () -> Unit,
    onSave: (title: String, location: String, time: String, durationMinutes: Int, eventType: EventType, note: String?, date: String?) -> Unit,
    modifier: Modifier = Modifier
) {
    var title by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(EventType.MEETING) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var startTime by remember { mutableStateOf(LocalTime.of(14, 30)) }
    var endTime by remember { mutableStateOf(LocalTime.of(15, 30)) }
    var durationMinutes by remember { mutableIntStateOf(60) }
    var note by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }
    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }

    LaunchedEffect(isVisible, event) {
        if (isVisible) {
            if (event != null) {
                title = event.title
                location = event.location
                selectedType = event.eventType
                selectedDate = event.date?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: LocalDate.now()
                val parsedStart = runCatching { LocalTime.parse(event.time) }.getOrDefault(LocalTime.of(14, 30))
                startTime = parsedStart
                durationMinutes = event.durationMinutes
                endTime = parsedStart.plusMinutes(event.durationMinutes.toLong())
                note = event.note ?: ""
            } else {
                title = ""
                location = ""
                selectedType = EventType.MEETING
                selectedDate = LocalDate.now()
                startTime = LocalTime.of(14, 30)
                durationMinutes = 60
                endTime = LocalTime.of(15, 30)
                note = ""
            }
        }
    }

    WindowBottomSheet(show = isVisible, onDismissRequest = onDismiss, title = if (event != null) "编辑日程事件" else "添加日程事件", modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState())
        ) {
            TextField(
                value = title,
                onValueChange = { title = it.filterNot { ch -> ch == '\n' || ch == '\r' } },
                label = "日程名称 (如: ACM集训例会、期中阶段测验)",
                useLabelAsPlaceholder = true,
                singleLine = true,
                maxLines = 1,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            TextField(
                value = location,
                onValueChange = { location = it.filterNot { ch -> ch == '\n' || ch == '\r' } },
                label = "地点 (如: 信科楼 205 / 教3-101)",
                useLabelAsPlaceholder = true,
                singleLine = true,
                maxLines = 1,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Date & Time Selection Card
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(text = "日期与起止时间", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MiuixTheme.colorScheme.primary, modifier = Modifier.padding(bottom = 10.dp))
                    TimePickerTriggerCapsule(label = "📅 日期", value = formatDisplayDate(selectedDate), onClick = { showDatePicker = true })
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TimePickerTriggerCapsule(label = "🕒 开始时间", value = formatDisplayTime(startTime), onClick = { showStartTimePicker = true }, modifier = Modifier.weight(1f))
                        TimePickerTriggerCapsule(label = "🏁 结束时间", value = formatDisplayTime(endTime), onClick = { showEndTimePicker = true }, modifier = Modifier.weight(1f))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Event Type selection
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(text = "日程类型", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MiuixTheme.colorScheme.primary, modifier = Modifier.padding(bottom = 8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        EventType.entries.forEach { type ->
                            val isSelected = type == selectedType
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) type.color.copy(alpha = 0.20f) else MiuixTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { selectedType = type }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(text = type.displayName, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal, color = if (isSelected) type.color else MiuixTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            TextField(
                value = note,
                onValueChange = { note = it },
                label = "备注 (如: 携带笔记本电脑/学生证)",
                useLabelAsPlaceholder = true,
                maxLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val timeStr = formatDisplayTime(startTime)
                    onSave(title, location, timeStr, durationMinutes, selectedType, note.ifBlank { null }, selectedDate.toString())
                },
                enabled = title.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColorsPrimary()
            ) {
                Text(text = if (event != null) "保存修改" else "添加日程", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    // Top-Level Material 3 Dialogs
    AppDatePickerDialog(
        isVisible = showDatePicker,
        initialDate = selectedDate,
        onDateSelected = { selectedDate = it; showDatePicker = false },
        onDismiss = { showDatePicker = false }
    )

    AppTimePickerDialog(
        isVisible = showStartTimePicker,
        initialTime = startTime,
        title = "选择开始时间",
        onTimeSelected = { newStart ->
            startTime = newStart
            if (!endTime.isAfter(newStart)) {
                endTime = newStart.plusMinutes(durationMinutes.toLong().coerceAtLeast(30))
            } else {
                durationMinutes = ChronoUnit.MINUTES.between(newStart, endTime).toInt().coerceAtLeast(15)
            }
            showStartTimePicker = false
        },
        onDismiss = { showStartTimePicker = false }
    )

    AppTimePickerDialog(
        isVisible = showEndTimePicker,
        initialTime = endTime,
        title = "选择结束时间",
        onTimeSelected = { newEnd ->
            if (newEnd.isAfter(startTime)) {
                endTime = newEnd
                durationMinutes = ChronoUnit.MINUTES.between(startTime, newEnd).toInt()
            } else {
                endTime = startTime.plusMinutes(30)
                durationMinutes = 30
            }
            showEndTimePicker = false
        },
        onDismiss = { showEndTimePicker = false }
    )
}

@Composable
private fun TimePickerTriggerCapsule(label: String, value: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MiuixTheme.colorScheme.onSurface.copy(alpha = 0.05f))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 12.sp, color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.7f))
        Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MiuixTheme.colorScheme.primary)
    }
}

private fun formatDisplayDate(date: LocalDate): String {
    val weekdays = listOf("", "周一", "周二", "周三", "周四", "周五", "周六", "周日")
    return "${date.monthValue}月${date.dayOfMonth}日 (${weekdays[date.dayOfWeek.value]})"
}

private fun formatDisplayTime(time: LocalTime): String = "%02d:%02d".format(time.hour, time.minute)

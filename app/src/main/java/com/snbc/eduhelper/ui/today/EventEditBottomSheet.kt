package com.snbc.eduhelper.ui.today

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.model.EventType
import com.snbc.eduhelper.model.ScheduleEvent
import com.snbc.eduhelper.ui.common.AppDatePickerDialog
import com.snbc.eduhelper.ui.common.AppGlassActionButton
import com.snbc.eduhelper.ui.common.AppGlassBottomSheet
import com.snbc.eduhelper.ui.common.AppTextField
import com.snbc.eduhelper.ui.common.AppTimePickerDialog
import com.snbc.eduhelper.ui.common.SheetFormGroup
import com.snbc.eduhelper.ui.common.SheetFormLabel
import com.snbc.eduhelper.ui.common.SheetPickerRow
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.ChronoUnit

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

    AppGlassBottomSheet(
        show = isVisible,
        onDismissRequest = onDismiss,
        title = if (event != null) "编辑日程事件" else "添加日程事件",
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(top = innerPadding.calculateTopPadding(), bottom = 24.dp)
        ) {
            AppTextField(
                value = title,
                onValueChange = { title = it.filterNot { ch -> ch == '\n' || ch == '\r' } },
                label = "日程名称 (如: ACM集训例会、期中阶段测验)",
                useLabelAsPlaceholder = true,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            AppTextField(
                value = location,
                onValueChange = { location = it.filterNot { ch -> ch == '\n' || ch == '\r' } },
                label = "地点 (如: 信科楼 205 / 教3-101)",
                useLabelAsPlaceholder = true,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            SheetFormLabel(text = "日期与起止时间")
            SheetFormGroup {
                SheetPickerRow(
                    label = "日期",
                    value = formatDisplayDate(selectedDate),
                    onClick = { showDatePicker = true }
                )
                Row(modifier = Modifier.fillMaxWidth()) {
                    SheetPickerRow(
                        label = "开始时间",
                        value = formatDisplayTime(startTime),
                        onClick = { showStartTimePicker = true },
                        modifier = Modifier.weight(1f)
                    )
                    SheetPickerRow(
                        label = "结束时间",
                        value = formatDisplayTime(endTime),
                        onClick = { showEndTimePicker = true },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            SheetFormLabel(text = "日程类型")
            EventTypeChips(
                selected = selectedType,
                onSelect = { selectedType = it }
            )

            Spacer(modifier = Modifier.height(16.dp))

            AppTextField(
                value = note,
                onValueChange = { note = it },
                label = "备注 (如: 携带笔记本电脑/学生证)",
                useLabelAsPlaceholder = true,
                maxLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            AppGlassActionButton(
                text = if (event != null) "保存修改" else "添加日程",
                onClick = {
                    val timeStr = formatDisplayTime(startTime)
                    onSave(title, location, timeStr, durationMinutes, selectedType, note.ifBlank { null }, selectedDate.toString())
                },
                enabled = title.isNotBlank(),
                role = GlassDialogButtonRole.Primary,
                modifier = Modifier.fillMaxWidth(),
            )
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

private fun formatDisplayDate(date: LocalDate): String {
    val weekdays = listOf("", "周一", "周二", "周三", "周四", "周五", "周六", "周日")
    return "${date.monthValue}月${date.dayOfMonth}日 (${weekdays[date.dayOfWeek.value]})"
}

private fun formatDisplayTime(time: LocalTime): String = "%02d:%02d".format(time.hour, time.minute)

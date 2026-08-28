package com.snbc.eduhelper.ui.todo

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snbc.eduhelper.model.TodoItem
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

@Composable
fun TodoEditBottomSheet(
    isVisible: Boolean,
    todo: TodoItem?,
    onDismiss: () -> Unit,
    onSave: (title: String, dueDate: String?) -> Unit,
    modifier: Modifier = Modifier
) {
    var title by remember { mutableStateOf("") }
    var selectedDueDate by remember { mutableStateOf<LocalDate?>(null) }
    var selectedDueTime by remember { mutableStateOf<LocalTime?>(null) }

    var showDueDatePicker by remember { mutableStateOf(false) }
    var showDueTimePicker by remember { mutableStateOf(false) }

    LaunchedEffect(isVisible, todo) {
        if (isVisible) {
            if (todo != null) {
                title = todo.title
                val rawDue = todo.dueDate?.trim()?.ifEmpty { null }
                if (rawDue != null && rawDue.contains(" ")) {
                    val parts = rawDue.split(" ")
                    selectedDueDate = runCatching { LocalDate.parse(parts[0]) }.getOrNull()
                    selectedDueTime = runCatching { LocalTime.parse(parts[1]) }.getOrNull()
                } else {
                    selectedDueDate = rawDue?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
                    selectedDueTime = null
                }
            } else {
                title = ""
                selectedDueDate = null
                selectedDueTime = null
            }
        }
    }

    WindowBottomSheet(
        show = isVisible,
        onDismissRequest = onDismiss,
        title = if (todo != null) "编辑待办事项" else "新增待办事项",
        modifier = modifier
    ) {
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
                label = "事项内容 (如：交高数作业)",
                useLabelAsPlaceholder = true,
                singleLine = true,
                maxLines = 1,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(14.dp))

            // Due Date & Specific Time Selection Card
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "截止时间",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MiuixTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // Date trigger
                    TodoTriggerCapsule(
                        label = "📅 截止日期",
                        value = selectedDueDate?.let { formatDisplayDate(it) } ?: "点击设置截止日期",
                        isSet = selectedDueDate != null,
                        onClick = { showDueDatePicker = true }
                    )

                    if (selectedDueDate != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        // Specific Time trigger
                        TodoTriggerCapsule(
                            label = "🕒 具体时间 (可选)",
                            value = selectedDueTime?.let { formatDisplayTime(it) } ?: "点击设置具体时间",
                            isSet = selectedDueTime != null,
                            onClick = { showDueTimePicker = true }
                        )

                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            if (selectedDueTime != null) {
                                Text(
                                    text = "清除时间",
                                    fontSize = 11.sp,
                                    color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                    modifier = Modifier
                                        .clickable { selectedDueTime = null }
                                        .padding(4.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Text(
                                text = "清除截止设置",
                                fontSize = 11.sp,
                                color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                modifier = Modifier
                                    .clickable {
                                        selectedDueDate = null
                                        selectedDueTime = null
                                    }
                                    .padding(4.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    val finalDueDate = selectedDueDate?.let { d ->
                        if (selectedDueTime != null) "$d ${formatDisplayTime(selectedDueTime!!)}" else d.toString()
                    }
                    onSave(title, finalDueDate)
                },
                enabled = title.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColorsPrimary()
            ) {
                Text(text = if (todo != null) "保存修改" else "添加待办", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    // Material 3 Date & Time Dialogs
    AppDatePickerDialog(
        isVisible = showDueDatePicker,
        initialDate = selectedDueDate ?: LocalDate.now(),
        onDateSelected = { selectedDueDate = it; showDueDatePicker = false },
        onDismiss = { showDueDatePicker = false }
    )

    AppTimePickerDialog(
        isVisible = showDueTimePicker,
        initialTime = selectedDueTime ?: LocalTime.of(18, 0),
        title = "设定截止具体时间",
        onTimeSelected = { selectedDueTime = it; showDueTimePicker = false },
        onDismiss = { showDueTimePicker = false }
    )
}

@Composable
private fun TodoTriggerCapsule(
    label: String,
    value: String,
    isSet: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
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
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSet) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurface.copy(alpha = 0.45f)
        )
    }
}

private fun formatDisplayDate(date: LocalDate): String {
    val weekdays = listOf("", "周一", "周二", "周三", "周四", "周五", "周六", "周日")
    return "${date.monthValue}月${date.dayOfMonth}日 (${weekdays[date.dayOfWeek.value]})"
}

private fun formatDisplayTime(time: LocalTime): String = "%02d:%02d".format(time.hour, time.minute)

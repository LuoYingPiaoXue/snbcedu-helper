package com.snbc.eduhelper.ui.todo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.model.TodoItem
import com.snbc.eduhelper.ui.common.AppDatePickerDialog
import com.snbc.eduhelper.ui.common.AppGlassActionButton
import com.snbc.eduhelper.ui.common.AppGlassBottomSheet
import com.snbc.eduhelper.ui.common.AppTextField
import com.snbc.eduhelper.ui.common.AppTimePickerDialog
import com.snbc.eduhelper.ui.common.SheetFormGroup
import com.snbc.eduhelper.ui.common.SheetFormLabel
import com.snbc.eduhelper.ui.common.SheetPickerRow
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.theme.MiuixTheme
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

    AppGlassBottomSheet(
        show = isVisible,
        onDismissRequest = onDismiss,
        title = if (todo != null) "编辑待办事项" else "新增待办事项",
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
                label = "事项内容 (如：交高数作业)",
                useLabelAsPlaceholder = true,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            SheetFormLabel(text = "截止时间")
            SheetFormGroup {
                SheetPickerRow(
                    label = "截止日期",
                    value = selectedDueDate?.let(::formatDisplayDate) ?: "点击设置",
                    isSet = selectedDueDate != null,
                    onClick = { showDueDatePicker = true }
                )
                if (selectedDueDate != null) {
                    SheetPickerRow(
                        label = "具体时间 (可选)",
                        value = selectedDueTime?.let(::formatDisplayTime) ?: "点击设置",
                        isSet = selectedDueTime != null,
                        onClick = { showDueTimePicker = true }
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (selectedDueTime != null) {
                            ClearButton(text = "清除时间", onClick = { selectedDueTime = null })
                        }
                        ClearButton(
                            text = "清除截止设置",
                            onClick = {
                                selectedDueDate = null
                                selectedDueTime = null
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            AppGlassActionButton(
                text = if (todo != null) "保存修改" else "添加待办",
                onClick = {
                    val finalDueDate = selectedDueDate?.let { d ->
                        if (selectedDueTime != null) "$d ${formatDisplayTime(selectedDueTime!!)}" else d.toString()
                    }
                    onSave(title, finalDueDate)
                },
                enabled = title.isNotBlank(),
                role = GlassDialogButtonRole.Primary,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    // Top-Level Material 3 Dialogs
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

/** Compact text button that takes a setting back out of the form. */
@Composable
private fun ClearButton(
    text: String,
    onClick: () -> Unit
) {
    TextButton(
        text = text,
        onClick = onClick,
        cornerRadius = 12.dp,
        minWidth = 0.dp,
        minHeight = 0.dp,
        colors = ButtonDefaults.textButtonColors(),
        insideMargin = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        textStyle = MiuixTheme.textStyles.body2
    )
}

private fun formatDisplayDate(date: LocalDate): String {
    val weekdays = listOf("", "周一", "周二", "周三", "周四", "周五", "周六", "周日")
    return "${date.monthValue}月${date.dayOfMonth}日 (${weekdays[date.dayOfWeek.value]})"
}

private fun formatDisplayTime(time: LocalTime): String = "%02d:%02d".format(time.hour, time.minute)

package com.snbc.eduhelper.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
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
import top.yukonga.miuix.kmp.basic.NumberPicker
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import java.time.LocalDate

/** Miuix [NumberPicker]-backed year/month/day wheel picker shared across date sheets. */
@Composable
fun MiuixDateWheelPicker(
    year: Int,
    month: Int,
    day: Int,
    onDateChange: (year: Int, month: Int, day: Int) -> Unit,
    modifier: Modifier = Modifier,
    yearRange: IntRange = 2020..2035,
    visibleItemCount: Int = 3,
) {
    val safeYear = year.coerceIn(yearRange)
    val safeMonth = month.coerceIn(1, 12)
    val maxDay = remember(safeYear, safeMonth) {
        LocalDate.of(safeYear, safeMonth, 1).lengthOfMonth()
    }
    val safeDay = day.coerceIn(1, maxDay)

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NumberPicker(
            value = safeYear,
            onValueChange = { newYear ->
                val newMaxDay = LocalDate.of(newYear, safeMonth, 1).lengthOfMonth()
                onDateChange(newYear, safeMonth, safeDay.coerceAtMost(newMaxDay))
            },
            range = yearRange,
            label = { "${it}年" },
            visibleItemCount = visibleItemCount,
            modifier = Modifier.weight(1.25f),
        )
        NumberPicker(
            value = safeMonth,
            onValueChange = { newMonth ->
                val newMaxDay = LocalDate.of(safeYear, newMonth, 1).lengthOfMonth()
                onDateChange(safeYear, newMonth, safeDay.coerceAtMost(newMaxDay))
            },
            range = 1..12,
            label = { "${it}月" },
            visibleItemCount = visibleItemCount,
            wrapAround = true,
            modifier = Modifier.weight(1f),
        )
        NumberPicker(
            value = safeDay,
            onValueChange = { newDay ->
                onDateChange(safeYear, safeMonth, newDay)
            },
            range = 1..maxDay,
            label = { "${it}日" },
            visibleItemCount = visibleItemCount,
            wrapAround = true,
            modifier = Modifier.weight(1f),
        )
    }
}

/**
 * Miuix glass bottom-sheet date picker replacing Material 3 [DatePickerDialog].
 */
@Composable
fun AppDatePickerDialog(
    isVisible: Boolean,
    initialDate: LocalDate? = null,
    onDateSelected: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
    title: String = "选择日期",
) {
    val startDate = initialDate ?: LocalDate.now()
    var year by remember(isVisible, startDate) { mutableIntStateOf(startDate.year) }
    var month by remember(isVisible, startDate) { mutableIntStateOf(startDate.monthValue) }
    var day by remember(isVisible, startDate) { mutableIntStateOf(startDate.dayOfMonth) }
    val selectedDate = remember(year, month, day) {
        val clampedDay = day.coerceIn(1, LocalDate.of(year, month, 1).lengthOfMonth())
        LocalDate.of(year, month, clampedDay)
    }
    val today = LocalDate.now()
    val weekdayCn = listOf("", "周一", "周二", "周三", "周四", "周五", "周六", "周日")[selectedDate.dayOfWeek.value]

    AppGlassBottomSheet(
        show = isVisible,
        onDismissRequest = onDismiss,
        title = title,
        progressiveBlur = false,
    ) { _ ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(top = 4.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${selectedDate.year}年${selectedDate.monthValue}月${selectedDate.dayOfMonth}日 · $weekdayCn",
                    fontSize = MiuixTheme.textStyles.body1.fontSize,
                    fontWeight = FontWeight.Medium,
                    color = MiuixTheme.colorScheme.primary,
                )
                if (selectedDate != today) {
                    LiquidGlassButton(
                        text = "回到今天",
                        onClick = {
                            year = today.year
                            month = today.monthValue
                            day = today.dayOfMonth
                        },
                        style = LiquidGlassButtonStyle.Secondary,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 5.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            MiuixDateWheelPicker(
                year = year,
                month = month,
                day = day,
                onDateChange = { y, m, d ->
                    year = y
                    month = m
                    day = d
                },
            )

            Spacer(modifier = Modifier.height(20.dp))

            AppGlassDialogButtons(
                confirmText = "确定",
                onCancel = onDismiss,
                onConfirm = { onDateSelected(selectedDate) },
            )
        }
    }
}

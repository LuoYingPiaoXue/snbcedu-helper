package com.snbc.eduhelper.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snbc.eduhelper.data.AcademicTermManager
import com.snbc.eduhelper.data.TermStatus
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.window.WindowBottomSheet
import top.yukonga.miuix.kmp.theme.MiuixTheme
import java.time.LocalDate

@Composable
fun StartDatePickerBottomSheet(
    isVisible: Boolean,
    currentStartDate: String,
    totalWeeks: Int,
    onDismiss: () -> Unit,
    onSelectStartDate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val initialDate = remember(isVisible, currentStartDate) {
        try {
            LocalDate.parse(currentStartDate)
        } catch (e: Exception) {
            LocalDate.of(2026, 9, 1)
        }
    }

    var selectedYear by remember(isVisible, initialDate) { mutableIntStateOf(initialDate.year) }
    var selectedMonth by remember(isVisible, initialDate) { mutableIntStateOf(initialDate.monthValue) }
    var selectedDay by remember(isVisible, initialDate) { mutableIntStateOf(initialDate.dayOfMonth) }

    val daysInMonth = remember(selectedYear, selectedMonth) {
        try {
            LocalDate.of(selectedYear, selectedMonth, 1).lengthOfMonth()
        } catch (e: Exception) {
            30
        }
    }

    val validDay = selectedDay.coerceIn(1, daysInMonth)
    val chosenDate = remember(selectedYear, selectedMonth, validDay) {
        try {
            LocalDate.of(selectedYear, selectedMonth, validDay)
        } catch (e: Exception) {
            initialDate
        }
    }

    val weekdayCn = listOf("", "周一", "周二", "周三", "周四", "周五", "周六", "周日")[chosenDate.dayOfWeek.value]
    val today = LocalDate.now()
    val calculatedStatus = remember(chosenDate, totalWeeks) {
        AcademicTermManager.getTermStatus(today, chosenDate, totalWeeks)
    }

    val statusDesc = when (calculatedStatus) {
        is TermStatus.BeforeTerm -> "🏖️ 未开学 · 距开学还剩 ${calculatedStatus.daysLeft} 天"
        is TermStatus.InTerm -> "🏫 学期进行中 · 今日对应第 ${calculatedStatus.currentWeek} 周"
        is TermStatus.InFinalWeek -> "🏁 学期最后一周 · 今日对应第 ${calculatedStatus.currentWeek} 周"
        is TermStatus.AfterTerm -> "🎉 学期已结束 · 已结课 ${calculatedStatus.daysPassed} 天"
    }

    WindowBottomSheet(
        show = isVisible,
        onDismissRequest = onDismiss,
        title = "开学日期设置",
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                text = "以此日期自动计算当前学期周次（建议设置为开学第一周的周一）",
                fontSize = 12.sp,
                color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Current Chosen Date Preview Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MiuixTheme.colorScheme.primary.copy(alpha = 0.08f))
                    .padding(14.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${chosenDate.year}年 ${chosenDate.monthValue}月 ${chosenDate.dayOfMonth}日 ($weekdayCn)",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MiuixTheme.colorScheme.primary
                        )
                        if (chosenDate.dayOfWeek.value != 1) {
                            Text(
                                text = "建议设为周一",
                                fontSize = 11.sp,
                                color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = statusDesc,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Year / Month / Day Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Year Spinner
                NumberSelectorField(
                    label = "年份",
                    value = "$selectedYear 年",
                    onMinus = { if (selectedYear > 2024) selectedYear-- },
                    onPlus = { if (selectedYear < 2030) selectedYear++ },
                    modifier = Modifier.weight(1.2f)
                )

                // Month Spinner
                NumberSelectorField(
                    label = "月份",
                    value = "$selectedMonth 月",
                    onMinus = { if (selectedMonth > 1) selectedMonth-- },
                    onPlus = { if (selectedMonth < 12) selectedMonth++ },
                    modifier = Modifier.weight(1f)
                )

                // Day Spinner
                NumberSelectorField(
                    label = "日期",
                    value = "$validDay 日",
                    onMinus = { if (validDay > 1) selectedDay = validDay - 1 },
                    onPlus = { if (validDay < daysInMonth) selectedDay = validDay + 1 },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Quick Presets
            Text(
                text = "快速对齐预设",
                fontSize = 12.sp,
                color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                modifier = Modifier.padding(bottom = 6.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val thisWeekMon = today.minusDays((today.dayOfWeek.value - 1).toLong())
                val nextWeekMon = thisWeekMon.plusWeeks(1)

                QuickDateButton(
                    text = "2026秋 (9-1)",
                    onClick = {
                        selectedYear = 2026
                        selectedMonth = 9
                        selectedDay = 1
                    },
                    modifier = Modifier.weight(1f)
                )
                QuickDateButton(
                    text = "本周一 (${thisWeekMon.monthValue}-${thisWeekMon.dayOfMonth})",
                    onClick = {
                        selectedYear = thisWeekMon.year
                        selectedMonth = thisWeekMon.monthValue
                        selectedDay = thisWeekMon.dayOfMonth
                    },
                    modifier = Modifier.weight(1f)
                )
                QuickDateButton(
                    text = "下周一 (${nextWeekMon.monthValue}-${nextWeekMon.dayOfMonth})",
                    onClick = {
                        selectedYear = nextWeekMon.year
                        selectedMonth = nextWeekMon.monthValue
                        selectedDay = nextWeekMon.dayOfMonth
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("取消")
                }

                Button(
                    onClick = { onSelectStartDate(chosenDate.toString()) },
                    modifier = Modifier.weight(2f)
                ) {
                    Text("确认修改")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

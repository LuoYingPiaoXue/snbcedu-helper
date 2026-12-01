package com.snbc.eduhelper.ui.settings

import androidx.compose.runtime.Composable
import com.snbc.eduhelper.ui.common.OptionGridSheet
import androidx.compose.ui.Modifier

private val WEEKS_OPTIONS = listOf(16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 28, 30)

/** Picks how many weeks the term runs for, which is how far the timetable can be swiped. */
@Composable
fun TotalWeeksPickerBottomSheet(
    isVisible: Boolean,
    currentTotalWeeks: Int,
    onDismiss: () -> Unit,
    onSelectTotalWeeks: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    OptionGridSheet(
        isVisible = isVisible,
        title = "学期总周数设置",
        summary = "选择当前学期的最长周数（影响课表滑动的最大周数）",
        options = WEEKS_OPTIONS.map { "$it 周" },
        selectedIndex = WEEKS_OPTIONS.indexOf(currentTotalWeeks),
        onDismiss = onDismiss,
        onSelect = { onSelectTotalWeeks(WEEKS_OPTIONS[it]) },
        modifier = modifier,
        notedIndex = WEEKS_OPTIONS.indexOf(20),
        note = "常用"
    )
}

package com.snbc.eduhelper.ui.settings

import androidx.compose.runtime.Composable
import com.snbc.eduhelper.ui.common.OptionGridSheet
import androidx.compose.ui.Modifier

private val DURATION_OPTIONS = listOf(40, 45, 50, 55, 60)

/** Picks how long one period of the timetable lasts. */
@Composable
fun CourseDurationPickerBottomSheet(
    isVisible: Boolean,
    currentDuration: Int,
    onDismiss: () -> Unit,
    onSelectDuration: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    OptionGridSheet(
        isVisible = isVisible,
        title = "单节课时长设置",
        summary = "设置单节课程的标准时长（高校常用 45 分钟或 50 分钟）",
        options = DURATION_OPTIONS.map { "$it 分钟" },
        selectedIndex = DURATION_OPTIONS.indexOf(currentDuration),
        onDismiss = onDismiss,
        onSelect = { onSelectDuration(DURATION_OPTIONS[it]) },
        modifier = modifier,
        columns = 3,
        notedIndex = DURATION_OPTIONS.indexOf(50),
        note = "默认作息"
    )
}

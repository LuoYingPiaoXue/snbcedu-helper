package com.snbc.eduhelper.ui.settings

import androidx.compose.runtime.Composable
import com.snbc.eduhelper.ui.common.OptionGridSheet
import androidx.compose.ui.Modifier

/** Sets which week of the term today is in, by hand. */
@Composable
fun CurrentWeekPickerBottomSheet(
    isVisible: Boolean,
    currentWeek: Int,
    totalWeeks: Int,
    onDismiss: () -> Unit,
    onSelectWeek: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    OptionGridSheet(
        isVisible = isVisible,
        title = "当前周校准",
        summary = "点击下方对应周次快速校准（校准后将自动对齐开学周）",
        options = (1..totalWeeks.coerceAtLeast(1)).map { "第 $it 周" },
        selectedIndex = currentWeek - 1,
        onDismiss = onDismiss,
        onSelect = { onSelectWeek(it + 1) },
        modifier = modifier
    )
}

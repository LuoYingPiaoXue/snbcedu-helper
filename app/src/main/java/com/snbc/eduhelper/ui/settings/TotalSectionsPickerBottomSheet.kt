package com.snbc.eduhelper.ui.settings

import androidx.compose.runtime.Composable
import com.snbc.eduhelper.ui.common.OptionGridSheet
import androidx.compose.ui.Modifier

private val SECTIONS_OPTIONS = listOf(8, 10, 11, 12, 13, 14, 16)

/** Picks how many periods a day of the timetable is divided into. */
@Composable
fun TotalSectionsPickerBottomSheet(
    isVisible: Boolean,
    currentSections: Int,
    onDismiss: () -> Unit,
    onSelectSections: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    OptionGridSheet(
        isVisible = isVisible,
        title = "每日总节数设置",
        summary = "设置课表每天展示的总节数（标准作息一般为 12 节）",
        options = SECTIONS_OPTIONS.map { "$it 节" },
        selectedIndex = SECTIONS_OPTIONS.indexOf(currentSections),
        onDismiss = onDismiss,
        onSelect = { onSelectSections(SECTIONS_OPTIONS[it]) },
        modifier = modifier,
        notedIndex = SECTIONS_OPTIONS.indexOf(12),
        note = "常用"
    )
}

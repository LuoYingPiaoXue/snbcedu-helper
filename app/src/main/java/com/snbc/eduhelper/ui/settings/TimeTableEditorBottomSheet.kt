package com.snbc.eduhelper.ui.settings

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.ui.common.SheetLead
import com.snbc.eduhelper.model.TimeSection
import com.snbc.eduhelper.ui.common.SheetFormGroup
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowBottomSheet

/**
 * Edits the times at which each period of the day starts and ends.
 *
 * Each period is a row; tapping it opens that period's times in place of the list. Going back
 * from a period returns to the list.
 */
@Composable
fun TimeTableEditorBottomSheet(
    isVisible: Boolean,
    timeSections: List<TimeSection>,
    onDismiss: () -> Unit,
    onUpdateTimeSection: (section: Int, startTime: String, endTime: String) -> Unit,
    onResetToDefault: () -> Unit,
    modifier: Modifier = Modifier
) {
    var editingSection by remember(isVisible) { mutableStateOf<TimeSection?>(null) }

    WindowBottomSheet(
        show = isVisible,
        onDismissRequest = {
            if (editingSection != null) editingSection = null else onDismiss()
        },
        title = if (editingSection != null) "编辑第 ${editingSection?.section} 节时间" else "作息时间表编辑",
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            val editing = editingSection
            if (editing != null) {
                SectionTimeEditor(
                    section = editing,
                    onSave = { start, end ->
                        onUpdateTimeSection(editing.section, start, end)
                        editingSection = null
                    },
                    onCancel = { editingSection = null }
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SheetLead(text = "共 ${timeSections.size} 节课 · 点击每节可修改")
                    TextButton(
                        text = "恢复默认作息",
                        onClick = onResetToDefault,
                        cornerRadius = 12.dp,
                        minWidth = 0.dp,
                        minHeight = 0.dp,
                        colors = ButtonDefaults.textButtonColorsPrimary(),
                        insideMargin = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        textStyle = MiuixTheme.textStyles.footnote1
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    SheetFormGroup {
                        timeSections.forEach { section ->
                            ArrowPreference(
                                title = "第 ${section.section} 节",
                                endActions = {
                                    Text(
                                        text = "${section.startTime} — ${section.endTime}",
                                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                                        fontWeight = FontWeight.Medium,
                                        color = MiuixTheme.colorScheme.onSurface
                                    )
                                },
                                onClick = { editingSection = section }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(
                    text = "完成",
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

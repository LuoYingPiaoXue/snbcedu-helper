package com.snbc.eduhelper.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.data.network.SemesterFormatter
import com.snbc.eduhelper.data.network.SemesterOption
import com.snbc.eduhelper.ui.common.AppGlassActionButton
import com.snbc.eduhelper.ui.common.AppGlassBottomSheet
import com.snbc.eduhelper.ui.common.AppTextField
import com.snbc.eduhelper.ui.common.SheetLead
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.preference.RadioButtonPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Picks the semester the timetable follows, from the ones the edu system offers, or by typing its
 * name where it is not on the list.
 */
@Composable
fun SemesterSelectionBottomSheet(
    isVisible: Boolean,
    currentSemester: String,
    onDismiss: () -> Unit,
    onSelectSemester: (String) -> Unit,
    modifier: Modifier = Modifier,
    availableSemesters: List<SemesterOption> = emptyList()
) {
    var customInput by remember(isVisible, currentSemester) { mutableStateOf(currentSemester) }

    val defaultPresets = listOf(
        "2025-2026学年 第二学期",
        "2025-2026学年 第一学期",
        "2026-2027学年 第一学期",
        "2026-2027学年 第二学期",
        "2024-2025学年 第二学期"
    )

    val displayedSemesters = if (availableSemesters.isNotEmpty()) {
        availableSemesters.map { opt ->
            val formatted = SemesterFormatter.formatSemesterName(opt.text.ifBlank { opt.value })
            formatted.ifBlank { opt.value }
        }.distinct()
    } else {
        defaultPresets
    }

    AppGlassBottomSheet(
        show = isVisible,
        onDismissRequest = onDismiss,
        title = "当前学期设置",
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(top = innerPadding.calculateTopPadding(), bottom = 16.dp)
        ) {
            SheetLead(
                text = if (availableSemesters.isNotEmpty()) "已自动同步教务系统可选学期，点击即可切换" else "选择快速预设学期，或自定义输入学期名称",
                modifier = Modifier.padding(top = 4.dp)
            )

            displayedSemesters.forEach { semester ->
                val isSelected = currentSemester == semester ||
                        SemesterFormatter.formatSemesterName(currentSemester) == semester
                RadioButtonPreference(
                    title = semester,
                    selected = isSelected,
                    onClick = { onSelectSemester(semester) }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "自定义学期名称",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                fontSize = MiuixTheme.textStyles.body2.fontSize,
                fontWeight = FontWeight.Medium,
                color = MiuixTheme.colorScheme.primary
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppTextField(
                    value = customInput,
                    onValueChange = { customInput = it.filterNot { ch -> ch == '\n' || ch == '\r' } },
                    label = "学期名称",
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    onImeAction = {
                        val name = customInput.trim()
                        if (name.isNotBlank()) onSelectSemester(name)
                    },
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                AppGlassActionButton(
                    text = "保存",
                    onClick = {
                        val name = customInput.trim()
                        if (name.isNotBlank()) onSelectSemester(name)
                    },
                    enabled = customInput.isNotBlank(),
                    role = GlassDialogButtonRole.Primary,
                )
            }
        }
    }
}

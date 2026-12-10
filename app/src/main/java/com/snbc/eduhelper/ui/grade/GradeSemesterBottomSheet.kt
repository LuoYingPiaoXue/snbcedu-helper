package com.snbc.eduhelper.ui.grade

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.data.model.SemesterItem
import com.snbc.eduhelper.ui.common.AppGlassBottomSheet
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.preference.RadioButtonPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** Picks the semester whose grades are listed, or all of them at once. */
@Composable
fun GradeSemesterBottomSheet(
    isVisible: Boolean,
    selectedSemesterId: String,
    semesters: List<SemesterItem>,
    onDismiss: () -> Unit,
    onSelectSemester: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    AppGlassBottomSheet(
        show = isVisible,
        onDismissRequest = onDismiss,
        title = "选择查询学期",
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(top = innerPadding.calculateTopPadding(), bottom = 16.dp)
        ) {
            Text(
                text = "可选择单学期成绩或历年全部成绩",
                fontSize = MiuixTheme.textStyles.body2.fontSize,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            // "全部学期" option (semester = "")
            RadioButtonPreference(
                title = "全部学期（历年所有成绩）",
                selected = selectedSemesterId.isEmpty(),
                onClick = { onSelectSemester("") }
            )

            semesters.forEach { semester ->
                RadioButtonPreference(
                    title = semester.semesterName.ifEmpty { semester.semesterId },
                    selected = selectedSemesterId == semester.semesterId,
                    onClick = { onSelectSemester(semester.semesterId) },
                    endActions = {
                        if (semester.isCurrent) CurrentTag()
                    }
                )
            }
        }
    }
}

/** Marks the semester that is on now. */
@Composable
private fun CurrentTag() {
    val primary = MiuixTheme.colorScheme.primary
    Text(
        text = "当前",
        fontSize = MiuixTheme.textStyles.footnote2.fontSize,
        fontWeight = FontWeight.Medium,
        color = primary,
        modifier = Modifier
            .padding(end = 4.dp)
            .background(primary.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
            .padding(horizontal = 5.dp, vertical = 2.dp)
    )
}

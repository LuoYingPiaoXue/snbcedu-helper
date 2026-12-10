package com.snbc.eduhelper.ui.grade

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.ui.common.AppGlassBottomSheet
import top.yukonga.miuix.kmp.preference.RadioButtonPreference

/** Picks which of a class's attempts counts towards its grade. */
@Composable
fun GradeTypeBottomSheet(
    isVisible: Boolean,
    currentGradeType: String,
    onDismiss: () -> Unit,
    onSelectGradeType: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val options = listOf(
        "1" to "最好成绩 (重修/补考取最高分)",
        "" to "全部成绩 (包含历次所有考试)",
        "0" to "首次成绩 (初次考试得分)"
    )

    AppGlassBottomSheet(
        show = isVisible,
        onDismissRequest = onDismiss,
        title = "成绩筛选类型",
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(top = innerPadding.calculateTopPadding(), bottom = 16.dp)
        ) {
            options.forEach { (type, label) ->
                RadioButtonPreference(
                    title = label,
                    selected = currentGradeType == type,
                    onClick = { onSelectGradeType(type) }
                )
            }
        }
    }
}

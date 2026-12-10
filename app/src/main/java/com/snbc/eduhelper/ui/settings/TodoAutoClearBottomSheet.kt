package com.snbc.eduhelper.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.model.TodoAutoClearDuration
import com.snbc.eduhelper.ui.common.AppGlassBottomSheet
import com.snbc.eduhelper.ui.common.SheetLead
import top.yukonga.miuix.kmp.preference.RadioButtonPreference

/** Picks how long a finished todo stays before the app clears it. */
@Composable
fun TodoAutoClearBottomSheet(
    isVisible: Boolean,
    currentDuration: TodoAutoClearDuration,
    onDismiss: () -> Unit,
    onSelectDuration: (TodoAutoClearDuration) -> Unit,
    modifier: Modifier = Modifier
) {
    AppGlassBottomSheet(
        show = isVisible,
        onDismissRequest = onDismiss,
        title = "自动清理已完成事项",
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(top = innerPadding.calculateTopPadding(), bottom = 16.dp)
        ) {
            SheetLead(
                text = "设置已打卡完成待办事项的自动清理保留期限",
                modifier = Modifier.padding(top = 4.dp)
            )

            val options = listOf(
                Triple(TodoAutoClearDuration.NEVER, "从不自动清理", "已完成待办将永久保留在列表中"),
                Triple(TodoAutoClearDuration.IMMEDIATELY, "完成后立即清理", "打卡勾选完成后立即自动清理"),
                Triple(TodoAutoClearDuration.ONE_DAY, "完成 1 天后清理", "保留 24 小时后自动清理"),
                Triple(TodoAutoClearDuration.THREE_DAYS, "完成 3 天后清理", "保留 3 天后自动清理"),
                Triple(TodoAutoClearDuration.SEVEN_DAYS, "完成 7 天后清理", "保留 1 周后自动清理"),
                Triple(TodoAutoClearDuration.THIRTY_DAYS, "完成 30 天后清理", "保留 1 个月后自动清理")
            )

            options.forEach { (duration, title, desc) ->
                RadioButtonPreference(
                    title = title,
                    summary = desc,
                    selected = currentDuration == duration,
                    onClick = {
                        onSelectDuration(duration)
                        onDismiss()
                    }
                )
            }
        }
    }
}

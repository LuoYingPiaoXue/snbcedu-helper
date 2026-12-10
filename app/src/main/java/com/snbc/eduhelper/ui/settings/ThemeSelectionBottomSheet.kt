package com.snbc.eduhelper.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.model.ThemeMode
import com.snbc.eduhelper.ui.common.AppGlassBottomSheet
import com.snbc.eduhelper.ui.common.SheetLead
import top.yukonga.miuix.kmp.preference.RadioButtonPreference

/** Picks whether the app follows the system's light or dark appearance, or keeps one of them. */
@Composable
fun ThemeSelectionBottomSheet(
    isVisible: Boolean,
    currentTheme: ThemeMode,
    onDismiss: () -> Unit,
    onSelectTheme: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier
) {
    AppGlassBottomSheet(
        show = isVisible,
        onDismissRequest = onDismiss,
        title = "深色模式设置",
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(top = innerPadding.calculateTopPadding(), bottom = 16.dp)
        ) {
            SheetLead(
                text = "选择深浅色视觉风格或跟随系统设置自动切换",
                modifier = Modifier.padding(top = 4.dp)
            )

            val options = listOf(
                Triple(ThemeMode.FOLLOW_SYSTEM, "跟随系统", "根据系统当前外观主题自动切换深浅色"),
                Triple(ThemeMode.LIGHT, "浅色模式", "始终保持清爽明亮的浅色视觉质感"),
                Triple(ThemeMode.DARK, "深色模式", "始终保持舒适沉浸的暗夜深色质感")
            )

            options.forEach { (mode, title, desc) ->
                RadioButtonPreference(
                    title = title,
                    summary = desc,
                    selected = currentTheme == mode,
                    onClick = {
                        onSelectTheme(mode)
                        onDismiss()
                    }
                )
            }
        }
    }
}

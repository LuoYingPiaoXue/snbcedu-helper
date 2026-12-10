package com.snbc.eduhelper.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.snbc.eduhelper.BuildConfig
import com.snbc.eduhelper.model.ThemeMode

@Composable
fun AppearanceSettingsGroup(
    state: SettingsUiState,
    viewModel: SettingsViewModel,
    onNavigateToWallpaper: () -> Unit,
    modifier: Modifier = Modifier
) {
    val themeEntries = ThemeMode.entries
    val themeLabels = remember { themeEntries.map { it.title } }

    SettingsGroup(title = "界面与个性化", modifier = modifier) {
        SettingsDropdownItem(
            title = "深色模式",
            subtitle = "选择深浅色主题或跟随系统",
            items = themeLabels,
            selectedIndex = themeEntries.indexOf(state.themeMode).coerceAtLeast(0),
            onSelectedIndexChange = { index ->
                themeEntries.getOrNull(index)?.let(viewModel::setThemeMode)
            }
        )
        SettingsDivider()
        SettingsSwitchItem(
            title = "莫奈动态取色",
            subtitle = if (state.hasCustomBackground) {
                "根据当前自定义壁纸自动生成协调配色"
            } else {
                "跟随系统壁纸生成莫奈动态主题色彩"
            },
            checked = state.dynamicColorEnabled,
            onCheckedChange = viewModel::setDynamicColorEnabled
        )
        SettingsDivider()
        SettingsItem(
            title = "课表背景壁纸",
            subtitle = if (state.hasCustomBackground) {
                "已开启自定义壁纸 · 遮罩 ${(state.backgroundDimAlpha * 100).toInt()}% · 模糊 ${state.backgroundBlurRadius.toInt()}dp"
            } else {
                "自定义课表壁纸、遮罩深度与毛玻璃效果"
            },
            value = if (state.hasCustomBackground) "已开启" else "默认",
            onClick = onNavigateToWallpaper
        )
    }
}

@Composable
fun ScheduleDisplaySettingsGroup(
    state: SettingsUiState,
    viewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    SettingsGroup(title = "课表显示设置", modifier = modifier) {
        SettingsSwitchItem(
            title = "显示非本周课程",
            subtitle = "开启后在课表中以浅色展示非本周课程，关闭后仅显示本周有课的格子",
            checked = state.showNonCurrentWeekCourses,
            onCheckedChange = viewModel::setShowNonCurrentWeekCourses
        )
    }
}

@Composable
fun SemesterSettingsGroup(
    state: SettingsUiState,
    viewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    SettingsGroup(title = "学期与周次", modifier = modifier) {
        SettingsItem(
            title = "当前学期",
            subtitle = "设置当前所在学年与学期",
            value = state.semesterName,
            onClick = viewModel::showSemesterDialog
        )
        SettingsDivider()
        SettingsItem(
            title = "开学日期",
            subtitle = state.termStatusSummary,
            value = state.semesterStartDate,
            onClick = viewModel::showStartDateDialog
        )
        SettingsDivider()
        SettingsItem(
            title = "当前周校准",
            subtitle = "手动校准当前为第几周",
            value = "第 ${state.currentWeek} 周",
            onClick = viewModel::showCurrentWeekDialog
        )
        SettingsDivider()
        SettingsItem(
            title = "学期总周数",
            subtitle = "设置本学期最大周数",
            value = "${state.totalWeeks} 周",
            onClick = viewModel::showTotalWeeksDialog
        )
    }
}

@Composable
fun TimetableSettingsGroup(
    state: SettingsUiState,
    viewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    SettingsGroup(title = "作息与节次", modifier = modifier) {
        SettingsItem(
            title = "每日总节数",
            subtitle = "设置课表每日展示的总节数",
            value = "${state.totalSectionsPerDay} 节",
            onClick = viewModel::showTotalSectionsDialog
        )
        SettingsDivider()
        SettingsItem(
            title = "单节课时长",
            subtitle = "每节课的标准上课时长",
            value = "${state.defaultCourseDuration} 分钟",
            onClick = viewModel::showCourseDurationDialog
        )
        SettingsDivider()
        SettingsItem(
            title = "作息时间表编辑",
            subtitle = "自定义每节课的开始与下课时间",
            value = "${state.timeSections.size}节已配置",
            onClick = viewModel::showTimeTableEditorDialog
        )
    }
}

@Composable
fun TodoSettingsGroup(
    state: SettingsUiState,
    viewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    SettingsGroup(title = "待办偏好", modifier = modifier) {
        SettingsItem(
            title = "自动清理已完成事项",
            subtitle = "超过设定保留期限的已完成待办将自动清理",
            value = state.todoAutoClearDuration.displayName,
            onClick = viewModel::showTodoAutoClearDialog
        )
    }
}

@Composable
fun AboutSettingsGroup(
    state: SettingsUiState,
    viewModel: SettingsViewModel,
    onNavigateToAbout: () -> Unit,
    modifier: Modifier = Modifier
) {
    SettingsGroup(title = "关于软件", modifier = modifier) {
        SettingsItem(
            title = "关于此应用",
            subtitle = "商小院助手 v${BuildConfig.VERSION_NAME}",
            value = "查看",
            onClick = onNavigateToAbout
        )
    }
}

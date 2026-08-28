package com.snbc.eduhelper.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun SettingsBottomSheets(
    state: SettingsUiState,
    viewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    // Theme Mode Selection BottomSheet
    ThemeSelectionBottomSheet(
        isVisible = state.isThemeDialogVisible,
        currentTheme = state.themeMode,
        onDismiss = viewModel::hideThemeDialog,
        onSelectTheme = viewModel::setThemeMode
    )

    // Todo Auto Clear BottomSheet
    TodoAutoClearBottomSheet(
        isVisible = state.isTodoAutoClearDialogVisible,
        currentDuration = state.todoAutoClearDuration,
        onDismiss = viewModel::hideTodoAutoClearDialog,
        onSelectDuration = viewModel::setTodoAutoClearDuration
    )

    // Semester Selection BottomSheet
    SemesterSelectionBottomSheet(
        isVisible = state.isSemesterDialogVisible,
        currentSemester = state.semesterName,
        availableSemesters = state.availableSemesters,
        onDismiss = viewModel::hideSemesterDialog,
        onSelectSemester = viewModel::setSemesterName
    )

    // Start Date Picker BottomSheet
    StartDatePickerBottomSheet(
        isVisible = state.isStartDateDialogVisible,
        currentStartDate = state.semesterStartDate,
        totalWeeks = state.totalWeeks,
        onDismiss = viewModel::hideStartDateDialog,
        onSelectStartDate = viewModel::setSemesterStartDate
    )

    // Current Week Picker BottomSheet
    CurrentWeekPickerBottomSheet(
        isVisible = state.isCurrentWeekDialogVisible,
        currentWeek = state.currentWeek,
        totalWeeks = state.totalWeeks,
        onDismiss = viewModel::hideCurrentWeekDialog,
        onSelectWeek = viewModel::calibrateCurrentWeek
    )

    // Total Weeks Picker BottomSheet
    TotalWeeksPickerBottomSheet(
        isVisible = state.isTotalWeeksDialogVisible,
        currentTotalWeeks = state.totalWeeks,
        onDismiss = viewModel::hideTotalWeeksDialog,
        onSelectTotalWeeks = viewModel::setTotalWeeks
    )

    // Total Sections Picker BottomSheet
    TotalSectionsPickerBottomSheet(
        isVisible = state.isTotalSectionsDialogVisible,
        currentSections = state.totalSectionsPerDay,
        onDismiss = viewModel::hideTotalSectionsDialog,
        onSelectSections = viewModel::setTotalSections
    )

    // Course Duration Picker BottomSheet
    CourseDurationPickerBottomSheet(
        isVisible = state.isCourseDurationDialogVisible,
        currentDuration = state.defaultCourseDuration,
        onDismiss = viewModel::hideCourseDurationDialog,
        onSelectDuration = viewModel::setCourseDuration
    )

    // Timetable Editor BottomSheet
    TimeTableEditorBottomSheet(
        isVisible = state.isTimeTableEditorDialogVisible,
        timeSections = state.timeSections,
        onDismiss = viewModel::hideTimeTableEditorDialog,
        onUpdateTimeSection = viewModel::updateTimeSection,
        onResetToDefault = viewModel::resetTimeSectionsToDefault
    )

    // Educational System Login BottomSheet
    LoginBottomSheet(
        isVisible = state.isLoginDialogVisible,
        isLoading = state.isSyncing,
        errorMessage = state.loginErrorMessage,
        initialAccount = state.account,
        onDismiss = viewModel::hideLoginDialog,
        onLogin = { username, password ->
            viewModel.loginAndSync(username, password)
        }
    )

    // Student Personal Profile BottomSheet
    StudentProfileBottomSheet(
        isVisible = state.isProfileDialogVisible,
        profile = state.studentProfile,
        account = state.account,
        lastSyncTime = state.lastSyncTime,
        onDismiss = viewModel::hideProfileDialog,
        onReSync = viewModel::reSync,
        onLogout = viewModel::logout
    )
}

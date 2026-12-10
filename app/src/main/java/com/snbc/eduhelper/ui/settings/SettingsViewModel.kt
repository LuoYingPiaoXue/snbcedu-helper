package com.snbc.eduhelper.ui.settings

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.snbc.eduhelper.data.TermStatus
import com.snbc.eduhelper.data.repository.ScheduleRepository
import com.snbc.eduhelper.model.StudentProfile
import com.snbc.eduhelper.model.ThemeMode
import com.snbc.eduhelper.model.TimeSection
import com.snbc.eduhelper.model.TodoAutoClearDuration
import com.snbc.eduhelper.utils.WallpaperManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Immutable
data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.FOLLOW_SYSTEM,
    val dynamicColorEnabled: Boolean = true,
    val hasCustomBackground: Boolean = false,
    val backgroundDimAlpha: Float = 0.35f,
    val backgroundBlurRadius: Float = 0f,
    val backgroundTimestamp: Long = 0L,
    val isSavingBackground: Boolean = false,
    val account: String? = null,
    val studentProfile: StudentProfile? = null,
    val lastSyncTime: String = "未同步",
    val isLoginDialogVisible: Boolean = false,
    val isSyncing: Boolean = false,
    val loginErrorMessage: String? = null,
    val toastMessage: String? = null,
    val semesterName: String = "2025-2026学年 第二学期",
    val availableSemesters: List<com.snbc.eduhelper.data.network.SemesterOption> = emptyList(),
    val semesterStartDate: String = "2026-03-02",
    val totalWeeks: Int = 20,
    val currentWeek: Int = 1,
    val termStatus: TermStatus = TermStatus.InTerm(1),
    val termStatusSummary: String = "当前为第 1 周",
    val totalSectionsPerDay: Int = 12,
    val defaultCourseDuration: Int = 50,
    val timeSections: List<TimeSection> = emptyList(),
    val showNonCurrentWeekCourses: Boolean = false,
    val isThemeDialogVisible: Boolean = false,
    val todoAutoClearDuration: TodoAutoClearDuration = TodoAutoClearDuration.NEVER,
    val isTodoAutoClearDialogVisible: Boolean = false,
    val isSemesterDialogVisible: Boolean = false,
    val isStartDateDialogVisible: Boolean = false,
    val isCurrentWeekDialogVisible: Boolean = false,
    val isTotalWeeksDialogVisible: Boolean = false,
    val isTotalSectionsDialogVisible: Boolean = false,
    val isCourseDurationDialogVisible: Boolean = false,
    val isTimeTableEditorDialogVisible: Boolean = false,
    val isProfileDialogVisible: Boolean = false
)

@Immutable
private data class AccountThemeState(
    val account: String?,
    val studentProfile: StudentProfile?,
    val syncTime: Long,
    val themeMode: ThemeMode,
    val dynamicColorEnabled: Boolean,
    val showNonCurrent: Boolean,
    val hasCustomBg: Boolean,
    val bgDimAlpha: Float,
    val bgBlurRadius: Float,
    val bgTimestamp: Long,
    val todoAutoClearDuration: TodoAutoClearDuration
)

@Immutable
private data class SemesterState(
    val semesterName: String,
    val availableSemesters: List<com.snbc.eduhelper.data.network.SemesterOption>,
    val startDate: String,
    val totalWeeks: Int,
    val currentWeek: Int,
    val termStatus: TermStatus
)

class SettingsViewModel : ViewModel() {

    private val repository = ScheduleRepository.getInstance()
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val accountThemeFlow = combine(
                repository.accountFlow,
                repository.studentProfileFlow,
                repository.lastSyncTimeFlow,
                repository.themeModeFlow,
                repository.dynamicColorEnabledFlow,
                repository.showNonCurrentWeekCoursesFlow,
                repository.hasCustomBackgroundFlow,
                repository.backgroundDimAlphaFlow,
                repository.backgroundBlurRadiusFlow,
                repository.backgroundTimestampFlow,
                repository.todoAutoClearDurationFlow
            ) { args: Array<Any?> ->
                AccountThemeState(
                    account = args[0] as String?,
                    studentProfile = args[1] as StudentProfile?,
                    syncTime = args[2] as Long,
                    themeMode = args[3] as ThemeMode,
                    dynamicColorEnabled = args[4] as Boolean,
                    showNonCurrent = args[5] as Boolean,
                    hasCustomBg = args[6] as Boolean,
                    bgDimAlpha = args[7] as Float,
                    bgBlurRadius = args[8] as Float,
                    bgTimestamp = args[9] as Long,
                    todoAutoClearDuration = args[10] as TodoAutoClearDuration
                )
            }

            val semesterFlow = combine(
                repository.semesterNameFlow,
                repository.availableSemestersFlow,
                repository.semesterStartDateFlow,
                repository.totalWeeksFlow,
                repository.currentWeekFlow,
                repository.termStatusFlow
            ) { args: Array<Any?> ->
                @Suppress("UNCHECKED_CAST")
                SemesterState(
                    semesterName = args[0] as String,
                    availableSemesters = args[1] as List<com.snbc.eduhelper.data.network.SemesterOption>,
                    startDate = args[2] as String,
                    totalWeeks = args[3] as Int,
                    currentWeek = args[4] as Int,
                    termStatus = args[5] as TermStatus
                )
            }

            val timetableFlow = combine(
                repository.totalSectionsPerDayFlow,
                repository.defaultCourseDurationFlow,
                repository.timeSectionsFlow
            ) { total, dur, sections ->
                Triple(total, dur, sections)
            }

            combine(accountThemeFlow, semesterFlow, timetableFlow) { at, sem, (totalSections, duration, timeSections) ->
                val formattedTime = if (at.syncTime > 0) dateFormat.format(Date(at.syncTime)) else "未同步"
                val summary = when (sem.termStatus) {
                    is TermStatus.BeforeTerm -> "未开学，距开学还剩 ${sem.termStatus.daysLeft} 天"
                    is TermStatus.InTerm -> "当前为第 ${sem.currentWeek} 周"
                    is TermStatus.InFinalWeek -> "学期最后一周 (第 ${sem.currentWeek} 周)"
                    is TermStatus.AfterTerm -> "学期已结束，已结课 ${sem.termStatus.daysPassed} 天"
                }
                _uiState.update {
                    it.copy(
                        account = at.account,
                        studentProfile = at.studentProfile,
                        lastSyncTime = formattedTime,
                        themeMode = at.themeMode,
                        dynamicColorEnabled = at.dynamicColorEnabled,
                        showNonCurrentWeekCourses = at.showNonCurrent,
                        hasCustomBackground = at.hasCustomBg,
                        backgroundDimAlpha = at.bgDimAlpha,
                        backgroundBlurRadius = at.bgBlurRadius,
                        backgroundTimestamp = at.bgTimestamp,
                        todoAutoClearDuration = at.todoAutoClearDuration,
                        semesterName = sem.semesterName,
                        availableSemesters = sem.availableSemesters,
                        semesterStartDate = sem.startDate,
                        totalWeeks = sem.totalWeeks,
                        currentWeek = sem.currentWeek,
                        termStatus = sem.termStatus,
                        termStatusSummary = summary,
                        totalSectionsPerDay = totalSections,
                        defaultCourseDuration = duration,
                        timeSections = timeSections
                    )
                }
            }.collect {}
        }
    }

    fun setBackgroundDimAlpha(alpha: Float) {
        repository.setBackgroundDimAlpha(alpha)
    }

    fun setBackgroundBlurRadius(radius: Float) {
        repository.setBackgroundBlurRadius(radius)
    }

    fun applyWallpaperPreset(dimAlpha: Float, blurRadius: Float) {
        repository.setBackgroundDimAlpha(dimAlpha)
        repository.setBackgroundBlurRadius(blurRadius)
    }

    fun saveCroppedWallpaper(context: Context, bytes: ByteArray) {
        _uiState.update { it.copy(isSavingBackground = true) }
        viewModelScope.launch {
            val success = WallpaperManager.saveWallpaper(context, bytes)
            if (success) {
                repository.notifyCustomBackgroundSaved()
                _uiState.update {
                    it.copy(
                        isSavingBackground = false,
                        toastMessage = "自定义课表背景已更新"
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isSavingBackground = false,
                        toastMessage = "背景图片保存失败，请重试"
                    )
                }
            }
        }
    }

    fun clearCustomBackground() {
        repository.clearCustomBackground()
        _uiState.update { it.copy(toastMessage = "已恢复默认背景") }
    }

    fun setThemeMode(mode: ThemeMode) { repository.setThemeMode(mode) }

    fun setDynamicColorEnabled(enabled: Boolean) { repository.setDynamicColorEnabled(enabled) }

    fun showTodoAutoClearDialog() { _uiState.update { it.copy(isTodoAutoClearDialogVisible = true) } }
    fun hideTodoAutoClearDialog() { _uiState.update { it.copy(isTodoAutoClearDialogVisible = false) } }
    fun setTodoAutoClearDuration(duration: TodoAutoClearDuration) { repository.setTodoAutoClearDuration(duration) }

    fun showLoginDialog() { _uiState.update { it.copy(isLoginDialogVisible = true, loginErrorMessage = null) } }
    fun hideLoginDialog() { _uiState.update { it.copy(isLoginDialogVisible = false, loginErrorMessage = null, isSyncing = false) } }

    fun reSync() {
        val account = _uiState.value.account
        val savedPassword = repository.getSavedPassword()
        if (!account.isNullOrBlank() && !savedPassword.isNullOrBlank()) {
            loginAndSync(account, savedPassword)
        } else {
            showLoginDialog()
        }
    }

    fun loginAndSync(username: String, password: String, onSuccess: () -> Unit = {}) {
        val cleanUser = username.filterNot { it.isWhitespace() }
        val cleanPwd = password.filterNot { it == '\n' || it == '\r' }
        if (cleanUser.isBlank() || cleanPwd.isBlank()) {
            _uiState.update { it.copy(loginErrorMessage = "学号和密码均不能为空") }
            return
        }
        _uiState.update { it.copy(isSyncing = true, loginErrorMessage = null) }
        viewModelScope.launch {
            val result = repository.loginAndSync(cleanUser, cleanPwd)
            result.onSuccess { courses ->
                _uiState.update {
                    it.copy(
                        isSyncing = false,
                        isLoginDialogVisible = false,
                        loginErrorMessage = null,
                        toastMessage = "同步成功，课表已更新（共 ${courses.size} 门课程）"
                    )
                }
                onSuccess()
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isSyncing = false,
                        loginErrorMessage = error.message ?: "登录同步失败，请检查网络或密码"
                    )
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _uiState.update { it.copy(account = null, lastSyncTime = "未同步", toastMessage = "已退出教务登录") }
        }
    }

    fun clearToast() { _uiState.update { it.copy(toastMessage = null) } }
    fun showThemeDialog() { _uiState.update { it.copy(isThemeDialogVisible = true) } }
    fun hideThemeDialog() { _uiState.update { it.copy(isThemeDialogVisible = false) } }
    fun setShowNonCurrentWeekCourses(show: Boolean) { repository.setShowNonCurrentWeekCourses(show) }

    fun showSemesterDialog() { _uiState.update { it.copy(isSemesterDialogVisible = true) } }
    fun hideSemesterDialog() { _uiState.update { it.copy(isSemesterDialogVisible = false) } }
    fun setSemesterName(name: String) {
        val matchingOpt = _uiState.value.availableSemesters.firstOrNull {
            it.text == name || it.value == name || repository.formatSemesterDisplayName(it.value) == name
        }
        val semesterCode = matchingOpt?.value ?: name
        viewModelScope.launch {
            repository.switchSemester(semesterCode)
        }
        hideSemesterDialog()
    }

    fun showStartDateDialog() { _uiState.update { it.copy(isStartDateDialogVisible = true) } }
    fun hideStartDateDialog() { _uiState.update { it.copy(isStartDateDialogVisible = false) } }
    fun setSemesterStartDate(dateStr: String) { repository.setSemesterStartDate(dateStr); hideStartDateDialog() }

    fun showCurrentWeekDialog() { _uiState.update { it.copy(isCurrentWeekDialogVisible = true) } }
    fun hideCurrentWeekDialog() { _uiState.update { it.copy(isCurrentWeekDialogVisible = false) } }
    fun calibrateCurrentWeek(week: Int) { repository.calibrateCurrentWeek(week); hideCurrentWeekDialog() }

    fun showTotalWeeksDialog() { _uiState.update { it.copy(isTotalWeeksDialogVisible = true) } }
    fun hideTotalWeeksDialog() { _uiState.update { it.copy(isTotalWeeksDialogVisible = false) } }
    fun setTotalWeeks(weeks: Int) { repository.setTotalWeeks(weeks); hideTotalWeeksDialog() }

    fun showTotalSectionsDialog() { _uiState.update { it.copy(isTotalSectionsDialogVisible = true) } }
    fun hideTotalSectionsDialog() { _uiState.update { it.copy(isTotalSectionsDialogVisible = false) } }
    fun setTotalSections(count: Int) { repository.setTotalSectionsPerDay(count); hideTotalSectionsDialog() }

    fun showCourseDurationDialog() { _uiState.update { it.copy(isCourseDurationDialogVisible = true) } }
    fun hideCourseDurationDialog() { _uiState.update { it.copy(isCourseDurationDialogVisible = false) } }
    fun setCourseDuration(duration: Int) { repository.setDefaultCourseDuration(duration); hideCourseDurationDialog() }

    fun showTimeTableEditorDialog() { _uiState.update { it.copy(isTimeTableEditorDialogVisible = true) } }
    fun hideTimeTableEditorDialog() { _uiState.update { it.copy(isTimeTableEditorDialogVisible = false) } }
    fun updateTimeSection(section: Int, start: String, end: String) { repository.updateTimeSection(section, start, end) }
    fun resetTimeSectionsToDefault() { repository.resetTimeSectionsToDefault() }

    fun showProfileDialog() { _uiState.update { it.copy(isProfileDialogVisible = true) } }
    fun hideProfileDialog() { _uiState.update { it.copy(isProfileDialogVisible = false) } }
}

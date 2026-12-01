package com.snbc.eduhelper.ui.schedule

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.snbc.eduhelper.data.MockDataProvider
import com.snbc.eduhelper.data.TermStatus
import com.snbc.eduhelper.data.repository.ScheduleRepository
import com.snbc.eduhelper.model.CourseItem
import com.snbc.eduhelper.model.TimeSection
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class ScheduleUiState(
    val selectedWeek: Int = 1,
    val currentWeek: Int = 1,
    val totalWeeks: Int = 20,
    val termStatus: TermStatus = TermStatus.InTerm(1),
    val semesterStartDate: String = "2026-09-01",
    val semesterName: String = "",
    val courses: List<CourseItem> = emptyList(),
    val timeSections: List<TimeSection> = emptyList(),
    val showNonCurrentWeekCourses: Boolean = false,
    val hasCustomBackground: Boolean = false,
    val backgroundDimAlpha: Float = 0.35f,
    val backgroundBlurRadius: Float = 0f,
    val backgroundTimestamp: Long = 0L,
    val selectedCourseForDetail: CourseItem? = null,
    val conflictingCoursesForDetail: List<CourseItem> = emptyList(),
    val isBottomSheetVisible: Boolean = false,
    val isWeekPickerVisible: Boolean = false,
    val pendingReschedule: RescheduleRequest? = null
)

class ScheduleViewModel : ViewModel() {

    private val repository = ScheduleRepository.getInstance()

    private val _uiState = MutableStateFlow(
        ScheduleUiState(
            selectedWeek = 1,
            currentWeek = 1,
            totalWeeks = 20,
            termStatus = TermStatus.InTerm(1),
            semesterStartDate = "2026-09-01",
            courses = emptyList(),
            timeSections = MockDataProvider.defaultTimeSections,
            showNonCurrentWeekCourses = false
        )
    )
    val uiState: StateFlow<ScheduleUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val backgroundDataFlow = combine(
                repository.hasCustomBackgroundFlow,
                repository.backgroundDimAlphaFlow,
                repository.backgroundBlurRadiusFlow,
                repository.backgroundTimestampFlow
            ) { hasBg, dimAlpha, blurRadius, timestamp ->
                BackgroundDisplayData(hasBg, dimAlpha, blurRadius, timestamp)
            }

            val coursesAndDisplayFlow = combine(
                repository.coursesFlow,
                repository.showNonCurrentWeekCoursesFlow,
                backgroundDataFlow
            ) { courses, showNonCurrent, bg ->
                ScheduleDisplayInfo(
                    courses = courses,
                    showNonCurrent = showNonCurrent,
                    hasCustomBackground = bg.hasBg,
                    dimAlpha = bg.dimAlpha,
                    blurRadius = bg.blurRadius,
                    timestamp = bg.timestamp
                )
            }

            val semesterScheduleFlow = combine(
                repository.semesterStartDateFlow,
                repository.totalWeeksFlow,
                repository.currentWeekFlow,
                repository.timeSectionsFlow,
                repository.termStatusFlow,
                repository.semesterNameFlow
            ) { args: Array<Any?> ->
                @Suppress("UNCHECKED_CAST")
                ScheduleSemesterInfo(
                    startDate = args[0] as String,
                    totalWeeks = args[1] as Int,
                    currentWeek = args[2] as Int,
                    timeSections = args[3] as List<TimeSection>,
                    termStatus = args[4] as TermStatus,
                    semesterName = args[5] as String
                )
            }

            combine(coursesAndDisplayFlow, semesterScheduleFlow) { cd, sem ->
                _uiState.update { current ->
                    val defaultTargetWeek = if (sem.termStatus is TermStatus.BeforeTerm) 1 else sem.currentWeek.coerceIn(1, sem.totalWeeks)
                    val isStartDateChanged = current.semesterStartDate != sem.startDate && sem.startDate.isNotBlank()
                    // 当前周发生翻越 (跨周) 时自动跳回新的本周, 避免停留在旧周视图
                    val isWeekRollover = current.currentWeek != sem.currentWeek
                    val newSelectedWeek = if ((current.courses.isEmpty() && cd.courses.isNotEmpty()) || isStartDateChanged || isWeekRollover) {
                        defaultTargetWeek
                    } else {
                        current.selectedWeek.coerceIn(1, sem.totalWeeks)
                    }
                    current.copy(
                        courses = cd.courses,
                        showNonCurrentWeekCourses = cd.showNonCurrent,
                        hasCustomBackground = cd.hasCustomBackground,
                        backgroundDimAlpha = cd.dimAlpha,
                        backgroundBlurRadius = cd.blurRadius,
                        backgroundTimestamp = cd.timestamp,
                        semesterStartDate = sem.startDate,
                        totalWeeks = sem.totalWeeks,
                        currentWeek = sem.currentWeek,
                        termStatus = sem.termStatus,
                        timeSections = sem.timeSections,
                        semesterName = sem.semesterName,
                        selectedWeek = newSelectedWeek
                    )
                }
            }.collect {}
        }
    }

    fun selectWeek(week: Int) {
        if (week in 1.._uiState.value.totalWeeks) {
            _uiState.update { it.copy(selectedWeek = week) }
        }
    }

    fun nextWeek() {
        val current = _uiState.value.selectedWeek
        if (current < _uiState.value.totalWeeks) selectWeek(current + 1)
    }

    fun prevWeek() {
        val current = _uiState.value.selectedWeek
        if (current > 1) selectWeek(current - 1)
    }

    fun resetToCurrentWeek() {
        val target = if (_uiState.value.termStatus is TermStatus.BeforeTerm) 1 else _uiState.value.currentWeek
        selectWeek(target)
    }

    fun resetToWeek(week: Int = 1) {
        selectWeek(week)
    }

    fun showWeekPicker() {
        _uiState.update { it.copy(isWeekPickerVisible = true) }
    }

    fun hideWeekPicker() {
        _uiState.update { it.copy(isWeekPickerVisible = false) }
    }

    /** Goes straight to [week] from the week picker, and closes the picker. */
    fun jumpToWeek(week: Int) {
        selectWeek(week)
        hideWeekPicker()
    }

    fun showCourseDetail(course: CourseItem) {
        val allInSlot = _uiState.value.courses.filter { other ->
            if (other.id == course.id) true else course.hasConflictWith(other)
        }
        _uiState.update {
            it.copy(
                selectedCourseForDetail = course,
                conflictingCoursesForDetail = if (allInSlot.size > 1) allInSlot else emptyList(),
                isBottomSheetVisible = true
            )
        }
    }

    fun selectCourseForDetail(course: CourseItem) {
        _uiState.update { it.copy(selectedCourseForDetail = course) }
    }

    fun dismissCourseDetail() {
        _uiState.update { it.copy(isBottomSheetVisible = false) }
    }

    fun requestReschedule(request: RescheduleRequest) {
        if (request.isChanged) _uiState.update { it.copy(pendingReschedule = request) }
    }

    fun confirmReschedule() {
        val request = _uiState.value.pendingReschedule ?: return
        repository.updateCourseSchedule(
            courseId = request.course.id,
            newDayOfWeek = request.targetDayOfWeek,
            newStartSection = request.targetStartSection
        )
        _uiState.update { it.copy(pendingReschedule = null) }
    }

    fun cancelReschedule() {
        _uiState.update { it.copy(pendingReschedule = null) }
    }
}

@Immutable
private data class BackgroundDisplayData(
    val hasBg: Boolean,
    val dimAlpha: Float,
    val blurRadius: Float,
    val timestamp: Long
)

@Immutable
private data class ScheduleDisplayInfo(
    val courses: List<CourseItem>,
    val showNonCurrent: Boolean,
    val hasCustomBackground: Boolean,
    val dimAlpha: Float,
    val blurRadius: Float,
    val timestamp: Long
)

@Immutable
private data class ScheduleSemesterInfo(
    val startDate: String,
    val totalWeeks: Int,
    val currentWeek: Int,
    val timeSections: List<TimeSection>,
    val termStatus: TermStatus,
    val semesterName: String
)

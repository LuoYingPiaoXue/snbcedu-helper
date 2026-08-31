package com.snbc.eduhelper.ui.today

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.snbc.eduhelper.data.TermStatus
import com.snbc.eduhelper.data.repository.ScheduleRepository
import com.snbc.eduhelper.model.CourseItem
import com.snbc.eduhelper.model.EventType
import com.snbc.eduhelper.model.ScheduleEvent
import com.snbc.eduhelper.model.StudentProfile
import com.snbc.eduhelper.model.TimeSection
import com.snbc.eduhelper.model.TimelineItem
import com.snbc.eduhelper.model.TodoItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.snbc.eduhelper.model.ScheduleEventEntity
import java.time.LocalDate
import java.time.LocalTime

typealias ScheduleEventRepository = ScheduleRepository

@Immutable
data class TodayUiState(
    val greeting: String = "早安，同学",
    val studentProfile: StudentProfile? = null,
    val studentName: String? = null,
    val formattedDate: String = "",
    val currentWeek: Int = 1,
    val currentDayOfWeek: Int = 1,
    val termStatus: TermStatus = TermStatus.InTerm(1),
    val semesterStartDate: String = "2026-09-01",
    val nextCourse: CourseItem? = null,
    val nextCourseTimeSection: TimeSection? = null,
    val nextCourseCountdown: String = "即将上课",
    val isCourseInProgress: Boolean = false,
    val timelineItems: List<TimelineItem> = emptyList(),
    val todayCourses: List<CourseItem> = emptyList(),
    val upcomingEvents: List<ScheduleEvent> = emptyList(),
    val totalClassesCount: Int = 0,
    val pendingTodosCount: Int = 0,
    val hasCustomBackground: Boolean = false,
    val backgroundDimAlpha: Float = 0.35f,
    val backgroundBlurRadius: Float = 0f,
    val backgroundTimestamp: Long = 0L,
    val isEventEditSheetVisible: Boolean = false,
    val editingEvent: ScheduleEvent? = null,
    val isEventActionMenuVisible: Boolean = false,
    val selectedEventForAction: ScheduleEvent? = null
)

class TodayViewModel : ViewModel() {

    private val repository = ScheduleRepository.getInstance()

    private val _uiState = MutableStateFlow(TodayUiState())
    val uiState: StateFlow<TodayUiState> = _uiState.asStateFlow()

    private val _upcomingEvents = MutableStateFlow<List<ScheduleEvent>>(emptyList())
    val upcomingEvents: StateFlow<List<ScheduleEventEntity>> = _upcomingEvents.asStateFlow()

    private val tickerFlow = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(30_000L)
        }
    }

    init {
        viewModelScope.launch {
            val userItemsFlow = combine(
                repository.coursesFlow,
                repository.eventsFlow,
                repository.todosFlow,
                repository.studentProfileFlow
            ) { courses, events, todos, profile ->
                UserItemsData(courses, events, todos, profile)
            }

            val termConfigFlow = combine(
                repository.currentWeekFlow,
                repository.timeSectionsFlow,
                repository.termStatusFlow,
                repository.semesterStartDateFlow
            ) { currentWeek, timeSections, termStatus, startDate ->
                TermConfigData(currentWeek, timeSections, termStatus, startDate)
            }

            val scheduleDataFlow = combine(userItemsFlow, termConfigFlow) { items, config ->
                TodayScheduleData(
                    courses = items.courses,
                    events = items.events,
                    todos = items.todos,
                    studentProfile = items.studentProfile,
                    currentWeek = config.currentWeek,
                    timeSections = config.timeSections,
                    termStatus = config.termStatus,
                    semesterStartDate = config.semesterStartDate
                )
            }

            val backgroundDataFlow = combine(
                repository.hasCustomBackgroundFlow,
                repository.backgroundDimAlphaFlow,
                repository.backgroundBlurRadiusFlow,
                repository.backgroundTimestampFlow
            ) { hasBg, dimAlpha, blurRadius, timestamp ->
                BackgroundDisplayData(hasBg, dimAlpha, blurRadius, timestamp)
            }

            combine(scheduleDataFlow, backgroundDataFlow, tickerFlow) { sched, bg, _ ->
                refreshState(
                    courses = sched.courses,
                    events = sched.events,
                    todos = sched.todos,
                    studentProfile = sched.studentProfile,
                    currentWeek = sched.currentWeek,
                    timeSections = sched.timeSections,
                    termStatus = sched.termStatus,
                    semesterStartDate = sched.semesterStartDate,
                    hasCustomBg = bg.hasBg,
                    dimAlpha = bg.dimAlpha,
                    blurRadius = bg.blurRadius,
                    timestamp = bg.timestamp
                )
            }.collect {}
        }
    }

    private suspend fun refreshState(
        courses: List<CourseItem>,
        events: List<ScheduleEvent>,
        todos: List<TodoItem>,
        studentProfile: StudentProfile?,
        currentWeek: Int,
        timeSections: List<TimeSection>,
        termStatus: TermStatus,
        semesterStartDate: String,
        hasCustomBg: Boolean,
        dimAlpha: Float,
        blurRadius: Float,
        timestamp: Long
    ) = withContext(Dispatchers.Default) {
        val today = LocalDate.now()
        val dayOfWeek = today.dayOfWeek.value
        val weekdaysCn = listOf("", "星期一", "星期二", "星期三", "星期四", "星期五", "星期六", "星期日")

        val now = LocalTime.now()
        val hour = now.hour
        val name = studentProfile?.name?.trim()?.ifBlank { null }
        val nameSuffix = if (!name.isNullOrBlank()) "${name}同学" else "同学"
        val greeting = when (hour) {
            in 5..11 -> "早安，$nameSuffix"
            in 12..13 -> "午安，$nameSuffix"
            in 14..18 -> "下午好，$nameSuffix"
            else -> "晚上好，$nameSuffix"
        }

        val formattedDate = "${today.monthValue}月${today.dayOfMonth}日 ${weekdaysCn[dayOfWeek]}"

        val isBeforeTerm = termStatus is TermStatus.BeforeTerm
        val isAfterTerm = termStatus is TermStatus.AfterTerm

        val todayCourses = if (isBeforeTerm || isAfterTerm) {
            emptyList()
        } else {
            courses.filter { course ->
                course.dayOfWeek == dayOfWeek && course.isActiveInWeek(currentWeek)
            }.sortedBy { it.startSection }
        }

        val todayEvents = events.filter { event ->
            val eventDate = parseEventDate(event, semesterStartDate)
            if (eventDate != null) {
                eventDate == today
            } else {
                event.dayOfWeek == dayOfWeek
            }
        }

        val maxUpcomingDate = today.plusDays(30)
        val upcomingEventsList = events.mapNotNull { event ->
            val eventDate = parseEventDate(event, semesterStartDate) ?: return@mapNotNull null
            if (eventDate.isAfter(today) && !eventDate.isAfter(maxUpcomingDate)) {
                event to eventDate
            } else {
                null
            }
        }
        .sortedWith(compareBy({ it.second }, { it.first.time }))
        .map { it.first }
        .take(10)

        _upcomingEvents.value = upcomingEventsList

        val nextCourse = if (isBeforeTerm || isAfterTerm) {
            null
        } else {
            CourseTimeUtils.findNextOrCurrentCourse(todayCourses, timeSections, now)
        }
        val nextSection = if (nextCourse != null) timeSections.firstOrNull { it.section == nextCourse.startSection } else null
        val isCourseInProgress = if (nextCourse != null) {
            CourseTimeUtils.isCourseInProgress(nextCourse, timeSections, now)
        } else {
            false
        }

        val items = mutableListOf<TimelineItem>()
        todayCourses.forEach { course ->
            val section = timeSections.firstOrNull { it.section == course.startSection }
            val isFinished = CourseTimeUtils.isCourseFinished(course, timeSections, now)
            val isCurrentOrNext = course.id == nextCourse?.id
            items.add(
                TimelineItem.CourseNode(
                    course = course,
                    timeSection = section,
                    isCurrentOrNext = isCurrentOrNext,
                    isFinished = isFinished
                )
            )
        }
        todayEvents.forEach { event ->
            val eventFinished = try {
                val eventTime = LocalTime.parse(event.time)
                now.isAfter(eventTime.plusMinutes(event.durationMinutes.toLong()))
            } catch (e: Exception) {
                false
            }
            items.add(TimelineItem.EventNode(event = event, isFinished = eventFinished))
        }

        val sortedTimeline = items.sortedBy { it.sortKey }

        val countdownText = CourseTimeUtils.calculateCourseCountdownText(
            nextCourse = nextCourse,
            timeSections = timeSections,
            termStatus = termStatus,
            now = now
        )

        val pendingCount = todos.count { !it.isDone }

        _uiState.update { current ->
            current.copy(
                greeting = greeting,
                studentProfile = studentProfile,
                studentName = name,
                formattedDate = formattedDate,
                currentWeek = currentWeek,
                currentDayOfWeek = dayOfWeek,
                termStatus = termStatus,
                semesterStartDate = semesterStartDate,
                nextCourse = nextCourse,
                nextCourseTimeSection = nextSection,
                nextCourseCountdown = countdownText,
                isCourseInProgress = isCourseInProgress,
                timelineItems = sortedTimeline,
                todayCourses = todayCourses,
                upcomingEvents = upcomingEventsList,
                totalClassesCount = todayCourses.size,
                pendingTodosCount = pendingCount,
                hasCustomBackground = hasCustomBg,
                backgroundDimAlpha = dimAlpha,
                backgroundBlurRadius = blurRadius,
                backgroundTimestamp = timestamp
            )
        }
    }

    private fun parseEventDate(event: ScheduleEvent, semesterStartDate: String): LocalDate? {
        if (!event.date.isNullOrBlank()) {
            return runCatching { LocalDate.parse(event.date) }.getOrNull()
        }
        return runCatching {
            val start = LocalDate.parse(semesterStartDate)
            start.plusWeeks((event.week.coerceAtLeast(1) - 1).toLong())
                .plusDays((event.dayOfWeek.coerceIn(1, 7) - 1).toLong())
        }.getOrNull()
    }

    fun showAddEventSheet() {
        _uiState.update { it.copy(isEventEditSheetVisible = true, editingEvent = null) }
    }

    fun showEditEventSheet(event: ScheduleEvent) {
        _uiState.update {
            it.copy(
                isEventEditSheetVisible = true,
                editingEvent = event,
                isEventActionMenuVisible = false,
                selectedEventForAction = null
            )
        }
    }

    fun dismissEventSheet() {
        _uiState.update { it.copy(isEventEditSheetVisible = false, editingEvent = null) }
    }

    fun saveEvent(
        title: String,
        location: String,
        time: String,
        durationMinutes: Int,
        eventType: EventType,
        note: String?,
        date: String? = null
    ) {
        val currentEditing = _uiState.value.editingEvent
        val parsedDate = date?.let { try { LocalDate.parse(it) } catch (e: Exception) { null } }
        val dayOfWeek = when {
            parsedDate != null -> parsedDate.dayOfWeek.value
            currentEditing != null -> currentEditing.dayOfWeek
            else -> _uiState.value.currentDayOfWeek
        }
        if (currentEditing != null) {
            repository.updateEvent(
                currentEditing.copy(
                    title = title.trim(),
                    location = location.trim(),
                    time = time.trim(),
                    durationMinutes = durationMinutes,
                    eventType = eventType,
                    note = note,
                    dayOfWeek = dayOfWeek,
                    date = date
                )
            )
        } else {
            repository.addEvent(
                title = title,
                location = location,
                time = time,
                durationMinutes = durationMinutes,
                eventType = eventType,
                dayOfWeek = dayOfWeek,
                week = _uiState.value.currentWeek,
                note = note,
                date = date
            )
        }
        dismissEventSheet()
    }

    fun showEventActionMenu(event: ScheduleEvent) {
        _uiState.update { it.copy(isEventActionMenuVisible = true, selectedEventForAction = event) }
    }

    fun dismissEventActionMenu() {
        _uiState.update { it.copy(isEventActionMenuVisible = false, selectedEventForAction = null) }
    }

    fun deleteEvent(eventId: String) {
        repository.deleteEvent(eventId)
        dismissEventActionMenu()
    }
}

@Immutable
private data class UserItemsData(
    val courses: List<CourseItem>,
    val events: List<ScheduleEvent>,
    val todos: List<TodoItem>,
    val studentProfile: StudentProfile?
)

@Immutable
private data class TermConfigData(
    val currentWeek: Int,
    val timeSections: List<TimeSection>,
    val termStatus: TermStatus,
    val semesterStartDate: String
)

@Immutable
private data class TodayScheduleData(
    val courses: List<CourseItem>,
    val events: List<ScheduleEvent>,
    val todos: List<TodoItem>,
    val studentProfile: StudentProfile?,
    val currentWeek: Int,
    val timeSections: List<TimeSection>,
    val termStatus: TermStatus,
    val semesterStartDate: String
)

@Immutable
private data class BackgroundDisplayData(
    val hasBg: Boolean,
    val dimAlpha: Float,
    val blurRadius: Float,
    val timestamp: Long
)

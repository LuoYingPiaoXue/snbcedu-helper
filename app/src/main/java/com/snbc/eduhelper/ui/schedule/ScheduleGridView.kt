package com.snbc.eduhelper.ui.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snbc.eduhelper.model.CourseItem
import com.snbc.eduhelper.model.TimeSection
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import java.time.LocalDate

internal val SECTION_HEIGHT: Dp = 62.dp
private val TIME_LABEL_WIDTH: Dp = 32.dp

@Composable
fun ScheduleGridView(
    selectedWeek: Int,
    courses: List<CourseItem>,
    timeSections: List<TimeSection>,
    onCourseClick: (CourseItem) -> Unit,
    modifier: Modifier = Modifier,
    semesterStartDate: String = "2026-03-02",
    showNonCurrentWeekCourses: Boolean = false,
    onReschedule: (RescheduleRequest) -> Unit = {}
) {
    val today = remember { LocalDate.now() }
    val density = LocalDensity.current
    val dragState = rememberScheduleDragState()

    val parsedStartDate = remember(semesterStartDate) {
        try {
            LocalDate.parse(semesterStartDate)
        } catch (e: Exception) {
            LocalDate.of(2026, 3, 2)
        }
    }

    val startWeekMonday = remember(parsedStartDate) {
        val dayOfWeekValue = parsedStartDate.dayOfWeek.value
        parsedStartDate.minusDays((dayOfWeekValue - 1).toLong())
    }

    val selectedWeekMonday = remember(startWeekMonday, selectedWeek) {
        startWeekMonday.plusWeeks((selectedWeek - 1).toLong())
    }

    val weekDates: List<LocalDate> = remember(selectedWeekMonday) {
        (0..6).map { dayOffset ->
            selectedWeekMonday.plusDays(dayOffset.toLong())
        }
    }

    val daysOfWeek = listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")

    Column(modifier = modifier.fillMaxSize()) {
        // Week Header - fully transparent matching the time column style
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Transparent)
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Month Cell
            Column(
                modifier = Modifier.width(TIME_LABEL_WIDTH),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "${selectedWeekMonday.monthValue}月",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MiuixTheme.colorScheme.onSurface
                )
            }

            // 7 Days
            daysOfWeek.forEachIndexed { index, day ->
                val date = weekDates[index]
                val isToday = date == today
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 1.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isToday) MiuixTheme.colorScheme.primary.copy(alpha = 0.12f) else Color.Transparent)
                        .padding(vertical = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = day,
                        fontSize = 11.sp,
                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                        color = if (isToday) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${date.dayOfMonth}日",
                        fontSize = 9.sp,
                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                        color = if (isToday) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                    )
                }
            }
        }

        // Grid Scrollable Body
        Row(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 96.dp)
        ) {
            // Left Time Column (1..12 sections)
            Column(modifier = Modifier.width(TIME_LABEL_WIDTH)) {
                timeSections.forEach { section ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(SECTION_HEIGHT),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${section.section}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MiuixTheme.colorScheme.onSurface
                            )
                            Text(
                                text = section.startTime,
                                fontSize = 8.sp,
                                color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.70f),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = section.endTime,
                                fontSize = 8.sp,
                                color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.70f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // 7 Days Course Columns
            val coursesByDay = remember(courses) {
                courses.groupBy { it.dayOfWeek }
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .onGloballyPositioned { layoutCoordinates ->
                        dragState.colWidthPx = layoutCoordinates.size.width / 7f
                        dragState.secHeightPx = with(density) { SECTION_HEIGHT.toPx() }
                        dragState.totalSections = timeSections.size
                    }
            ) {
                (1..7).forEach { dayIndex ->
                    val dayCourses = coursesByDay[dayIndex] ?: emptyList()
                    val dayDate = weekDates.getOrNull(dayIndex - 1)
                    DayCourseColumn(
                        dayIndex = dayIndex,
                        dayDate = dayDate,
                        today = today,
                        selectedWeek = selectedWeek,
                        courses = dayCourses,
                        showNonCurrentWeekCourses = showNonCurrentWeekCourses,
                        totalSections = timeSections.size,
                        onCourseClick = onCourseClick,
                        modifier = Modifier.weight(1f),
                        dragState = dragState,
                        onReschedule = onReschedule
                    )
                }
            }
        }
    }
}

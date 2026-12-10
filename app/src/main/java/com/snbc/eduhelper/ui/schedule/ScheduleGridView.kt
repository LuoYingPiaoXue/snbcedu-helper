package com.snbc.eduhelper.ui.schedule

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snbc.eduhelper.model.CourseItem
import com.snbc.eduhelper.model.TimeSection
import com.snbc.eduhelper.ui.theme.AppThemeState
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.squircle.squircleSurface
import top.yukonga.miuix.kmp.theme.MiuixTheme
import java.time.LocalDate

private val WEEKDAYS = listOf("一", "二", "三", "四", "五", "六", "日")
private val MONTHS = listOf(
    "JAN", "FEB", "MAR", "APR", "MAY", "JUN", "JUL", "AUG", "SEP", "OCT", "NOV", "DEC"
)

/**
 * One week of the timetable.
 *
 * Under a row of days sits the grid: a column of periods down the left, then a column for each
 * weekday with the classes that fall on it laid over dashed cell lines.
 *
 * The periods share out the height the days leave them, so on a tall enough screen the whole day
 * shows at once. Where it does not fit, the days stay put while the grid scrolls under them.
 *
 * @param selectedWeek Which week of the term is on show.
 * @param semesterStartDate First Monday of the term, which places each day of the week.
 * @param showNonCurrentWeekCourses Whether to also draw the classes that do not run this week.
 * @param onReschedule Receives a request when a class is dragged to another slot.
 */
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
    val dragState = rememberScheduleDragState()
    val colors = MiuixTheme.colorScheme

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

    Column(modifier = modifier.fillMaxSize()) {
        // Days of the week, over the month the week starts in.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .width(TIME_LABEL_WIDTH)
                    .padding(start = 8.dp, end = 2.dp)
            ) {
                BareText(
                    text = "${selectedWeekMonday.monthValue}",
                    color = colors.onSurface,
                    fontSize = MiuixTheme.textStyles.title3.fontSize,
                    fontWeight = FontWeight.Medium
                )
                BareText(
                    text = MONTHS[selectedWeekMonday.monthValue - 1],
                    color = secondaryTextColor(),
                    fontSize = MiuixTheme.textStyles.footnote2.fontSize,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.5.sp
                )
            }

            WEEKDAYS.forEachIndexed { index, day ->
                val date = weekDates[index]
                val isToday = date == today
                val isDark = AppThemeState.isDarkTheme()
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .then(
                                if (isToday) {
                                    Modifier.squircleSurface(
                                        color = colors.primary.copy(alpha = if (isDark) 0.24f else 0.12f),
                                        cornerRadius = 10.dp
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        BareText(
                            text = day,
                            color = if (isToday) colors.primary else colors.onSurface,
                            fontSize = MiuixTheme.textStyles.body1.fontSize,
                            fontWeight = if (isToday) FontWeight.Medium else FontWeight.Normal
                        )
                        BareText(
                            text = "${date.dayOfMonth}",
                            color = if (isToday) colors.primary else secondaryTextColor(),
                            fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                            fontWeight = if (isToday) FontWeight.Medium else FontWeight.Normal
                        )
                    }
                }
            }
        }

        HorizontalDivider()

        BoxWithConstraints(modifier = Modifier.fillMaxWidth().weight(1f)) {
            val sectionCount = timeSections.size.coerceAtLeast(1)
            // Each period takes an even share of the day, less the room the dock needs, and no
            // less than a height the classes still fit in.
            val sectionHeight = ((maxHeight - dockClearance()) / sectionCount)
                .coerceAtLeast(MinSectionHeight)

            ScheduleGridBody(
                sectionHeight = sectionHeight,
                selectedWeek = selectedWeek,
                courses = courses,
                timeSections = timeSections,
                weekDates = weekDates,
                today = today,
                showNonCurrentWeekCourses = showNonCurrentWeekCourses,
                onCourseClick = onCourseClick,
                onReschedule = onReschedule,
                dragState = dragState
            )
        }
    }
}

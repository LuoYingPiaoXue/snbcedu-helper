package com.snbc.eduhelper.ui.schedule

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snbc.eduhelper.model.CourseItem
import com.snbc.eduhelper.model.TimeSection
import com.snbc.eduhelper.ui.theme.AppThemeState
import top.yukonga.miuix.kmp.glass.GlassNavigationBarDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme
import java.time.LocalDate

/** Width of the column of periods down the left. The row of days leaves the same room. */
internal val TIME_LABEL_WIDTH: Dp = 46.dp

/**
 * Shortest a period is drawn. A day that does not fit at it keeps it and scrolls, rather than
 * squeeze the classes down until their names and rooms no longer fit.
 */
internal val MinSectionHeight: Dp = 58.dp

/**
 * Room to leave under the grid for the floating dock, with a little air above it.
 *
 * The dock is [GlassNavigationBar] laid out at the bottom of the page. Its height is known, and
 * under it, it leaves the system's navigation bar, by the same rule as the bar itself applies, so
 * that a day which fits whole clears the dock on any navigation bar.
 */
@Composable
internal fun dockClearance(): Dp {
    val density = LocalDensity.current
    val systemBottom = with(density) { WindowInsets.navigationBars.getBottom(density).toDp() }
    val underDock = when {
        systemBottom <= 16.dp -> 20.dp
        systemBottom >= 28.dp -> systemBottom
        else -> 12.dp + systemBottom
    }
    return GlassNavigationBarDefaults.Height + underDock + 12.dp
}

/**
 * The grid under the row of days: a column of periods down the left, then a column for each
 * weekday with the classes that fall on it laid over dashed cell lines.
 *
 * @param sectionHeight How tall each period is.
 * @param selectedWeek Which week of the term is on show.
 * @param weekDates The seven days of that week, Monday first.
 * @param today Washed over its own column, under the cell lines.
 * @param showNonCurrentWeekCourses Whether to also draw the classes that do not run this week.
 * @param onReschedule Receives a request when a class is dragged to another slot.
 */
@Composable
internal fun ScheduleGridBody(
    sectionHeight: Dp,
    selectedWeek: Int,
    courses: List<CourseItem>,
    timeSections: List<TimeSection>,
    weekDates: List<LocalDate>,
    today: LocalDate,
    showNonCurrentWeekCourses: Boolean,
    onCourseClick: (CourseItem) -> Unit,
    onReschedule: (RescheduleRequest) -> Unit,
    dragState: ScheduleDragState,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val colors = MiuixTheme.colorScheme
    val coursesByDay = remember(courses) {
        courses.groupBy { it.dayOfWeek }
    }
    val gridLineColor = colors.dividerLine
    val todayTint = colors.primary.copy(alpha = if (AppThemeState.isDarkTheme()) 0.10f else 0.07f)

    Row(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = dockClearance())
    ) {
        // Left Time Column: each period's number, then when it starts and ends.
        Column(modifier = Modifier.width(TIME_LABEL_WIDTH)) {
            timeSections.forEach { section ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(sectionHeight)
                        .padding(start = 8.dp, end = 2.dp, top = 4.dp)
                ) {
                    BareText(
                        text = "${section.section}",
                        color = colors.onSurface,
                        fontSize = 14.sp,
                        lineHeight = 17.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false,
                    )
                    BareText(
                        text = section.startTime,
                        color = secondaryTextColor(),
                        fontSize = 10.sp,
                        lineHeight = 12.sp,
                        letterSpacing = (-0.2).sp,
                        textAlign = TextAlign.Start,
                        maxLines = 1,
                        softWrap = false,
                    )
                    BareText(
                        text = section.endTime,
                        color = secondaryTextColor(),
                        fontSize = 10.sp,
                        lineHeight = 12.sp,
                        letterSpacing = (-0.2).sp,
                        textAlign = TextAlign.Start,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }

        // 7 Days Course Columns, over the dashed lines of their cells.
        Box(
            modifier = Modifier
                .weight(1f)
                .onGloballyPositioned { layoutCoordinates ->
                    dragState.colWidthPx = layoutCoordinates.size.width / 7f
                    dragState.secHeightPx = with(density) { sectionHeight.toPx() }
                    dragState.totalSections = timeSections.size
                }
                .drawBehind {
                    // Today's tint goes down first, so the cell lines stay visible over it.
                    val columnWidth = size.width / 7f
                    val todayIndex = weekDates.indexOf(today)
                    if (todayIndex >= 0) {
                        drawRect(
                            color = todayTint,
                            topLeft = Offset(columnWidth * todayIndex, 0f),
                            size = Size(columnWidth, size.height)
                        )
                    }
                    drawGridLines(
                        sections = timeSections.size,
                        sectionHeight = sectionHeight,
                        color = gridLineColor
                    )
                }
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                (1..7).forEach { dayIndex ->
                    DayCourseColumn(
                        dayIndex = dayIndex,
                        sectionHeight = sectionHeight,
                        selectedWeek = selectedWeek,
                        courses = coursesByDay[dayIndex] ?: emptyList(),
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

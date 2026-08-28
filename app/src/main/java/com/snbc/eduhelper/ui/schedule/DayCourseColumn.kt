package com.snbc.eduhelper.ui.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.snbc.eduhelper.model.CourseItem
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import java.time.LocalDate

@Composable
fun DayCourseColumn(
    dayIndex: Int,
    dayDate: LocalDate?,
    today: LocalDate,
    selectedWeek: Int,
    courses: List<CourseItem>,
    showNonCurrentWeekCourses: Boolean,
    totalSections: Int,
    onCourseClick: (CourseItem) -> Unit,
    modifier: Modifier = Modifier,
    dragState: ScheduleDragState? = null,
    onReschedule: (RescheduleRequest) -> Unit = {}
) {
    val isToday = dayDate == today

    // Memoize collision resolution & course list filtering
    val renderedCourses = remember(courses, selectedWeek, showNonCurrentWeekCourses) {
        val candidateCourses = if (showNonCurrentWeekCourses) {
            courses
        } else {
            courses.filter { it.isActiveInWeek(selectedWeek) }
        }

        val list = mutableListOf<RenderedCourseGroup>()
        val sortedCourses = candidateCourses.sortedWith(
            compareByDescending<CourseItem> { it.isActiveInWeek(selectedWeek) }
                .thenBy { it.startSection }
        )
        val occupiedSections = mutableSetOf<Int>()

        sortedCourses.forEach { course ->
            val courseSections = (course.startSection..course.endSection).toSet()
            val overlaps = (occupiedSections intersect courseSections).isNotEmpty()
            val conflictingInSlot = candidateCourses.filter { other ->
                if (other.id == course.id) true else course.hasConflictWith(other)
            }
            val hasConflict = conflictingInSlot.size > 1

            if (!overlaps) {
                list.add(
                    RenderedCourseGroup(
                        primaryCourse = course,
                        allConflictingCourses = conflictingInSlot,
                        hasConflict = hasConflict
                    )
                )
                occupiedSections.addAll(courseSections)
            }
        }
        list
    }

    val isDraggingInThisDay = dragState?.isDragging == true && dragState.draggingCourse?.dayOfWeek == dayIndex

    Box(
        modifier = modifier
            .height(SECTION_HEIGHT * totalSections)
            .background(if (isToday) MiuixTheme.colorScheme.primary.copy(alpha = 0.08f) else Color.Transparent)
            .zIndex(if (isDraggingInThisDay) 99f else 0f)
    ) {
        // Grid subtle border indicators
        Column(modifier = Modifier.fillMaxSize()) {
            repeat(totalSections) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(SECTION_HEIGHT)
                        .padding(vertical = 0.5.dp)
                        .background(MiuixTheme.colorScheme.onSurface.copy(alpha = 0.02f))
                )
            }
        }

        // Drop Target Cell Highlight Placeholder (isolated subcomponent)
        if (dragState != null) {
            DropTargetIndicator(
                dayIndex = dayIndex,
                dragState = dragState
            )
        }

        // Render course cards
        renderedCourses.forEach { group ->
            val course = group.primaryCourse
            val isActive = course.isActiveInWeek(selectedWeek)
            val topOffset = SECTION_HEIGHT * (course.startSection - 1)
            val cardHeight = SECTION_HEIGHT * course.sectionCount
            val isDraggingThisCourse = dragState?.isDragging == true && dragState.draggingCourse?.id == course.id

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(cardHeight)
                    .offset(y = topOffset)
                    .zIndex(if (isDraggingThisCourse) 99f else 0f)
            ) {
                CourseGridItem(
                    course = course,
                    isSelectedWeekActive = isActive,
                    hasConflict = group.hasConflict,
                    conflictCount = group.allConflictingCourses.size,
                    onClick = remember(course) { { onCourseClick(course) } },
                    dragState = dragState,
                    onReschedule = onReschedule
                )
            }
        }
    }
}

private data class RenderedCourseGroup(
    val primaryCourse: CourseItem,
    val allConflictingCourses: List<CourseItem>,
    val hasConflict: Boolean
)

@Composable
private fun DropTargetIndicator(
    dayIndex: Int,
    dragState: ScheduleDragState
) {
    if (dragState.isDragging && dragState.targetDayOfWeek == dayIndex) {
        val draggingCount = dragState.draggingCourse?.sectionCount ?: 2
        val targetTopOffset = SECTION_HEIGHT * (dragState.targetStartSection - 1)
        val targetHeight = SECTION_HEIGHT * draggingCount

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(targetHeight)
                .offset(y = targetTopOffset)
                .padding(1.5.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MiuixTheme.colorScheme.primary.copy(alpha = 0.20f))
                .border(
                    width = 1.5.dp,
                    color = MiuixTheme.colorScheme.primary,
                    shape = RoundedCornerShape(8.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "调整至此",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MiuixTheme.colorScheme.primary
                )
                Text(
                    text = "第${dragState.targetStartSection}-${dragState.targetStartSection + draggingCount - 1}节",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Medium,
                    color = MiuixTheme.colorScheme.primary.copy(alpha = 0.85f)
                )
            }
        }
    }
}

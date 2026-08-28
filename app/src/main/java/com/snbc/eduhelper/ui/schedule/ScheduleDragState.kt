package com.snbc.eduhelper.ui.schedule

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import com.snbc.eduhelper.model.CourseItem

@Immutable
data class RescheduleRequest(
    val course: CourseItem,
    val targetDayOfWeek: Int,
    val targetStartSection: Int
) {
    val isChanged: Boolean
        get() = targetDayOfWeek != course.dayOfWeek || targetStartSection != course.startSection

    val targetEndSection: Int
        get() = targetStartSection + course.sectionCount - 1
}

class ScheduleDragState {
    var draggingCourse by mutableStateOf<CourseItem?>(null)
        private set

    var dragOffset by mutableStateOf(Offset.Zero)
        private set

    var targetDayOfWeek by mutableIntStateOf(1)
        private set

    var targetStartSection by mutableIntStateOf(1)
        private set

    var isDragging by mutableStateOf(false)
        private set

    var colWidthPx by mutableFloatStateOf(0f)
    var secHeightPx by mutableFloatStateOf(0f)
    var totalSections by mutableIntStateOf(12)

    fun startDrag(course: CourseItem) {
        draggingCourse = course
        isDragging = true
        dragOffset = Offset.Zero
        targetDayOfWeek = course.dayOfWeek
        targetStartSection = course.startSection
    }

    fun onDrag(dragAmount: Offset) {
        val course = draggingCourse ?: return
        dragOffset += dragAmount

        if (colWidthPx > 0f && secHeightPx > 0f) {
            val originX = (course.dayOfWeek - 1) * colWidthPx
            val originY = (course.startSection - 1) * secHeightPx

            val currentCenterX = originX + dragOffset.x + (colWidthPx / 2f)
            val currentTopY = originY + dragOffset.y

            val computedDay = kotlin.math.floor(currentCenterX / colWidthPx).toInt() + 1
            val computedSection = kotlin.math.floor((currentTopY + secHeightPx * 0.4f) / secHeightPx).toInt() + 1

            val maxStartSection = (totalSections - course.sectionCount + 1).coerceAtLeast(1)

            targetDayOfWeek = computedDay.coerceIn(1, 7)
            targetStartSection = computedSection.coerceIn(1, maxStartSection)
        }
    }

    fun endDrag(onReschedule: (RescheduleRequest) -> Unit) {
        val course = draggingCourse
        if (course != null) {
            val request = RescheduleRequest(course, targetDayOfWeek, targetStartSection)
            if (request.isChanged) {
                onReschedule(request)
            }
        }
        cancelDrag()
    }

    fun cancelDrag() {
        draggingCourse = null
        isDragging = false
        dragOffset = Offset.Zero
    }
}

@Composable
fun rememberScheduleDragState(): ScheduleDragState {
    return remember { ScheduleDragState() }
}

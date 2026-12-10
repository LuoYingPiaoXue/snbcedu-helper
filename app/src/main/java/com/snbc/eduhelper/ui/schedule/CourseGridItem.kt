package com.snbc.eduhelper.ui.schedule

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.snbc.eduhelper.model.CourseItem
import com.snbc.eduhelper.ui.theme.AppThemeState
import com.snbc.eduhelper.ui.theme.CoursePalette
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.squircle.squircleSurface
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * A class in the timetable grid. Tap it for its details; hold it and drag to move it.
 *
 * @param isSelectedWeekActive Whether the class runs in the week on show.
 * @param hasConflict Whether another class shares its slot; [conflictCount] says how many.
 * @param dragState Tracks a class being moved, when the grid accepts moves.
 */
@Composable
fun CourseGridItem(
    course: CourseItem,
    isSelectedWeekActive: Boolean,
    hasConflict: Boolean,
    conflictCount: Int = 1,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    dragState: ScheduleDragState? = null,
    onReschedule: (RescheduleRequest) -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current
    val isDark = AppThemeState.isDarkTheme()
    val style = CoursePalette.getCourseStyle(
        index = course.colorIndex,
        isDimmed = !isSelectedWeekActive
    )

    val isDraggingThis = dragState?.isDragging == true && dragState.draggingCourse?.id == course.id
    val cardCorner = 9.dp
    val cardShape = remember { GlassShape(cardCorner) }
    var isPressed by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = when {
            isDraggingThis -> 1.05f
            isPressed -> 0.95f
            else -> 1.0f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "CourseItemScale"
    )

    val isAdjusted = course.isCustomModified && isSelectedWeekActive && !hasConflict

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(1.5.dp)
            .zIndex(if (isDraggingThis) 99f else 0f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (isDraggingThis) 0.88f else 1.0f
                translationX = if (isDraggingThis) dragState.dragOffset.x else 0f
                translationY = if (isDraggingThis) dragState.dragOffset.y else 0f
                shadowElevation = if (isDraggingThis) 16.dp.toPx() else 0f
                shape = cardShape
                clip = true
            }
            .squircleSurface(color = style.background, cornerRadius = cardCorner)
            .border(
                width = if (isDraggingThis) 1.5.dp else if (isSelectedWeekActive) 1.dp else 0.5.dp,
                color = if (isDraggingThis) MiuixTheme.colorScheme.primary else style.border,
                shape = cardShape
            )
            .pointerInput(course.id, dragState) {
                if (dragState != null) {
                    detectDragGesturesAfterLongPress(
                        onDragStart = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            dragState.startDrag(course)
                        },
                        onDragEnd = {
                            dragState.endDrag(onReschedule)
                        },
                        onDragCancel = {
                            dragState.cancelDrag()
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            dragState.onDrag(dragAmount)
                        }
                    )
                }
            }
            .pointerInput(course.id) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    },
                    onTap = {
                        if (dragState?.isDragging != true) {
                            onClick()
                        }
                    }
                )
            }
            .padding(horizontal = 2.5.dp, vertical = 3.5.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Course Name. How many lines it may take follows from what is left above the room.
            Text(
                text = course.name,
                modifier = Modifier.fillMaxWidth(),
                fontSize = if (course.sectionCount == 1) 10.sp else 10.5.sp,
                lineHeight = 12.5.sp,
                letterSpacing = (-0.15).sp,
                fontWeight = if (isSelectedWeekActive) FontWeight.Medium else FontWeight.Normal,
                color = style.text,
                textAlign = TextAlign.Center,
                maxLines = when {
                    course.sectionCount >= 3 -> 6
                    course.sectionCount == 2 -> 3
                    else -> 2
                },
                overflow = TextOverflow.Ellipsis
            )

            // The room, and on a long class the teacher, sit at the bottom of the block whatever
            // the name takes up above them.
            Spacer(modifier = Modifier.weight(1f))

            if (course.sectionCount >= 3 && course.teacher.isNotBlank()) {
                Text(
                    text = course.teacher,
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 9.sp,
                    color = style.text.copy(alpha = if (isSelectedWeekActive) 0.72f else 0.58f),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(1.dp))
            }

            // A single-period block has room for two lines of it; a taller one can spare more.
            if (course.room.isNotBlank()) {
                Text(
                    text = course.room,
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 9.sp,
                    lineHeight = 11.sp,
                    color = style.text.copy(alpha = if (isSelectedWeekActive) 0.85f else 0.70f),
                    textAlign = TextAlign.Center,
                    maxLines = if (course.sectionCount == 1) 2 else 4,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Marks, in the top end corner where they keep clear of the room at the bottom.
        if (hasConflict || !isSelectedWeekActive || course.isCustomModified) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .clip(GlassShape(topStart = 0.dp, topEnd = cardCorner, bottomEnd = 0.dp, bottomStart = 8.dp))
                    .background(
                        if (isAdjusted) {
                            MiuixTheme.colorScheme.primary.copy(alpha = 0.20f)
                        } else {
                            Color.White.copy(alpha = if (isDark) 0.16f else 0.60f)
                        }
                    )
                    .padding(horizontal = 3.5.dp, vertical = 1.dp),
                    verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when {
                        !isSelectedWeekActive -> "非本周"
                        hasConflict && conflictCount > 1 -> "重叠($conflictCount)"
                        hasConflict -> "重叠"
                        else -> "已微调"
                    },
                    fontSize = 8.sp,
                    fontWeight = if (isSelectedWeekActive) FontWeight.Medium else FontWeight.Normal,
                    color = if (isAdjusted) MiuixTheme.colorScheme.primary else style.badge
                )
            }
        }
    }
}

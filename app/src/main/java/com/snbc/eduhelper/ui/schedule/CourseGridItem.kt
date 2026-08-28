package com.snbc.eduhelper.ui.schedule

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.snbc.eduhelper.model.CourseItem
import com.snbc.eduhelper.ui.theme.CoursePalette
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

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
    val style = CoursePalette.getCourseStyle(
        index = course.colorIndex,
        isDimmed = !isSelectedWeekActive
    )

    val isDraggingThis = dragState?.isDragging == true && dragState.draggingCourse?.id == course.id
    val cardShape = RoundedCornerShape(10.dp)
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
            .clip(cardShape)
            .background(style.background)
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
            .padding(horizontal = 4.dp, vertical = 3.5.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Course Name
            Text(
                text = course.name,
                fontSize = 11.sp,
                lineHeight = 13.sp,
                fontWeight = if (isSelectedWeekActive) FontWeight.Bold else FontWeight.Normal,
                color = style.text,
                maxLines = if (course.sectionCount >= 3) 4 else 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            // Classroom
            Text(
                text = "@${course.room}",
                fontSize = 9.sp,
                lineHeight = 11.sp,
                fontWeight = if (isSelectedWeekActive) FontWeight.Medium else FontWeight.Normal,
                color = if (isSelectedWeekActive) style.text.copy(alpha = 0.90f) else style.text.copy(alpha = 0.75f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (course.sectionCount >= 3) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = course.teacher,
                    fontSize = 9.sp,
                    color = if (isSelectedWeekActive) style.text.copy(alpha = 0.75f) else style.text.copy(alpha = 0.6f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Badges
        if (hasConflict || !isSelectedWeekActive || course.isCustomModified) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        if (course.isCustomModified && isSelectedWeekActive && !hasConflict) {
                            MiuixTheme.colorScheme.primary.copy(alpha = 0.20f)
                        } else if (!isSelectedWeekActive) {
                            style.badge.copy(alpha = 0.15f)
                        } else {
                            style.badge.copy(alpha = 0.25f)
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
                        course.isCustomModified -> "已微调"
                        else -> ""
                    },
                    fontSize = 8.sp,
                    fontWeight = if (isSelectedWeekActive) FontWeight.Bold else FontWeight.Medium,
                    color = if (course.isCustomModified && isSelectedWeekActive && !hasConflict) {
                        MiuixTheme.colorScheme.primary
                    } else {
                        style.badge
                    }
                )
            }
        }
    }
}

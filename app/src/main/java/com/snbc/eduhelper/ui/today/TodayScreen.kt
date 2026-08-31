package com.snbc.eduhelper.ui.today

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.model.CourseItem
import com.snbc.eduhelper.ui.common.liquidGlass
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Add
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun TodayScreen(
    viewModel: TodayViewModel,
    onCourseClick: (CourseItem) -> Unit,
    onNavigateToTodo: () -> Unit,
    onPreviewWeek1Click: () -> Unit = {},
    onViewHistoryScheduleClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "greeting_header") {
                TodayGreetingHeader(
                    greeting = state.greeting,
                    formattedDate = state.formattedDate,
                    currentWeek = state.currentWeek,
                    termStatus = state.termStatus,
                    classesCount = state.totalClassesCount,
                    pendingTodosCount = state.pendingTodosCount,
                    onTodoCapsuleClick = onNavigateToTodo
                )
            }

            item(key = "next_class_card") {
                NextClassCard(
                    course = state.nextCourse,
                    timeSection = state.nextCourseTimeSection,
                    countdown = state.nextCourseCountdown,
                    termStatus = state.termStatus,
                    semesterStartDate = state.semesterStartDate,
                    isCourseInProgress = state.isCourseInProgress,
                    onPreviewWeek1Click = onPreviewWeek1Click,
                    onViewHistoryScheduleClick = onViewHistoryScheduleClick
                )
            }

            item(key = "today_timeline") {
                TodayTimeline(
                    items = state.timelineItems,
                    termStatus = state.termStatus,
                    onCourseClick = onCourseClick,
                    onEventClick = viewModel::showEditEventSheet,
                    onEventLongClick = viewModel::showEventActionMenu
                )
            }

            item(key = "upcoming_events") {
                UpcomingEventsSection(
                    upcomingEvents = state.upcomingEvents,
                    semesterStartDate = state.semesterStartDate,
                    onEventClick = viewModel::showEditEventSheet,
                    onEventLongClick = viewModel::showEventActionMenu,
                    onDeleteEvent = viewModel::deleteEvent
                )
            }
        }

        // Liquid Glass Circular Floating Action Button (FAB) for adding Schedule Events
        TodayFloatingActionButton(
            onClick = viewModel::showAddEventSheet,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 96.dp)
        )

        // Add / Edit Schedule Event BottomSheet
        EventEditBottomSheet(
            isVisible = state.isEventEditSheetVisible,
            event = state.editingEvent,
            onDismiss = viewModel::dismissEventSheet,
            onSave = viewModel::saveEvent
        )

        // Event Long Press Action Menu Dialog
        EventActionMenuDialog(
            event = state.selectedEventForAction,
            isVisible = state.isEventActionMenuVisible,
            onDismiss = viewModel::dismissEventActionMenu,
            onEdit = viewModel::showEditEventSheet,
            onDelete = viewModel::deleteEvent
        )
    }
}

@Composable
private fun TodayFloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "TodayFabScale"
    )

    val circleShape = CircleShape

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = 12.dp,
                shape = circleShape,
                spotColor = MiuixTheme.colorScheme.primary.copy(alpha = 0.45f),
                ambientColor = MiuixTheme.colorScheme.primary.copy(alpha = 0.25f)
            )
            .size(56.dp)
            .clip(circleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .liquidGlass(
                shape = circleShape,
                tint = MiuixTheme.colorScheme.primary,
                tintAlpha = 0.85f,
                blurRadius = 16.dp,
                borderWidth = 1.2.dp,
                borderColor = Color.White.copy(alpha = 0.60f),
                hasLensRefraction = true
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = MiuixIcons.Add,
            contentDescription = "添加日程",
            tint = MiuixTheme.colorScheme.onPrimary,
            modifier = Modifier.size(28.dp)
        )
    }
}

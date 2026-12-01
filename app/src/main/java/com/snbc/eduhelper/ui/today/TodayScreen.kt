package com.snbc.eduhelper.ui.today

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.data.TermStatus
import com.snbc.eduhelper.model.CourseItem
import com.snbc.eduhelper.model.ScheduleEvent
import com.snbc.eduhelper.ui.common.AppPage
import com.snbc.eduhelper.ui.common.ItemActionDialog
import com.snbc.eduhelper.ui.common.PageFab
import com.snbc.eduhelper.ui.common.isScrolledBack
import com.snbc.eduhelper.ui.common.pageScroll
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior

@Composable
fun TodayScreen(
    viewModel: TodayViewModel,
    onCourseClick: (CourseItem) -> Unit,
    onPreviewWeek1Click: () -> Unit = {},
    onViewHistoryScheduleClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val scrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()

    Box(modifier = modifier.fillMaxSize()) {
        AppPage(
            title = "今日",
            largeTitle = state.greeting,
            subtitle = todaySubtitle(state),
            scrollBehavior = scrollBehavior,
            isContentScrolled = isScrolledBack(listState)
        ) { innerPadding ->
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .pageScroll(scrollBehavior),
                overscrollEffect = null,
                contentPadding = PaddingValues(
                    top = innerPadding.calculateTopPadding(),
                    bottom = 96.dp
                )
            ) {
                item(key = "next_class_card") {
                    NextClassCard(
                        course = state.nextCourse,
                        timeSection = state.nextCourseTimeSection,
                        countdown = state.nextCourseCountdown,
                        termStatus = state.termStatus,
                        semesterStartDate = state.semesterStartDate,
                        isCourseInProgress = state.isCourseInProgress,
                        onPreviewWeek1Click = onPreviewWeek1Click,
                        onViewHistoryScheduleClick = onViewHistoryScheduleClick,
                        modifier = Modifier.padding(top = 4.dp)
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
        }

        // Add / Edit Schedule Event BottomSheet
        EventEditBottomSheet(
            isVisible = state.isEventEditSheetVisible,
            event = state.editingEvent,
            onDismiss = viewModel::dismissEventSheet,
            onSave = viewModel::saveEvent
        )

        // Event Long Press Action Menu Dialog
        val actionEvent = state.selectedEventForAction
        ItemActionDialog(
            show = state.isEventActionMenuVisible && actionEvent != null,
            title = "日程操作",
            itemTitle = actionEvent?.title.orEmpty(),
            itemSummary = actionEvent?.let(::eventSummary).orEmpty(),
            editLabel = "编辑日程",
            deleteLabel = "删除日程",
            onEdit = {
                if (actionEvent != null) viewModel.showEditEventSheet(actionEvent) else viewModel.dismissEventActionMenu()
            },
            onDelete = {
                if (actionEvent != null) viewModel.deleteEvent(actionEvent.id) else viewModel.dismissEventActionMenu()
            },
            onDismiss = viewModel::dismissEventActionMenu
        )

        // Floating Action Button for adding Schedule Events
        PageFab(onClick = viewModel::showAddEventSheet, contentDescription = "添加日程")
    }
}

/** Line under the greeting: the date and week of the term, or how far off the term is. */
private fun todaySubtitle(state: TodayUiState): String = when (val status = state.termStatus) {
    is TermStatus.BeforeTerm -> "假期中 · 距开学还有 ${status.daysLeft} 天"
    is TermStatus.InTerm -> "${state.formattedDate} · 第 ${state.currentWeek} 周"
    is TermStatus.InFinalWeek -> "${state.formattedDate} · 学期最后一周"
    is TermStatus.AfterTerm -> "假期中 · 已结课 ${status.daysPassed} 天"
}

private fun eventSummary(event: ScheduleEvent): String = buildList {
    event.date?.takeIf { it.isNotBlank() }?.let { add(it) }
    add("${event.time} (${event.durationMinutes}分钟)")
    event.location.takeIf { it.isNotBlank() }?.let { add(it) }
}.joinToString(" · ")

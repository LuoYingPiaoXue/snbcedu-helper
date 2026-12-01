package com.snbc.eduhelper.ui.schedule

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.data.TermStatus
import com.snbc.eduhelper.ui.common.AppPage
import com.snbc.eduhelper.ui.common.OptionGridSheet

/**
 * The timetable, laid straight across the page: its header with the week on show, then under that
 * a page of days and classes for each week. Swiping a page steps a week, and so do the arrows in
 * the header.
 */
@Composable
fun ScheduleScreen(
    viewModel: ScheduleViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()

    val pageCount = state.totalWeeks.coerceAtLeast(1)
    val initialPage = (state.selectedWeek - 1).coerceIn(0, pageCount - 1)
    val pagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { pageCount }
    )

    // Sync when user swipes pager
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.collect { page ->
            val targetWeek = page + 1
            if (targetWeek != state.selectedWeek) {
                viewModel.selectWeek(targetWeek)
            }
        }
    }

    // Sync when selectedWeek is changed from header buttons or externally
    LaunchedEffect(state.selectedWeek) {
        val targetPage = (state.selectedWeek - 1).coerceIn(0, pageCount - 1)
        if (pagerState.currentPage != targetPage) {
            pagerState.animateScrollToPage(targetPage)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // The timetable brings its own header, so the page has no top bar: a timetable wants the room.
        AppPage(title = "课表", showTopBar = false) { insets ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = insets.calculateTopPadding())
                    .padding(horizontal = 6.dp)
            ) {
                ScheduleHeader(
                    selectedWeek = state.selectedWeek,
                    currentWeek = state.currentWeek,
                    totalWeeks = state.totalWeeks,
                    termStatus = state.termStatus,
                    semesterName = state.semesterName,
                    onPrevWeek = viewModel::prevWeek,
                    onNextWeek = viewModel::nextWeek,
                    onResetToCurrent = viewModel::resetToCurrentWeek,
                    onPickWeek = viewModel::showWeekPicker
                )

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    key = { page -> page + 1 }
                ) { page ->
                    val week = page + 1
                    ScheduleGridView(
                        selectedWeek = week,
                        semesterStartDate = state.semesterStartDate,
                        courses = state.courses,
                        timeSections = state.timeSections,
                        showNonCurrentWeekCourses = state.showNonCurrentWeekCourses,
                        onCourseClick = viewModel::showCourseDetail,
                        onReschedule = viewModel::requestReschedule
                    )
                }
            }
        }

        // Course Detail Float Popup
        CourseDetailDialog(
            course = state.selectedCourseForDetail,
            conflictingCourses = state.conflictingCoursesForDetail,
            onSelectCourse = viewModel::selectCourseForDetail,
            timeSections = state.timeSections,
            isVisible = state.isBottomSheetVisible,
            onDismiss = viewModel::dismissCourseDetail
        )

        // Reschedule Secondary Confirmation Dialog
        RescheduleConfirmDialog(
            request = state.pendingReschedule,
            existingCourses = state.courses,
            timeSections = state.timeSections,
            onConfirm = viewModel::confirmReschedule,
            onCancel = viewModel::cancelReschedule
        )

        // Week picker, opened from the week's title
        OptionGridSheet(
            isVisible = state.isWeekPickerVisible,
            title = "查看周次",
            summary = weekPickerSummary(currentWeek = state.currentWeek, termStatus = state.termStatus),
            options = (1..pageCount).map { "第 $it 周" },
            selectedIndex = state.selectedWeek - 1,
            notedIndex = state.currentWeek - 1,
            note = "本周",
            onDismiss = viewModel::hideWeekPicker,
            onSelect = { viewModel.jumpToWeek(it + 1) }
        )
    }
}

/** What the week picker says above its weeks: which of them is the current one, while there is one. */
private fun weekPickerSummary(currentWeek: Int, termStatus: TermStatus): String = when (termStatus) {
    is TermStatus.InTerm, is TermStatus.InFinalWeek -> "本周是第 $currentWeek 周"
    else -> "点击要查看的周次"
}

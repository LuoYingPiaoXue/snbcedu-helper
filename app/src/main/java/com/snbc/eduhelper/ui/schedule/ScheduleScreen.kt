package com.snbc.eduhelper.ui.schedule

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier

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
        Column(modifier = Modifier.fillMaxSize()) {
            ScheduleHeader(
                selectedWeek = state.selectedWeek,
                currentWeek = state.currentWeek,
                totalWeeks = state.totalWeeks,
                termStatus = state.termStatus,
                onPrevWeek = viewModel::prevWeek,
                onNextWeek = viewModel::nextWeek,
                onResetToCurrent = viewModel::resetToCurrentWeek
            )

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f),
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
    }
}

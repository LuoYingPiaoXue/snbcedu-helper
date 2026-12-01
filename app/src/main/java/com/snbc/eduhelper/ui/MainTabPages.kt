package com.snbc.eduhelper.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.zIndex
import com.snbc.eduhelper.ui.more.MoreScreen
import com.snbc.eduhelper.ui.schedule.ScheduleScreen
import com.snbc.eduhelper.ui.schedule.ScheduleViewModel
import com.snbc.eduhelper.ui.settings.SettingsScreen
import com.snbc.eduhelper.ui.settings.SettingsViewModel
import com.snbc.eduhelper.ui.today.TodayScreen
import com.snbc.eduhelper.ui.today.TodayViewModel
import com.snbc.eduhelper.ui.todo.TodoScreen
import com.snbc.eduhelper.ui.todo.TodoViewModel

/**
 * Time the FloatingDock indicator is given to travel before a tab that was never composed takes
 * over the page.
 *
 * Building a page for the first time is a long main-thread frame: in a debug build on a fresh
 * install, a few hundred milliseconds. The indicator's springs advance with frame time, so a frame
 * that stalls mid-travel makes the indicator jump the rest of the way. Letting it arrive first
 * turns that jump into a pause before the page changes. By then both of its springs have reached
 * the destination, within their first small overshoot.
 */
internal const val COLD_TAB_TRAVEL_MS = 320L

/** The page of main tab [tab]. */
@Composable
internal fun MainTabPage(
    tab: Int,
    todayViewModel: TodayViewModel,
    todoViewModel: TodoViewModel,
    scheduleViewModel: ScheduleViewModel,
    settingsViewModel: SettingsViewModel,
    onSelectTab: (Int) -> Unit,
    onOpenScreen: (ActiveScreen) -> Unit,
) {
    when (tab) {
        0 -> TodayScreen(
            viewModel = todayViewModel,
            onCourseClick = { course ->
                scheduleViewModel.showCourseDetail(course)
                onSelectTab(2)
            },
            onPreviewWeek1Click = {
                scheduleViewModel.resetToWeek(1)
                onSelectTab(2)
            },
            onViewHistoryScheduleClick = {
                scheduleViewModel.resetToWeek(scheduleViewModel.uiState.value.totalWeeks)
                onSelectTab(2)
            }
        )
        1 -> TodoScreen(viewModel = todoViewModel)
        2 -> ScheduleScreen(viewModel = scheduleViewModel)
        3 -> MoreScreen(
            onNavigateToGrade = { onOpenScreen(ActiveScreen.GRADE) },
            onNavigateToElectricity = { onOpenScreen(ActiveScreen.ELECTRICITY) }
        )
        4 -> SettingsScreen(
            viewModel = settingsViewModel,
            onNavigateToWallpaper = { onOpenScreen(ActiveScreen.WALLPAPER) },
            onNavigateToAbout = { onOpenScreen(ActiveScreen.ABOUT) }
        )
    }
}

/**
 * Hosts one main tab's page. The page stays composed while another tab is shown, so returning to
 * this tab redraws the page instead of rebuilding it.
 *
 * A page that is not shown draws nothing and gets [HiddenTabPage].
 *
 * @param visible Whether this page is the one on screen.
 */
@Composable
internal fun TabPage(
    visible: Boolean,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(if (visible) 1f else 0f)
            .drawWithContent { if (visible) drawContent() }
            .then(if (visible) Modifier else HiddenTabPage),
        content = { content() }
    )
}

/**
 * Applied to a page that is not shown: it must neither react to touch nor reach accessibility
 * services.
 *
 * Every pointer event is consumed before the content of the page can react to it: the pass used
 * reaches an ancestor ahead of its descendants.
 */
private val HiddenTabPage = Modifier
    .pointerInput(Unit) {
        awaitPointerEventScope {
            while (true) {
                awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
            }
        }
    }
    .clearAndSetSemantics { }

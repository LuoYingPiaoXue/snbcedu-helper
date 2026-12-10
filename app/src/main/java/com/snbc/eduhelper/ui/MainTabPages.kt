package com.snbc.eduhelper.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.zIndex
import com.snbc.eduhelper.ui.about.AboutScreen
import com.snbc.eduhelper.ui.about.LicenseScreen
import com.snbc.eduhelper.ui.electricity.ElectricityScreen
import com.snbc.eduhelper.ui.grade.GradeScreen
import com.snbc.eduhelper.ui.more.MoreScreen
import com.snbc.eduhelper.ui.schedule.ScheduleScreen
import com.snbc.eduhelper.ui.schedule.ScheduleViewModel
import com.snbc.eduhelper.ui.settings.SettingsScreen
import com.snbc.eduhelper.ui.settings.SettingsViewModel
import com.snbc.eduhelper.ui.settings.wallpaper.WallpaperSettingScreen
import com.snbc.eduhelper.ui.today.TodayScreen
import com.snbc.eduhelper.ui.today.TodayViewModel
import com.snbc.eduhelper.ui.todo.TodoScreen
import com.snbc.eduhelper.ui.todo.TodoViewModel

/** Hosts the active screen transition between main tabs and detail destinations. */
@Composable
internal fun MainScreenHost(
    activeScreen: ActiveScreen,
    onActiveScreenChange: (ActiveScreen) -> Unit,
    shownTabs: Set<Int>,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    todayViewModel: TodayViewModel,
    todoViewModel: TodoViewModel,
    scheduleViewModel: ScheduleViewModel,
    settingsViewModel: SettingsViewModel,
) {
    AnimatedContent(
        targetState = activeScreen,
        transitionSpec = {
            val forwardEnter = slideInHorizontally(animationSpec = spring(dampingRatio = 0.85f, stiffness = 380f)) { width -> (width * 0.35f).toInt() } +
                fadeIn(animationSpec = tween(260))
            val forwardExit = slideOutHorizontally(animationSpec = spring(dampingRatio = 0.85f, stiffness = 380f)) { width -> -(width * 0.15f).toInt() } +
                fadeOut(animationSpec = tween(200)) +
                scaleOut(targetScale = 0.95f, animationSpec = spring(dampingRatio = 0.85f, stiffness = 380f))

            val popEnter = slideInHorizontally(animationSpec = spring(dampingRatio = 0.85f, stiffness = 380f)) { width -> -(width * 0.15f).toInt() } +
                fadeIn(animationSpec = tween(260)) +
                scaleIn(initialScale = 0.95f, animationSpec = spring(dampingRatio = 0.85f, stiffness = 380f))
            val popExit = slideOutHorizontally(animationSpec = spring(dampingRatio = 0.85f, stiffness = 380f)) { width -> (width * 0.35f).toInt() } +
                fadeOut(animationSpec = tween(200))

            when {
                initialState == ActiveScreen.MAIN && targetState != ActiveScreen.MAIN -> forwardEnter togetherWith forwardExit
                initialState != ActiveScreen.MAIN && targetState == ActiveScreen.MAIN -> popEnter togetherWith popExit
                initialState == ActiveScreen.ABOUT && targetState == ActiveScreen.LICENSE -> forwardEnter togetherWith forwardExit
                initialState == ActiveScreen.LICENSE && targetState == ActiveScreen.ABOUT -> popEnter togetherWith popExit
                else -> fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
            }
        },
        label = "MainScreenPageTransition",
        modifier = Modifier.fillMaxSize()
    ) { target ->
        when (target) {
            ActiveScreen.GRADE -> GradeScreen(onBack = { onActiveScreenChange(ActiveScreen.MAIN) })
            ActiveScreen.ELECTRICITY -> ElectricityScreen(onBack = { onActiveScreenChange(ActiveScreen.MAIN) })
            ActiveScreen.WALLPAPER -> WallpaperSettingScreen(
                viewModel = settingsViewModel,
                onBack = { onActiveScreenChange(ActiveScreen.MAIN) },
            )
            ActiveScreen.ABOUT -> AboutScreen(
                onBack = { onActiveScreenChange(ActiveScreen.MAIN) },
                onNavigateToLicenses = { onActiveScreenChange(ActiveScreen.LICENSE) },
            )
            ActiveScreen.LICENSE -> LicenseScreen(onBack = { onActiveScreenChange(ActiveScreen.ABOUT) })
            ActiveScreen.MAIN -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    shownTabs.forEach { tab ->
                        key(tab) {
                            TabPage(visible = tab == selectedTab) {
                                MainTabPage(
                                    tab = tab,
                                    todayViewModel = todayViewModel,
                                    todoViewModel = todoViewModel,
                                    scheduleViewModel = scheduleViewModel,
                                    settingsViewModel = settingsViewModel,
                                    onSelectTab = onSelectTab,
                                    onOpenScreen = onActiveScreenChange,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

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

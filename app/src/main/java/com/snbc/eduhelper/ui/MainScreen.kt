package com.snbc.eduhelper.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import com.snbc.eduhelper.data.repository.ScheduleRepository
import com.snbc.eduhelper.ui.about.AboutScreen
import com.snbc.eduhelper.ui.about.LicenseScreen
import com.snbc.eduhelper.ui.common.CustomBackgroundSurface
import com.snbc.eduhelper.ui.common.FloatingDock
import com.snbc.eduhelper.ui.electricity.ElectricityScreen
import com.snbc.eduhelper.ui.grade.GradeScreen
import com.snbc.eduhelper.ui.schedule.ScheduleViewModel
import com.snbc.eduhelper.ui.settings.SettingsViewModel
import com.snbc.eduhelper.ui.settings.wallpaper.WallpaperSettingScreen
import com.snbc.eduhelper.ui.today.TodayViewModel
import com.snbc.eduhelper.ui.todo.TodoViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.utils.MiuixPopupUtils

enum class MainTab(val title: String) {
    TODAY("今日"),
    TODO("待办"),
    SCHEDULE("课表"),
    MORE("功能"),
    SETTINGS("设置")
}

enum class ActiveScreen {
    MAIN,
    GRADE,
    ELECTRICITY,
    WALLPAPER,
    ABOUT,
    LICENSE
}

@Composable
fun MainScreen(
    todayViewModel: TodayViewModel = viewModel(),
    todoViewModel: TodoViewModel = viewModel(),
    scheduleViewModel: ScheduleViewModel = viewModel(),
    settingsViewModel: SettingsViewModel = viewModel()
) {
    // The page on screen and the tab the FloatingDock points at. They differ only while a page
    // that was never composed waits for the indicator: see [COLD_TAB_TRAVEL_MS].
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var targetTab by rememberSaveable { mutableIntStateOf(selectedTab) }
    var activeScreen by rememberSaveable { mutableStateOf(ActiveScreen.MAIN) }

    // Tabs opened so far. Each stays composed under [TabPage], so going back to one redraws it
    // instead of rebuilding it.
    var composedTabs by remember { mutableStateOf(setOf(selectedTab)) }
    val shownTabs = if (selectedTab in composedTabs) composedTabs else composedTabs + selectedTab
    SideEffect { if (selectedTab !in composedTabs) composedTabs = composedTabs + selectedTab }

    LaunchedEffect(targetTab) {
        if (targetTab != selectedTab) {
            if (targetTab !in composedTabs) delay(COLD_TAB_TRAVEL_MS)
            selectedTab = targetTab
        }
    }

    // From the FloatingDock. A page that is already composed takes over at once.
    val selectTab: (Int) -> Unit = { tab ->
        targetTab = tab
        if (tab in composedTabs) selectedTab = tab
    }
    // From a shortcut on a page, where the destination is what was asked for.
    val openTab: (Int) -> Unit = { tab ->
        targetTab = tab
        selectedTab = tab
    }

    val repository = remember { ScheduleRepository.getInstance() }
    val hasCustomBackground by repository.hasCustomBackgroundFlow.collectAsState()
    val backgroundDimAlpha by repository.backgroundDimAlphaFlow.collectAsState()
    val backgroundBlurRadius by repository.backgroundBlurRadiusFlow.collectAsState()
    val backgroundTimestamp by repository.backgroundTimestampFlow.collectAsState()

    // The dock's todo tab carries the number of todos still open.
    val pendingTodos by remember(todoViewModel) {
        todoViewModel.uiState
            .map { it.inProgressCount }
            .distinctUntilChanged()
    }.collectAsState(initial = 0)

    val pageBackdrop = rememberLayerBackdrop()

    val navSpring = spring<Float>(dampingRatio = 0.85f, stiffness = 380f)

    Box(modifier = Modifier.fillMaxSize()) {
        // Layer 1: The underlying page layer (Wallpaper + Scrolled Content) captured into pageBackdrop
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(pageBackdrop)
        ) {
            CustomBackgroundSurface(
                hasCustomBackground = hasCustomBackground,
                backgroundDimAlpha = backgroundDimAlpha,
                backgroundBlurRadius = backgroundBlurRadius,
                backgroundTimestamp = backgroundTimestamp,
                modifier = Modifier.fillMaxSize()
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

                        if (initialState == ActiveScreen.MAIN && targetState != ActiveScreen.MAIN) {
                            forwardEnter togetherWith forwardExit
                        } else if (initialState != ActiveScreen.MAIN && targetState == ActiveScreen.MAIN) {
                            popEnter togetherWith popExit
                        } else if (initialState == ActiveScreen.ABOUT && targetState == ActiveScreen.LICENSE) {
                            forwardEnter togetherWith forwardExit
                        } else if (initialState == ActiveScreen.LICENSE && targetState == ActiveScreen.ABOUT) {
                            popEnter togetherWith popExit
                        } else {
                            fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
                        }
                    },
                    label = "MainScreenPageTransition",
                    modifier = Modifier.fillMaxSize()
                ) { target ->
                    when (target) {
                        ActiveScreen.GRADE -> {
                            GradeScreen(
                                onBack = { activeScreen = ActiveScreen.MAIN }
                            )
                        }
                        ActiveScreen.ELECTRICITY -> {
                            ElectricityScreen(
                                onBack = { activeScreen = ActiveScreen.MAIN }
                            )
                        }
                        ActiveScreen.WALLPAPER -> {
                            WallpaperSettingScreen(
                                viewModel = settingsViewModel,
                                onBack = { activeScreen = ActiveScreen.MAIN }
                            )
                        }
                        ActiveScreen.ABOUT -> {
                            AboutScreen(
                                onBack = { activeScreen = ActiveScreen.MAIN },
                                onNavigateToLicenses = { activeScreen = ActiveScreen.LICENSE }
                            )
                        }
                        ActiveScreen.LICENSE -> {
                            LicenseScreen(
                                onBack = { activeScreen = ActiveScreen.ABOUT }
                            )
                        }
                        ActiveScreen.MAIN -> {
                            // Every page brings its own top bar, and with it the status-bar inset.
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
                                                onSelectTab = openTab,
                                                onOpenScreen = { activeScreen = it }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Layer 2: Suspended FloatingDock at zIndex 10f (hidden with fluid slide & fade when entering sub-screens)
        AnimatedVisibility(
            visible = activeScreen == ActiveScreen.MAIN,
            enter = fadeIn(tween(220)) + slideInVertically(animationSpec = spring(dampingRatio = 0.85f, stiffness = 380f)) { it },
            exit = fadeOut(tween(180)) + slideOutVertically(animationSpec = spring(dampingRatio = 0.85f, stiffness = 380f)) { it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .zIndex(10f)
        ) {
            FloatingDock(
                selectedTab = targetTab,
                onTabSelected = selectTab,
                backdrop = pageBackdrop,
                pendingTodos = pendingTodos
            )
        }

        // Layer 3: Miuix Popup Host on topmost layer (zIndex 100f) so all BottomSheets and Dialogs appear above everything
        Box(modifier = Modifier.fillMaxSize().zIndex(100f)) {
            MiuixPopupUtils.MiuixPopupHost()
        }
    }
}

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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.snbc.eduhelper.data.repository.ScheduleRepository
import com.snbc.eduhelper.ui.common.CustomBackgroundSurface
import com.snbc.eduhelper.ui.common.FloatingDock
import com.snbc.eduhelper.ui.electricity.ElectricityScreen
import com.snbc.eduhelper.ui.grade.GradeScreen
import com.snbc.eduhelper.ui.more.MoreScreen
import com.snbc.eduhelper.ui.schedule.ScheduleScreen
import com.snbc.eduhelper.ui.schedule.ScheduleViewModel
import com.snbc.eduhelper.ui.settings.SettingsScreen
import com.snbc.eduhelper.ui.settings.SettingsViewModel
import com.snbc.eduhelper.ui.today.TodayScreen
import com.snbc.eduhelper.ui.today.TodayViewModel
import com.snbc.eduhelper.ui.todo.TodoScreen
import com.snbc.eduhelper.ui.todo.TodoViewModel
import com.snbc.eduhelper.ui.about.AboutScreen
import com.snbc.eduhelper.ui.about.LicenseScreen
import com.snbc.eduhelper.ui.settings.wallpaper.WallpaperSettingScreen
import top.yukonga.miuix.kmp.basic.Scaffold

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
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var activeScreen by rememberSaveable { mutableStateOf(ActiveScreen.MAIN) }

    val repository = remember { ScheduleRepository.getInstance() }
    val hasCustomBackground by repository.hasCustomBackgroundFlow.collectAsState()
    val backgroundDimAlpha by repository.backgroundDimAlphaFlow.collectAsState()
    val backgroundBlurRadius by repository.backgroundBlurRadiusFlow.collectAsState()
    val backgroundTimestamp by repository.backgroundTimestampFlow.collectAsState()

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
                            Scaffold(
                                modifier = Modifier.fillMaxSize(),
                                containerColor = Color.Transparent,
                                contentWindowInsets = WindowInsets.statusBars
                            ) { innerPadding ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(top = innerPadding.calculateTopPadding())
                                ) {
                                    when (selectedTab) {
                                        0 -> TodayScreen(
                                            viewModel = todayViewModel,
                                            onNavigateToTodo = { selectedTab = 1 },
                                            onCourseClick = { course ->
                                                scheduleViewModel.showCourseDetail(course)
                                                selectedTab = 2
                                            },
                                            onPreviewWeek1Click = {
                                                scheduleViewModel.resetToWeek(1)
                                                selectedTab = 2
                                            },
                                            onViewHistoryScheduleClick = {
                                                scheduleViewModel.resetToWeek(scheduleViewModel.uiState.value.totalWeeks)
                                                selectedTab = 2
                                            }
                                        )
                                        1 -> TodoScreen(viewModel = todoViewModel)
                                        2 -> ScheduleScreen(viewModel = scheduleViewModel)
                                        3 -> MoreScreen(
                                            onNavigateToGrade = { activeScreen = ActiveScreen.GRADE },
                                            onNavigateToElectricity = { activeScreen = ActiveScreen.ELECTRICITY }
                                        )
                                        4 -> SettingsScreen(
                                            viewModel = settingsViewModel,
                                            onNavigateToWallpaper = { activeScreen = ActiveScreen.WALLPAPER },
                                            onNavigateToAbout = { activeScreen = ActiveScreen.ABOUT }
                                        )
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
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it },
                backdrop = pageBackdrop
            )
        }

        // Layer 3: Miuix Popup Host on topmost layer (zIndex 100f) so all BottomSheets and Dialogs appear above everything
        Box(modifier = Modifier.fillMaxSize().zIndex(100f)) {
            top.yukonga.miuix.kmp.utils.MiuixPopupUtils.MiuixPopupHost()
        }
    }
}

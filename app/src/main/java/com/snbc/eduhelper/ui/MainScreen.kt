package com.snbc.eduhelper.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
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
import com.snbc.eduhelper.data.repository.ScheduleRepository
import com.snbc.eduhelper.ui.common.CustomBackgroundSurface
import com.snbc.eduhelper.ui.common.FloatingDock
import com.snbc.eduhelper.ui.common.FloatingDockActionButton
import com.snbc.eduhelper.ui.common.LocalOverlayBackdrop
import com.snbc.eduhelper.ui.schedule.ScheduleViewModel
import com.snbc.eduhelper.ui.settings.SettingsViewModel
import com.snbc.eduhelper.ui.today.TodayViewModel
import com.snbc.eduhelper.ui.todo.TodoViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Add
import top.yukonga.miuix.kmp.symbol.toImageVector

enum class MainTab(val title: String) {
    TODAY("今日"),
    TODO("待办"),
    SCHEDULE("课表"),
    MORE("更多"),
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

    // Tabs opened so far. Each stays composed under [TabPage], so going back to one redraws it
    // instead of rebuilding it.
    var composedTabs by remember { mutableStateOf(setOf(selectedTab)) }
    val shownTabs = if (selectedTab in composedTabs) composedTabs else composedTabs + selectedTab
    SideEffect { if (selectedTab !in composedTabs) composedTabs = composedTabs + selectedTab }

    val selectTab: (Int) -> Unit = { tab -> selectedTab = tab }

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
    val overlayBackdrop = rememberLayerBackdrop()
    val addIcon = remember { MiuixIcons.Symbol.Add.toImageVector() }

    CompositionLocalProvider(LocalOverlayBackdrop provides overlayBackdrop) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0),
        ) { _ ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(overlayBackdrop)
            ) {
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
                MainScreenHost(
                    activeScreen = activeScreen,
                    onActiveScreenChange = { activeScreen = it },
                    shownTabs = shownTabs,
                    selectedTab = selectedTab,
                    onSelectTab = selectTab,
                    todayViewModel = todayViewModel,
                    todoViewModel = todoViewModel,
                    scheduleViewModel = scheduleViewModel,
                    settingsViewModel = settingsViewModel,
                )
            }
        }

                // Layer 2: Suspended FloatingDock at zIndex 10f (hidden when entering sub-screens)
                AnimatedVisibility(
                    visible = activeScreen == ActiveScreen.MAIN,
                    enter = fadeIn(tween(220)) + slideInVertically(animationSpec = spring(dampingRatio = 0.85f, stiffness = 380f)) { it },
                    exit = fadeOut(tween(180)) + slideOutVertically(animationSpec = spring(dampingRatio = 0.85f, stiffness = 380f)) { it },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .zIndex(10f)
                ) {
                    val trailingAction: (@Composable () -> Unit)? = when (selectedTab) {
                        MainTab.TODAY.ordinal -> {
                            {
                                FloatingDockActionButton(
                                    icon = addIcon,
                                    contentDescription = "添加日程",
                                    backdrop = pageBackdrop,
                                    onClick = todayViewModel::showAddEventSheet,
                                )
                            }
                        }
                        MainTab.TODO.ordinal -> {
                            {
                                FloatingDockActionButton(
                                    icon = addIcon,
                                    contentDescription = "新增待办",
                                    backdrop = pageBackdrop,
                                    onClick = todoViewModel::showAddTodoSheet,
                                )
                            }
                        }
                        else -> null
                    }
                    FloatingDock(
                        selectedTab = selectedTab,
                        onTabSelected = selectTab,
                        backdrop = pageBackdrop,
                        pendingTodos = pendingTodos,
                        trailingAction = trailingAction,
                    )
                }
            }
        }
    }
}

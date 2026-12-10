package com.snbc.eduhelper.ui.common

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Badge
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
import top.yukonga.miuix.kmp.glass.GlassNavigationBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.GridView
import top.yukonga.miuix.kmp.icon.symbol.HomeScreen
import top.yukonga.miuix.kmp.icon.symbol.Settings
import top.yukonga.miuix.kmp.icon.symbol.Tasks
import top.yukonga.miuix.kmp.icon.symbol.Weeks
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Floating glass capsule that switches between the five main tabs.
 *
 * It is Miuix's [GlassNavigationBar] with this app's destinations: the indicator follows a drag
 * and settles on release, and the bar applies its own navigation-bar insets.
 *
 * @param pendingTodos Todos still open, shown as a badge on the todo tab. None hides the badge.
 */
@Composable
fun FloatingDock(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    backdrop: Backdrop? = LocalLiquidBackdrop.current,
    pendingTodos: Int = 0
) {
    val haptic = LocalHapticFeedback.current
    val homeIcon = remember { MiuixIcons.Symbol.HomeScreen.toImageVector() }
    val tasksIcon = remember { MiuixIcons.Symbol.Tasks.toImageVector() }
    val weeksIcon = remember { MiuixIcons.Symbol.Weeks.toImageVector() }
    val gridIcon = remember { MiuixIcons.Symbol.GridView.toImageVector() }
    val settingsIcon = remember { MiuixIcons.Symbol.Settings.toImageVector() }
    val items = remember(pendingTodos) {
        listOf(
            GlassNavigationItem(icon = homeIcon, label = "今日"),
            GlassNavigationItem(
                icon = tasksIcon,
                label = "待办",
                badge = if (pendingTodos > 0) {
                    { Badge { Text(text = pendingTodos.toString()) } }
                } else {
                    null
                }
            ),
            GlassNavigationItem(icon = weeksIcon, label = "课表"),
            GlassNavigationItem(icon = gridIcon, label = "更多"),
            GlassNavigationItem(icon = settingsIcon, label = "设置"),
        )
    }

    GlassNavigationBar(
        items = items,
        selectedIndex = selectedTab,
        onSelect = { index ->
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onTabSelected(index)
        },
        backdrop = backdrop,
        modifier = modifier
            .widthIn(max = 420.dp)
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        unselectedColor = MiuixTheme.colorScheme.onBackground.copy(alpha = 0.70f),
    )
}

package com.snbc.eduhelper.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsIgnoringVisibility
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.snbc.eduhelper.ui.theme.AppThemeState
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Backup
import top.yukonga.miuix.kmp.icon.extended.GridView
import top.yukonga.miuix.kmp.icon.extended.Home
import top.yukonga.miuix.kmp.icon.extended.More
import top.yukonga.miuix.kmp.icon.extended.Settings
import top.yukonga.miuix.kmp.icon.extended.Tasks
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Immutable
private data class DockItemData(
    val title: String,
    val icon: ImageVector
)

private val LightContainerColor = Color(0xFFF2F4F8)
private val LightAccentColor = Color(0xFF006FD6)

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun FloatingDock(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    backdrop: Backdrop? = LocalLiquidBackdrop.current
) {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val isDarkTheme = AppThemeState.isDarkTheme()
    val lightGlass = !isDarkTheme

    // Use the stable navigation-bar inset as the physical screen edge
    val systemBottomPx = WindowInsets.navigationBarsIgnoringVisibility
        .only(WindowInsetsSides.Bottom)
        .getBottom(density)
    val bottomInset = with(density) { systemBottomPx.toDp() }
    val bottomOffset = (bottomInset + 8.dp).coerceAtLeast(8.dp)

    val items = remember {
        listOf(
            DockItemData("今日", MiuixIcons.Home),
            DockItemData("待办", MiuixIcons.Tasks),
            DockItemData("课表", MiuixIcons.GridView),
            DockItemData("更多", MiuixIcons.Backup),
            DockItemData("设置", MiuixIcons.Settings)
        )
    }

    val dockTextColor = if (isDarkTheme) Color.White.copy(alpha = 0.7f) else Color(0xFF666666)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, bottom = bottomOffset),
        contentAlignment = Alignment.BottomCenter
    ) {
        if (backdrop != null) {
            LiquidBottomTabs(
                selectedTabIndex = { selectedTab },
                onTabSelected = { index ->
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onTabSelected(index)
                },
                backdrop = backdrop,
                tabsCount = items.size,
                modifier = Modifier.width(330.dp),
                containerHeight = 54.dp,
                indicatorHeight = 46.dp,
                blurRadius = 1.3.dp,
                containerAlpha = if (lightGlass) 0.54f else 0.45f,
                lensHeight = 10.dp,
                lensAmount = 40.dp,
                indicatorWidthOverflow = 6.dp,
                indicatorHeightOverflow = 4.dp,
                indicatorLensHeight = 12.dp,
                indicatorLensAmount = 17.dp,
                officialHighlightAlpha = 0.07f,
                officialShadowAlpha = 0.05f,
                officialInnerShadowAlpha = 0.08f,
                chromaticAberrationEnabled = true,
                isLightThemeOverride = lightGlass,
                lightContainerColor = LightContainerColor,
                lightAccentColor = LightAccentColor,
                useOfficialGlassParameters = true
            ) {
                items.forEachIndexed { index, item ->
                    LiquidBottomTab(
                        onClick = {
                            if (selectedTab != index) {
                                haptic.performHapticFeedback(
                                    HapticFeedbackType.TextHandleMove
                                )
                                onTabSelected(index)
                            }
                        }
                    ) {
                        DockTabContent(
                            item = item,
                            defaultColor = dockTextColor
                        )
                    }
                }
            }
        } else {
            FallbackDock(
                items = items,
                selectedTab = selectedTab,
                onTabSelected = onTabSelected,
                isDarkTheme = isDarkTheme
            )
        }
    }
}

@Composable
private fun DockTabContent(
    item: DockItemData,
    defaultColor: Color = Color.Unspecified
) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .background(Color.Transparent),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp, Alignment.CenterVertically)
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = item.title,
            modifier = Modifier.size(22.dp),
            tint = defaultColor
        )
        Text(
            text = item.title,
            color = defaultColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun FallbackDock(
    items: List<DockItemData>,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    isDarkTheme: Boolean
) {
    val capsuleShape = RoundedCornerShape(50)
    val containerBg = if (isDarkTheme) {
        Color(0xFF1E1E1E).copy(alpha = 0.85f)
    } else {
        MiuixTheme.colorScheme.surface.copy(alpha = 0.85f)
    }
    val defaultColor = if (isDarkTheme) Color.White.copy(alpha = 0.7f) else Color(0xFF666666)
    val activeColor = if (isDarkTheme) Color.White else MiuixTheme.colorScheme.primary
    Row(
        modifier = Modifier
            .width(330.dp)
            .height(54.dp)
            .clip(capsuleShape)
            .background(containerBg)
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEachIndexed { index, item ->
            val selected = selectedTab == index
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(capsuleShape)
                    .background(
                        if (selected) {
                            if (isDarkTheme) Color.White.copy(alpha = 0.15f)
                            else MiuixTheme.colorScheme.primary.copy(alpha = 0.15f)
                        } else Color.Transparent
                    )
                    .clickable { onTabSelected(index) },
                contentAlignment = Alignment.Center
            ) {
                DockTabContent(
                    item = item,
                    defaultColor = if (selected) activeColor else defaultColor
                )
            }
        }
    }
}

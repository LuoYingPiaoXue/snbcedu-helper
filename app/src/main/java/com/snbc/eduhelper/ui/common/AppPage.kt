package com.snbc.eduhelper.ui.common

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.overScrollVertical

/**
 * A page under Miuix's [GlassTopAppBar], the way the Miuix example lays its pages out.
 *
 * The bar shows [largeTitle] and [subtitle] while the page is at the top. As the page scrolls it
 * folds them into a centred [title], brings the glass up under its buttons, and fades a band in
 * behind the title so it stays legible over what passes beneath it.
 *
 * The bar handles the status-bar inset itself, so [content] only needs the padding it is given.
 *
 * @param title Title of the bar once the large title has folded away.
 * @param largeTitle Title of the bar while the page is at the top.
 * @param subtitle Line under the large title.
 * @param expanded Whether to show [largeTitle] at all. `false` keeps the bar down to [title] and
 *   [subtitle], for a page whose content needs the room.
 * @param showTopBar Whether to lay the page under the bar at all. `false` leaves the page to bring
 *   its own header, as the timetable does; it then starts under the status bar.
 * @param onBack Shows a back button that calls it; `null`, the default, on the main pages.
 * @param scrollBehavior Drives the fold from the page's scroll. `null` keeps the large title.
 * @param isContentScrolled Whether the page can scroll back, which brings the glass up under the
 *   buttons. See [isScrolledBack].
 * @param actions Buttons at the end of the bar; a [GlassIconButton] each.
 * @param bottomContent Pinned under the title inside the bar, such as the page's own tabs.
 */
@Composable
fun AppPage(
    title: String,
    modifier: Modifier = Modifier,
    largeTitle: String = title,
    subtitle: String = "",
    expanded: Boolean = true,
    showTopBar: Boolean = true,
    onBack: (() -> Unit)? = null,
    scrollBehavior: ScrollBehavior? = null,
    isContentScrolled: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
    bottomContent: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    if (!showTopBar) {
        // The bar is what keeps a page off the status bar, so without it the page does that itself.
        val top = WindowInsets.systemBars
            .only(WindowInsetsSides.Top)
            .asPaddingValues()
            .calculateTopPadding()
        Box(modifier = modifier.fillMaxSize()) {
            content(PaddingValues(top = top))
        }
        return
    }

    val wallpaperBackdrop = LocalLiquidBackdrop.current
    var bodyCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val contentBackdrop = rememberLayerBackdrop {
        val coords = bodyCoordinates?.takeIf { it.isAttached }
        if (wallpaperBackdrop != null && coords != null) {
            with(wallpaperBackdrop) { drawBackdrop(this@rememberLayerBackdrop, coords) }
        }
        drawContent()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            GlassTopAppBar(
                title = title,
                isContentScrolled = isContentScrolled,
                expandable = expanded,
                progressiveBlur = true,
                largeTitle = largeTitle,
                subtitle = subtitle,
                backdrop = contentBackdrop,
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    if (onBack != null) {
                        GlassIconButton(onClick = onBack) {
                            Icon(
                                painter = rememberSymbolPainter(MiuixIcons.Symbol.Back),
                                contentDescription = "返回",
                                modifier = Modifier.size(24.dp),
                                tint = MiuixTheme.colorScheme.onSurface,
                            )
                        }
                    }
                },
                actions = actions,
                bottomContent = bottomContent,
            )
        },
        content = { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .onGloballyPositioned { bodyCoordinates = it }
                    .layerBackdrop(contentBackdrop)
            ) {
                content(innerPadding)
            }
        },
    )
}

/**
 * Scroll modifiers for whatever scrolls a page whose title folds away: Miuix's elastic overscroll,
 * which also lets the bar's buttons rise while the page is pulled, and the nested-scroll
 * connection that reports the page's scroll to [scrollBehavior].
 */
@Composable
fun Modifier.pageScroll(scrollBehavior: ScrollBehavior): Modifier = this
    .overScrollVertical(onOffsetChanged = { scrollBehavior.state.overscrollOffset = it })
    .nestedScroll(scrollBehavior.nestedScrollConnection)

/** Whether [state] can scroll back towards its start, read without recomposing on every frame. */
@Composable
fun isScrolledBack(state: LazyListState): Boolean {
    val scrolled by remember(state) { computedStateOf { state.canScrollBackward } }
    return scrolled
}

/** Whether [state] can scroll back towards its start, read without recomposing on every frame. */
@Composable
fun isScrolledBack(state: ScrollState): Boolean {
    val scrolled by remember(state) { derivedStateOf { state.canScrollBackward } }
    return scrolled
}

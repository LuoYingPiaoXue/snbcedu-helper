package com.snbc.eduhelper.ui.todo

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.model.TodoItem
import com.snbc.eduhelper.ui.common.AppPage
import com.snbc.eduhelper.ui.common.AppTokens
import com.snbc.eduhelper.ui.common.ItemActionDialog
import com.snbc.eduhelper.ui.common.LocalLiquidBackdrop
import com.snbc.eduhelper.ui.common.LocalOnWallpaper
import com.snbc.eduhelper.ui.common.PageCaption
import com.snbc.eduhelper.ui.common.isScrolledBack
import com.snbc.eduhelper.ui.common.liquidGlassControl
import com.snbc.eduhelper.ui.common.pageScroll
import com.snbc.eduhelper.ui.theme.AppThemeState
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.TabRowWithContour
import top.yukonga.miuix.kmp.glass.GlassSegmentedTabRow
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Tasks
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun TodoScreen(
    viewModel: TodoViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val scrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()
    val isContentScrolled = isScrolledBack(listState)
    val filters = TodoFilter.entries

    Box(modifier = modifier.fillMaxSize()) {
        AppPage(
            title = "待办",
            subtitle = "已完成 ${state.completedCount}/${state.allCount} 项",
            scrollBehavior = scrollBehavior,
            isContentScrolled = isContentScrolled,
            bottomContent = {
                TodoFilterTabs(
                    tabs = filters.map { filter -> "${filter.label} ${filter.count(state)}" },
                    selectedIndex = filters.indexOf(state.selectedFilter),
                    onSelect = { viewModel.setFilter(filters[it]) },
                    surfaceAlpha = if (LocalOnWallpaper.current || isContentScrolled) 1f else 0f,
                    modifier = Modifier
                        .padding(horizontal = AppTokens.PageMargin)
                        .padding(top = 4.dp, bottom = 10.dp)
                )
            }
        ) { innerPadding ->
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .pageScroll(scrollBehavior),
                overscrollEffect = null,
                contentPadding = PaddingValues(
                    top = innerPadding.calculateTopPadding() + 6.dp,
                    bottom = 96.dp
                )
            ) {
                if (state.filteredTodos.isEmpty()) {
                    item(key = "empty") {
                        TodoEmptyState(filter = state.selectedFilter)
                    }
                } else {
                    items(
                        items = state.filteredTodos,
                        key = { it.id },
                        contentType = { "todo" }
                    ) { todo ->
                        TodoCard(
                            todo = todo,
                            onToggle = { viewModel.toggleTodo(todo.id) },
                            onLongClick = { viewModel.showTodoActionMenu(todo) },
                            modifier = Modifier
                                .padding(horizontal = AppTokens.PageMargin)
                                .padding(bottom = 10.dp)
                        )
                    }
                }
            }
        }

        // Edit / Add BottomSheet
        TodoEditBottomSheet(
            isVisible = state.isTodoEditSheetVisible,
            todo = state.editingTodo,
            onDismiss = viewModel::dismissTodoEditSheet,
            onSave = viewModel::saveTodo
        )

        // Long Press Action Menu Dialog
        val actionTodo = state.selectedTodoForAction
        ItemActionDialog(
            show = state.isActionMenuVisible && actionTodo != null,
            title = "待办事项操作",
            itemTitle = actionTodo?.title.orEmpty(),
            itemSummary = actionTodo?.let(::todoSummary).orEmpty(),
            editLabel = "编辑待办",
            deleteLabel = "删除待办",
            onEdit = {
                if (actionTodo != null) viewModel.showEditTodoSheet(actionTodo) else viewModel.dismissTodoActionMenu()
            },
            onDelete = {
                if (actionTodo != null) viewModel.deleteTodo(actionTodo.id) else viewModel.dismissTodoActionMenu()
            },
            onDismiss = viewModel::dismissTodoActionMenu
        )
    }
}

/** How many todos a filter leaves in the list. */
private fun TodoFilter.count(state: TodoUiState): Int = when (this) {
    TodoFilter.ALL -> state.allCount
    TodoFilter.IN_PROGRESS -> state.inProgressCount
    TodoFilter.COMPLETED -> state.completedCount
}

/**
 * Tabs that pick which todos are listed, on glass when there is a backdrop to sample.
 */
@Composable
private fun TodoFilterTabs(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    surfaceAlpha: Float,
    modifier: Modifier = Modifier
) {
    val backdrop = LocalLiquidBackdrop.current
    if (backdrop != null) {
        GlassSegmentedTabRow(
            tabs = tabs,
            selectedIndex = selectedIndex,
            onSelect = onSelect,
            backdrop = backdrop,
            surfaceAlpha = surfaceAlpha,
            modifier = modifier
        )
    } else {
        TabRowWithContour(
            tabs = tabs,
            selectedTabIndex = selectedIndex,
            onTabSelected = onSelect,
            modifier = modifier
        )
    }
}

private fun todoSummary(todo: TodoItem): String = buildList {
    add(if (todo.isDone) "已完成" else "进行中")
    todo.dueDate?.takeIf { it.isNotBlank() }?.let { add("截止: $it") }
}.joinToString(" · ")

/** What the list says when the filter in use leaves nothing. */
@Composable
private fun TodoEmptyState(
    filter: TodoFilter,
    modifier: Modifier = Modifier
) {
    val isDark = AppThemeState.isDarkTheme()
    val message = when (filter) {
        TodoFilter.ALL -> "暂无待办事项，点击右下角 ＋ 记录新任务～"
        TodoFilter.IN_PROGRESS -> "太棒了！所有进行中的待办都已完成！"
        TodoFilter.COMPLETED -> "暂无已完成的事项，加油行动起来吧！"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp)
            .padding(top = 56.dp, bottom = 96.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .liquidGlassControl(
                    shape = AppTokens.TileShape,
                    tint = MiuixTheme.colorScheme.primary.copy(alpha = if (isDark) 0.28f else 0.12f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = rememberSymbolPainter(MiuixIcons.Symbol.Tasks),
                contentDescription = null,
                tint = MiuixTheme.colorScheme.primary,
                modifier = Modifier.size(30.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        PageCaption(
            text = message,
            fontSize = MiuixTheme.textStyles.body1.fontSize,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
    }
}

package com.snbc.eduhelper.ui.todo

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snbc.eduhelper.ui.common.liquidGlass
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Add
import top.yukonga.miuix.kmp.icon.extended.Tasks
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun TodoScreen(
    viewModel: TodoViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Header Section: Big title & Filter Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "待办事项",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MiuixTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "已完成 ${state.completedCount}/${state.allCount} 项 · 高效自律每一天",
                        fontSize = 12.sp,
                        color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                TodoFilterChips(
                    selectedFilter = state.selectedFilter,
                    onFilterSelected = viewModel::setFilter,
                    allCount = state.allCount,
                    inProgressCount = state.inProgressCount,
                    completedCount = state.completedCount
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Todo List or Empty State
            if (state.filteredTodos.isEmpty()) {
                TodoEmptyState(
                    filter = state.selectedFilter,
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(items = state.filteredTodos, key = { it.id }) { todo ->
                        TodoCard(
                            todo = todo,
                            onToggle = { viewModel.toggleTodo(todo.id) },
                            onLongClick = { viewModel.showTodoActionMenu(todo) }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(100.dp)) }
                }
            }
        }

        // Floating Action Button (FAB)
        TodoFab(
            onClick = viewModel::showAddTodoSheet,
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 20.dp, bottom = 96.dp)
        )

        // Edit / Add BottomSheet
        TodoEditBottomSheet(
            isVisible = state.isTodoEditSheetVisible,
            todo = state.editingTodo,
            onDismiss = viewModel::dismissTodoEditSheet,
            onSave = viewModel::saveTodo
        )

        // Long Press Action Menu Dialog
        TodoActionMenuDialog(
            todo = state.selectedTodoForAction,
            isVisible = state.isActionMenuVisible,
            onDismiss = viewModel::dismissTodoActionMenu,
            onEdit = viewModel::showEditTodoSheet,
            onDelete = viewModel::deleteTodo
        )
    }
}

@Composable
private fun TodoEmptyState(
    filter: TodoFilter,
    modifier: Modifier = Modifier
) {
    val message = when (filter) {
        TodoFilter.ALL -> "暂无待办事项，点击右下角 ＋ 记录新任务～"
        TodoFilter.IN_PROGRESS -> "🎉 太棒了！所有进行中的待办都已完成！"
        TodoFilter.COMPLETED -> "暂无已完成的事项，加油行动起来吧！"
    }

    Box(modifier = modifier.padding(bottom = 80.dp), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .liquidGlass(
                        shape = RoundedCornerShape(20.dp),
                        tint = MiuixTheme.colorScheme.primary.copy(alpha = 0.12f),
                        blurRadius = 12.dp,
                        borderWidth = 1.dp,
                        borderColor = MiuixTheme.colorScheme.primary.copy(alpha = 0.30f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = MiuixIcons.Tasks,
                    contentDescription = null,
                    tint = MiuixTheme.colorScheme.primary.copy(alpha = 0.8f),
                    modifier = Modifier.size(32.dp)
                )
            }
            Text(
                text = message,
                fontSize = 14.sp,
                color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                modifier = Modifier.padding(horizontal = 24.dp)
            )
        }
    }
}

@Composable
private fun TodoFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "TodoFabScale"
    )

    val circleShape = CircleShape

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = 12.dp,
                shape = circleShape,
                spotColor = MiuixTheme.colorScheme.primary.copy(alpha = 0.45f),
                ambientColor = MiuixTheme.colorScheme.primary.copy(alpha = 0.25f)
            )
            .size(56.dp)
            .clip(circleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .liquidGlass(
                shape = circleShape,
                tint = MiuixTheme.colorScheme.primary,
                tintAlpha = 0.85f,
                blurRadius = 16.dp,
                borderWidth = 1.2.dp,
                borderColor = Color.White.copy(alpha = 0.60f),
                hasLensRefraction = true
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = MiuixIcons.Add,
            contentDescription = "新增待办",
            tint = MiuixTheme.colorScheme.onPrimary,
            modifier = Modifier.size(28.dp)
        )
    }
}

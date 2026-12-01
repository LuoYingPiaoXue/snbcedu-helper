package com.snbc.eduhelper.ui.todo

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.model.TodoItem
import com.snbc.eduhelper.ui.common.AppTokens
import com.snbc.eduhelper.ui.common.LiquidGlassCard
import com.snbc.eduhelper.ui.common.LiquidGlassCapsule
import top.yukonga.miuix.kmp.basic.Checkbox
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * One todo. Tapping anywhere on the card ticks it; holding it opens its actions.
 *
 * @param onToggle Marks the todo done, or undone when it already is.
 * @param onLongClick Opens the actions for the todo.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TodoCard(
    todo: TodoItem,
    onToggle: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentAlpha by animateFloatAsState(
        targetValue = if (todo.isDone) 0.55f else 1.0f,
        animationSpec = tween(durationMillis = 200),
        label = "TodoContentAlpha"
    )

    LiquidGlassCard(
        onClick = onToggle,
        onLongClick = onLongClick,
        shape = AppTokens.TileShape,
        elevation = 0.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .graphicsLayer { alpha = contentAlpha },
            verticalAlignment = Alignment.CenterVertically
        ) {
            // The card takes the tap, so the checkbox only shows and animates the state.
            Checkbox(
                state = if (todo.isDone) ToggleableState.On else ToggleableState.Off,
                onClick = null,
                modifier = Modifier.padding(end = 14.dp)
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = todo.title,
                    fontSize = MiuixTheme.textStyles.headline2.fontSize,
                    fontWeight = if (todo.isDone) FontWeight.Normal else FontWeight.Medium,
                    color = MiuixTheme.colorScheme.onSurface,
                    textDecoration = if (todo.isDone) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                val hasDetail = !todo.dueDate.isNullOrBlank() ||
                        (todo.targetTime != null && todo.targetTime != "今日待办") ||
                        todo.isBetweenClasses ||
                        !todo.relatedCourseName.isNullOrBlank()
                if (hasDetail) {
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (!todo.dueDate.isNullOrBlank()) {
                            LiquidGlassCapsule(text = "截止: ${todo.dueDate}", isHighlight = true)
                        }
                        if (todo.targetTime != null && todo.targetTime != "今日待办") {
                            LiquidGlassCapsule(text = todo.targetTime, isHighlight = false)
                        }
                        if (todo.isBetweenClasses) {
                            LiquidGlassCapsule(text = "课间速办", isHighlight = true)
                        }
                        if (!todo.relatedCourseName.isNullOrBlank()) {
                            LiquidGlassCapsule(text = todo.relatedCourseName, isHighlight = true)
                        }
                    }
                }
            }
        }
    }
}

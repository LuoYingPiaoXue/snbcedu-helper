package com.snbc.eduhelper.ui.todo

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snbc.eduhelper.model.TodoItem
import com.snbc.eduhelper.ui.common.LiquidGlassCapsule
import com.snbc.eduhelper.ui.common.liquidGlass
import com.snbc.eduhelper.ui.theme.AppThemeState
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Ok
import top.yukonga.miuix.kmp.theme.MiuixTheme

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun TodoCard(
    todo: TodoItem,
    onToggle: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = AppThemeState.isDarkTheme()
    val cardShape = RoundedCornerShape(16.dp)

    val contentAlpha by animateFloatAsState(
        targetValue = if (todo.isDone) 0.55f else 1.0f,
        animationSpec = tween(durationMillis = 200),
        label = "TodoContentAlpha"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 6.dp,
                shape = cardShape,
                spotColor = Color.Black.copy(alpha = if (isDark) 0.25f else 0.06f),
                ambientColor = Color.Black.copy(alpha = if (isDark) 0.15f else 0.03f)
            )
            .liquidGlass(
                shape = cardShape,
                tint = MiuixTheme.colorScheme.surface,
                tintAlpha = if (isDark) 0.55f else 0.50f,
                blurRadius = 14.dp,
                borderWidth = 1.dp,
                borderColor = Color.White.copy(alpha = if (isDark) 0.15f else 0.40f),
                hasLensRefraction = true
            )
            .clip(cardShape)
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onToggle,
                onLongClick = onLongClick
            )
            .padding(14.dp)
            .graphicsLayer { alpha = contentAlpha }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Large circular animated checkbox
            TodoCheckbox(
                isChecked = todo.isDone,
                onToggle = onToggle
            )

            Spacer(modifier = Modifier.width(14.dp))

            // Todo content details
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = todo.title,
                    fontSize = 15.sp,
                    fontWeight = if (todo.isDone) FontWeight.Normal else FontWeight.SemiBold,
                    color = MiuixTheme.colorScheme.onSurface,
                    textDecoration = if (todo.isDone) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (!todo.dueDate.isNullOrBlank()) {
                        LiquidGlassCapsule(
                            text = "📅 截止: ${todo.dueDate}",
                            isHighlight = true
                        )
                    }

                    if (todo.targetTime != null && todo.targetTime != "今日待办") {
                        LiquidGlassCapsule(
                            text = "⏰ ${todo.targetTime}",
                            isHighlight = false
                        )
                    }

                    if (todo.isBetweenClasses) {
                        LiquidGlassCapsule(
                            text = "⚡ 课间速办",
                            isHighlight = true
                        )
                    }

                    if (!todo.relatedCourseName.isNullOrBlank()) {
                        LiquidGlassCapsule(
                            text = "📖 ${todo.relatedCourseName}",
                            isHighlight = true
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TodoCheckbox(
    isChecked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (isChecked) 1.0f else 0.95f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "CheckboxScale"
    )

    val bgColor by animateColorAsState(
        targetValue = if (isChecked) MiuixTheme.colorScheme.primary else Color.Transparent,
        animationSpec = tween(durationMillis = 180),
        label = "CheckboxBg"
    )

    val borderColor by animateColorAsState(
        targetValue = if (isChecked) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurface.copy(alpha = 0.35f),
        animationSpec = tween(durationMillis = 180),
        label = "CheckboxBorder"
    )

    Box(
        modifier = modifier
            .size(26.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(bgColor)
            .border(width = 2.dp, color = borderColor, shape = CircleShape)
            .clip(CircleShape)
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onToggle
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isChecked) {
            Icon(
                imageVector = MiuixIcons.Ok,
                contentDescription = "已完成",
                tint = MiuixTheme.colorScheme.onPrimary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

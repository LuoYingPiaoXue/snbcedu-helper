package com.snbc.eduhelper.ui.todo

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snbc.eduhelper.ui.common.liquidGlass
import com.snbc.eduhelper.ui.theme.AppThemeState
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

enum class TodoFilter(val label: String) {
    ALL("全部"),
    IN_PROGRESS("进行中"),
    COMPLETED("已完成")
}

@Composable
fun TodoFilterChips(
    selectedFilter: TodoFilter,
    onFilterSelected: (TodoFilter) -> Unit,
    allCount: Int,
    inProgressCount: Int,
    completedCount: Int,
    modifier: Modifier = Modifier
) {
    val isDark = AppThemeState.isDarkTheme()
    val outerShape = CircleShape

    val outerMaskColor = if (isDark) Color(0xFF14171E).copy(alpha = 0.58f) else Color.White.copy(alpha = 0.68f)
    val outerBorderColor = if (isDark) Color.White.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.55f)

    Box(
        modifier = modifier
            .shadow(
                elevation = 6.dp,
                shape = outerShape,
                spotColor = Color.Black.copy(alpha = if (isDark) 0.30f else 0.06f),
                ambientColor = Color.Black.copy(alpha = if (isDark) 0.15f else 0.03f)
            )
            .liquidGlass(
                shape = outerShape,
                tint = outerMaskColor,
                blurRadius = 16.dp,
                borderWidth = 1.dp,
                borderColor = outerBorderColor,
                hasLensRefraction = false
            )
            .padding(3.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TodoFilter.entries.forEach { filter ->
                val isSelected = filter == selectedFilter
                val count = when (filter) {
                    TodoFilter.ALL -> allCount
                    TodoFilter.IN_PROGRESS -> inProgressCount
                    TodoFilter.COMPLETED -> completedCount
                }

                val interactionSource = remember { MutableInteractionSource() }
                val isPressed by interactionSource.collectIsPressedAsState()
                val scale by animateFloatAsState(
                    targetValue = if (isPressed) 0.94f else 1.0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "TodoFilterItemScale_${filter.name}"
                )

                val itemShape = CircleShape

                val targetBgColor = if (isSelected) {
                    if (isDark) Color(0xFF1976D2).copy(alpha = 0.35f) else MiuixTheme.colorScheme.primary.copy(alpha = 0.14f)
                } else {
                    Color.Transparent
                }

                val targetBorderColor = if (isSelected) {
                    if (isDark) Color(0xFF64B5F6).copy(alpha = 0.50f) else MiuixTheme.colorScheme.primary.copy(alpha = 0.35f)
                } else {
                    Color.Transparent
                }

                val targetTextColor = if (isSelected) {
                    if (isDark) Color(0xFF90CAF9) else MiuixTheme.colorScheme.primary
                } else {
                    if (isDark) Color.White.copy(alpha = 0.70f) else MiuixTheme.colorScheme.onSurface.copy(alpha = 0.60f)
                }

                val bgColor by animateColorAsState(
                    targetValue = targetBgColor,
                    animationSpec = tween(durationMillis = 180),
                    label = "FilterChipBg"
                )

                val borderColor by animateColorAsState(
                    targetValue = targetBorderColor,
                    animationSpec = tween(durationMillis = 180),
                    label = "FilterChipBorder"
                )

                val textColor by animateColorAsState(
                    targetValue = targetTextColor,
                    animationSpec = tween(durationMillis = 180),
                    label = "FilterChipText"
                )

                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .clip(itemShape)
                        .background(bgColor)
                        .then(
                            if (isSelected) {
                                Modifier.border(
                                    width = 1.dp,
                                    color = borderColor,
                                    shape = itemShape
                                )
                            } else Modifier
                        )
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null
                        ) { onFilterSelected(filter) }
                        .padding(horizontal = 11.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = filter.label,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = textColor
                        )
                        Text(
                            text = "$count",
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = textColor.copy(alpha = if (isSelected) 0.90f else 0.55f)
                        )
                    }
                }
            }
        }
    }
}

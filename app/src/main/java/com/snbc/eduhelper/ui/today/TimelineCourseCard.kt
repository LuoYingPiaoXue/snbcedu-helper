package com.snbc.eduhelper.ui.today

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snbc.eduhelper.model.CourseItem
import com.snbc.eduhelper.ui.theme.AppThemeState
import com.snbc.eduhelper.ui.theme.CoursePalette
import top.yukonga.miuix.kmp.basic.Text

@Composable
fun TimelineCourseCard(
    course: CourseItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isFinished: Boolean = false
) {
    val isDark = AppThemeState.isDarkTheme()
    val style = CoursePalette.getCourseStyle(course.colorIndex, isDimmed = isFinished)

    val cardShape = RoundedCornerShape(14.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "TimelineCourseScale"
    )

    val cardBg = if (isFinished) {
        if (isDark) Color(0xFF1C2025).copy(alpha = 0.45f) else Color(0xFFF1F3F5).copy(alpha = 0.65f)
    } else {
        style.background
    }

    val cardBorder = if (isFinished) {
        if (isDark) Color(0xFF2B313A).copy(alpha = 0.50f) else Color(0xFFE1E4E8).copy(alpha = 0.60f)
    } else {
        style.border
    }

    val titleColor = if (isFinished) {
        if (isDark) Color(0xFF9EABB8).copy(alpha = 0.70f) else Color(0xFF64748B)
    } else {
        style.text
    }

    val roomColor = if (isFinished) {
        if (isDark) Color(0xFF9EABB8).copy(alpha = 0.60f) else Color(0xFF64748B).copy(alpha = 0.85f)
    } else {
        style.text.copy(alpha = 0.90f)
    }

    val teacherColor = if (isFinished) {
        if (isDark) Color(0xFF9EABB8).copy(alpha = 0.55f) else Color(0xFF64748B).copy(alpha = 0.75f)
    } else {
        style.text.copy(alpha = 0.85f)
    }

    val badgeText = if (isFinished) {
        "第${course.startSection}-${course.endSection}节 · 已结束"
    } else {
        "第${course.startSection}-${course.endSection}节"
    }

    val badgeBg = if (isFinished) {
        if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)
    } else {
        if (isDark) Color.White.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.25f)
    }

    val badgeTextColor = if (isFinished) {
        if (isDark) Color(0xFF9EABB8) else Color(0xFF64748B)
    } else {
        style.text
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(cardShape)
            .background(cardBg)
            .border(
                width = 1.dp,
                color = cardBorder,
                shape = cardShape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = course.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = titleColor,
                    modifier = Modifier.weight(1f, fill = false).padding(end = 8.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(badgeBg)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = badgeText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = badgeTextColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (course.room.isNotBlank()) "📍 ${course.room}" else "📍 未安排教室",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = roomColor,
                    modifier = Modifier.weight(1f, fill = false).padding(end = 8.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (course.teacher.isNotBlank()) {
                    Text(
                        text = course.teacher,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = teacherColor,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

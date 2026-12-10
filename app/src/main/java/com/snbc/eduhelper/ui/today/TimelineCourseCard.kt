package com.snbc.eduhelper.ui.today

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.model.CourseItem
import com.snbc.eduhelper.ui.common.AppTokens
import com.snbc.eduhelper.ui.common.LiquidGlassCard
import com.snbc.eduhelper.ui.common.LiquidGlassCapsule
import com.snbc.eduhelper.ui.theme.CoursePalette
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Contacts
import top.yukonga.miuix.kmp.icon.symbol.Location
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * A class of the day on the timeline. The bar down its start edge carries the class's colour.
 *
 * @param isFinished Whether the class is over, which takes the colour off it and fades the card.
 */
@Composable
fun TimelineCourseCard(
    course: CourseItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isFinished: Boolean = false
) {
    val style = CoursePalette.getCourseStyle(course.colorIndex, isDimmed = isFinished)
    val contentAlpha by animateFloatAsState(
        targetValue = if (isFinished) 0.55f else 1.0f,
        animationSpec = tween(durationMillis = 200),
        label = "TimelineCourseAlpha"
    )

    LiquidGlassCard(
        onClick = onClick,
        shape = AppTokens.TileShape,
        elevation = 0.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .graphicsLayer { alpha = contentAlpha },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(style.accent, RoundedCornerShape(2.dp))
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = course.name,
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                        fontSize = MiuixTheme.textStyles.headline2.fontSize,
                        fontWeight = FontWeight.Medium,
                        color = MiuixTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    LiquidGlassCapsule(
                        text = "第${course.startSection}-${course.endSection}节" + if (isFinished) " · 已结束" else "",
                        isHighlight = !isFinished
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MetaLine(
                        icon = MiuixIcons.Symbol.Location,
                        text = course.room.ifBlank { "未安排教室" },
                        modifier = Modifier.weight(1.4f, fill = false).padding(end = 12.dp)
                    )
                    if (course.teacher.isNotBlank()) {
                        MetaLine(
                            icon = MiuixIcons.Symbol.Contacts,
                            text = course.teacher,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                }
            }
        }
    }
}

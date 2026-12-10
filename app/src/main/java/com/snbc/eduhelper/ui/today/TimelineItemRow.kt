package com.snbc.eduhelper.ui.today

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.model.CourseItem
import com.snbc.eduhelper.model.ScheduleEvent
import com.snbc.eduhelper.model.TimelineItem
import com.snbc.eduhelper.ui.common.AppTokens
import com.snbc.eduhelper.ui.common.LocalOnWallpaper
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * One entry of the day's timeline: its time, a node on the line that runs down the page, and
 * the card beside it.
 *
 * The line runs the full height of the row, above and below the node, so it reaches the next
 * row's line without a break. The gap between cards is padding inside the row for that reason.
 *
 * @param isFirst Whether no entry comes before this one, which starts the line at the node.
 * @param isLast Whether no entry comes after this one, which ends it there.
 */
@Composable
fun TimelineItemRow(
    item: TimelineItem,
    isFirst: Boolean,
    isLast: Boolean,
    onCourseClick: (CourseItem) -> Unit,
    onEventClick: (ScheduleEvent) -> Unit,
    onEventLongClick: (ScheduleEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val onSurface = MiuixTheme.colorScheme.onSurface
    val primary = MiuixTheme.colorScheme.primary

    val targetNodeColor = when (item) {
        is TimelineItem.EventNode -> {
            if (item.isFinished) item.event.eventType.color.copy(alpha = 0.35f)
            else item.event.eventType.color
        }
        is TimelineItem.CourseNode -> {
            when {
                item.isFinished -> onSurface.copy(alpha = 0.25f)
                item.isCurrentOrNext -> primary
                else -> primary.copy(alpha = 0.7f)
            }
        }
    }

    val nodeColor by animateColorAsState(
        targetValue = targetNodeColor,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "TimelineNodeColor"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .padding(horizontal = AppTokens.PageMargin),
        verticalAlignment = Alignment.Top
    ) {
        // The time sits level with the first line of the card.
        Text(
            text = item.time,
            modifier = Modifier
                .width(44.dp)
                .padding(top = 16.dp, end = 2.dp),
            fontSize = MiuixTheme.textStyles.footnote1.fontSize,
            fontWeight = FontWeight.Medium,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            textAlign = TextAlign.End,
            maxLines = 1
        )

        Spacer(modifier = Modifier.width(10.dp))

        // The line and its node. Over a wallpaper the line needs more of it to show at all.
        val lineColor = onSurface.copy(alpha = if (LocalOnWallpaper.current) 0.32f else 0.12f)
        Column(
            modifier = Modifier
                .width(10.dp)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .width(1.5.dp)
                    .height(19.dp)
                    .background(if (isFirst) Color.Transparent else lineColor)
            )
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(nodeColor, CircleShape)
            )
            Box(
                modifier = Modifier
                    .width(1.5.dp)
                    .weight(1f)
                    .background(if (isLast) Color.Transparent else lineColor)
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 0.dp else 10.dp)
        ) {
            when (item) {
                is TimelineItem.CourseNode -> TimelineCourseCard(
                    course = item.course,
                    isFinished = item.isFinished,
                    onClick = { onCourseClick(item.course) }
                )

                is TimelineItem.EventNode -> TimelineEventCard(
                    event = item.event,
                    isFinished = item.isFinished,
                    onClick = { onEventClick(item.event) },
                    onLongClick = { onEventLongClick(item.event) }
                )
            }
        }
    }
}

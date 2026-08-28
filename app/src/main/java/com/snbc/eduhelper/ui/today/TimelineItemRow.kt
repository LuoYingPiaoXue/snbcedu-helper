package com.snbc.eduhelper.ui.today

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snbc.eduhelper.model.CourseItem
import com.snbc.eduhelper.model.ScheduleEvent
import com.snbc.eduhelper.model.TimelineItem
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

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
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Left Column: Time & Node with connecting line
        Column(
            modifier = Modifier.width(60.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = item.time,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Node Dot with smooth color animation
            val targetNodeColor = when (item) {
                is TimelineItem.EventNode -> {
                    if (item.isFinished) {
                        item.event.eventType.color.copy(alpha = 0.35f)
                    } else {
                        item.event.eventType.color
                    }
                }
                is TimelineItem.CourseNode -> {
                    when {
                        item.isFinished -> MiuixTheme.colorScheme.onSurface.copy(alpha = 0.25f)
                        item.isCurrentOrNext -> MiuixTheme.colorScheme.primary
                        else -> MiuixTheme.colorScheme.primary.copy(alpha = 0.7f)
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

            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(nodeColor)
            )

            // Line downwards
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(64.dp)
                        .background(MiuixTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Right Column: Card Content
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 12.dp else 16.dp)
        ) {
            when (item) {
                is TimelineItem.CourseNode -> {
                    TimelineCourseCard(
                        course = item.course,
                        isFinished = item.isFinished,
                        onClick = { onCourseClick(item.course) }
                    )
                }
                is TimelineItem.EventNode -> {
                    TimelineEventCard(
                        event = item.event,
                        isFinished = item.isFinished,
                        onClick = { onEventClick(item.event) },
                        onLongClick = { onEventLongClick(item.event) }
                    )
                }
            }
        }
    }
}

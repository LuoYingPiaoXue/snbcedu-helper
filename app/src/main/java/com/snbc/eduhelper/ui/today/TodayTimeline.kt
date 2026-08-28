package com.snbc.eduhelper.ui.today

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snbc.eduhelper.data.TermStatus
import com.snbc.eduhelper.model.CourseItem
import com.snbc.eduhelper.model.ScheduleEvent
import com.snbc.eduhelper.model.TimelineItem
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun TodayTimeline(
    items: List<TimelineItem>,
    termStatus: TermStatus,
    onCourseClick: (CourseItem) -> Unit,
    onEventClick: (ScheduleEvent) -> Unit,
    onEventLongClick: (ScheduleEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val isBeforeTerm = termStatus is TermStatus.BeforeTerm
    val isAfterTerm = termStatus is TermStatus.AfterTerm
    val isFinalWeek = termStatus is TermStatus.InFinalWeek

    val timelineTitle = when {
        isBeforeTerm -> "假期日程与准备清单"
        isAfterTerm -> "假期日程与活动"
        else -> "今日课程与日程时间线"
    }

    val timelineSubTitle = when {
        isBeforeTerm -> "(开学准备与活动)"
        isAfterTerm -> "(假期活动与安排)"
        isFinalWeek -> "(终章周课程与考试)"
        else -> "(课程与活动/会议)"
    }

    val emptyHint = when {
        isBeforeTerm -> "假期暂无日程安排，点击右下角 ＋ 可添加新活动"
        isAfterTerm -> "暂无日程安排，好好享受假期吧 🏖️"
        else -> "今日暂无课程和日程安排，点击右下角 ＋ 可添加新日程"
    }

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = timelineTitle,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = MiuixTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = timelineSubTitle,
                fontSize = 12.sp,
                color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        if (isBeforeTerm) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MiuixTheme.colorScheme.primary.copy(alpha = 0.08f))
                    .padding(14.dp)
            ) {
                Column {
                    Text(
                        text = "🎒 开学准备小贴士",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MiuixTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "准备好学生证、教材、学习用品，提前调整作息，元气满满迎接新学期！",
                        fontSize = 12.sp,
                        color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                        lineHeight = 17.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        if (items.isEmpty()) {
            Text(
                text = emptyHint,
                fontSize = 14.sp,
                color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                modifier = Modifier.padding(16.dp)
            )
        } else {
            items.forEachIndexed { index, item ->
                TimelineItemRow(
                    item = item,
                    isFirst = index == 0,
                    isLast = index == items.lastIndex,
                    onCourseClick = onCourseClick,
                    onEventClick = onEventClick,
                    onEventLongClick = onEventLongClick
                )
            }
        }
    }
}

package com.snbc.eduhelper.ui.today

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snbc.eduhelper.data.TermStatus
import com.snbc.eduhelper.model.CourseItem
import com.snbc.eduhelper.model.ScheduleEvent
import com.snbc.eduhelper.model.TimelineItem
import com.snbc.eduhelper.ui.common.AppSectionTitle
import com.snbc.eduhelper.ui.common.AppTokens
import com.snbc.eduhelper.ui.common.LiquidGlassCard
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** What the day holds, earliest first, under a heading that follows the term. */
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

    val timelineTitle = when {
        isBeforeTerm -> "假期日程与准备清单"
        isAfterTerm -> "假期日程与活动"
        else -> "今日课程与日程"
    }

    val emptyHint = when {
        isBeforeTerm -> "假期暂无日程安排，点击右下角 ＋ 可添加新活动"
        isAfterTerm -> "暂无日程安排，好好享受假期吧"
        else -> "今日暂无课程和日程安排，点击右下角 ＋ 可添加新日程"
    }

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        AppSectionTitle(text = timelineTitle)

        if (isBeforeTerm) {
            TermStartTip()
            Spacer(modifier = Modifier.height(10.dp))
        }

        if (items.isEmpty()) {
            TimelineNotice(text = emptyHint)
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

/** Card that holds a line of the page's own, such as why there is nothing to list. */
@Composable
internal fun TimelineNotice(
    text: String,
    modifier: Modifier = Modifier
) {
    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppTokens.PageMargin),
        shape = AppTokens.TileShape,
        elevation = 0.dp
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(AppTokens.CardPadding),
            fontSize = MiuixTheme.textStyles.body2.fontSize,
            lineHeight = 20.sp,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary
        )
    }
}

/** Advice for getting ready, shown while the term has not begun. */
@Composable
private fun TermStartTip() {
    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AppTokens.PageMargin),
        shape = AppTokens.TileShape,
        elevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(AppTokens.CardPadding)) {
            Text(
                text = "开学准备小贴士",
                fontSize = MiuixTheme.textStyles.body2.fontSize,
                fontWeight = FontWeight.Medium,
                color = MiuixTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "准备好学生证、教材、学习用品，提前调整作息，元气满满迎接新学期！",
                fontSize = MiuixTheme.textStyles.body2.fontSize,
                lineHeight = 20.sp,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
            )
        }
    }
}

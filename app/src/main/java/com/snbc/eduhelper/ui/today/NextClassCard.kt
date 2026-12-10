package com.snbc.eduhelper.ui.today

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.data.TermStatus
import com.snbc.eduhelper.model.CourseItem
import com.snbc.eduhelper.model.TimeSection
import com.snbc.eduhelper.ui.common.AppTokens
import com.snbc.eduhelper.ui.common.LiquidGlassCard
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Contacts
import top.yukonga.miuix.kmp.icon.symbol.Location
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * The card at the top of the page: what is being taught now or comes next, or where the term
 * stands while no class does.
 */
@Composable
fun NextClassCard(
    course: CourseItem?,
    timeSection: TimeSection?,
    countdown: String,
    termStatus: TermStatus,
    semesterStartDate: String,
    isCourseInProgress: Boolean = false,
    onPreviewWeek1Click: () -> Unit = {},
    onViewHistoryScheduleClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppTokens.PageMargin)
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
    ) {
        when (termStatus) {
            is TermStatus.BeforeTerm -> VacationCountdownCard(
                termStatus = termStatus,
                semesterStartDate = semesterStartDate,
                onPreviewWeek1Click = onPreviewWeek1Click
            )

            is TermStatus.AfterTerm -> TermEndFocusCard(
                daysPassed = termStatus.daysPassed,
                onViewHistoryScheduleClick = onViewHistoryScheduleClick
            )

            else -> AnimatedContent(
                targetState = course,
                transitionSpec = {
                    (fadeIn(animationSpec = tween(200)) + scaleIn(initialScale = 0.98f, animationSpec = tween(200)))
                        .togetherWith(fadeOut(tween(150)))
                },
                label = "NextClassContentAnimation"
            ) { currentCourse ->
                if (currentCourse == null) {
                    if (termStatus is TermStatus.InFinalWeek) {
                        FinalWeekFocusCard()
                    } else {
                        RestFocusCard()
                    }
                } else {
                    CourseFocusContent(
                        course = currentCourse,
                        timeSection = timeSection,
                        countdown = countdown,
                        isCourseInProgress = isCourseInProgress,
                        isFinalWeek = termStatus is TermStatus.InFinalWeek
                    )
                }
            }
        }
    }
}

/** The class now in progress or up next. */
@Composable
private fun CourseFocusContent(
    course: CourseItem,
    timeSection: TimeSection?,
    countdown: String,
    isCourseInProgress: Boolean,
    isFinalWeek: Boolean
) {
    val labelText = when {
        isCourseInProgress && isFinalWeek -> "正在上课 · 终章周"
        isCourseInProgress -> "正在上课"
        isFinalWeek -> "下一节课 · 终章周"
        else -> "下一节课"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(AppTokens.CardPadding)
    ) {
        FocusCardHeader(label = labelText, badge = countdown)

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = course.name,
            fontSize = MiuixTheme.textStyles.title3.fontSize,
            fontWeight = FontWeight.Medium,
            color = MiuixTheme.colorScheme.onSurface
        )

        // When the class starts and ends, once the timetable says.
        timeSection?.let { section ->
            if (section.startTime.isNotBlank() && section.endTime.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${section.startTime} - ${section.endTime}",
                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MetaLine(
                icon = MiuixIcons.Symbol.Location,
                text = course.room.ifBlank { "未安排教室" },
                modifier = Modifier.weight(1f, fill = false)
            )
            if (course.teacher.isNotBlank()) {
                Spacer(modifier = Modifier.width(12.dp))
                MetaLine(icon = MiuixIcons.Symbol.Contacts, text = course.teacher)
            }
        }
    }
}

/** Nothing left to attend today. */
@Composable
private fun RestFocusCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AppTokens.CardPadding, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "今日课程已全部结束，好好休息吧",
            fontSize = MiuixTheme.textStyles.title4.fontSize,
            fontWeight = FontWeight.Medium,
            color = MiuixTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "今日任务全部达成，准备迎接明天吧",
            fontSize = MiuixTheme.textStyles.body2.fontSize,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            textAlign = TextAlign.Center
        )
    }
}

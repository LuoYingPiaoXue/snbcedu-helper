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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import com.snbc.eduhelper.model.TimeSection
import com.snbc.eduhelper.ui.common.LiquidGlassCard
import com.snbc.eduhelper.ui.common.LiquidGlassCapsule
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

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
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ),
        shape = RoundedCornerShape(20.dp),
        elevation = 10.dp
    ) {
        if (termStatus is TermStatus.BeforeTerm) {
            VacationCountdownCard(
                termStatus = termStatus,
                semesterStartDate = semesterStartDate,
                onPreviewWeek1Click = onPreviewWeek1Click
            )
        } else if (termStatus is TermStatus.AfterTerm) {
            TermEndFocusCard(
                daysPassed = termStatus.daysPassed,
                onViewHistoryScheduleClick = onViewHistoryScheduleClick
            )
        } else {
            AnimatedContent(
                targetState = course,
                transitionSpec = {
                    (fadeIn(animationSpec = tween(200)) + scaleIn(initialScale = 0.98f, animationSpec = tween(200)))
                        .togetherWith(fadeOut(animationSpec = tween(150)))
                },
                label = "NextClassContentAnimation"
            ) { currentCourse ->
                if (currentCourse == null) {
                    if (termStatus is TermStatus.InFinalWeek) {
                        FinalWeekFocusCard()
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "🎉 今日课程已全部结束，好好休息吧！",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MiuixTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "今日任务全部达成，准备迎接明天吧～",
                                fontSize = 13.sp,
                                color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        // Header tag & Countdown
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(MiuixTheme.colorScheme.primary)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                val labelText = when {
                                    isCourseInProgress && termStatus is TermStatus.InFinalWeek -> "正在上课 · 🏁 终章周"
                                    isCourseInProgress -> "正在上课"
                                    termStatus is TermStatus.InFinalWeek -> "下一节课 · 🏁 终章周"
                                    else -> "下一节课"
                                }
                                Text(
                                    text = labelText,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MiuixTheme.colorScheme.primary
                                )
                            }

                            LiquidGlassCapsule(
                                text = countdown,
                                isHighlight = true
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Course Name
                        Text(
                            text = currentCourse.name,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MiuixTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Classroom & Teacher info
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            LiquidGlassCapsule(
                                text = "📍 ${currentCourse.room}",
                                isHighlight = false,
                                modifier = Modifier.weight(1f, fill = false).padding(end = 8.dp)
                            )

                            if (currentCourse.teacher.isNotBlank()) {
                                LiquidGlassCapsule(
                                    text = currentCourse.teacher,
                                    isHighlight = false
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

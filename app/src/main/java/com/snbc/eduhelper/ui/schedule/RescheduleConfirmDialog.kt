package com.snbc.eduhelper.ui.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snbc.eduhelper.model.CourseItem
import com.snbc.eduhelper.model.TimeSection
import com.snbc.eduhelper.ui.common.AppTokens
import com.snbc.eduhelper.ui.common.SheetFormGroup
import com.snbc.eduhelper.ui.theme.CoursePalette
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowDialog

private val WEEKDAY_NAMES = listOf("", "周一", "周二", "周三", "周四", "周五", "周六", "周日")

/**
 * Asks to confirm a class moved to another slot, after the timetable's drag ends.
 *
 * It only shows for a move that changed something, and warns when the class would land on another.
 */
@Composable
fun RescheduleConfirmDialog(
    request: RescheduleRequest?,
    existingCourses: List<CourseItem> = emptyList(),
    timeSections: List<TimeSection>,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    // The dialog slides out after the request is gone, so it keeps the last one it showed.
    var lastRequest by remember { mutableStateOf(request) }
    if (request != null) {
        lastRequest = request
    }
    val shown = lastRequest
    val show = request != null && request.isChanged

    WindowDialog(
        show = show,
        title = "确认调课",
        onDismissRequest = onCancel,
        modifier = modifier
    ) {
        if (shown != null) {
            val course = shown.course
            val style = CoursePalette.getCourseStyle(course.colorIndex)
            val colors = MiuixTheme.colorScheme

            val conflictingCourses = remember(shown, existingCourses) {
                val simulatedMovedCourse = shown.course.copy(
                    dayOfWeek = shown.targetDayOfWeek,
                    startSection = shown.targetStartSection
                )
                existingCourses.filter { other ->
                    other.id != shown.course.id && simulatedMovedCourse.hasConflictWith(other)
                }
            }

            val oldDayName = WEEKDAY_NAMES.getOrElse(course.dayOfWeek) { "周${course.dayOfWeek}" }
            val newDayName = WEEKDAY_NAMES.getOrElse(shown.targetDayOfWeek) { "周${shown.targetDayOfWeek}" }

            val oldTime = timeRange(timeSections, course.startSection, course.endSection)
            val newTime = timeRange(timeSections, shown.targetStartSection, shown.targetEndSection)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp)
            ) {
                CourseBanner(course = course, style = style)

                Spacer(modifier = Modifier.height(14.dp))

                // Before and after
                SheetFormGroup {
                    RescheduleTimeRow(
                        tag = "调整前",
                        tagColor = colors.onSurfaceVariantSummary,
                        timeDesc = "$oldDayName 第 ${course.startSection}-${course.endSection} 节$oldTime",
                        isStrikethrough = true
                    )
                    RescheduleTimeRow(
                        tag = "调整至",
                        tagColor = colors.primary,
                        timeDesc = "$newDayName 第 ${shown.targetStartSection}-${shown.targetEndSection} 节$newTime",
                        isHighlight = true
                    )
                }

                if (conflictingCourses.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.errorContainer, AppTokens.TileShape)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "时段冲突预警",
                            fontSize = MiuixTheme.textStyles.body2.fontSize,
                            fontWeight = FontWeight.Medium,
                            color = colors.error
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val names = conflictingCourses.joinToString("、") { it.name }
                        Text(
                            text = "目标时段已有课程：$names，调整后两门课程将在此时间段重叠。",
                            fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                            lineHeight = 18.sp,
                            color = colors.onSurface.copy(alpha = 0.85f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "提示：调课仅在本地生效，如需恢复原课表可在设置中重新同步。",
                    fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                    color = colors.onSurfaceVariantActions,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TextButton(
                        text = "取消",
                        onClick = onCancel,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        text = "确认调整",
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.textButtonColorsPrimary()
                    )
                }
            }
        }
    }
}

/** The times a span of sections runs, in brackets, or nothing when the timetable has no times. */
private fun timeRange(timeSections: List<TimeSection>, startSection: Int, endSection: Int): String {
    val start = timeSections.firstOrNull { it.section == startSection }?.startTime ?: ""
    val end = timeSections.firstOrNull { it.section == endSection }?.endTime ?: ""
    return if (start.isNotEmpty() && end.isNotEmpty()) " ($start-$end)" else ""
}

@Composable
private fun RescheduleTimeRow(
    tag: String,
    tagColor: Color,
    timeDesc: String,
    modifier: Modifier = Modifier,
    isStrikethrough: Boolean = false,
    isHighlight: Boolean = false
) {
    val colors = MiuixTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = tag,
            modifier = Modifier
                .background(tagColor.copy(alpha = if (isHighlight) 0.16f else 0.10f), RoundedCornerShape(6.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp),
            fontSize = MiuixTheme.textStyles.footnote2.fontSize,
            fontWeight = FontWeight.Medium,
            color = tagColor
        )

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = timeDesc,
            fontSize = MiuixTheme.textStyles.body2.fontSize,
            fontWeight = if (isHighlight) FontWeight.Medium else FontWeight.Normal,
            color = if (isHighlight) colors.primary else colors.onSurface.copy(alpha = 0.75f),
            textDecoration = if (isStrikethrough) TextDecoration.LineThrough else TextDecoration.None
        )
    }
}

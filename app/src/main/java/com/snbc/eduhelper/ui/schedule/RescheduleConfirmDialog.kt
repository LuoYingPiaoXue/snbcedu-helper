package com.snbc.eduhelper.ui.schedule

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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snbc.eduhelper.model.CourseItem
import com.snbc.eduhelper.model.TimeSection
import com.snbc.eduhelper.ui.theme.CoursePalette
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.window.WindowDialog
import top.yukonga.miuix.kmp.theme.MiuixTheme

private val WEEKDAY_NAMES = listOf("", "周一", "周二", "周三", "周四", "周五", "周六", "周日")

@Composable
fun RescheduleConfirmDialog(
    request: RescheduleRequest?,
    existingCourses: List<CourseItem> = emptyList(),
    timeSections: List<TimeSection>,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val show = request != null && request.isChanged

    WindowDialog(
        show = show,
        title = "确认调课",
        onDismissRequest = onCancel,
        modifier = modifier
    ) {
        if (request != null) {
            val course = request.course
            val style = CoursePalette.getCourseStyle(course.colorIndex)

            val conflictingCourses = remember(request, existingCourses) {
                val simulatedMovedCourse = request.course.copy(
                    dayOfWeek = request.targetDayOfWeek,
                    startSection = request.targetStartSection
                )
                existingCourses.filter { other ->
                    other.id != request.course.id &&
                    simulatedMovedCourse.hasConflictWith(other)
                }
            }

            val oldDayName = WEEKDAY_NAMES.getOrElse(course.dayOfWeek) { "周${course.dayOfWeek}" }
            val newDayName = WEEKDAY_NAMES.getOrElse(request.targetDayOfWeek) { "周${request.targetDayOfWeek}" }

            val oldStartSec = course.startSection
            val oldEndSec = course.endSection
            val newStartSec = request.targetStartSection
            val newEndSec = request.targetEndSection

            val oldTimeStart = timeSections.firstOrNull { it.section == oldStartSec }?.startTime ?: ""
            val oldTimeEnd = timeSections.firstOrNull { it.section == oldEndSec }?.endTime ?: ""
            val oldTimeStr = if (oldTimeStart.isNotEmpty() && oldTimeEnd.isNotEmpty()) " ($oldTimeStart-$oldTimeEnd)" else ""

            val newTimeStart = timeSections.firstOrNull { it.section == newStartSec }?.startTime ?: ""
            val newTimeEnd = timeSections.firstOrNull { it.section == newEndSec }?.endTime ?: ""
            val newTimeStr = if (newTimeStart.isNotEmpty() && newTimeEnd.isNotEmpty()) " ($newTimeStart-$newTimeEnd)" else ""

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                // Course Header Card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(style.background)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(style.badge)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = course.name,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = style.text
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "@${course.room} · ${course.teacher}",
                            fontSize = 12.sp,
                            color = style.text.copy(alpha = 0.75f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Comparison Box
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        // Original Time
                        RescheduleTimeRow(
                            tag = "调整前",
                            tagColor = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            timeDesc = "$oldDayName 第 $oldStartSec-$oldEndSec 节$oldTimeStr",
                            isStrikethrough = true
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Target Time
                        RescheduleTimeRow(
                            tag = "调整至",
                            tagColor = MiuixTheme.colorScheme.primary,
                            timeDesc = "$newDayName 第 $newStartSec-$newEndSec 节$newTimeStr",
                            isHighlight = true
                        )
                    }
                }

                if (conflictingCourses.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MiuixTheme.colorScheme.error.copy(alpha = 0.08f))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "⚠️", fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "时段冲突预警",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MiuixTheme.colorScheme.error
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                val names = conflictingCourses.joinToString("、") { it.name }
                                Text(
                                    text = "目标时段已有课程：$names，调整后两门课程将在此时间段重叠。",
                                    fontSize = 11.sp,
                                    color = MiuixTheme.colorScheme.error.copy(alpha = 0.90f),
                                    lineHeight = 14.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "提示：调课仅在本地生效，如需恢复原课表可在设置中重新同步。",
                    fontSize = 11.sp,
                    color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    lineHeight = 15.sp,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onCancel,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                            contentColor = MiuixTheme.colorScheme.onSurface
                        )
                    ) {
                        Text("取消", fontWeight = FontWeight.Medium)
                    }

                    Button(
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColorsPrimary()
                    ) {
                        Text("确认调整", fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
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
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(tagColor.copy(alpha = if (isHighlight) 0.15f else 0.1f))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = tag,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = tagColor
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = timeDesc,
            fontSize = 13.sp,
            fontWeight = if (isHighlight) FontWeight.Bold else FontWeight.Normal,
            color = if (isHighlight) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )
    }
}

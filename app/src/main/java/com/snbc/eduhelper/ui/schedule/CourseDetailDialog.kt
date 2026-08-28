package com.snbc.eduhelper.ui.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowDialog

@Composable
fun CourseDetailDialog(
    course: CourseItem?,
    conflictingCourses: List<CourseItem> = emptyList(),
    onSelectCourse: (CourseItem) -> Unit = {},
    timeSections: List<TimeSection>,
    isVisible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var lastCourse by remember { mutableStateOf(course) }
    if (course != null) {
        lastCourse = course
    }
    val displayCourse = course ?: lastCourse
    val style = if (displayCourse != null) CoursePalette.getCourseStyle(displayCourse.colorIndex) else null

    WindowDialog(
        show = isVisible && displayCourse != null,
        title = "课程详情",
        onDismissRequest = onDismiss,
        modifier = modifier
    ) {
        if (displayCourse != null && style != null) {
            val startSectionTime = timeSections.firstOrNull { it.section == displayCourse.startSection }?.startTime ?: ""
            val endSectionTime = timeSections.firstOrNull { it.section == displayCourse.endSection }?.endTime ?: ""
            val timeRange = if (startSectionTime.isNotEmpty() && endSectionTime.isNotEmpty()) {
                "$startSectionTime - $endSectionTime"
            } else {
                ""
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                // If there are multiple conflicting courses in this slot, show conflict header and switcher pills
                if (conflictingCourses.size > 1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MiuixTheme.colorScheme.primary.copy(alpha = 0.08f))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "⚠️ 此节次包含 ${conflictingCourses.size} 门重叠课程，点击可切换查看：",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MiuixTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(conflictingCourses) { item ->
                            val isSelected = item.id == displayCourse.id
                            val itemStyle = CoursePalette.getCourseStyle(item.colorIndex)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) itemStyle.background else MiuixTheme.colorScheme.onSurface.copy(alpha = 0.06f))
                                    .border(
                                        width = if (isSelected) 1.5.dp else 0.5.dp,
                                        color = if (isSelected) itemStyle.border else Color.Transparent,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { onSelectCourse(item) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = item.name,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) itemStyle.text else MiuixTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                }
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
                            text = displayCourse.name,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = style.text
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "@${displayCourse.room} · ${displayCourse.teacher}",
                            fontSize = 12.sp,
                            color = style.text.copy(alpha = 0.75f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Detail Attributes Card
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        DetailItemRow(label = "教室", value = displayCourse.room, icon = "📍")
                        Spacer(modifier = Modifier.height(8.dp))
                        DetailItemRow(label = "授课教师", value = displayCourse.teacher, icon = "👨‍🏫")
                        Spacer(modifier = Modifier.height(8.dp))
                        DetailItemRow(label = "周次安排", value = displayCourse.weekRangeDescription, icon = "🗓️")
                        Spacer(modifier = Modifier.height(8.dp))
                        DetailItemRow(
                            label = "上课节次",
                            value = "${displayCourse.sectionRangeDescription} ${if (timeRange.isNotEmpty()) "($timeRange)" else ""}",
                            icon = "⏰"
                        )

                        if (!displayCourse.note.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            DetailItemRow(label = "课程备注", value = displayCourse.note, icon = "📝")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "提示：长按课表格子可进入调课模式调整上课时间。",
                    fontSize = 11.sp,
                    color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    lineHeight = 15.sp,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Action Button
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColorsPrimary()
                ) {
                    Text("我知道了", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}

@Composable
private fun DetailItemRow(
    label: String,
    value: String,
    icon: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = icon, fontSize = 15.sp)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            fontSize = 13.sp,
            color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.width(68.dp)
        )
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = MiuixTheme.colorScheme.onSurface
        )
    }
}

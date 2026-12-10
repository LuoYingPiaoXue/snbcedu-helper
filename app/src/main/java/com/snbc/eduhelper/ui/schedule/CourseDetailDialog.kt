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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.model.CourseItem
import com.snbc.eduhelper.model.TimeSection
import com.snbc.eduhelper.ui.common.AppGlassActionButton
import com.snbc.eduhelper.ui.common.AppGlassDialog
import com.snbc.eduhelper.ui.common.AppTokens
import com.snbc.eduhelper.ui.common.SheetFormGroup
import com.snbc.eduhelper.ui.theme.CourseColorStyle
import com.snbc.eduhelper.ui.theme.CoursePalette
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.squircle.squircleSurface
import top.yukonga.miuix.kmp.theme.MiuixTheme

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

    AppGlassDialog(
        show = isVisible && displayCourse != null,
        title = "课程详情",
        onDismissRequest = onDismiss,
        modifier = modifier
    ) {
        if (displayCourse != null && style != null) {
            val startSectionTime = timeSections.firstOrNull { it.section == displayCourse.startSection }?.startTime ?: ""
            val endSectionTime = timeSections.firstOrNull { it.section == displayCourse.endSection }?.endTime ?: ""
            val timeRange = if (startSectionTime.isNotEmpty() && endSectionTime.isNotEmpty()) {
                "($startSectionTime-$endSectionTime)"
            } else {
                ""
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp)
            ) {
                // If there are multiple conflicting courses in this slot, show conflict header and switcher pills
                if (conflictingCourses.size > 1) {
                    Text(
                        text = "此节次包含 ${conflictingCourses.size} 门重叠课程，点击可切换查看",
                        fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                        fontWeight = FontWeight.Medium,
                        color = MiuixTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(conflictingCourses) { item ->
                            ConflictCourseChip(
                                name = item.name,
                                isSelected = item.id == displayCourse.id,
                                style = CoursePalette.getCourseStyle(item.colorIndex),
                                onClick = { onSelectCourse(item) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                }

                CourseBanner(course = displayCourse, style = style)

                Spacer(modifier = Modifier.height(14.dp))

                // Detail Attributes
                SheetFormGroup {
                    DetailRow(label = "教室", value = displayCourse.room)
                    DetailRow(label = "授课教师", value = displayCourse.teacher)
                    DetailRow(label = "周次安排", value = displayCourse.weekRangeDescription)
                    DetailRow(
                        label = "上课节次",
                        value = "${displayCourse.sectionRangeDescription} $timeRange".trim()
                    )
                    if (!displayCourse.note.isNullOrBlank()) {
                        DetailRow(label = "课程备注", value = displayCourse.note)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "提示：长按课表格子可进入调课模式调整上课时间。",
                    fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                    color = MiuixTheme.colorScheme.onSurfaceVariantActions,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))

                AppGlassActionButton(
                    text = "我知道了",
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    role = GlassDialogButtonRole.Primary,
                )
            }
        }
    }
}

/**
 * The class a dialog is about: its block colour, name, room and teacher.
 */
@Composable
internal fun CourseBanner(
    course: CourseItem,
    style: CourseColorStyle,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .squircleSurface(color = style.background, cornerRadius = AppTokens.TileCornerRadius)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(style.accent, CircleShape)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = course.name,
                fontSize = MiuixTheme.textStyles.title4.fontSize,
                fontWeight = FontWeight.Medium,
                color = style.text
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "@${course.room} · ${course.teacher}",
                fontSize = MiuixTheme.textStyles.body2.fontSize,
                color = style.text.copy(alpha = 0.80f)
            )
        }
    }
}

/** One of the classes that share a slot; tap it to read that one instead. */
@Composable
private fun ConflictCourseChip(
    name: String,
    isSelected: Boolean,
    style: CourseColorStyle,
    onClick: () -> Unit
) {
    val shape = AppTokens.ControlShape
    val colors = MiuixTheme.colorScheme
    Box(
        modifier = Modifier
            .squircleSurface(
                color = if (isSelected) style.background else colors.secondaryVariant,
                cornerRadius = 10.dp,
            )
            .border(
                width = if (isSelected) 1.5.dp else 0.5.dp,
                color = if (isSelected) style.border else colors.outline,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = name,
            fontSize = MiuixTheme.textStyles.footnote1.fontSize,
            fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
            color = if (isSelected) style.text else colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** A labelled line of the form at the heart of a dialog. */
@Composable
internal fun DetailRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            modifier = Modifier.width(72.dp),
            fontSize = MiuixTheme.textStyles.body2.fontSize,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary
        )
        Text(
            text = value,
            modifier = Modifier.weight(1f),
            fontSize = MiuixTheme.textStyles.body2.fontSize,
            color = MiuixTheme.colorScheme.onSurface
        )
    }
}

package com.snbc.eduhelper.ui.grade

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snbc.eduhelper.data.model.CourseGradeItem
import com.snbc.eduhelper.ui.theme.AppThemeState
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun GradeTableRow(
    item: CourseGradeItem,
    modifier: Modifier = Modifier
) {
    val isFailed = item.isFailed
    val isDark = AppThemeState.isDarkTheme()
    val scoreColor = if (isFailed) Color(0xFFE53935) else MiuixTheme.colorScheme.onSurface
    // 未及格整行暗红高亮，保持 LiquidGlass 半透明质感；深色主题加深以保证可读性
    val rowBackground = if (isFailed) {
        if (isDark) Color(0xFF8B0000).copy(alpha = 0.32f) else Color(0xFF8B0000).copy(alpha = 0.14f)
    } else {
        Color.Transparent
    }
    val creditStr = if (item.credit % 1.0 == 0.0) {
        item.credit.toInt().toString()
    } else {
        item.credit.toString()
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(rowBackground)
            .padding(horizontal = 4.dp, vertical = 11.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. 课程名称 (权重最大，支持长文本自适应换行)
            Text(
                text = item.courseName,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = MiuixTheme.colorScheme.onSurface,
                lineHeight = 17.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(2.7f),
                textAlign = TextAlign.Start
            )

            // 2. 课程编号
            Text(
                text = item.courseNo,
                fontSize = 12.sp,
                color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(2.1f),
                textAlign = TextAlign.Start
            )

            // 3. 学分
            Text(
                text = creditStr,
                fontSize = 13.sp,
                color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                modifier = Modifier.weight(0.9f),
                textAlign = TextAlign.Center
            )

            // 4. 课程属性 (必修/限选/任选)
            Text(
                text = item.courseAttribute.ifEmpty { "必修" },
                fontSize = 13.sp,
                color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                modifier = Modifier.weight(1.3f),
                textAlign = TextAlign.Center
            )

            // 5. 成绩 (不及格标红高亮)
            Text(
                text = item.score,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = scoreColor,
                modifier = Modifier.weight(1.1f),
                textAlign = TextAlign.End
            )
        }
    }
}

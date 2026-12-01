package com.snbc.eduhelper.ui.grade

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.data.model.CourseGradeItem
import com.snbc.eduhelper.ui.common.AppTokens
import com.snbc.eduhelper.ui.theme.AppThemeState
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * One class of the grade table: its name and number, credit, kind and score.
 *
 * A class that was failed is tinted red, across the whole row and in its score.
 */
@Composable
fun GradeTableRow(
    item: CourseGradeItem,
    modifier: Modifier = Modifier
) {
    val isFailed = item.isFailed
    val isDark = AppThemeState.isDarkTheme()
    val colors = MiuixTheme.colorScheme
    val scoreColor = if (isFailed) colors.error else colors.onSurface
    // 未及格整行暗红高亮；深色主题加深以保证可读性
    val rowBackground = if (isFailed) {
        Color(0xFF8B0000).copy(alpha = if (isDark) 0.32f else 0.14f)
    } else {
        Color.Transparent
    }
    val creditStr = if (item.credit % 1.0 == 0.0) {
        item.credit.toInt().toString()
    } else {
        item.credit.toString()
    }
    val size = MiuixTheme.textStyles.footnote1.fontSize

    // The tint reaches a little past the text, but stays inside the card's padding.
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .background(rowBackground, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. 课程名称 (权重最大，支持长文本自适应换行)
            Text(
                text = item.courseName,
                fontSize = size,
                fontWeight = FontWeight.Medium,
                color = colors.onSurface,
                lineHeight = AppTokens.BodyLineHeight,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(2.7f),
                textAlign = TextAlign.Start
            )

            // 2. 课程编号
            Text(
                text = item.courseNo,
                fontSize = size,
                color = colors.onSurfaceVariantSummary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(2.1f),
                textAlign = TextAlign.Start
            )

            // 3. 学分
            Text(
                text = creditStr,
                fontSize = size,
                color = colors.onSurface.copy(alpha = 0.85f),
                modifier = Modifier.weight(0.9f),
                textAlign = TextAlign.Center
            )

            // 4. 课程属性 (必修/限选/任选)
            Text(
                text = item.courseAttribute.ifEmpty { "必修" },
                fontSize = size,
                color = colors.onSurface.copy(alpha = 0.85f),
                modifier = Modifier.weight(1.3f),
                textAlign = TextAlign.Center
            )

            // 5. 成绩 (不及格标红高亮)
            Text(
                text = item.score,
                fontSize = MiuixTheme.textStyles.body2.fontSize,
                fontWeight = FontWeight.Medium,
                color = scoreColor,
                modifier = Modifier.weight(1.1f),
                textAlign = TextAlign.End
            )
        }
    }
}

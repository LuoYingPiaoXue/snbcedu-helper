package com.snbc.eduhelper.ui.grade

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snbc.eduhelper.ui.common.AppTokens
import com.snbc.eduhelper.ui.common.DropdownChevron
import com.snbc.eduhelper.ui.common.LiquidGlassCard
import com.snbc.eduhelper.ui.common.LiquidGlassCapsule
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Who the grades belong to, and the semester they are from. Tapping the semester picks another.
 */
@Composable
fun GradeStudentCard(
    studentName: String,
    studentId: String,
    selectedSemesterName: String,
    onSemesterClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MiuixTheme.colorScheme

    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppTokens.PageMargin)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppTokens.CardPadding),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = studentName.ifEmpty { "未登录" },
                    fontSize = MiuixTheme.textStyles.title4.fontSize,
                    fontWeight = FontWeight.Medium,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (studentId.isNotBlank()) "学号: $studentId" else "点击登录后同步个人成绩",
                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                    color = colors.onSurfaceVariantSummary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            LiquidGlassCapsule(
                text = selectedSemesterName,
                fontSize = 14.sp,
                isHighlight = true,
                trailingIcon = { DropdownChevron(tint = colors.onTertiaryContainer) },
                onClick = onSemesterClick,
                modifier = Modifier.widthIn(max = 220.dp)
            )
        }
    }
}

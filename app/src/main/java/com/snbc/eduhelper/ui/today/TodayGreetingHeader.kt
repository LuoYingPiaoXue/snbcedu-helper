package com.snbc.eduhelper.ui.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snbc.eduhelper.data.TermStatus
import com.snbc.eduhelper.ui.common.LiquidGlassCapsule
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun TodayGreetingHeader(
    greeting: String,
    formattedDate: String,
    currentWeek: Int,
    termStatus: TermStatus,
    classesCount: Int,
    pendingTodosCount: Int,
    onTodoCapsuleClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val subtitle = when (termStatus) {
        is TermStatus.BeforeTerm -> "🏖️ 假期中 · 距开学还有 ${termStatus.daysLeft} 天"
        is TermStatus.InTerm -> "$formattedDate · 第 $currentWeek 周"
        is TermStatus.InFinalWeek -> "$formattedDate · 🏁 学期最后一周"
        is TermStatus.AfterTerm -> "🎉 假期中 · 已结课 ${termStatus.daysPassed} 天"
    }

    val todoCapsuleText = if (pendingTodosCount > 0) {
        "待办 $pendingTodosCount 项"
    } else {
        "待办已清空"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = greeting,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MiuixTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            // Clickable Todo capsule with LiquidGlass styling
            LiquidGlassCapsule(
                text = todoCapsuleText,
                trailingText = if (pendingTodosCount > 0) "›" else "✓",
                leadingDot = pendingTodosCount > 0,
                leadingDotColor = MiuixTheme.colorScheme.primary,
                isHighlight = pendingTodosCount > 0,
                onClick = onTodoCapsuleClick
            )
        }
    }
}

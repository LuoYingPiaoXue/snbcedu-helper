package com.snbc.eduhelper.ui.schedule

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snbc.eduhelper.data.TermStatus
import com.snbc.eduhelper.ui.common.LiquidGlassButton
import com.snbc.eduhelper.ui.common.LiquidGlassButtonStyle
import com.snbc.eduhelper.ui.common.LiquidGlassCapsule
import com.snbc.eduhelper.ui.common.LiquidGlassIconButton
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun ScheduleHeader(
    selectedWeek: Int,
    currentWeek: Int,
    totalWeeks: Int,
    termStatus: TermStatus,
    onPrevWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onResetToCurrent: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBeforeTerm = termStatus is TermStatus.BeforeTerm
    val isCurrent = if (isBeforeTerm) selectedWeek == 1 else selectedWeek == currentWeek

    val badgeTextContent = when {
        isBeforeTerm && selectedWeek == 1 -> "未开学"
        isBeforeTerm -> "非本周"
        termStatus is TermStatus.InFinalWeek && isCurrent -> "最后一周"
        termStatus is TermStatus.AfterTerm -> if (selectedWeek == totalWeeks) "已结课" else "非本周"
        isCurrent -> "本周"
        else -> "非本周"
    }

    val shouldShowReset = if (isBeforeTerm) selectedWeek != 1 else selectedWeek != currentWeek
    val resetText = if (isBeforeTerm) "回第1周" else "回本周"

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .animateContentSize(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "第 $selectedWeek 周",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MiuixTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.width(8.dp))

            LiquidGlassCapsule(
                text = badgeTextContent,
                isHighlight = isCurrent
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimatedVisibility(
                visible = shouldShowReset,
                enter = fadeIn() + scaleIn(initialScale = 0.9f),
                exit = fadeOut() + scaleOut(targetScale = 0.9f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LiquidGlassButton(
                        text = resetText,
                        onClick = onResetToCurrent,
                        style = LiquidGlassButtonStyle.Primary,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 9.dp, vertical = 5.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
            }

            // Prev Button (Micro Glass Circle)
            LiquidGlassIconButton(
                onClick = onPrevWeek,
                enabled = selectedWeek > 1,
                size = 32.dp
            ) {
                Text(
                    text = "◀",
                    fontSize = 12.sp,
                    color = if (selectedWeek > 1) {
                        MiuixTheme.colorScheme.onSurface
                    } else {
                        MiuixTheme.colorScheme.onSurface.copy(alpha = 0.25f)
                    }
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Next Button (Micro Glass Circle)
            LiquidGlassIconButton(
                onClick = onNextWeek,
                enabled = selectedWeek < totalWeeks,
                size = 32.dp
            ) {
                Text(
                    text = "▶",
                    fontSize = 12.sp,
                    color = if (selectedWeek < totalWeeks) {
                        MiuixTheme.colorScheme.onSurface
                    } else {
                        MiuixTheme.colorScheme.onSurface.copy(alpha = 0.25f)
                    }
                )
            }
        }
    }
}

package com.snbc.eduhelper.ui.schedule

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snbc.eduhelper.data.TermStatus
import com.snbc.eduhelper.ui.common.DropdownChevron
import com.snbc.eduhelper.ui.common.LiquidGlassCapsule
import com.snbc.eduhelper.ui.common.LocalLiquidBackdrop
import com.snbc.eduhelper.ui.common.LocalOnWallpaper
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.ChevronBackward
import top.yukonga.miuix.kmp.icon.symbol.ChevronForward
import top.yukonga.miuix.kmp.icon.symbol.Weeks
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * The timetable's own header, at the top of the page.
 *
 * On the left, the week on show with where it stands in the term, and under that the semester.
 * Tapping the week opens the week picker. On the right, the way back to the current week while
 * another one is on show, and the arrows that step a week at a time.
 *
 * Its text starts level with the periods down the left of the grid, and its last arrow ends as
 * far from the other edge.
 */
@Composable
fun ScheduleHeader(
    selectedWeek: Int,
    currentWeek: Int,
    totalWeeks: Int,
    termStatus: TermStatus,
    semesterName: String,
    onPrevWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onResetToCurrent: () -> Unit,
    onPickWeek: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBeforeTerm = termStatus is TermStatus.BeforeTerm
    val isCurrent = if (isBeforeTerm) selectedWeek == 1 else selectedWeek == currentWeek
    val colors = MiuixTheme.colorScheme

    // Where the week stands. A week that is simply not the current one says nothing: the button
    // that leads back to the current week says it instead.
    val weekNote = when {
        isBeforeTerm && selectedWeek == 1 -> "未开学"
        termStatus is TermStatus.InFinalWeek && isCurrent -> "最后一周"
        termStatus is TermStatus.AfterTerm && selectedWeek == totalWeeks -> "已结课"
        isCurrent -> "本周"
        else -> ""
    }

    val shouldShowReset = if (isBeforeTerm) selectedWeek != 1 else selectedWeek != currentWeek

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 10.dp, end = 10.dp)
            .padding(top = 10.dp, bottom = 6.dp)
            .animateContentSize(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier
                    .squircleClip(10.dp)
                    .clickable(onClick = onPickWeek)
                    .padding(top = 2.dp, end = 8.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BareText(
                    text = "第 $selectedWeek 周",
                    color = colors.onSurface,
                    fontSize = MiuixTheme.textStyles.title3.fontSize,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
                if (weekNote.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(6.dp))
                    LiquidGlassCapsule(
                        text = weekNote,
                        isHighlight = true,
                        fontSize = 11.sp,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                DropdownChevron(
                    tint = colors.onSurfaceVariantActions,
                    modifier = Modifier.padding(start = 2.dp)
                )
            }

            if (semesterName.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                BareText(
                    text = semesterName,
                    color = secondaryTextColor(),
                    fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                    maxLines = 1
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AnimatedVisibility(
                visible = shouldShowReset,
                enter = fadeIn() + scaleIn(initialScale = 0.9f),
                exit = fadeOut() + scaleOut(targetScale = 0.9f)
            ) {
                ScheduleHeaderButton(
                    icon = MiuixIcons.Symbol.Weeks,
                    available = true,
                    contentDescription = "回到本周",
                    onClick = onResetToCurrent
                )
            }

            ScheduleHeaderButton(
                icon = MiuixIcons.Symbol.ChevronBackward,
                available = selectedWeek > 1,
                contentDescription = "上一周",
                onClick = onPrevWeek
            )

            ScheduleHeaderButton(
                icon = MiuixIcons.Symbol.ChevronForward,
                available = selectedWeek < totalWeeks,
                contentDescription = "下一周",
                onClick = onNextWeek
            )
        }
    }
}

/**
 * Compact glass icon button aligned with the timetable header controls.
 */
@Composable
private fun ScheduleHeaderButton(
    icon: VariableSymbol,
    available: Boolean,
    contentDescription: String,
    onClick: () -> Unit
) {
    val onWallpaper = LocalOnWallpaper.current
    val fill = if (onWallpaper) {
        GlassTopAppBarDefaults.buttonFill()
    } else {
        MiuixTheme.colorScheme.surfaceContainer
    }
    GlassIconButton(
        onClick = onClick,
        inheritTopBarMaterial = false,
        backdrop = if (onWallpaper) LocalLiquidBackdrop.current else null,
        size = 38.dp,
        fill = fill,
        stroke = if (onWallpaper) GlassTopAppBarDefaults.buttonStroke() else null,
        shadow = null,
    ) {
        Icon(
            painter = rememberSymbolPainter(icon),
            contentDescription = contentDescription,
            modifier = Modifier.size(20.dp),
            tint = MiuixTheme.colorScheme.onSurface.copy(alpha = if (available) 1f else 0.30f)
        )
    }
}

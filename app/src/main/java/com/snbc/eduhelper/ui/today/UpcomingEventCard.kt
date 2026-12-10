package com.snbc.eduhelper.ui.today

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.model.ScheduleEvent
import com.snbc.eduhelper.ui.common.AppTokens
import com.snbc.eduhelper.ui.common.LiquidGlassCard
import com.snbc.eduhelper.ui.common.LiquidGlassCapsule
import com.snbc.eduhelper.ui.common.liquidGlassControl
import com.snbc.eduhelper.ui.theme.AppThemeState
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.icon.symbol.Location
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.ChronoUnit

/**
 * An event of a day to come. Swiping it away deletes it.
 *
 * @param semesterStartDate First Monday of the term, which places an event given by week and weekday.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpcomingEventCard(
    event: ScheduleEvent,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onDelete: (String) -> Unit,
    modifier: Modifier = Modifier,
    semesterStartDate: String = "2026-09-01"
) {
    val isDark = AppThemeState.isDarkTheme()
    val today = remember { LocalDate.now() }
    val eventDate = remember(event.date, event.week, event.dayOfWeek, semesterStartDate) {
        parseCardEventDate(event, semesterStartDate)
    }

    val (monthDayText, relativeDaysText) = remember(eventDate, today) {
        if (eventDate != null) {
            val diff = ChronoUnit.DAYS.between(today, eventDate)
            val rel = when (diff) {
                0L -> "今天"
                1L -> "明天"
                2L -> "后天"
                else -> "${diff}天后"
            }
            "%02d-%02d".format(eventDate.monthValue, eventDate.dayOfMonth) to rel
        } else {
            "近期" to "待定"
        }
    }

    val timeRangeText = remember(event.time, event.durationMinutes) {
        calculateTimeRange(event.time, event.durationMinutes)
    }

    val dismissState = rememberSwipeToDismissBoxState()
    LaunchedEffect(dismissState.currentValue) {
        if (dismissState.currentValue == SwipeToDismissBoxValue.EndToStart) {
            onDelete(event.id)
        }
    }

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = true,
        modifier = modifier.fillMaxWidth(),
        backgroundContent = {
            val isSwiping = dismissState.targetValue == SwipeToDismissBoxValue.EndToStart
            val alpha by animateFloatAsState(if (isSwiping) 1.0f else 0.65f, label = "DismissAlpha")
            val error = MiuixTheme.colorScheme.error
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.background(error.copy(alpha = alpha), AppTokens.TileShape)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Icon(
                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Delete),
                        contentDescription = "删除",
                        modifier = Modifier.size(18.dp),
                        tint = MiuixTheme.colorScheme.onError
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "删除",
                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                        fontWeight = FontWeight.Medium,
                        color = MiuixTheme.colorScheme.onError
                    )
                }
            }
        }
    ) {
        LiquidGlassCard(
            onClick = onClick,
            onLongClick = onLongClick,
            shape = AppTokens.TileShape,
            elevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DateTile(monthDay = monthDayText, relativeDays = relativeDaysText)

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = event.title,
                        fontSize = MiuixTheme.textStyles.headline2.fontSize,
                        fontWeight = FontWeight.Medium,
                        color = MiuixTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = timeRangeText,
                            modifier = Modifier.padding(end = 8.dp),
                            fontSize = MiuixTheme.textStyles.body2.fontSize,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                        )
                        if (event.location.isNotBlank()) {
                            MetaLine(
                                icon = MiuixIcons.Symbol.Location,
                                text = event.location,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                        }
                    }
                    if (!event.note.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = event.note,
                            fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                LiquidGlassCapsule(
                    text = event.eventType.displayName,
                    tint = event.eventType.color
                )
            }
        }
    }
}

/** The date an event falls on, and how far off that is, in a tinted tile. */
@Composable
private fun DateTile(
    monthDay: String,
    relativeDays: String,
    modifier: Modifier = Modifier
) {
    val isDark = AppThemeState.isDarkTheme()
    Column(
        modifier = modifier
            .liquidGlassControl(
                shape = AppTokens.ControlShape,
                tint = MiuixTheme.colorScheme.primary.copy(alpha = if (isDark) 0.28f else 0.12f)
            )
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = monthDay,
            fontSize = MiuixTheme.textStyles.footnote1.fontSize,
            fontWeight = FontWeight.Medium,
            color = MiuixTheme.colorScheme.onTertiaryContainer
        )
        Text(
            text = relativeDays,
            fontSize = MiuixTheme.textStyles.footnote2.fontSize,
            color = MiuixTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.80f)
        )
    }
}

private fun parseCardEventDate(event: ScheduleEvent, semesterStartDate: String): LocalDate? {
    if (!event.date.isNullOrBlank()) return runCatching { LocalDate.parse(event.date) }.getOrNull()
    return runCatching {
        val start = LocalDate.parse(semesterStartDate)
        start.plusWeeks((event.week.coerceAtLeast(1) - 1).toLong()).plusDays((event.dayOfWeek.coerceIn(1, 7) - 1).toLong())
    }.getOrNull()
}

private fun calculateTimeRange(startTime: String, durationMinutes: Int): String {
    return try {
        val start = LocalTime.parse(startTime)
        val end = start.plusMinutes(durationMinutes.toLong())
        "%02d:%02d ~ %02d:%02d".format(start.hour, start.minute, end.hour, end.minute)
    } catch (e: Exception) {
        startTime
    }
}

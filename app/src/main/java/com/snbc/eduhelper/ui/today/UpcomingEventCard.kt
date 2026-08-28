package com.snbc.eduhelper.ui.today

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snbc.eduhelper.model.ScheduleEvent
import com.snbc.eduhelper.ui.common.LiquidGlassCapsule
import com.snbc.eduhelper.ui.common.liquidGlass
import com.snbc.eduhelper.ui.theme.AppThemeState
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Delete
import top.yukonga.miuix.kmp.theme.MiuixTheme
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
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
    val cardShape = RoundedCornerShape(16.dp)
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
    androidx.compose.runtime.LaunchedEffect(dismissState.currentValue) {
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
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(cardShape)
                    .background(Color(0xFFE53935).copy(alpha = alpha * 0.9f))
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = MiuixIcons.Delete, contentDescription = "删除", tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "删除", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(elevation = 6.dp, shape = cardShape, spotColor = Color.Black.copy(alpha = if (isDark) 0.25f else 0.06f))
                .liquidGlass(shape = cardShape, tint = MiuixTheme.colorScheme.surface, tintAlpha = if (isDark) 0.55f else 0.50f, blurRadius = 14.dp, borderWidth = 1.dp, borderColor = Color.White.copy(alpha = if (isDark) 0.15f else 0.40f))
                .clip(cardShape)
                .combinedClickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick, onLongClick = onLongClick)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                DateMicroBadge(monthDay = monthDayText, relativeDays = relativeDaysText)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = event.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MiuixTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(text = timeRangeText, fontSize = 12.sp, color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.65f))
                        if (event.location.isNotBlank()) {
                            Text(text = "·", fontSize = 12.sp, color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.35f))
                            Text(text = "📍 ${event.location}", fontSize = 12.sp, color = MiuixTheme.colorScheme.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    if (!event.note.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(text = "📝 ${event.note}", fontSize = 11.sp, color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.50f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                LiquidGlassCapsule(text = "🏷️ ${event.eventType.displayName}", tint = event.eventType.color, isHighlight = true)
            }
        }
    }
}

@Composable
private fun DateMicroBadge(monthDay: String, relativeDays: String, modifier: Modifier = Modifier) {
    val isDark = AppThemeState.isDarkTheme()
    val badgeShape = RoundedCornerShape(10.dp)
    Column(
        modifier = modifier
            .clip(badgeShape)
            .background(if (isDark) MiuixTheme.colorScheme.primary.copy(alpha = 0.16f) else MiuixTheme.colorScheme.primary.copy(alpha = 0.08f))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = monthDay, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MiuixTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(MiuixTheme.colorScheme.primary.copy(alpha = if (isDark) 0.30f else 0.15f))
                .padding(horizontal = 5.dp, vertical = 1.dp)
        ) {
            Text(text = relativeDays, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = MiuixTheme.colorScheme.primary)
        }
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

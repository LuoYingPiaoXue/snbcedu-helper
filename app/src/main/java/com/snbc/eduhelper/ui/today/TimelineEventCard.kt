package com.snbc.eduhelper.ui.today

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.model.ScheduleEvent
import com.snbc.eduhelper.ui.common.AppTokens
import com.snbc.eduhelper.ui.common.LiquidGlassCard
import com.snbc.eduhelper.ui.common.LiquidGlassCapsule
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Location
import top.yukonga.miuix.kmp.icon.symbol.Notes
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * An event of the day on the timeline. The bar down its start edge carries the colour of its type.
 *
 * @param isFinished Whether the event is over, which takes the colour off it and fades the card.
 */
@Composable
fun TimelineEventCard(
    event: ScheduleEvent,
    isFinished: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val eventColor = event.eventType.color
    val contentAlpha by animateFloatAsState(
        targetValue = if (isFinished) 0.55f else 1.0f,
        animationSpec = tween(durationMillis = 200),
        label = "TimelineEventAlpha"
    )

    LiquidGlassCard(
        onClick = onClick,
        onLongClick = onLongClick,
        shape = AppTokens.TileShape,
        elevation = 0.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .graphicsLayer { alpha = contentAlpha },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(eventColor.copy(alpha = if (isFinished) 0.35f else 1f), RoundedCornerShape(2.dp))
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = event.title,
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                        fontSize = MiuixTheme.textStyles.headline2.fontSize,
                        fontWeight = FontWeight.Medium,
                        color = MiuixTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    LiquidGlassCapsule(
                        text = event.eventType.displayName,
                        tint = eventColor,
                        leadingDot = true,
                        leadingDotColor = eventColor
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${event.durationMinutes} 分钟",
                        modifier = Modifier.padding(end = 12.dp),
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
                    Spacer(modifier = Modifier.height(6.dp))
                    MetaLine(icon = MiuixIcons.Symbol.Notes, text = event.note)
                }
            }
        }
    }
}

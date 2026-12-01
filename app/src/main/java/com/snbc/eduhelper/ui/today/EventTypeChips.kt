package com.snbc.eduhelper.ui.today

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.model.EventType
import com.snbc.eduhelper.ui.theme.AppThemeState
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * One pill per kind of event. The kind in use is tinted with its colour.
 *
 * @param selected The kind of the event being edited.
 * @param onSelect Called with the kind tapped.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun EventTypeChips(
    selected: EventType,
    onSelect: (EventType) -> Unit
) {
    val isDark = AppThemeState.isDarkTheme()
    val onSurface = MiuixTheme.colorScheme.onSurface
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        EventType.entries.forEach { type ->
            val isSelected = type == selected
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        if (isSelected) {
                            type.color.copy(alpha = if (isDark) 0.30f else 0.18f)
                        } else {
                            onSurface.copy(alpha = if (isDark) 0.10f else 0.06f)
                        }
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onSelect(type) }
                    .padding(horizontal = 14.dp, vertical = 7.dp)
            ) {
                Text(
                    text = type.displayName,
                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                    fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                    color = if (isSelected) {
                        if (isDark) lerp(type.color, Color.White, 0.45f) else type.color
                    } else {
                        onSurface
                    }
                )
            }
        }
    }
}

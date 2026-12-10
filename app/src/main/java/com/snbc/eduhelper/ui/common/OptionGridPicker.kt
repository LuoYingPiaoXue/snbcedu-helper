package com.snbc.eduhelper.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.ui.theme.AppThemeState
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.squircle.squircleSurface
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Grid of pills, one for each value a setting can take. The value in use is filled with the
 * primary colour.
 *
 * @param options Label of every value, in the order they are offered.
 * @param selectedIndex Index of the value in use among [options].
 * @param onSelect Called with the index of the pill tapped.
 * @param columns Pills per row.
 * @param notedIndex Index of the pill that carries a [note], such as the value most people use.
 */
@Composable
fun OptionGrid(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    columns: Int = 4,
    notedIndex: Int = -1,
    note: String = ""
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.chunked(columns).forEachIndexed { rowIndex, rowOptions ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowOptions.forEachIndexed { column, label ->
                    val index = rowIndex * columns + column
                    val isSelected = index == selectedIndex
                    OptionPill(
                        label = label,
                        note = if (index == notedIndex) note else "",
                        isSelected = isSelected,
                        onClick = { onSelect(index) },
                        modifier = Modifier.weight(1f)
                    )
                }
                // Keep the pills of a short last row the width of the others.
                if (rowOptions.size < columns) {
                    repeat(columns - rowOptions.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun OptionPill(
    label: String,
    note: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = AppThemeState.isDarkTheme()
    val colors = MiuixTheme.colorScheme

    Box(
        modifier = modifier
            .squircleSurface(
                color = if (isSelected) colors.primary else colors.onSurface.copy(alpha = if (isDark) 0.10f else 0.05f),
                cornerRadius = AppTokens.ControlCornerRadius
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                fontSize = MiuixTheme.textStyles.body2.fontSize,
                fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                color = if (isSelected) colors.onPrimary else colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (note.isNotEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = note,
                    fontSize = MiuixTheme.textStyles.footnote2.fontSize,
                    color = if (isSelected) colors.onPrimary.copy(alpha = 0.85f) else colors.onSurfaceVariantSummary
                )
            }
        }
    }
}

/**
 * Bottom sheet whose content is an [OptionGrid].
 *
 * @param summary Line at the top of the sheet that says what the values are for.
 * @param onDismiss Called when the sheet is dismissed.
 */
@Composable
fun OptionGridSheet(
    isVisible: Boolean,
    title: String,
    summary: String,
    options: List<String>,
    selectedIndex: Int,
    onDismiss: () -> Unit,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    columns: Int = 4,
    notedIndex: Int = -1,
    note: String = ""
) {
    AppGlassBottomSheet(
        show = isVisible,
        onDismissRequest = onDismiss,
        title = title,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(top = innerPadding.calculateTopPadding(), bottom = 24.dp)
        ) {
            SheetLead(text = summary, modifier = Modifier.padding(top = 4.dp))
            Spacer(modifier = Modifier.height(4.dp))
            OptionGrid(
                options = options,
                selectedIndex = selectedIndex,
                onSelect = onSelect,
                columns = columns,
                notedIndex = notedIndex,
                note = note
            )
        }
    }
}

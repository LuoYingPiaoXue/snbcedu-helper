package com.snbc.eduhelper.ui.common

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.icon.symbol.Edit
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** What the dialog says while it is up. */
private data class ActionDialogContent(
    val title: String,
    val itemTitle: String,
    val itemSummary: String,
    val editLabel: String,
    val deleteLabel: String
)

/**
 * Dialog that offers to edit or delete one item.
 *
 * @param show Whether the dialog is up. It stays composed while it closes, so keep calling it
 *   after [show] turns false.
 * @param title Title of the dialog.
 * @param itemTitle Name of the item the actions apply to.
 * @param itemSummary Line under the name: when the item is due, or where it takes place. Blank
 *   hides the line.
 * @param editLabel Label of the edit action.
 * @param deleteLabel Label of the delete action.
 * @param onDismiss Called when the dialog is dismissed.
 */
@Composable
fun ItemActionDialog(
    show: Boolean,
    title: String,
    itemTitle: String,
    itemSummary: String,
    editLabel: String,
    deleteLabel: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    // The dialog slides out after the caller has let go of the item, so it keeps the last one it showed.
    var content by remember { mutableStateOf<ActionDialogContent?>(null) }
    if (show) {
        content = ActionDialogContent(title, itemTitle, itemSummary, editLabel, deleteLabel)
    }
    val shown = content ?: return

    val currentOnEdit by rememberUpdatedState(onEdit)
    val currentOnDelete by rememberUpdatedState(onDelete)

    AppGlassDialog(
        show = show,
        title = shown.title,
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = shown.itemTitle,
                fontSize = MiuixTheme.textStyles.headline1.fontSize,
                fontWeight = FontWeight.Medium,
                color = MiuixTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            if (shown.itemSummary.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = shown.itemSummary,
                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            ActionButton(
                icon = MiuixIcons.Symbol.Edit,
                label = shown.editLabel,
                role = GlassDialogButtonRole.Normal,
                onClick = { currentOnEdit() }
            )
            Spacer(modifier = Modifier.height(8.dp))
            ActionButton(
                icon = MiuixIcons.Symbol.Delete,
                label = shown.deleteLabel,
                role = GlassDialogButtonRole.Destructive,
                onClick = { currentOnDelete() }
            )

            Spacer(modifier = Modifier.height(12.dp))

            AppGlassActionButton(
                text = "取消",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ActionButton(
    icon: VariableSymbol,
    label: String,
    role: GlassDialogButtonRole,
    onClick: () -> Unit
) {
    GlassDialogButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        role = role
    ) {
        val tint = LocalContentColor.current
        Icon(
            painter = rememberSymbolPainter(icon),
            contentDescription = null,
            modifier = Modifier.size(22.dp),
            tint = tint
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(text = label, style = MiuixTheme.textStyles.button, color = tint)
    }
}

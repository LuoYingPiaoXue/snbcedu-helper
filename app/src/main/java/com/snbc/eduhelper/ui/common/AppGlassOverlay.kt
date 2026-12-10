package com.snbc.eduhelper.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassBottomSheet
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Shared [GlassBottomSheet] wrapper reading [LocalOverlayBackdrop] so sheets blur pages and the
 * floating dock underneath while hosting inside the root Scaffold.
 */
@Composable
fun AppGlassBottomSheet(
    show: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    allowDismiss: Boolean = true,
    progressiveBlur: Boolean = true,
    startAction: (@Composable () -> Unit)? = null,
    endAction: (@Composable () -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    GlassBottomSheet(
        show = show,
        onDismissRequest = onDismissRequest,
        backdrop = LocalOverlayBackdrop.current ?: LocalLiquidBackdrop.current,
        modifier = modifier,
        allowDismiss = allowDismiss,
        renderInRootScaffold = true,
        progressiveBlur = progressiveBlur,
        title = title,
        startAction = startAction,
        endAction = endAction,
        content = content,
    )
}

/**
 * Shared [GlassDialog] wrapper reading [LocalOverlayBackdrop] so dialogs blur pages and the
 * floating dock underneath while hosting inside the root Scaffold.
 */
@Composable
fun AppGlassDialog(
    show: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    summary: String? = null,
    content: @Composable () -> Unit,
) {
    GlassDialog(
        show = show,
        onDismissRequest = onDismissRequest,
        backdrop = LocalOverlayBackdrop.current ?: LocalLiquidBackdrop.current,
        modifier = modifier,
        renderInRootScaffold = true,
        title = title,
        summary = summary,
        content = content,
    )
}

/** Single-action button sized for [GlassDialog] and [GlassBottomSheet] action footers. */
@Composable
fun AppGlassActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    role: GlassDialogButtonRole = GlassDialogButtonRole.Normal,
) {
    GlassDialogButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        role = role,
    ) {
        Text(
            text = text,
            style = MiuixTheme.textStyles.button,
            fontWeight = FontWeight.Medium,
            color = LocalContentColor.current,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Paired Cancel / Confirm footer for sheets and dialogs using Miuix [GlassDialogButton]. */
@Composable
fun AppGlassDialogButtons(
    cancelText: String = "取消",
    confirmText: String,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    cancelEnabled: Boolean = true,
    confirmEnabled: Boolean = true,
    confirmRole: GlassDialogButtonRole = GlassDialogButtonRole.Primary,
    confirmWeight: Float = 1f,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AppGlassActionButton(
            text = cancelText,
            onClick = onCancel,
            enabled = cancelEnabled,
            role = GlassDialogButtonRole.Normal,
            modifier = Modifier.weight(1f),
        )
        AppGlassActionButton(
            text = confirmText,
            onClick = onConfirm,
            enabled = confirmEnabled,
            role = confirmRole,
            modifier = Modifier.weight(confirmWeight),
        )
    }
}

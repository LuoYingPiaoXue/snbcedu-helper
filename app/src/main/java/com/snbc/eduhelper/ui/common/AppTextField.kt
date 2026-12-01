package com.snbc.eduhelper.ui.common

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import top.yukonga.miuix.kmp.basic.TextField

/**
 * Miuix text field whose value is hoisted as a [String], the way this app's UI state holds input.
 *
 * It bridges that value to Miuix's state-based [TextField]. Edits are reported through
 * [onValueChange], and whatever the caller then holds in [value] is written back, so an edit that
 * the caller filters or rejects cannot linger in the field.
 *
 * @param singleLine Keeps the field to one line and turns the Enter key into the keyboard action.
 * @param maxLines Height limit in lines when [singleLine] is false.
 * @param onImeAction Handles the keyboard action of [keyboardOptions]; the platform default runs
 *   when null.
 */
@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "",
    useLabelAsPlaceholder: Boolean = false,
    singleLine: Boolean = false,
    maxLines: Int = Int.MAX_VALUE,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onImeAction: (() -> Unit)? = null,
) {
    val state = rememberTextFieldState(value)
    val currentValue by rememberUpdatedState(value)
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val currentOnImeAction by rememberUpdatedState(onImeAction)
    val imeActionHandler = remember { KeyboardActionHandler { currentOnImeAction?.invoke() } }
    // Bumped after every reported edit, so the write-back below also runs when the caller keeps
    // the same value and thereby rejects the edit.
    var reportedEdits by remember { mutableIntStateOf(0) }

    LaunchedEffect(value, reportedEdits) {
        if (state.text.toString() != value) {
            state.setTextAndPlaceCursorAtEnd(value)
        }
    }
    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }.collect { text ->
            if (text == currentValue) return@collect
            currentOnValueChange(text)
            reportedEdits++
        }
    }

    TextField(
        state = state,
        modifier = modifier,
        label = label,
        useLabelAsPlaceholder = useLabelAsPlaceholder,
        keyboardOptions = keyboardOptions,
        onKeyboardAction = if (onImeAction != null) imeActionHandler else null,
        lineLimits = when {
            singleLine -> TextFieldLineLimits.SingleLine
            else -> TextFieldLineLimits.MultiLine(maxHeightInLines = maxLines)
        },
    )
}

package com.snbc.eduhelper.ui.common

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.ui.today.MiuixTimePicker
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import java.time.LocalTime

/**
 * Miuix glass bottom-sheet time wheel picker replacing Material 3 [TimePicker].
 */
@Composable
fun AppTimePickerDialog(
    isVisible: Boolean,
    initialTime: LocalTime? = null,
    onTimeSelected: (LocalTime) -> Unit,
    onDismiss: () -> Unit,
    title: String = "选择时间",
) {
    val startTime = initialTime ?: LocalTime.of(12, 0)
    var hour by remember(isVisible, startTime) { mutableIntStateOf(startTime.hour) }
    var minute by remember(isVisible, startTime) { mutableIntStateOf(startTime.minute) }

    AppGlassBottomSheet(
        show = isVisible,
        onDismissRequest = onDismiss,
        title = title,
        progressiveBlur = false,
    ) { _ ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(top = 4.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "当前设定：%02d:%02d".format(hour, minute),
                fontSize = MiuixTheme.textStyles.body1.fontSize,
                fontWeight = FontWeight.Medium,
                color = MiuixTheme.colorScheme.primary,
            )

            Spacer(modifier = Modifier.height(14.dp))

            MiuixTimePicker(
                hour = hour,
                minute = minute,
                onTimeChange = { h, m ->
                    hour = h
                    minute = m
                },
            )

            Spacer(modifier = Modifier.height(20.dp))

            AppGlassDialogButtons(
                confirmText = "确定",
                onCancel = onDismiss,
                onConfirm = { onTimeSelected(LocalTime.of(hour, minute)) },
            )
        }
    }
}

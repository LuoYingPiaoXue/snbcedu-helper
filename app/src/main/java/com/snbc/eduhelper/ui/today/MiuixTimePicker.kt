package com.snbc.eduhelper.ui.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.basic.NumberPicker
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun MiuixTimePicker(
    hour: Int,
    minute: Int,
    onTimeChange: (hour: Int, minute: Int) -> Unit,
    modifier: Modifier = Modifier,
    visibleItemCount: Int = 3
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Hour Wheel
        NumberPicker(
            value = hour.coerceIn(0, 23),
            onValueChange = { newHour -> onTimeChange(newHour, minute) },
            range = 0..23,
            label = { "%02d".format(it) },
            visibleItemCount = visibleItemCount,
            wrapAround = true,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = ":",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MiuixTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        // Minute Wheel
        NumberPicker(
            value = minute.coerceIn(0, 59),
            onValueChange = { newMinute -> onTimeChange(hour, newMinute) },
            range = 0..59,
            label = { "%02d".format(it) },
            visibleItemCount = visibleItemCount,
            wrapAround = true,
            modifier = Modifier.weight(1f)
        )
    }
}

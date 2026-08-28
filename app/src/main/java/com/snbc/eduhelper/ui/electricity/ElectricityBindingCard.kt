package com.snbc.eduhelper.ui.electricity

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snbc.eduhelper.ui.common.liquidGlass
import com.snbc.eduhelper.ui.theme.AppThemeState
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun ElectricityBindingCard(
    inputRoomText: String,
    inputError: String?,
    isLoading: Boolean,
    onInputChange: (String) -> Unit,
    onBindClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = AppThemeState.isDarkTheme()
    val shape = RoundedCornerShape(22.dp)

    val iconGradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFF38EF7D),
            Color(0xFF11998E)
        )
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = shape,
                spotColor = Color(0xFF11998E).copy(alpha = if (isDark) 0.35f else 0.15f),
                ambientColor = Color(0xFF38EF7D).copy(alpha = if (isDark) 0.20f else 0.08f)
            )
            .liquidGlass(
                shape = shape,
                tint = MiuixTheme.colorScheme.surface,
                tintAlpha = if (isDark) 0.55f else 0.50f,
                blurRadius = 16.dp,
                borderWidth = 1.dp,
                borderColor = Color.White.copy(alpha = if (isDark) 0.18f else 0.40f),
                hasLensRefraction = true
            )
            .clip(shape)
            .padding(22.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(iconGradient),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "⚡", fontSize = 24.sp)
                }

                Column {
                    Text(
                        text = "绑定宿舍电表",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MiuixTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "绑定后可一键随时查询余额与通断电状态",
                        fontSize = 12.sp,
                        color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.60f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "房间名称",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MiuixTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            TextField(
                value = inputRoomText,
                onValueChange = onInputChange,
                label = "例如：3-302、1-106",
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onBindClick() }),
                modifier = Modifier.fillMaxWidth()
            )

            if (!inputError.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = inputError,
                    fontSize = 12.sp,
                    color = Color(0xFFE53935),
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "💡 提示：以宿舍电控录入名称为准（如 3 栋 302 室请输入 3-302）",
                fontSize = 11.sp,
                color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.50f),
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onBindClick,
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(
                    color = Color(0xFF10B981)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isLoading) "正在查询中…" else "立即绑定并查询",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

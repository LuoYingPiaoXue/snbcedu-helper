package com.snbc.eduhelper.ui.electricity

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.ui.common.AppIcons
import com.snbc.eduhelper.ui.common.AppTextField
import com.snbc.eduhelper.ui.common.AppTokens
import com.snbc.eduhelper.ui.common.LiquidGlassCard
import com.snbc.eduhelper.ui.common.SheetFormLabel
import com.snbc.eduhelper.ui.common.liquidGlassControl
import com.snbc.eduhelper.ui.theme.AppThemeState
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

private val ElectricityGreen = Color(0xFF10B981)

/**
 * Form that binds a dorm room to the app, so its meter can be looked up.
 *
 * @param inputError Why [inputRoomText] was refused; `null` when it has not been.
 * @param isLoading Whether a lookup is running, which disables the button.
 * @param onBindClick Binds the room and looks up its meter.
 */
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
    val colors = MiuixTheme.colorScheme

    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppTokens.PageMargin)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppTokens.CardPadding)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .liquidGlassControl(
                            shape = AppTokens.ControlShape,
                            tint = ElectricityGreen.copy(alpha = if (isDark) 0.30f else 0.14f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = AppIcons.Bolt,
                        contentDescription = null,
                        modifier = Modifier.size(26.dp),
                        tint = if (isDark) lerp(ElectricityGreen, Color.White, 0.35f) else ElectricityGreen
                    )
                }

                Column {
                    Text(
                        text = "绑定宿舍电表",
                        fontSize = MiuixTheme.textStyles.title4.fontSize,
                        fontWeight = FontWeight.Medium,
                        color = colors.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "绑定后可一键随时查询余额与通断电状态",
                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                        color = colors.onSurfaceVariantSummary
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            SheetFormLabel(text = "房间名称", modifier = Modifier.padding(horizontal = 4.dp))

            AppTextField(
                value = inputRoomText,
                onValueChange = onInputChange,
                label = "例如：3-302、1-106",
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                onImeAction = onBindClick,
                modifier = Modifier.fillMaxWidth()
            )

            if (!inputError.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = inputError,
                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                    fontWeight = FontWeight.Medium,
                    color = colors.error,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "提示：以宿舍电控录入名称为准（如 3 栋 302 室请输入 3-302）",
                fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                lineHeight = AppTokens.BodyLineHeight,
                color = colors.onSurfaceVariantSummary,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onBindClick,
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColorsPrimary(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = if (isLoading) "正在查询中…" else "立即绑定并查询")
            }
        }
    }
}

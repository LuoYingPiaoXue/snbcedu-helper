package com.snbc.eduhelper.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.ui.common.SheetLead
import com.snbc.eduhelper.ui.common.AppTextField
import com.snbc.eduhelper.ui.common.AppTokens
import com.snbc.eduhelper.ui.common.LiquidGlassButton
import com.snbc.eduhelper.ui.common.LiquidGlassButtonStyle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowBottomSheet

@Composable
fun LoginBottomSheet(
    isVisible: Boolean,
    isLoading: Boolean,
    errorMessage: String?,
    initialAccount: String?,
    onDismiss: () -> Unit,
    onLogin: (username: String, password: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var username by remember(isVisible) { mutableStateOf(initialAccount?.filterNot { it.isWhitespace() } ?: "") }
    var password by remember(isVisible) { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    WindowBottomSheet(
        show = isVisible,
        onDismissRequest = { if (!isLoading) onDismiss() },
        title = "绑定教务系统",
        allowDismiss = !isLoading,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 24.dp)
        ) {
            SheetLead(text = "登录强智教务系统，一键同步课表与学期课程")

            // Username field
            AppTextField(
                value = username,
                onValueChange = { input ->
                    // 过滤所有空格与换行符，保证纯单行有效输入
                    username = input.filterNot { it.isWhitespace() }
                },
                label = "学号",
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Ascii,
                    imeAction = ImeAction.Next
                ),
                onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Password field
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PasswordTextField(
                    value = password,
                    onValueChange = { input ->
                        // 过滤回车换行符，防止换行符误计入密码
                        password = input.filterNot { it == '\n' || it == '\r' }
                    },
                    visible = isPasswordVisible,
                    onDone = {
                        val cleanUser = username.trim()
                        if (cleanUser.isNotBlank() && password.isNotBlank() && !isLoading) {
                            focusManager.clearFocus()
                            onLogin(cleanUser, password)
                        }
                    },
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                LiquidGlassButton(
                    text = if (isPasswordVisible) "隐藏" else "显示",
                    onClick = { isPasswordVisible = !isPasswordVisible },
                    style = LiquidGlassButtonStyle.Secondary
                )
            }

            // Error text
            if (!errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MiuixTheme.colorScheme.errorContainer, AppTokens.ControlShape)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = errorMessage,
                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                        lineHeight = AppTokens.BodyLineHeight,
                        color = MiuixTheme.colorScheme.error
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LiquidGlassButton(
                    text = "取消",
                    onClick = onDismiss,
                    enabled = !isLoading,
                    style = LiquidGlassButtonStyle.Secondary,
                    contentPadding = PaddingValues(vertical = 12.dp),
                    modifier = Modifier.weight(1f)
                )

                LiquidGlassButton(
                    text = if (isLoading) "正在登录同步..." else "登录并同步课表",
                    onClick = {
                        focusManager.clearFocus()
                        onLogin(username.trim(), password)
                    },
                    enabled = !isLoading && username.isNotBlank() && password.isNotBlank(),
                    style = LiquidGlassButtonStyle.Primary,
                    contentPadding = PaddingValues(vertical = 12.dp),
                    modifier = Modifier.weight(2f)
                )
            }
        }
    }
}

/**
 * Password field of the edu-system login.
 *
 * Miuix 0.9.5 has no secure text field: its state-based [TextField] cannot mask input without
 * giving up password semantics, so this one field stays on the value-based overload.
 */
@Suppress("DEPRECATION")
@Composable
private fun PasswordTextField(
    value: String,
    onValueChange: (String) -> Unit,
    visible: Boolean,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        label = "教务系统密码",
        singleLine = true,
        maxLines = 1,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
    )
}

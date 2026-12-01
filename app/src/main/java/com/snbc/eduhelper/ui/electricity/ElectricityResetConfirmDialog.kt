package com.snbc.eduhelper.ui.electricity

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snbc.eduhelper.ui.common.AppTokens
import com.snbc.eduhelper.ui.common.SheetFormGroup
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowDialog

/** Asks to confirm unbinding the dorm room: the binding and the cached readings go with it. */
@Composable
fun ElectricityResetConfirmDialog(
    isVisible: Boolean,
    roomName: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MiuixTheme.colorScheme

    WindowDialog(
        show = isVisible,
        title = "重新绑定宿舍",
        onDismissRequest = onCancel,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp)
        ) {
            SheetFormGroup {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "当前绑定宿舍",
                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                        color = colors.onSurfaceVariantSummary
                    )
                    Text(
                        text = roomName.ifBlank { "未绑定房间" },
                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                        fontWeight = FontWeight.Medium,
                        color = colors.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "解绑后将清除本机的宿舍关联及电费缓存数据，确认后可重新输入楼栋与房间号进行绑定。",
                fontSize = MiuixTheme.textStyles.body1.fontSize,
                lineHeight = 24.sp,
                color = colors.onSurface,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "提示：解绑仅影响本机电费查询，不影响校园电费账户与实际余额。",
                fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                lineHeight = AppTokens.BodyLineHeight,
                color = colors.onSurfaceVariantActions,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TextButton(
                    text = "取消",
                    onClick = onCancel,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    text = "确认解绑",
                    onClick = onConfirm,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.textButtonColors(
                        color = colors.error.copy(alpha = 0.12f),
                        textColor = colors.error
                    )
                )
            }
        }
    }
}

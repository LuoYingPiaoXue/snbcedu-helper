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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snbc.eduhelper.model.StudentProfile
import com.snbc.eduhelper.ui.common.LiquidGlassButton
import com.snbc.eduhelper.ui.common.LiquidGlassButtonStyle
import com.snbc.eduhelper.ui.common.LiquidGlassCard
import com.snbc.eduhelper.ui.theme.AppThemeState
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun SettingsAccountCard(
    account: String?,
    lastSyncTime: String,
    onLoginClick: () -> Unit,
    onReSyncClick: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier,
    studentProfile: StudentProfile? = null,
    onCardClick: () -> Unit = onLoginClick
) {
    val isLoggedIn = !account.isNullOrBlank()
    val isDark = AppThemeState.isDarkTheme()
    val headerColor = if (isDark) Color(0xFF70B4FF) else MiuixTheme.colorScheme.primary

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "教务账号",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.3.sp,
            color = headerColor,
            modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
        )

        LiquidGlassCard(
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth(),
            onClick = { if (isLoggedIn) onCardClick() else onLoginClick() }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(
                            if (isLoggedIn) {
                                if (isDark) Color(0xFF1E3A8A).copy(alpha = 0.40f) else MiuixTheme.colorScheme.primary.copy(alpha = 0.16f)
                            } else {
                                if (isDark) Color.White.copy(alpha = 0.10f) else MiuixTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isLoggedIn) "🎓" else "👤",
                        fontSize = 22.sp
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    val realName = studentProfile?.name?.trim()?.ifBlank { null }
                    val studentId = studentProfile?.studentId?.trim()?.ifBlank { null } ?: account.orEmpty()

                    if (isLoggedIn) {
                        Text(
                            text = if (!realName.isNullOrBlank()) realName else "学号：$studentId",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MiuixTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "学号: $studentId",
                            fontSize = 12.sp,
                            color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.70f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "上次同步: $lastSyncTime",
                            fontSize = 11.sp,
                            color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.50f),
                            maxLines = 1
                        )
                    } else {
                        Text(
                            text = "未登录教务账号",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MiuixTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "点击绑定学号并同步最新课表",
                            fontSize = 12.sp,
                            color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                        )
                    }
                }

                if (isLoggedIn) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LiquidGlassButton(
                            text = "重新同步",
                            onClick = onReSyncClick,
                            style = LiquidGlassButtonStyle.Primary,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        )

                        LiquidGlassButton(
                            text = "退出",
                            onClick = onLogoutClick,
                            style = LiquidGlassButtonStyle.Secondary,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                } else {
                    LiquidGlassButton(
                        text = "去登录",
                        onClick = onLoginClick,
                        style = LiquidGlassButtonStyle.Primary,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

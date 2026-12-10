package com.snbc.eduhelper.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.model.StudentProfile
import com.snbc.eduhelper.ui.common.AppSectionTitle
import com.snbc.eduhelper.ui.common.AppTokens
import com.snbc.eduhelper.ui.common.LiquidGlassButton
import com.snbc.eduhelper.ui.common.LiquidGlassButtonStyle
import com.snbc.eduhelper.ui.common.LiquidGlassCard
import com.snbc.eduhelper.ui.common.liquidGlassControl
import com.snbc.eduhelper.ui.theme.AppThemeState
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Contacts
import top.yukonga.miuix.kmp.icon.symbol.Remove1
import top.yukonga.miuix.kmp.icon.symbol.Reset
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * The edu-system account the app is tied to, and when it last synced. Tapping the card opens the
 * student's profile, or the login sheet while there is no account.
 */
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
    val colors = MiuixTheme.colorScheme

    val realName = studentProfile?.name?.trim()?.ifBlank { null }
    val studentId = studentProfile?.studentId?.trim()?.ifBlank { null } ?: account.orEmpty()

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        AppSectionTitle(text = "教务账号")

        LiquidGlassCard(
            onClick = { if (isLoggedIn) onCardClick() else onLoginClick() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppTokens.PageMargin)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .padding(AppTokens.CardPadding),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .liquidGlassControl(
                            shape = CircleShape,
                            tint = if (isLoggedIn) {
                                colors.primary.copy(alpha = if (isDark) 0.28f else 0.14f)
                            } else {
                                colors.onSurface.copy(alpha = if (isDark) 0.10f else 0.06f)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Contacts),
                        contentDescription = null,
                        modifier = Modifier.size(26.dp),
                        tint = if (isLoggedIn) colors.primary else colors.onSurfaceVariantSummary
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp)
                ) {
                    if (isLoggedIn) {
                        Text(
                            text = realName ?: "学号：$studentId",
                            fontSize = MiuixTheme.textStyles.title4.fontSize,
                            fontWeight = FontWeight.Medium,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "学号: $studentId",
                            fontSize = MiuixTheme.textStyles.body2.fontSize,
                            color = colors.onSurfaceVariantSummary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "上次同步: $lastSyncTime",
                            fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                            color = colors.onSurfaceVariantSummary,
                            maxLines = 1
                        )
                    } else {
                        Text(
                            text = "未登录教务账号",
                            fontSize = MiuixTheme.textStyles.title4.fontSize,
                            fontWeight = FontWeight.Medium,
                            color = colors.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "点击绑定学号并同步最新课表",
                            fontSize = MiuixTheme.textStyles.body2.fontSize,
                            color = colors.onSurfaceVariantSummary
                        )
                    }
                }

                if (isLoggedIn) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        LiquidGlassButton(
                            text = "重新同步",
                            onClick = onReSyncClick,
                            leadingIcon = {
                                Icon(
                                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Reset),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = colors.onTertiaryContainer
                                )
                            }
                        )
                        LiquidGlassButton(
                            text = "退出",
                            onClick = onLogoutClick,
                            style = LiquidGlassButtonStyle.Secondary,
                            leadingIcon = {
                                Icon(
                                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Remove1),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = colors.onSurface.copy(alpha = if (isDark) 0.92f else 0.85f)
                                )
                            }
                        )
                    }
                } else {
                    LiquidGlassButton(text = "去登录", onClick = onLoginClick)
                }
            }
        }
    }
}

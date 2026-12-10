package com.snbc.eduhelper.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.model.StudentProfile
import com.snbc.eduhelper.ui.common.AppGlassActionButton
import com.snbc.eduhelper.ui.common.AppGlassBottomSheet
import com.snbc.eduhelper.ui.common.LiquidGlassCapsule
import com.snbc.eduhelper.ui.common.SheetFormGroup
import com.snbc.eduhelper.ui.theme.AppThemeState
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Contacts
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** The student behind the account, as the edu system has them. */
@Composable
fun StudentProfileBottomSheet(
    isVisible: Boolean,
    profile: StudentProfile?,
    account: String?,
    lastSyncTime: String,
    onDismiss: () -> Unit,
    onReSync: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = AppThemeState.isDarkTheme()
    val colors = MiuixTheme.colorScheme

    AppGlassBottomSheet(
        show = isVisible,
        onDismissRequest = onDismiss,
        title = "学生个人档案",
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(top = innerPadding.calculateTopPadding() + 8.dp, bottom = 24.dp)
        ) {
            val name = profile?.name?.trim()?.ifBlank { null } ?: "教务学生"
            val studentId = profile?.studentId?.trim()?.ifBlank { null } ?: account.orEmpty()
            val genderEth = listOfNotNull(
                profile?.gender?.trim()?.ifBlank { null },
                profile?.ethnicity?.trim()?.ifBlank { null }
            ).joinToString(" · ")

            // Portrait and name
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(
                            color = colors.primary.copy(alpha = if (isDark) 0.25f else 0.12f),
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Contacts),
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                        tint = colors.primary
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = name,
                            fontSize = MiuixTheme.textStyles.title3.fontSize,
                            fontWeight = FontWeight.Medium,
                            color = colors.onSurface
                        )
                        if (genderEth.isNotBlank()) {
                            LiquidGlassCapsule(text = genderEth)
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "学号: $studentId",
                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                        color = colors.onSurfaceVariantSummary
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            SheetFormGroup {
                ProfileInfoRow(label = "所属学院", value = profile?.department?.ifBlank { null } ?: "教务系统未分配")
                ProfileInfoRow(label = "就读专业", value = profile?.major?.ifBlank { null } ?: "教务系统未分配")
                ProfileInfoRow(label = "行政班级", value = profile?.className?.ifBlank { null } ?: "教务系统未分配")
                if (!profile?.birthday.isNullOrBlank()) {
                    ProfileInfoRow(label = "出生日期", value = formatBirthday(profile.birthday))
                }
                ProfileInfoRow(label = "上次同步", value = lastSyncTime)
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AppGlassActionButton(
                    text = "退出登录",
                    onClick = {
                        onDismiss()
                        onLogout()
                    },
                    role = GlassDialogButtonRole.Destructive,
                    modifier = Modifier.weight(1f)
                )

                AppGlassActionButton(
                    text = "重新同步",
                    onClick = {
                        onDismiss()
                        onReSync()
                    },
                    role = GlassDialogButtonRole.Primary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/** A labelled line of the student's record. */
@Composable
private fun ProfileInfoRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val colors = MiuixTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(end = 12.dp),
            fontSize = MiuixTheme.textStyles.body2.fontSize,
            color = colors.onSurfaceVariantSummary
        )
        Text(
            text = value,
            fontSize = MiuixTheme.textStyles.body2.fontSize,
            fontWeight = FontWeight.Medium,
            color = colors.onSurface,
            modifier = Modifier.weight(1f, fill = false)
        )
    }
}

private fun formatBirthday(raw: String): String {
    val trimmed = raw.trim()
    if (trimmed.length == 8 && trimmed.all { it.isDigit() }) {
        val y = trimmed.substring(0, 4)
        val m = trimmed.substring(4, 6)
        val d = trimmed.substring(6, 8)
        return "$y-$m-$d"
    }
    return trimmed
}

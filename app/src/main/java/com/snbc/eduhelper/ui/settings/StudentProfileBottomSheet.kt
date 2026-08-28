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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snbc.eduhelper.model.StudentProfile
import com.snbc.eduhelper.ui.common.LiquidGlassButton
import com.snbc.eduhelper.ui.common.LiquidGlassButtonStyle
import com.snbc.eduhelper.ui.common.LiquidGlassCapsule
import com.snbc.eduhelper.ui.common.LiquidGlassCard
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowBottomSheet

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
    WindowBottomSheet(
        show = isVisible,
        onDismissRequest = onDismiss,
        title = "学生个人档案",
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            val name = profile?.name?.trim()?.ifBlank { null } ?: "教务学生"
            val studentId = profile?.studentId?.trim()?.ifBlank { null } ?: account.orEmpty()
            val genderEth = listOfNotNull(
                profile?.gender?.trim()?.ifBlank { null },
                profile?.ethnicity?.trim()?.ifBlank { null }
            ).joinToString(" · ")

            // Header Avatar & Name
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(MiuixTheme.colorScheme.primary.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🎓",
                        fontSize = 28.sp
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
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MiuixTheme.colorScheme.onSurface
                        )

                        if (genderEth.isNotBlank()) {
                            LiquidGlassCapsule(
                                text = genderEth,
                                isHighlight = true
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "学号: $studentId",
                        fontSize = 13.sp,
                        color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Details Glass Card
            LiquidGlassCard(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfileInfoRow(label = "所属学院", value = profile?.department?.ifBlank { null } ?: "教务系统未分配")
                    ProfileInfoRow(label = "就读专业", value = profile?.major?.ifBlank { null } ?: "教务系统未分配")
                    ProfileInfoRow(label = "行政班级", value = profile?.className?.ifBlank { null } ?: "教务系统未分配")
                    if (!profile?.birthday.isNullOrBlank()) {
                        val formattedBday = formatBirthday(profile.birthday)
                        ProfileInfoRow(label = "出生日期", value = formattedBday)
                    }
                    ProfileInfoRow(label = "上次同步", value = lastSyncTime)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LiquidGlassButton(
                    text = "退出登录",
                    onClick = {
                        onDismiss()
                        onLogout()
                    },
                    style = LiquidGlassButtonStyle.Destructive,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    modifier = Modifier.weight(1f)
                )

                LiquidGlassButton(
                    text = "重新同步",
                    onClick = {
                        onDismiss()
                        onReSync()
                    },
                    style = LiquidGlassButtonStyle.Primary,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ProfileInfoRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.55f)
        )
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = MiuixTheme.colorScheme.onSurface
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

package com.snbc.eduhelper.ui.grade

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snbc.eduhelper.ui.common.LiquidGlassCapsule
import com.snbc.eduhelper.ui.common.liquidGlass
import com.snbc.eduhelper.ui.theme.AppThemeState
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun GradeStudentCard(
    studentName: String,
    studentId: String,
    selectedSemesterName: String,
    onSemesterClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = AppThemeState.isDarkTheme()
    val cardShape = RoundedCornerShape(18.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 6.dp,
                shape = cardShape,
                spotColor = Color.Black.copy(alpha = if (isDark) 0.25f else 0.06f),
                ambientColor = Color.Black.copy(alpha = if (isDark) 0.15f else 0.03f)
            )
            .liquidGlass(
                shape = cardShape,
                tint = MiuixTheme.colorScheme.surface,
                tintAlpha = if (isDark) 0.55f else 0.50f,
                blurRadius = 16.dp,
                borderWidth = 1.dp,
                borderColor = Color.White.copy(alpha = if (isDark) 0.15f else 0.40f),
                hasLensRefraction = true
            )
            .clip(cardShape)
            .padding(horizontal = 18.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                // Student Name
                Text(
                    text = studentName.ifEmpty { "未登录" },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MiuixTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(3.dp))

                // Student ID
                Text(
                    text = if (studentId.isNotBlank()) "学号: $studentId" else "点击登录后同步个人成绩",
                    fontSize = 12.sp,
                    color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.60f),
                    fontWeight = FontWeight.Normal
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Semester Selector LiquidGlass Capsule Button
            val iconTint = if (isDark) Color(0xFF90CAF9) else MiuixTheme.colorScheme.primary
            LiquidGlassCapsule(
                text = selectedSemesterName,
                isHighlight = true,
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "选择学期",
                        modifier = Modifier.size(16.dp),
                        tint = iconTint
                    )
                },
                onClick = onSemesterClick
            )
        }
    }
}

package com.snbc.eduhelper.ui.grade

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snbc.eduhelper.ui.common.LiquidGlassCapsule
import com.snbc.eduhelper.ui.theme.AppThemeState
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun GradeReportHeaderSection(
    gradeTypeName: String,
    onGradeTypeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "成绩单",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MiuixTheme.colorScheme.onSurface
        )

        GradeTypeCapsule(
            gradeTypeName = gradeTypeName,
            onClick = onGradeTypeClick
        )
    }
}

@Composable
fun GradeTypeCapsule(
    gradeTypeName: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = AppThemeState.isDarkTheme()
    val iconTint = if (isDark) Color(0xFF90CAF9) else MiuixTheme.colorScheme.primary

    LiquidGlassCapsule(
        text = gradeTypeName,
        isHighlight = true,
        trailingIcon = {
            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = "筛选成绩类型",
                modifier = Modifier.size(16.dp),
                tint = iconTint
            )
        },
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
fun GradeTableHeaderRow(
    modifier: Modifier = Modifier
) {
    val headerColor = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.55f)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "课程 ⬍",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = headerColor,
            modifier = Modifier.weight(2.7f),
            textAlign = TextAlign.Start
        )
        Text(
            text = "课程编号 ⬍",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = headerColor,
            modifier = Modifier.weight(2.1f),
            textAlign = TextAlign.Start
        )
        Text(
            text = "学分 ⬍",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = headerColor,
            modifier = Modifier.weight(0.9f),
            textAlign = TextAlign.Center
        )
        Text(
            text = "课程属性 ⬍",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = headerColor,
            modifier = Modifier.weight(1.3f),
            textAlign = TextAlign.Center
        )
        Text(
            text = "成绩 ⬍",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = headerColor,
            modifier = Modifier.weight(1.1f),
            textAlign = TextAlign.End
        )
    }
}

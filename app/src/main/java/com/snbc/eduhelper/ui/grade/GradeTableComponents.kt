package com.snbc.eduhelper.ui.grade

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.ui.common.AppSectionTitle
import com.snbc.eduhelper.ui.common.AppTokens
import com.snbc.eduhelper.ui.common.DropdownChevron
import com.snbc.eduhelper.ui.common.LiquidGlassCapsule
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** How far the table's content sits from the edge of the card it is on. */
internal val TABLE_MARGIN = AppTokens.CardPadding

/** The table's heading, with the control that picks which kind of grades it lists. */
@Composable
fun GradeReportHeaderSection(
    gradeTypeName: String,
    onGradeTypeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppSectionTitle(
        text = "成绩单",
        modifier = modifier,
        trailing = {
            GradeTypeCapsule(
                gradeTypeName = gradeTypeName,
                onClick = onGradeTypeClick
            )
        }
    )
}

@Composable
fun GradeTypeCapsule(
    gradeTypeName: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LiquidGlassCapsule(
        text = gradeTypeName,
        isHighlight = true,
        trailingIcon = { DropdownChevron(tint = MiuixTheme.colorScheme.onTertiaryContainer) },
        onClick = onClick,
        modifier = modifier
    )
}

/** Names of the table's columns. */
@Composable
fun GradeTableHeaderRow(
    modifier: Modifier = Modifier
) {
    val headerColor = MiuixTheme.colorScheme.onSurfaceVariantSummary
    val style = MiuixTheme.textStyles.footnote1.fontSize

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = TABLE_MARGIN)
            .padding(top = 8.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "课程",
            fontSize = style,
            fontWeight = FontWeight.Medium,
            color = headerColor,
            modifier = Modifier.weight(2.7f),
            textAlign = TextAlign.Start
        )
        Text(
            text = "课程编号",
            fontSize = style,
            fontWeight = FontWeight.Medium,
            color = headerColor,
            modifier = Modifier.weight(2.1f),
            textAlign = TextAlign.Start
        )
        Text(
            text = "学分",
            fontSize = style,
            fontWeight = FontWeight.Medium,
            color = headerColor,
            modifier = Modifier.weight(0.9f),
            textAlign = TextAlign.Center
        )
        Text(
            text = "课程属性",
            fontSize = style,
            fontWeight = FontWeight.Medium,
            color = headerColor,
            modifier = Modifier.weight(1.3f),
            textAlign = TextAlign.Center
        )
        Text(
            text = "成绩",
            fontSize = style,
            fontWeight = FontWeight.Medium,
            color = headerColor,
            modifier = Modifier.weight(1.1f),
            textAlign = TextAlign.End
        )
    }
}

package com.snbc.eduhelper.ui.today

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.data.TermStatus
import com.snbc.eduhelper.ui.common.AppTokens
import com.snbc.eduhelper.ui.common.LiquidGlassButton
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** The term has not begun. Counts down to it and offers a look at its first week. */
@Composable
fun VacationCountdownCard(
    termStatus: TermStatus.BeforeTerm,
    semesterStartDate: String,
    onPreviewWeek1Click: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(AppTokens.CardPadding)
    ) {
        FocusCardHeader(label = "假期蓄势中", badge = "倒计时 ${termStatus.daysLeft} 天")

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "新学期蓄势待发，好好享受假期吧",
            fontSize = MiuixTheme.textStyles.title3.fontSize,
            fontWeight = FontWeight.Medium,
            color = MiuixTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(6.dp))

        FocusBodyText(text = "开学日期：$semesterStartDate · 第 1 周课表已排布就绪")

        Spacer(modifier = Modifier.height(16.dp))

        LiquidGlassButton(
            text = "预览开学第 1 周课表",
            onClick = onPreviewWeek1Click,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 10.dp)
        )
    }
}

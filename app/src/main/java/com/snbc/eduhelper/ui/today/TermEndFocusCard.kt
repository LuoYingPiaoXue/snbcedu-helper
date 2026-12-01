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
import com.snbc.eduhelper.ui.common.AppTokens
import com.snbc.eduhelper.ui.common.LiquidGlassButton
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** The term is over. Offers a look back at the timetable it ran on. */
@Composable
fun TermEndFocusCard(
    daysPassed: Int,
    onViewHistoryScheduleClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(AppTokens.CardPadding)
    ) {
        FocusCardHeader(label = "本学期圆满结课", badge = "已结课 $daysPassed 天")

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "辛苦啦！本学期课程已圆满结束",
            fontSize = MiuixTheme.textStyles.title3.fontSize,
            fontWeight = FontWeight.Medium,
            color = MiuixTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(6.dp))

        FocusBodyText(text = "卸下书包，好好休息，尽情享受属于你的假期时光吧")

        Spacer(modifier = Modifier.height(16.dp))

        LiquidGlassButton(
            text = "查看历史课表",
            onClick = onViewHistoryScheduleClick,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 10.dp)
        )
    }
}

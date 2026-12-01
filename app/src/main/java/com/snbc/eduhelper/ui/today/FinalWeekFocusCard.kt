package com.snbc.eduhelper.ui.today

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.ui.common.AppTokens
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** The last week of the term and nothing left to attend today. */
@Composable
fun FinalWeekFocusCard(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(AppTokens.CardPadding)
    ) {
        FocusCardHeader(label = "学期最后一周", badge = "全力以赴")

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "本学期最后一战，全力以赴！",
            fontSize = MiuixTheme.textStyles.title3.fontSize,
            fontWeight = FontWeight.Medium,
            color = MiuixTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(6.dp))

        FocusBodyText(text = "课程即将画上句号，考完就能痛快迎接假期啦")
    }
}

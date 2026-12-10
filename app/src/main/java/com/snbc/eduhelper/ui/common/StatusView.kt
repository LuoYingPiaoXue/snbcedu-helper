package com.snbc.eduhelper.ui.common

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.ui.theme.AppThemeState
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Stand-in for content that is loading, missing or could not be fetched: a spinner or an icon, a
 * line saying what happened, and the way out if there is one.
 *
 * @param title What happened.
 * @param icon Icon on a tile of [tint]. `null`, the default, shows a spinner instead.
 * @param message Line under the title that says more.
 * @param actionLabel Label of the button that offers the way out; `null` hides the button.
 * @param onAction Called when the button is tapped.
 */
@Composable
fun StatusView(
    title: String,
    modifier: Modifier = Modifier,
    icon: VariableSymbol? = null,
    tint: Color = MiuixTheme.colorScheme.primary,
    message: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val isDark = AppThemeState.isDarkTheme()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp)
            .padding(top = 48.dp, bottom = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .liquidGlassControl(
                        shape = AppTokens.TileShape,
                        tint = tint.copy(alpha = if (isDark) 0.28f else 0.12f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = rememberSymbolPainter(icon),
                    contentDescription = null,
                    modifier = Modifier.size(30.dp),
                    tint = tint
                )
            }
        } else {
            CircularProgressIndicator(modifier = Modifier.size(36.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = title,
            fontSize = MiuixTheme.textStyles.title4.fontSize,
            fontWeight = FontWeight.Medium,
            color = MiuixTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        if (message != null) {
            Spacer(modifier = Modifier.height(6.dp))
            PageCaption(
                text = message,
                textAlign = TextAlign.Center
            )
        }

        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(20.dp))
            TextButton(
                text = actionLabel,
                onClick = onAction,
                colors = ButtonDefaults.textButtonColorsPrimary()
            )
        }
    }
}

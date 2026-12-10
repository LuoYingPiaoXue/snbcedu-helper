package com.snbc.eduhelper.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.ui.common.AppSectionTitle
import com.snbc.eduhelper.ui.common.AppTokens
import com.snbc.eduhelper.ui.common.LiquidGlassButton
import com.snbc.eduhelper.ui.common.LiquidGlassButtonStyle
import com.snbc.eduhelper.ui.common.LiquidGlassCard
import com.snbc.eduhelper.ui.common.LocalLiquidBackdrop
import com.snbc.eduhelper.ui.common.LocalOverlayBackdrop
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * A titled group of settings, as Miuix lays them out: a small title over a card of rows.
 */
@Composable
fun SettingsGroup(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        AppSectionTitle(text = title)
        SettingsCard(content = content)
    }
}

/** Glass card that holds the rows of one group of settings. */
@Composable
fun SettingsCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppTokens.PageMargin)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            content = content
        )
    }
}

@Composable
fun SettingsDivider(
    modifier: Modifier = Modifier
) {
    HorizontalDivider(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppTokens.CardPadding)
    )
}

/**
 * Row of a setting. Tapping it calls [onClick], which opens whatever chooses its value.
 *
 * What stands at the end of the row is [value], followed by Miuix's arrow. A row with an
 * [actionButtonText] gets that button instead, and no arrow: the button acts in place.
 *
 * @param subtitle Line under the title that says what the setting does.
 * @param value What the setting is set to.
 * @param actionButtonText Label of a button that acts in place.
 * @param actionButtonStyle Style of that button.
 * @param onActionButtonClick Called when the button is tapped.
 */
@Composable
fun SettingsItem(
    title: String,
    subtitle: String? = null,
    value: String? = null,
    actionButtonText: String? = null,
    onActionButtonClick: (() -> Unit)? = null,
    actionButtonStyle: LiquidGlassButtonStyle = LiquidGlassButtonStyle.Primary,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val buttonLabel = actionButtonText
    val onButtonClick = onActionButtonClick

    when {
        buttonLabel != null && onButtonClick != null -> BasicComponent(
            title = title,
            summary = subtitle,
            endActions = {
                LiquidGlassButton(
                    text = buttonLabel,
                    onClick = onButtonClick,
                    style = actionButtonStyle
                )
            },
            insideMargin = PaddingValues(AppTokens.CardPadding),
            onClick = onClick,
            modifier = modifier
        )

        value.isNullOrBlank() -> ArrowPreference(
            title = title,
            summary = subtitle,
            onClick = onClick,
            modifier = modifier
        )

        else -> ArrowPreference(
            title = title,
            summary = subtitle,
            endActions = { SettingsValue(value) },
            onClick = onClick,
            modifier = modifier
        )
    }
}

/** What a setting is set to, in the style Miuix gives the end of a row. */
@Composable
private fun SettingsValue(value: String) {
    Text(
        text = value,
        fontSize = MiuixTheme.textStyles.body2.fontSize,
        color = MiuixTheme.colorScheme.onSurfaceVariantActions,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

/** Row of a setting that is either on or off. Tapping the row switches it. */
@Composable
fun SettingsSwitchItem(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    SwitchPreference(
        title = title,
        summary = subtitle,
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier
    )
}

/** Row of a setting whose choices open in an anchored [GlassDropdownPreference]. */
@Composable
fun SettingsDropdownItem(
    title: String,
    items: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    GlassDropdownPreference(
        onSelectedIndexChange = onSelectedIndexChange,
        items = items,
        selectedIndex = selectedIndex,
        title = title,
        backdrop = LocalOverlayBackdrop.current ?: LocalLiquidBackdrop.current,
        summary = subtitle,
        modifier = modifier
    )
}

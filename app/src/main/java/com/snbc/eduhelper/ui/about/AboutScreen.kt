package com.snbc.eduhelper.ui.about

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.snbc.eduhelper.BuildConfig
import com.snbc.eduhelper.ui.common.AppPage
import com.snbc.eduhelper.ui.common.AppTokens
import com.snbc.eduhelper.ui.common.LiquidGlassCard
import com.snbc.eduhelper.ui.common.LiquidGlassCapsule
import com.snbc.eduhelper.ui.common.isScrolledBack
import com.snbc.eduhelper.ui.common.pageScroll
import com.snbc.eduhelper.ui.settings.SettingsDivider
import com.snbc.eduhelper.ui.settings.SettingsGroup
import com.snbc.eduhelper.ui.settings.SettingsItem
import com.snbc.eduhelper.ui.theme.AppThemeState
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun AboutScreen(
    onBack: () -> Unit,
    onNavigateToLicenses: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current
    val scrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()

    BackHandler(onBack = onBack)

    AppPage(
        title = "关于软件",
        onBack = onBack,
        scrollBehavior = scrollBehavior,
        isContentScrolled = isScrolledBack(listState),
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .pageScroll(scrollBehavior),
            overscrollEffect = null,
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding(),
                bottom = 32.dp
            )
        ) {
            item(key = "hero") {
                AboutAppHero(modifier = Modifier.padding(top = 8.dp))
            }

            // Open Source & Licensing Card Group
            item(key = "open_source") {
                SettingsGroup(title = "开源与社区") {
                    SettingsItem(
                        title = "开发者首页",
                        subtitle = "落桜飘雪",
                        value = "GitHub",
                        onClick = {
                            uriHandler.openUri("https://github.com/LuoYingPiaoXue")
                        }
                    )
                    SettingsDivider()
                    SettingsItem(
                        title = "查看源码",
                        subtitle = "GitHub 开源仓库 · 欢迎 Star 与提交 PR",
                        value = "GitHub",
                        onClick = {
                            uriHandler.openUri("https://github.com/LuoYingPiaoXue/snbcedu-helper")
                        }
                    )
                    SettingsDivider()
                    SettingsItem(
                        title = "开源协议",
                        subtitle = "本项目采用 Apache License 2.0 开源",
                        value = "Apache-2.0",
                        onClick = {
                            uriHandler.openUri("https://www.apache.org/licenses/LICENSE-2.0.txt")
                        }
                    )
                    SettingsDivider()
                    SettingsItem(
                        title = "第三方开源声明",
                        subtitle = "查看本项目引用的所有开源库与组件明细",
                        value = "${ThirdPartyLicensesData.libraries.size} 项",
                        onClick = onNavigateToLicenses
                    )
                }
            }
        }
    }
}

/** The app's icon, name and version, at the top of the page. */
@Composable
private fun AboutAppHero(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isDark = AppThemeState.isDarkTheme()
    val appIcon = remember(context) {
        try {
            context.packageManager.getApplicationIcon(context.packageName)
        } catch (_: Exception) {
            null
        }
    }

    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppTokens.PageMargin)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 28.dp, horizontal = AppTokens.CardPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .shadow(
                        elevation = 8.dp,
                        shape = AppTokens.CardShape,
                        spotColor = Color.Black.copy(alpha = if (isDark) 0.40f else 0.15f),
                        ambientColor = Color.Black.copy(alpha = if (isDark) 0.20f else 0.08f)
                    )
                    .clip(AppTokens.CardShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = appIcon,
                    contentDescription = "应用图标",
                    modifier = Modifier.size(68.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "商小院助手",
                fontSize = MiuixTheme.textStyles.title2.fontSize,
                fontWeight = FontWeight.Medium,
                color = MiuixTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "SNBC Edu Helper for Android",
                fontSize = MiuixTheme.textStyles.body2.fontSize,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
            )

            Spacer(modifier = Modifier.height(14.dp))

            LiquidGlassCapsule(
                text = "v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE}) · ${if (BuildConfig.DEBUG) "Debug" else "Release"}"
            )
        }
    }
}

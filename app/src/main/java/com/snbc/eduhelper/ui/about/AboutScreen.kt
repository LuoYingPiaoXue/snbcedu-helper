package com.snbc.eduhelper.ui.about

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.snbc.eduhelper.BuildConfig
import com.snbc.eduhelper.ui.common.LiquidGlassCard
import com.snbc.eduhelper.ui.common.SubScreenTopBar
import com.snbc.eduhelper.ui.settings.SettingsDivider
import com.snbc.eduhelper.ui.settings.SettingsGroup
import com.snbc.eduhelper.ui.settings.SettingsItem
import com.snbc.eduhelper.ui.theme.AppThemeState
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun AboutScreen(
    onBack: () -> Unit,
    onNavigateToLicenses: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current
    val isDark = AppThemeState.isDarkTheme()

    BackHandler(onBack = onBack)

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(bottom = 96.dp)
        ) {
            item {
                SubScreenTopBar(
                    title = "关于软件",
                    subtitle = "SNBC Edu Helper",
                    onBack = onBack,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(18.dp))
            }

            // App Brand Hero Section
            item {
                AboutAppHero(
                    isDark = isDark,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(22.dp))
            }

            // Open Source & Licensing Card Group
            item {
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

@Composable
private fun AboutAppHero(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appIcon = remember(context) {
        try {
            context.packageManager.getApplicationIcon(context.packageName)
        } catch (_: Exception) {
            null
        }
    }

    LiquidGlassCard(
        shape = RoundedCornerShape(24.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // App Icon with smooth rounded border & elevation
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .shadow(
                        elevation = 8.dp,
                        shape = RoundedCornerShape(20.dp),
                        spotColor = Color.Black.copy(alpha = if (isDark) 0.40f else 0.15f),
                        ambientColor = Color.Black.copy(alpha = if (isDark) 0.20f else 0.08f)
                    )
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = if (isDark) 0.20f else 0.60f),
                        shape = RoundedCornerShape(20.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = appIcon,
                    contentDescription = "应用图标",
                    modifier = Modifier.size(72.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // App Name
            Text(
                text = "商小院助手",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MiuixTheme.colorScheme.onSurface,
                letterSpacing = (-0.2).sp
            )

            Spacer(modifier = Modifier.height(2.dp))

            // English / Tagline
            Text(
                text = "SNBC Edu Helper for Android",
                fontSize = 13.sp,
                color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.60f)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Version Badge
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MiuixTheme.colorScheme.primary.copy(alpha = if (isDark) 0.18f else 0.10f))
                    .border(
                        width = 0.8.dp,
                        color = MiuixTheme.colorScheme.primary.copy(alpha = if (isDark) 0.35f else 0.20f),
                        shape = CircleShape
                    )
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE}) · Release",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isDark) Color(0xFF70B4FF) else MiuixTheme.colorScheme.primary
                )
            }
        }
    }
}

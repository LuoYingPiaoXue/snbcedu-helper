package com.snbc.eduhelper.ui.about

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snbc.eduhelper.ui.common.LiquidGlassCard
import com.snbc.eduhelper.ui.common.SubScreenTopBar
import com.snbc.eduhelper.ui.theme.AppThemeState
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun LicenseScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current
    val isDark = AppThemeState.isDarkTheme()
    val libraries = remember { ThirdPartyLicensesData.libraries }

    BackHandler(onBack = onBack)

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 96.dp)
        ) {
            item {
                SubScreenTopBar(
                    title = "第三方开源声明",
                    subtitle = "Third-Party Licenses (${libraries.size})",
                    onBack = onBack
                )
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "本项目基于以下优秀的开源软件与组件构建，向所有开源项目作者及贡献者致以崇高的敬意。",
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.60f),
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            itemsIndexed(
                items = libraries,
                key = { _, lib -> lib.artifact }
            ) { _, library ->
                LicenseLibraryCard(
                    library = library,
                    isDark = isDark,
                    onClick = {
                        if (library.url.isNotBlank()) {
                            uriHandler.openUri(library.url)
                        }
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun LicenseLibraryCard(
    library: ThirdPartyLibrary,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val itemShape = RoundedCornerShape(18.dp)

    val pressedBg by animateColorAsState(
        targetValue = if (isPressed) MiuixTheme.colorScheme.onSurface.copy(alpha = 0.06f) else Color.Transparent,
        animationSpec = tween(80),
        label = "LicenseCardPress"
    )

    LiquidGlassCard(
        shape = itemShape,
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(itemShape)
                .background(pressedBg)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                )
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header row: Library Name + Version/License Badges + Arrow
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = library.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MiuixTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // License Badge
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MiuixTheme.colorScheme.primary.copy(alpha = if (isDark) 0.16f else 0.08f))
                                .border(
                                    width = 0.6.dp,
                                    color = MiuixTheme.colorScheme.primary.copy(alpha = if (isDark) 0.30f else 0.15f),
                                    shape = CircleShape
                                )
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = library.license,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (isDark) Color(0xFF70B4FF) else MiuixTheme.colorScheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        // Version text
                        Text(
                            text = "v${library.version}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.50f)
                        )

                        Spacer(modifier = Modifier.width(4.dp))

                        Text(
                            text = "›",
                            fontSize = 16.sp,
                            color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.40f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Artifact Identifier
                Text(
                    text = library.artifact,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Description
                Text(
                    text = library.description,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.70f)
                )
            }
        }
    }
}

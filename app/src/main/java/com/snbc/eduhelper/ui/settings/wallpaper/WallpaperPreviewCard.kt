package com.snbc.eduhelper.ui.settings.wallpaper

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.snbc.eduhelper.ui.common.LiquidGlassCapsule
import com.snbc.eduhelper.ui.common.LiquidGlassCard
import com.snbc.eduhelper.ui.theme.AppThemeState
import com.snbc.eduhelper.utils.WallpaperManager
import kotlinx.coroutines.Dispatchers
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun WallpaperPreviewCard(
    hasCustomBackground: Boolean,
    backgroundDimAlpha: Float,
    backgroundBlurRadius: Float,
    backgroundTimestamp: Long,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isDark = AppThemeState.isDarkTheme()
    val config = LocalConfiguration.current
    val previewHeight = (config.screenHeightDp * 0.38f).coerceIn(240f, 350f).dp

    val wallpaperFile = remember(hasCustomBackground, backgroundTimestamp) {
        if (hasCustomBackground) WallpaperManager.getWallpaperFile(context) else null
    }

    val containerShape = RoundedCornerShape(22.dp)
    val borderColor = if (isDark) Color.White.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.60f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(previewHeight)
            .shadow(
                elevation = 10.dp,
                shape = containerShape,
                spotColor = Color.Black.copy(alpha = if (isDark) 0.40f else 0.12f),
                ambientColor = Color.Black.copy(alpha = if (isDark) 0.20f else 0.05f)
            )
            .clip(containerShape)
            .border(width = 1.2.dp, color = borderColor, shape = containerShape)
    ) {
        // 1. Wallpaper & Filter Backdrop Layer
        if (hasCustomBackground && wallpaperFile != null) {
            val imageRequest = remember(wallpaperFile, backgroundTimestamp) {
                ImageRequest.Builder(context)
                    .data(wallpaperFile)
                    .dispatcher(Dispatchers.IO)
                    .memoryCacheKey("wallpaper_preview_$backgroundTimestamp")
                    .crossfade(false)
                    .build()
            }

            val imageModifier = if (backgroundBlurRadius > 0.5f) {
                Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = 1.06f
                        scaleY = 1.06f
                    }
                    .blur(
                        radius = backgroundBlurRadius.dp,
                        edgeTreatment = BlurredEdgeTreatment.Unbounded
                    )
            } else {
                Modifier.fillMaxSize()
            }

            AsyncImage(
                model = imageRequest,
                contentDescription = "壁纸预览",
                contentScale = ContentScale.Crop,
                modifier = imageModifier
            )

            // Dim Mask Overlay
            val dimColor = if (isDark) {
                Color.Black.copy(alpha = backgroundDimAlpha.coerceIn(0.0f, 0.85f))
            } else {
                Color.White.copy(alpha = (backgroundDimAlpha * 0.85f).coerceIn(0.0f, 0.85f))
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(dimColor)
            )
        } else {
            val defaultGradient = if (isDark) {
                Brush.verticalGradient(listOf(Color(0xFF1F2430), Color(0xFF10131A)))
            } else {
                Brush.verticalGradient(listOf(Color(0xFFEEF2F6), Color(0xFFE2E8F0)))
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(defaultGradient)
            )
        }

        // 2. Miniature Mock UI Layer
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Mock Status Bar & Header
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "09:41",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.80f)
                    )
                    Text(
                        text = "5G  100%",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.70f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "今日 · 第 12 周",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MiuixTheme.colorScheme.onSurface
                    )
                    LiquidGlassCapsule(
                        text = "实时效果预览",
                        tint = MiuixTheme.colorScheme.primary,
                        isHighlight = true
                    )
                }
            }

            // Mock Focus Course Card
            LiquidGlassCard(
                shape = RoundedCornerShape(14.dp),
                blurRadius = 10.dp,
                elevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF10B981))
                            )
                            Text(
                                text = "第 3-4 节 · 正在进行",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF10B981)
                            )
                        }
                        Text(
                            text = "一教 302",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "高等数学 (下) · 微积分与微分方程",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MiuixTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "09:55 - 11:35 · 主讲：王教授",
                        fontSize = 10.sp,
                        color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                    )
                }
            }

            // Mock Weekday Strip & Mini Floating Dock
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("一", "二", "三", "四", "五").forEach { day ->
                        val isToday = day == "三"
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isToday) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = day,
                                fontSize = 10.sp,
                                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                                color = if (isToday) Color.White else MiuixTheme.colorScheme.onSurface.copy(alpha = 0.70f)
                            )
                        }
                    }
                }

                // Mini Capsule Dock Mockup
                LiquidGlassCapsule(
                    text = "•••  胶囊导航  •••",
                    isHighlight = false
                )
            }
        }
    }
}

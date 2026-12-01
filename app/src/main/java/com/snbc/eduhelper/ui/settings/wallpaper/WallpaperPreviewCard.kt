package com.snbc.eduhelper.ui.settings.wallpaper

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.snbc.eduhelper.ui.theme.AppThemeState
import com.snbc.eduhelper.utils.WallpaperManager
import kotlinx.coroutines.Dispatchers

/**
 * The wallpaper with the mask and blur currently set, shown behind a miniature of the main page,
 * so the effect of the settings can be judged before leaving the page.
 *
 * @param backgroundDimAlpha Strength of the mask that keeps the page legible over the wallpaper.
 * @param backgroundBlurRadius Blur applied to the wallpaper itself.
 * @param backgroundTimestamp When the wallpaper was last replaced; picks it up again when it does.
 */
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

    val containerShape = RoundedCornerShape(24.dp)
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

        // 2. Miniature of the main page
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            PreviewHeader()
            PreviewFocusCard()
            PreviewFooter()
        }
    }
}

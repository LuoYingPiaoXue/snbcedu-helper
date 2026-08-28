package com.snbc.eduhelper.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.snbc.eduhelper.ui.theme.AppThemeState
import com.snbc.eduhelper.utils.WallpaperManager
import kotlinx.coroutines.Dispatchers
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun CustomBackgroundSurface(
    hasCustomBackground: Boolean,
    backgroundDimAlpha: Float,
    backgroundBlurRadius: Float = 0f,
    backgroundTimestamp: Long,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val isDark = AppThemeState.isDarkTheme()
    val backdrop = rememberLayerBackdrop()

    val wallpaperFile = remember(hasCustomBackground, backgroundTimestamp) {
        if (hasCustomBackground) WallpaperManager.getWallpaperFile(context) else null
    }

    CompositionLocalProvider(LocalLiquidBackdrop provides backdrop) {
        Box(modifier = modifier.fillMaxSize()) {
            // Backdrop source layer (Image or base theme background)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(backdrop)
            ) {
                if (hasCustomBackground && wallpaperFile != null) {
                    val imageRequest = remember(wallpaperFile, backgroundTimestamp) {
                        ImageRequest.Builder(context)
                            .data(wallpaperFile)
                            .dispatcher(Dispatchers.IO)
                            .memoryCacheKey("wallpaper_$backgroundTimestamp")
                            .crossfade(false)
                            .build()
                    }

                    val imageModifier = if (backgroundBlurRadius > 0.5f) {
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = 1.05f
                                scaleY = 1.05f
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
                        contentDescription = "课表背景",
                        contentScale = ContentScale.Crop,
                        modifier = imageModifier
                    )

                    // Dimming Overlay (Adaptive for Light/Dark themes)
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
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MiuixTheme.colorScheme.background)
                    )
                }
            }

            // Foreground Content
            content()
        }
    }
}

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
import com.snbc.eduhelper.ui.theme.AppThemeState
import com.snbc.eduhelper.utils.WallpaperManager
import kotlinx.coroutines.Dispatchers
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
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

    CompositionLocalProvider(
        LocalLiquidBackdrop provides backdrop,
        LocalOnWallpaper provides hasCustomBackground
    ) {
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
                    // Miuix lays its pages on `surface`, a step off the `surfaceContainer` its
                    // cards are made of, so a glass card still stands out from the page.
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MiuixTheme.colorScheme.surface)
                    )
                }
            }

            // Foreground Content
            content()
        }
    }
}

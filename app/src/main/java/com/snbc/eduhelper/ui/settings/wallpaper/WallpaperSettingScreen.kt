package com.snbc.eduhelper.ui.settings.wallpaper

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.ui.common.AppPage
import com.snbc.eduhelper.ui.common.AppTokens
import com.snbc.eduhelper.ui.common.ImageCropper
import com.snbc.eduhelper.ui.common.isScrolledBack
import com.snbc.eduhelper.ui.common.pageScroll
import com.snbc.eduhelper.ui.settings.SettingsViewModel
import com.snbc.eduhelper.utils.WallpaperManager
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior

@Composable
fun WallpaperSettingScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val config = LocalConfiguration.current
    val scrollBehavior = MiuixScrollBehavior()
    val scrollState = rememberScrollState()
    val screenAspectRatio = remember(config) {
        config.screenWidthDp.toFloat() / config.screenHeightDp.coerceAtLeast(1).toFloat()
    }

    var pendingCropBitmap by remember { mutableStateOf<ImageBitmap?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val bitmap = WallpaperManager.decodeUriToBitmap(context, uri)
                if (bitmap != null) {
                    pendingCropBitmap = bitmap
                } else {
                    Toast.makeText(context, "图片解析失败，请重试", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    LaunchedEffect(state.toastMessage) {
        state.toastMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearToast()
        }
    }

    BackHandler(onBack = onBack)

    AppPage(
        title = "课表背景壁纸",
        subtitle = "个性化壁纸、遮罩深度与毛玻璃效果",
        onBack = onBack,
        scrollBehavior = scrollBehavior,
        isContentScrolled = isScrolledBack(scrollState),
        modifier = modifier
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .pageScroll(scrollBehavior)
                    .padding(top = innerPadding.calculateTopPadding(), bottom = 32.dp)
            ) {
                // Real-Time Live Preview Viewport
                WallpaperPreviewCard(
                    hasCustomBackground = state.hasCustomBackground,
                    backgroundDimAlpha = state.backgroundDimAlpha,
                    backgroundBlurRadius = state.backgroundBlurRadius,
                    backgroundTimestamp = state.backgroundTimestamp,
                    modifier = Modifier
                        .padding(horizontal = AppTokens.PageMargin)
                        .padding(top = 8.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Sliders, Controls & Management Sections
                WallpaperControlSections(
                    hasCustomBackground = state.hasCustomBackground,
                    isSavingBackground = state.isSavingBackground,
                    backgroundDimAlpha = state.backgroundDimAlpha,
                    backgroundBlurRadius = state.backgroundBlurRadius,
                    onPickWallpaper = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onClearWallpaper = viewModel::clearCustomBackground,
                    onDimAlphaChange = viewModel::setBackgroundDimAlpha,
                    onBlurRadiusChange = viewModel::setBackgroundBlurRadius,
                    onApplyPreset = viewModel::applyWallpaperPreset
                )
            }

            // Image Cropper Dialog
            if (pendingCropBitmap != null) {
                ImageCropper(
                    imageBitmap = pendingCropBitmap,
                    aspectRatio = screenAspectRatio,
                    onCropConfirmed = { bytes ->
                        viewModel.saveCroppedWallpaper(context, bytes)
                        pendingCropBitmap = null
                    },
                    onDismiss = {
                        pendingCropBitmap = null
                    }
                )
            }
        }
    }
}

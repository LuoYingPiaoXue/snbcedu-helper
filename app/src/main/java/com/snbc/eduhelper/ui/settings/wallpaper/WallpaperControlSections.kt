package com.snbc.eduhelper.ui.settings.wallpaper

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snbc.eduhelper.ui.common.LiquidGlassButtonStyle
import com.snbc.eduhelper.ui.common.LiquidGlassCapsule
import com.snbc.eduhelper.ui.common.LiquidGlassCard
import com.snbc.eduhelper.ui.settings.SettingsDivider
import com.snbc.eduhelper.ui.settings.SettingsGroup
import com.snbc.eduhelper.ui.settings.SettingsItem
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.preference.SliderPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

private data class WallpaperPreset(
    val name: String,
    val dimAlpha: Float,
    val blurRadius: Float,
    val desc: String
)

private val WALLPAPER_PRESETS = listOf(
    WallpaperPreset("纯净透亮", 0.20f, 0f, "0dp / 20%"),
    WallpaperPreset("均衡推荐", 0.35f, 12f, "12dp / 35%"),
    WallpaperPreset("朦胧磨砂", 0.48f, 20f, "20dp / 48%"),
    WallpaperPreset("深邃沉浸", 0.65f, 28f, "28dp / 65%")
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WallpaperControlSections(
    hasCustomBackground: Boolean,
    isSavingBackground: Boolean,
    backgroundDimAlpha: Float,
    backgroundBlurRadius: Float,
    onPickWallpaper: () -> Unit,
    onClearWallpaper: () -> Unit,
    onDimAlphaChange: (Float) -> Unit,
    onBlurRadiusChange: (Float) -> Unit,
    onApplyPreset: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    Column(modifier = modifier.fillMaxWidth()) {
        // 1. Wallpaper Source Management
        SettingsGroup(title = "壁纸管理") {
            SettingsItem(
                title = "选择背景壁纸",
                subtitle = if (hasCustomBackground) {
                    "已应用自定义壁纸，点击可重新裁剪更换"
                } else {
                    "从相册选择照片并按屏幕比例裁剪为壁纸"
                },
                actionButtonText = if (isSavingBackground) {
                    "处理中..."
                } else if (hasCustomBackground) {
                    "更换壁纸"
                } else {
                    "从相册选取"
                },
                actionButtonStyle = LiquidGlassButtonStyle.Primary,
                onActionButtonClick = onPickWallpaper
            )

            if (hasCustomBackground) {
                SettingsDivider()
                SettingsItem(
                    title = "恢复默认背景",
                    subtitle = "清除自定义背景壁纸并重置视觉参数",
                    actionButtonText = "恢复默认",
                    actionButtonStyle = LiquidGlassButtonStyle.Destructive,
                    onActionButtonClick = onClearWallpaper
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 2. Visual Texture Sliders
        SettingsGroup(title = "视觉与质感调节") {
            SliderPreference(
                value = backgroundDimAlpha,
                onValueChange = onDimAlphaChange,
                title = "背景遮罩深度",
                summary = "调节遮罩透明度（0%~80%），保障文字与课表格子清晰易读",
                valueText = "${(backgroundDimAlpha * 100).toInt()}%",
                valueRange = 0f..0.80f,
                insideMargin = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            )

            SettingsDivider()

            SliderPreference(
                value = backgroundBlurRadius,
                onValueChange = onBlurRadiusChange,
                title = "背景模糊度",
                summary = "调节壁纸毛玻璃模糊程度（0dp~30dp），增强层次感与内容聚焦",
                valueText = "${backgroundBlurRadius.toInt()} dp",
                valueRange = 0f..30f,
                insideMargin = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 3. Quick Style Presets
        SettingsGroup(title = "一键预设风格") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WALLPAPER_PRESETS.forEach { preset ->
                        val isMatched = (backgroundBlurRadius - preset.blurRadius).let { kotlin.math.abs(it) < 1.5f } &&
                                (backgroundDimAlpha - preset.dimAlpha).let { kotlin.math.abs(it) < 0.04f }

                        LiquidGlassCapsule(
                            text = preset.name,
                            trailingText = preset.desc,
                            isHighlight = isMatched,
                            tint = if (isMatched) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onApplyPreset(preset.dimAlpha, preset.blurRadius)
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 4. Helpful Tips Card
        LiquidGlassCard(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = "💡 提示：高模糊度与适度遮罩可显著提升课表文字在复杂壁纸下的辨识度。调整后的视觉参数将即时全局生效于今日、课表及主界面。",
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
            )
        }
    }
}

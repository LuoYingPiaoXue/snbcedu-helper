package com.snbc.eduhelper.ui.theme

import android.app.Activity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.snbc.eduhelper.data.repository.ScheduleRepository
import com.snbc.eduhelper.model.ThemeMode
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.darkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme

@Immutable
data class CourseColorStyle(
    val background: Color,
    val text: Color,
    val border: Color,
    val badge: Color
)

object CoursePalette {
    private val lightPalette = listOf(
        CourseColorStyle(Color(0xFF3B82F6), Color(0xFF1D4ED8), Color(0xFF60A5FA), Color(0xFF2563EB)),
        CourseColorStyle(Color(0xFF10B981), Color(0xFF065F46), Color(0xFF34D399), Color(0xFF059669)),
        CourseColorStyle(Color(0xFF8B5CF6), Color(0xFF5B21B6), Color(0xFFA78BFA), Color(0xFF7C3AED)),
        CourseColorStyle(Color(0xFFF59E0B), Color(0xFF92400E), Color(0xFFFBBF24), Color(0xFFD97706)),
        CourseColorStyle(Color(0xFFF43F5E), Color(0xFF9F1239), Color(0xFFFB7185), Color(0xFFE11D48)),
        CourseColorStyle(Color(0xFF06B6D4), Color(0xFF155E75), Color(0xFF22D3EE), Color(0xFF0891B2)),
        CourseColorStyle(Color(0xFF6366F1), Color(0xFF3730A3), Color(0xFF818CF8), Color(0xFF4F46E5)),
        CourseColorStyle(Color(0xFFF97316), Color(0xFF9A3412), Color(0xFFFB923C), Color(0xFFEA580C))
    )

    private val darkPalette = listOf(
        CourseColorStyle(Color(0xFF1E3A8A), Color(0xFFBFDBFE), Color(0xFF3B82F6), Color(0xFF93C5FD)),
        CourseColorStyle(Color(0xFF064E3B), Color(0xFFA7F3D0), Color(0xFF10B981), Color(0xFF6EE7B7)),
        CourseColorStyle(Color(0xFF4C1D95), Color(0xFFDDD6FE), Color(0xFF8B5CF6), Color(0xFFC4B5FD)),
        CourseColorStyle(Color(0xFF78350F), Color(0xFFFDE68A), Color(0xFFF59E0B), Color(0xFFFCD34D)),
        CourseColorStyle(Color(0xFF881337), Color(0xFFFECDD3), Color(0xFFF43F5E), Color(0xFFFDA4AF)),
        CourseColorStyle(Color(0xFF164E63), Color(0xFFA5F3FC), Color(0xFF06B6D4), Color(0xFF67E8F9)),
        CourseColorStyle(Color(0xFF312E81), Color(0xFFC7D2FE), Color(0xFF6366F1), Color(0xFFA5B4FC)),
        CourseColorStyle(Color(0xFF7C2D12), Color(0xFFFFEDD5), Color(0xFFF97316), Color(0xFFFDBA74))
    )

    @Composable
    fun getCourseStyle(index: Int, isDimmed: Boolean = false): CourseColorStyle {
        val isDark = AppThemeState.isDarkTheme()
        val palette = if (isDark) darkPalette else lightPalette
        val baseStyle = palette[index.mod(palette.size)]

        val targetBackground = if (isDimmed) {
            (if (isDark) Color(0xFF1C2025) else Color(0xFFF1F3F5)).copy(alpha = 0.40f)
        } else {
            baseStyle.background.copy(alpha = 0.88f)
        }

        val targetText = if (isDimmed) {
            (if (isDark) Color(0xFF9EABB8) else Color(0xFF808894)).copy(alpha = 0.80f)
        } else {
            if (isDark) baseStyle.text else Color.White
        }

        val targetBorder = if (isDimmed) {
            (if (isDark) Color(0xFF2B313A) else Color(0xFFE1E4E8)).copy(alpha = 0.45f)
        } else {
            baseStyle.border.copy(alpha = 0.90f)
        }

        val targetBadge = if (isDimmed) {
            (if (isDark) Color(0xFF8B94A0) else Color(0xFF78818E)).copy(alpha = 0.80f)
        } else {
            if (isDark) baseStyle.badge else Color.White
        }

        return CourseColorStyle(
            background = targetBackground,
            text = targetText,
            border = targetBorder,
            badge = targetBadge
        )
    }
}

object AppThemeState {
    @Composable
    fun isDarkTheme(): Boolean {
        val themeMode by ScheduleRepository.getInstance().themeModeFlow.collectAsState()
        return when (themeMode) {
            ThemeMode.FOLLOW_SYSTEM -> isSystemInDarkTheme()
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
        }
    }

    @Composable
    fun colorSchemeMode(): ColorSchemeMode {
        val themeMode by ScheduleRepository.getInstance().themeModeFlow.collectAsState()
        return when (themeMode) {
            ThemeMode.FOLLOW_SYSTEM -> ColorSchemeMode.System
            ThemeMode.LIGHT -> ColorSchemeMode.Light
            ThemeMode.DARK -> ColorSchemeMode.Dark
        }
    }
}

@Composable
fun AppTheme(
    content: @Composable () -> Unit
) {
    val isDark = AppThemeState.isDarkTheme()
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = !isDark
                insetsController.isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    val targetColors = if (isDark) darkColorScheme() else lightColorScheme()
    val animSpec = spring<Color>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow
    )

    val animatedColors = targetColors.copy(
        primary = animateColorAsState(targetColors.primary, animSpec, label = "primary").value,
        onPrimary = animateColorAsState(targetColors.onPrimary, animSpec, label = "onPrimary").value,
        surface = animateColorAsState(targetColors.surface, animSpec, label = "surface").value,
        onSurface = animateColorAsState(targetColors.onSurface, animSpec, label = "onSurface").value,
        background = animateColorAsState(targetColors.background, animSpec, label = "background").value,
        onBackground = animateColorAsState(targetColors.onBackground, animSpec, label = "onBackground").value,
        disabledPrimaryButton = animateColorAsState(targetColors.disabledPrimaryButton, animSpec, label = "disabledPrimaryButton").value
    )

    MiuixTheme(
        colors = animatedColors,
        content = content
    )
}

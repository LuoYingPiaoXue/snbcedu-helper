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
    val badge: Color,
    val accent: Color
)

object CoursePalette {
    // One hue per entry, in the order [CourseColorStyle] wants it in a light theme: a pale block
    // with a deep text colour on it, and the saturated tone itself for marks outside a block.
    private val lightPalette = listOf(
        CourseColorStyle(Color(0xFFDBEAFE), Color(0xFF1D4ED8), Color(0xFF3B82F6), Color(0xFF1D4ED8), Color(0xFF3B82F6)),
        CourseColorStyle(Color(0xFFD1FAE5), Color(0xFF047857), Color(0xFF10B981), Color(0xFF047857), Color(0xFF10B981)),
        CourseColorStyle(Color(0xFFEDE9FE), Color(0xFF6D28D9), Color(0xFF8B5CF6), Color(0xFF6D28D9), Color(0xFF8B5CF6)),
        CourseColorStyle(Color(0xFFFEF3C7), Color(0xFF92400E), Color(0xFFF59E0B), Color(0xFF92400E), Color(0xFFF59E0B)),
        CourseColorStyle(Color(0xFFFFE4E6), Color(0xFFBE123C), Color(0xFFF43F5E), Color(0xFFBE123C), Color(0xFFF43F5E)),
        CourseColorStyle(Color(0xFFCFFAFE), Color(0xFF0E7490), Color(0xFF06B6D4), Color(0xFF0E7490), Color(0xFF06B6D4)),
        CourseColorStyle(Color(0xFFE0E7FF), Color(0xFF4338CA), Color(0xFF6366F1), Color(0xFF4338CA), Color(0xFF6366F1)),
        CourseColorStyle(Color(0xFFFFEDD5), Color(0xFF9A3412), Color(0xFFF97316), Color(0xFF9A3412), Color(0xFFF97316))
    )

    // The same hues for a dark theme: a deep block with a pale text colour on it.
    private val darkPalette = listOf(
        CourseColorStyle(Color(0xFF1E3A8A), Color(0xFFBFDBFE), Color(0xFF3B82F6), Color(0xFF93C5FD), Color(0xFF93C5FD)),
        CourseColorStyle(Color(0xFF064E3B), Color(0xFFA7F3D0), Color(0xFF10B981), Color(0xFF6EE7B7), Color(0xFF6EE7B7)),
        CourseColorStyle(Color(0xFF4C1D95), Color(0xFFDDD6FE), Color(0xFF8B5CF6), Color(0xFFC4B5FD), Color(0xFFC4B5FD)),
        CourseColorStyle(Color(0xFF78350F), Color(0xFFFDE68A), Color(0xFFF59E0B), Color(0xFFFCD34D), Color(0xFFFCD34D)),
        CourseColorStyle(Color(0xFF881337), Color(0xFFFECDD3), Color(0xFFF43F5E), Color(0xFFFDA4AF), Color(0xFFFDA4AF)),
        CourseColorStyle(Color(0xFF164E63), Color(0xFFA5F3FC), Color(0xFF06B6D4), Color(0xFF67E8F9), Color(0xFF67E8F9)),
        CourseColorStyle(Color(0xFF312E81), Color(0xFFC7D2FE), Color(0xFF6366F1), Color(0xFFA5B4FC), Color(0xFFA5B4FC)),
        CourseColorStyle(Color(0xFF7C2D12), Color(0xFFFED7AA), Color(0xFFF97316), Color(0xFFFDBA74), Color(0xFFFDBA74))
    )

    /**
     * Colours of the course at [index] in the palette.
     *
     * @param isDimmed Takes the colour off the course: the neutral style of a class that is over, or
     *   that does not run in the week on show.
     */
    @Composable
    fun getCourseStyle(index: Int, isDimmed: Boolean = false): CourseColorStyle {
        val isDark = AppThemeState.isDarkTheme()
        val palette = if (isDark) darkPalette else lightPalette
        val baseStyle = palette[index.mod(palette.size)]

        if (isDimmed) {
            return if (isDark) {
                CourseColorStyle(
                    background = Color(0xFF1C2025).copy(alpha = 0.40f),
                    text = Color(0xFF9EABB8),
                    border = Color(0xFF2B313A).copy(alpha = 0.45f),
                    badge = Color(0xFF8B94A0),
                    accent = Color(0xFF9EABB8).copy(alpha = 0.45f)
                )
            } else {
                CourseColorStyle(
                    background = Color(0xFFF1F3F5).copy(alpha = 0.60f),
                    text = Color(0xFF64748B),
                    border = Color(0xFFE1E4E8).copy(alpha = 0.60f),
                    badge = Color(0xFF64748B),
                    accent = Color(0xFF94A3B8)
                )
            }
        }

        return baseStyle.copy(
            background = baseStyle.background.copy(alpha = 0.96f),
            border = baseStyle.border.copy(alpha = if (isDark) 0.90f else 0.45f)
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

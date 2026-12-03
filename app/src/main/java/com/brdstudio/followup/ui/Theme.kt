package com.brdstudio.followup.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/** Every colour the app draws with, so a whole theme can be swapped at once. */
class AppColors(
    val isDark: Boolean,
    val bg: Color,
    val surface: Color,
    val nav: Color,
    val line: Color,
    val outline: Color,
    val ink: Color,
    val muted: Color,
    val accent: Color,
    val onAccent: Color,
    val onAccentSoft: Color,
    val accentContainer: Color,
    val lockBg: Color,
    val lockCircle: Color,
    val lockAccent: Color,
    val lockText: Color,
    val lockMuted: Color,
    val amberBg: Color,
    val amberFg: Color,
    val greenBg: Color,
    val greenFg: Color,
    val redBg: Color,
    val redFg: Color
)

const val THEME_LIGHT = "light"
const val THEME_MIDNIGHT = "midnight"
const val THEME_INDIGO = "indigo"

class ThemeChoice(val id: String, val name: String, val note: String)

val themeChoices = listOf(
    ThemeChoice(THEME_LIGHT, "White", "Bright and clean"),
    ThemeChoice(THEME_MIDNIGHT, "Midnight Teal", "Dark, deep teal with a mint accent"),
    ThemeChoice(THEME_INDIGO, "Indigo Dusk", "Dark navy with a soft violet accent")
)

private val LightColors = AppColors(
    isDark = false,
    bg = Color(0xFFF6F7F9), surface = Color(0xFFFFFFFF), nav = Color(0xFFFFFFFF),
    line = Color(0xFFE5E7EB), outline = Color(0xFFD1D5DB),
    ink = Color(0xFF1F2937), muted = Color(0xFF4B5563),
    accent = Color(0xFF0F766E), onAccent = Color(0xFFFFFFFF),
    onAccentSoft = Color(0xFFCCFBF1), accentContainer = Color(0xFFCCFBF1),
    lockBg = Color(0xFF0F2F2C), lockCircle = Color(0xFF134E4A), lockAccent = Color(0xFF5EEAD4),
    lockText = Color(0xFFFFFFFF), lockMuted = Color(0xFFCCFBF1),
    amberBg = Color(0xFFFEF3C7), amberFg = Color(0xFF92400E),
    greenBg = Color(0xFFDCFCE7), greenFg = Color(0xFF166534),
    redBg = Color(0xFFFEE2E2), redFg = Color(0xFF991B1B)
)

private val MidnightColors = AppColors(
    isDark = true,
    bg = Color(0xFF0A1416), surface = Color(0xFF11242A), nav = Color(0xFF0E1C20),
    line = Color(0xFF1E3A40), outline = Color(0xFF2F5258),
    ink = Color(0xFFE6F4F1), muted = Color(0xFF9BB5B2),
    accent = Color(0xFF2DD4BF), onAccent = Color(0xFF04201C),
    onAccentSoft = Color(0xFF0B4A43), accentContainer = Color(0xFF0F3B38),
    lockBg = Color(0xFF0A1416), lockCircle = Color(0xFF11242A), lockAccent = Color(0xFF2DD4BF),
    lockText = Color(0xFFE6F4F1), lockMuted = Color(0xFF9BB5B2),
    amberBg = Color(0xFF3A2A0A), amberFg = Color(0xFFFCD34D),
    greenBg = Color(0xFF0F2E1C), greenFg = Color(0xFF86EFAC),
    redBg = Color(0xFF3A1216), redFg = Color(0xFFFCA5A5)
)

private val IndigoColors = AppColors(
    isDark = true,
    bg = Color(0xFF0E0F1E), surface = Color(0xFF171935), nav = Color(0xFF12142B),
    line = Color(0xFF2B2E5C), outline = Color(0xFF43478A),
    ink = Color(0xFFE9E9FF), muted = Color(0xFFA5A8D6),
    accent = Color(0xFF8B93FF), onAccent = Color(0xFF0E1030),
    onAccentSoft = Color(0xFF1C1F5E), accentContainer = Color(0xFF2A2D6B),
    lockBg = Color(0xFF0E0F1E), lockCircle = Color(0xFF171935), lockAccent = Color(0xFF8B93FF),
    lockText = Color(0xFFE9E9FF), lockMuted = Color(0xFFA5A8D6),
    amberBg = Color(0xFF3A2A0A), amberFg = Color(0xFFFCD34D),
    greenBg = Color(0xFF0F2E1C), greenFg = Color(0xFF86EFAC),
    redBg = Color(0xFF3A1216), redFg = Color(0xFFFCA5A5)
)

fun paletteOf(id: String): AppColors = when (id) {
    THEME_MIDNIGHT -> MidnightColors
    THEME_INDIGO -> IndigoColors
    else -> LightColors
}

val LocalAppColors = staticCompositionLocalOf { LightColors }

// Short names used all over the screens; each one follows the active theme.
val Teal: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.accent
val OnAccent: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.onAccent
val OnAccentSoft: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.onAccentSoft
val AccentContainer: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.accentContainer
val SurfaceColor: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.surface
val NavColor: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.nav
val Ink: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.ink
val Muted: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.muted
val LineGrey: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.line
val AmberBg: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.amberBg
val AmberFg: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.amberFg
val GreenBg: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.greenBg
val GreenFg: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.greenFg
val RedBg: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.redBg
val RedFg: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.redFg

private fun AppColors.scheme() = if (isDark) {
    darkColorScheme(
        primary = accent, onPrimary = onAccent,
        primaryContainer = accentContainer, onPrimaryContainer = ink,
        secondary = accent, onSecondary = onAccent,
        background = bg, onBackground = ink,
        surface = surface, onSurface = ink,
        surfaceVariant = line, onSurfaceVariant = muted,
        surfaceContainerLowest = bg, surfaceContainerLow = bg,
        surfaceContainer = surface, surfaceContainerHigh = surface,
        surfaceContainerHighest = line,
        outline = outline, outlineVariant = line,
        error = redFg, onError = bg, errorContainer = redBg, onErrorContainer = redFg
    )
} else {
    lightColorScheme(
        primary = accent, onPrimary = onAccent,
        primaryContainer = accentContainer, onPrimaryContainer = ink,
        secondary = accent, onSecondary = onAccent,
        background = bg, onBackground = ink,
        surface = surface, onSurface = ink,
        surfaceVariant = Color(0xFFF1F5F9), onSurfaceVariant = muted,
        outline = outline, outlineVariant = line,
        error = redFg, onError = Color.White, errorContainer = redBg, onErrorContainer = redFg
    )
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
fun FollowUpTheme(themeId: String, content: @Composable () -> Unit) {
    val colors = paletteOf(themeId)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = view.context.findActivity()?.window
            if (window != null) {
                window.statusBarColor = colors.surface.toArgb()
                window.navigationBarColor = colors.nav.toArgb()
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !colors.isDark
                controller.isAppearanceLightNavigationBars = !colors.isDark
            }
        }
    }

    androidx.compose.runtime.CompositionLocalProvider(LocalAppColors provides colors) {
        MaterialTheme(colorScheme = colors.scheme(), content = content)
    }
}

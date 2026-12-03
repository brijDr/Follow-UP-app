package com.brdstudio.followup.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Teal = Color(0xFF0F766E)
val TealDark = Color(0xFF0F2F2C)
val TealSoft = Color(0xFFCCFBF1)
val PageGrey = Color(0xFFF6F7F9)
val Ink = Color(0xFF1F2937)
val Muted = Color(0xFF4B5563)
val LineGrey = Color(0xFFE5E7EB)

val AmberBg = Color(0xFFFEF3C7)
val AmberFg = Color(0xFF92400E)
val GreenBg = Color(0xFFDCFCE7)
val GreenFg = Color(0xFF166534)
val RedBg = Color(0xFFFEE2E2)
val RedFg = Color(0xFF991B1B)

private val scheme = lightColorScheme(
    primary = Teal,
    onPrimary = Color.White,
    primaryContainer = TealSoft,
    onPrimaryContainer = TealDark,
    secondary = Teal,
    onSecondary = Color.White,
    background = PageGrey,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = Muted,
    outline = Color(0xFFD1D5DB),
    outlineVariant = LineGrey,
    error = RedFg,
    onError = Color.White,
    errorContainer = RedBg,
    onErrorContainer = RedFg
)

@Composable
fun FollowUpTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, content = content)
}

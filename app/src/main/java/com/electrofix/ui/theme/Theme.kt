package com.electrofix.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.view.WindowCompat

// ── Custom color extensions ───────────────────────────────
data class ElectroFixColors(
    val bgBase: Color,
    val bgSurface: Color,
    val bgCard: Color,
    val bgElevated: Color,
    val bgInput: Color,
    val borderColor: Color,
    val borderSubtle: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val accentSoft: Color,
    val accentGlow: Color,
    val isDark: Boolean
)

val LocalElectroFixColors = staticCompositionLocalOf {
    ElectroFixColors(
        bgBase       = DarkBase,
        bgSurface    = DarkSurface,
        bgCard       = DarkCard,
        bgElevated   = DarkElevated,
        bgInput      = DarkInput,
        borderColor  = Blue600.copy(alpha = 0.18f),
        borderSubtle = Color.White.copy(alpha = 0.06f),
        textPrimary  = Color(0xFFF0F6FF),
        textSecondary= Color(0xFF8BA8CC),
        textMuted    = Color(0xFF4A6585),
        accentSoft   = Blue600.copy(alpha = 0.15f),
        accentGlow   = Blue600.copy(alpha = 0.30f),
        isDark       = true
    )
}

private val darkColorScheme = darkColorScheme(
    primary         = Blue600,
    onPrimary       = Color.White,
    primaryContainer= Blue600.copy(alpha = 0.15f),
    secondary       = Amber500,
    onSecondary     = Color.White,
    background      = DarkBase,
    surface         = DarkSurface,
    onBackground    = Color(0xFFF0F6FF),
    onSurface       = Color(0xFFF0F6FF),
    onSurfaceVariant= Color(0xFF8BA8CC),
    outline         = Blue600.copy(alpha = 0.18f),
    error           = Red500,
    surfaceVariant  = DarkCard,
    surfaceContainer= DarkElevated,
    surfaceContainerHigh = DarkInput
)

private val lightColorScheme = lightColorScheme(
    primary         = Blue600,
    onPrimary       = Color.White,
    primaryContainer= Blue600.copy(alpha = 0.08f),
    secondary       = Amber500,
    onSecondary     = Color.White,
    background      = LightBase,
    surface         = LightSurface,
    onBackground    = Color(0xFF0A1628),
    onSurface       = Color(0xFF0A1628),
    onSurfaceVariant= Color(0xFF4A6585),
    outline         = Blue600.copy(alpha = 0.15f),
    error           = Red500,
    surfaceVariant  = LightCard,
    surfaceContainer= LightElevated,
    surfaceContainerHigh = LightInput
)

// ── Theme composable ──────────────────────────────────────
@Composable
fun ElectroFixTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) darkColorScheme else lightColorScheme

    val customColors = if (darkTheme) {
        ElectroFixColors(
            bgBase       = DarkBase,
            bgSurface    = DarkSurface,
            bgCard       = DarkCard,
            bgElevated   = DarkElevated,
            bgInput      = DarkInput,
            borderColor  = Blue600.copy(alpha = 0.18f),
            borderSubtle = Color.White.copy(alpha = 0.06f),
            textPrimary  = Color(0xFFF0F6FF),
            textSecondary= Color(0xFF8BA8CC),
            textMuted    = Color(0xFF4A6585),
            accentSoft   = Blue600.copy(alpha = 0.15f),
            accentGlow   = Blue600.copy(alpha = 0.30f),
            isDark       = true
        )
    } else {
        ElectroFixColors(
            bgBase       = LightBase,
            bgSurface    = LightSurface,
            bgCard       = LightCard,
            bgElevated   = LightElevated,
            bgInput      = LightInput,
            borderColor  = Blue600.copy(alpha = 0.15f),
            borderSubtle = Color.Black.copy(alpha = 0.06f),
            textPrimary  = Color(0xFF0A1628),
            textSecondary= Color(0xFF4A6585),
            textMuted    = Color(0xFF8BA8CC),
            accentSoft   = Blue600.copy(alpha = 0.08f),
            accentGlow   = Blue600.copy(alpha = 0.20f),
            isDark       = false
        )
    }

    CompositionLocalProvider(LocalElectroFixColors provides customColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography  = ElectroFixTypography,
            shapes      = ElectroFixShapes,
            content     = content
        )
    }
}

// Convenient accessor
val MaterialTheme.efColors: ElectroFixColors
    @Composable get() = LocalElectroFixColors.current

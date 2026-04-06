package com.example.finmate.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary               = PrimaryGreen,
    onPrimary             = Color.White,
    primaryContainer      = PrimaryGreenLight,
    onPrimaryContainer    = PrimaryGreenDark,
    secondary             = AccentBlue,
    onSecondary           = Color.White,
    secondaryContainer    = Color(0xFFDDE8FF),
    onSecondaryContainer  = AccentBlueDark,
    tertiary              = AccentPurple,
    onTertiary            = Color.White,
    background            = BackgroundLight,
    onBackground          = TextPrimaryLight,
    surface               = SurfaceLight,
    onSurface             = TextPrimaryLight,
    surfaceVariant        = Color(0xFFEEF0F8),
    onSurfaceVariant      = TextSecondaryLight,
    error                 = ErrorRed,
    onError               = Color.White,
    outline               = Color(0xFFCDD0E0),
    outlineVariant        = Color(0xFFE5E7F0)
)

private val DarkColorScheme = darkColorScheme(
    primary               = PrimaryGreen,
    onPrimary             = Color.Black,
    primaryContainer      = Color(0xFF004D20),
    onPrimaryContainer    = Color(0xFF69F0AE),
    secondary             = Color(0xFF82B1FF),
    onSecondary           = Color(0xFF00215C),
    secondaryContainer    = Color(0xFF1A3A6B),
    onSecondaryContainer  = Color(0xFFB3CFFF),
    tertiary              = Color(0xFFB39DDB),
    onTertiary            = Color(0xFF2D1B69),
    background            = BackgroundDark,
    onBackground          = TextPrimaryDark,
    surface               = SurfaceDark,
    onSurface             = TextPrimaryDark,
    surfaceVariant        = CardDark,
    onSurfaceVariant      = TextSecondaryDark,
    error                 = Color(0xFFEF9A9A),
    onError               = Color(0xFF7F0000),
    outline               = Color(0xFF3A3D52),
    outlineVariant        = Color(0xFF2A2D3E)
)

// Extended colors for custom properties not in Material3
data class ExtendedColors(
    val cardBackground      : Color,
    val elevatedCard        : Color,
    val headerGradientStart : Color,
    val headerGradientEnd   : Color,
    val isDark              : Boolean
)

val LocalExtendedColors = compositionLocalOf {
    ExtendedColors(
        cardBackground      = CardLight,
        elevatedCard        = CardLight,
        headerGradientStart = Color(0xFF1A1D27),
        headerGradientEnd   = Color(0xFF232635),
        isDark              = false
    )
}

// Easy accessor from any composable
val MaterialTheme.extendedColors: ExtendedColors
    @Composable get() = LocalExtendedColors.current

@Composable
fun FinMateTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val extendedColors = if (darkTheme) {
        ExtendedColors(
            cardBackground      = CardDark,
            elevatedCard        = ElevatedCardDark,
            headerGradientStart = Color(0xFF0A0C14),
            headerGradientEnd   = Color(0xFF131620),
            isDark              = true
        )
    } else {
        ExtendedColors(
            cardBackground      = CardLight,
            elevatedCard        = Color(0xFFF8F9FF),
            headerGradientStart = Color(0xFF1A1D27),
            headerGradientEnd   = Color(0xFF232635),
            isDark              = false
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view)
                .isAppearanceLightStatusBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography  = Typography,
            content     = content
        )
    }
}
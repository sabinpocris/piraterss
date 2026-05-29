package com.s.pirate.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary              = NewsBlack,
    onPrimary            = NewsWhite,
    primaryContainer     = NewsOffWhite,
    onPrimaryContainer   = NewsBlack,
    secondary            = NewsMid,
    onSecondary          = NewsWhite,
    secondaryContainer   = NewsRule,
    onSecondaryContainer = NewsDark,
    tertiary             = NewsGreen,        // green is better
    onTertiary           = NewsWhite,
    tertiaryContainer    = Color(0xFFD7F0D8),
    onTertiaryContainer  = Color(0xFF002106),
    background           = NewsWhite,
    onBackground         = NewsBlack,
    surface              = NewsWhite,
    onSurface            = NewsBlack,
    surfaceVariant       = NewsOffWhite,
    onSurfaceVariant     = NewsMid,
    outline              = NewsRule,
    outlineVariant       = Color(0xFFE5E2DC),
    error                = Color(0xFFB00020),
    onError              = NewsWhite,
)

private val DarkColorScheme = darkColorScheme(
    primary              = NewsDark_OnSurf,
    onPrimary            = NewsDark_Bg,
    primaryContainer     = NewsDark_Surface,
    onPrimaryContainer   = NewsDark_OnSurf,
    secondary            = NewsDark_Mid,
    onSecondary          = NewsDark_Bg,
    secondaryContainer   = Color(0xFF252525),
    onSecondaryContainer = NewsDark_OnSurf,
    tertiary             = NewsDark_Green,   // switched to green
    onTertiary           = NewsDark_Bg,
    tertiaryContainer    = Color(0xFF1B3A1C),
    onTertiaryContainer  = Color(0xFFB7F0BA),
    background           = NewsDark_Bg,
    onBackground         = NewsDark_OnSurf,
    surface              = NewsDark_Surface,
    onSurface            = NewsDark_OnSurf,
    surfaceVariant       = Color(0xFF1E1E1E),
    onSurfaceVariant     = NewsDark_Mid,
    outline              = NewsDark_Rule,
    outlineVariant       = Color(0xFF2A2A2A),
    error                = Color(0xFFCF6679),
    onError              = NewsDark_Bg,
)

@Composable
fun PirateTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content,
    )
}

package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val PurpleGradientLightScheme = lightColorScheme(
    primary = RoyalPurple,
    onPrimary = CrispWhite,
    primaryContainer = LightBackground,
    onPrimaryContainer = MidnightPurple,
    secondary = VibrantViolet,
    onSecondary = CrispWhite,
    secondaryContainer = LightBackground,
    onSecondaryContainer = MidnightPurple,
    tertiary = SoftLavender,
    onTertiary = MidnightPurple,
    tertiaryContainer = LightBackground,
    onTertiaryContainer = DarkText,
    background = LightBackground,
    onBackground = DarkText,
    surface = CrispWhite,
    onSurface = DarkText,
    surfaceVariant = LightBackground,
    onSurfaceVariant = MutedDarkText,
    outline = BorderPurple,
    outlineVariant = SoftLavender,
    error = EmergencyCoral,
    onError = CrispWhite,
    errorContainer = EmergencyTint,
    onErrorContainer = EmergencyCoral
)

private val PurpleGradientDarkScheme = darkColorScheme(
    primary = VibrantViolet,
    onPrimary = CrispWhite,
    primaryContainer = RoyalPurple,
    onPrimaryContainer = LightBackground,
    secondary = SoftLavender,
    onSecondary = MidnightPurple,
    secondaryContainer = Color(0xFF381D6A),
    onSecondaryContainer = LightBackground,
    tertiary = RoyalPurple,
    onTertiary = CrispWhite,
    tertiaryContainer = Color(0xFF27134E),
    onTertiaryContainer = LightBackground,
    background = MidnightPurple,
    onBackground = LightBackground,
    surface = Color(0xFF21113C),
    onSurface = LightBackground,
    surfaceVariant = Color(0xFF2F1A56),
    onSurfaceVariant = Color(0xFFD6C8F9),
    outline = Color(0xFF5A3E92),
    outlineVariant = Color(0xFF3E286C),
    error = Color(0xFFFF8A80),
    onError = Color(0xFF5A120A),
    errorContainer = Color(0xFF7A1D16),
    onErrorContainer = Color(0xFFFFDAD6)
)

val KeraShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun KeraLocalTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    accessibilityMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) PurpleGradientDarkScheme else PurpleGradientLightScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = buildKeraTypography(accessibilityMode),
        shapes = KeraShapes,
        content = content
    )
}

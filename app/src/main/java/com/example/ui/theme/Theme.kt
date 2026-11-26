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

private val KeraLightColorScheme = lightColorScheme(
    primary = DeepOceanBlue,
    onPrimary = CrispWhite,
    primaryContainer = MorningMist,
    onPrimaryContainer = DeepOceanBlue,
    secondary = LagoonTeal,
    onSecondary = CrispWhite,
    secondaryContainer = MountainMint,
    onSecondaryContainer = DeepOceanBlue,
    tertiary = TropicalForestGreen,
    onTertiary = CrispWhite,
    tertiaryContainer = NaturalSand,
    onTertiaryContainer = DeepOceanBlue,
    background = SoftMistBackground,
    onBackground = DeepSlateText,
    surface = CrispWhite,
    onSurface = DeepSlateText,
    surfaceVariant = MorningMist,
    onSurfaceVariant = MutedOceanText,
    outline = MistBorder,
    outlineVariant = NaturalSand,
    error = EmergencyCoral,
    onError = CrispWhite,
    errorContainer = EmergencyTint,
    onErrorContainer = EmergencyCoral
)

private val KeraDarkColorScheme = darkColorScheme(
    primary = WaterfallAqua,
    onPrimary = DeepOceanBlue,
    primaryContainer = OceanNavy,
    onPrimaryContainer = MorningMist,
    secondary = TropicalForestGreen,
    onSecondary = CrispWhite,
    secondaryContainer = LagoonTeal,
    onSecondaryContainer = CrispWhite,
    tertiary = MountainMint,
    onTertiary = DeepOceanBlue,
    tertiaryContainer = Color(0xFF14495C),
    onTertiaryContainer = NaturalSand,
    background = Color(0xFF041E2C),
    onBackground = MorningMist,
    surface = Color(0xFF072B3E),
    onSurface = CrispWhite,
    surfaceVariant = OceanNavy,
    onSurfaceVariant = MountainMint,
    outline = Color(0xFF1D5D73),
    outlineVariant = Color(0xFF124154),
    error = Color(0xFFFF8A7A),
    onError = Color(0xFF540E07),
    errorContainer = Color(0xFF741D14),
    onErrorContainer = Color(0xFFFFDAD5)
)

private val HighContrastLightScheme = KeraLightColorScheme.copy(
    background = CrispWhite,
    surface = CrispWhite,
    onBackground = Color.Black,
    onSurface = Color.Black,
    onSurfaceVariant = DeepOceanBlue,
    outline = DeepOceanBlue
)

val KeraShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KeraLocalTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    accessibilityMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        accessibilityMode && !darkTheme -> HighContrastLightScheme
        darkTheme -> KeraDarkColorScheme
        else -> KeraLightColorScheme
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = buildKeraTypography(accessibilityMode),
        shapes = KeraShapes,
        content = content
    )
}

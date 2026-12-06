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

private val M7LightColorScheme = lightColorScheme(
    primary = M7RoyalBlue,
    onPrimary = M7PureWhite,
    primaryContainer = M7SkyTint,
    onPrimaryContainer = M7DeepNavy,
    secondary = M7VibrantCobalt,
    onSecondary = M7PureWhite,
    secondaryContainer = Color(0xFFDCEBFF),
    onSecondaryContainer = M7DeepNavy,
    tertiary = M7Emerald,
    onTertiary = M7PureWhite,
    tertiaryContainer = M7EmeraldContainer,
    onTertiaryContainer = Color(0xFF064E3B),
    background = M7LightBlueBg,
    onBackground = M7InkDark,
    surface = M7PureWhite,
    onSurface = M7InkDark,
    surfaceVariant = M7SkyTint,
    onSurfaceVariant = M7SlateMuted,
    outline = M7CardBorder,
    error = M7ErrorRed,
    onError = M7PureWhite,
    errorContainer = M7ErrorContainer,
    onErrorContainer = Color(0xFF7F1D1D)
)

private val M7DarkColorScheme = darkColorScheme(
    primary = M7DarkPrimary,
    onPrimary = M7DeepNavy,
    primaryContainer = M7DarkSurfaceVariant,
    onPrimaryContainer = Color(0xFFE0ECFF),
    secondary = M7DarkSecondary,
    onSecondary = M7DeepNavy,
    secondaryContainer = Color(0xFF1E3A6E),
    onSecondaryContainer = Color(0xFFDCEBFF),
    tertiary = Color(0xFF34D399),
    onTertiary = Color(0xFF064E3B),
    background = M7DarkBg,
    onBackground = M7DarkOnSurface,
    surface = M7DarkSurface,
    onSurface = M7DarkOnSurface,
    surfaceVariant = M7DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF28457A),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A)
)

val M7Shapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun M7SketchTheme(
    isHindi: Boolean = true,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) M7DarkColorScheme else M7LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = m7Typography(isHindi = isHindi),
        shapes = M7Shapes,
        content = content
    )
}

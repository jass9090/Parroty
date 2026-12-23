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

private val ParrotLightColorScheme = lightColorScheme(
    primary = ParrotViolet,
    onPrimary = Color.White,
    primaryContainer = ParrotVioletSoft,
    onPrimaryContainer = ParrotVioletDeep,
    secondary = ParrotEmerald,
    onSecondary = Color.White,
    secondaryContainer = ParrotEmeraldSoft,
    onSecondaryContainer = Color(0xFF0A4D16),
    tertiary = TileOrangeBottom,
    onTertiary = Color.White,
    tertiaryContainer = WarningAmberSoft,
    onTertiaryContainer = Color(0xFF663C00),
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorRedSoft,
    onErrorContainer = Color(0xFF6E0E21)
)

private val ParrotDarkColorScheme = darkColorScheme(
    primary = Color(0xFF9C7BFF),
    onPrimary = Color(0xFF1C0A52),
    primaryContainer = ParrotVioletDark,
    onPrimaryContainer = Color(0xFFF0EAFF),
    secondary = Color(0xFF56E36D),
    onSecondary = Color(0xFF06390F),
    secondaryContainer = Color(0xFF115E1E),
    onSecondaryContainer = ParrotEmeraldSoft,
    tertiary = TileOrangeTop,
    onTertiary = Color(0xFF472300),
    tertiaryContainer = Color(0xFF6E3804),
    onTertiaryContainer = WarningAmberSoft,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    error = Color(0xFFFF6B86),
    onError = Color(0xFF540516),
    errorContainer = Color(0xFF7D1126),
    onErrorContainer = ErrorRedSoft
)

val ParrotShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun ParrotEnglishTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ParrotDarkColorScheme else ParrotLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ParrotTypography,
        shapes = ParrotShapes,
        content = content
    )
}

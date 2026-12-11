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

enum class ThemeMode {
    DARK,
    LIGHT,
    SYSTEM
}

private val HurDarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = StudioObsidian,
    primaryContainer = ElectricBlueContainer,
    onPrimaryContainer = Color(0xFFE0F4FF),
    secondary = NeonPurple,
    onSecondary = Color.White,
    secondaryContainer = NeonPurpleContainer,
    onSecondaryContainer = Color(0xFFF3E8FF),
    tertiary = EmeraldGlow,
    onTertiary = StudioObsidian,
    background = StudioObsidian,
    onBackground = Color(0xFFF1F5F9),
    surface = StudioDeepNavy,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = StudioSurface,
    onSurfaceVariant = Color(0xFFA3B3D9),
    surfaceContainerLow = StudioDeepNavy,
    surfaceContainer = StudioSurface,
    surfaceContainerHigh = StudioSurfaceHigh,
    surfaceContainerHighest = StudioSurfaceHighest,
    outline = StudioBorder,
    outlineVariant = Color(0xFF1D284D),
    error = RoseAlert,
    onError = Color.White
)

private val HurLightColorScheme = lightColorScheme(
    primary = LightSecondaryBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6EFFF),
    onPrimaryContainer = Color(0xFF062C47),
    secondary = LightPrimaryPurple,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDE9FE),
    onSecondaryContainer = Color(0xFF2E1065),
    tertiary = EmeraldGlow,
    onTertiary = Color.White,
    background = LightBg,
    onBackground = LightNavyText,
    surface = LightSurface,
    onSurface = LightNavyText,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightSubText,
    surfaceContainerLow = Color(0xFFF8FAFF),
    surfaceContainer = LightSurface,
    surfaceContainerHigh = Color(0xFFEDF2FB),
    surfaceContainerHighest = LightSurfaceVariant,
    outline = Color(0xFFCBD5E1),
    outlineVariant = Color(0xFFE2E8F0),
    error = Color(0xFFE11D48),
    onError = Color.White
)

val HurShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun HurCreatorTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (isDark) HurDarkColorScheme else HurLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = HurTypography,
        shapes = HurShapes,
        content = content
    )
}

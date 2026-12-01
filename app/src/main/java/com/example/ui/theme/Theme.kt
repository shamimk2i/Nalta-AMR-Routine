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
import com.example.model.AcademicGroup
import com.example.model.ThemeMode

private val LightColorScheme = lightColorScheme(
    primary = CobaltPrimary,
    onPrimary = Color.White,
    primaryContainer = CobaltContainer,
    onPrimaryContainer = CobaltOnContainer,
    secondary = SkySecondary,
    onSecondary = Color.White,
    secondaryContainer = SkyContainer,
    onSecondaryContainer = DeepNavy,
    background = LightBackground,
    onBackground = DeepNavy,
    surface = LightSurface,
    onSurface = DeepNavy,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = SlateSecondary,
    outline = LightOutline,
    outlineVariant = LightOutlineSubtle,
    error = DangerRed,
    onError = Color.White,
    errorContainer = DangerRedBgLight,
    onErrorContainer = DangerRed,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimaryBlue,
    onPrimary = Color(0xFF061E47),
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = Color(0xFFD6E6FF),
    secondary = Color(0xFF38BDF8),
    onSecondary = Color(0xFF062538),
    secondaryContainer = Color(0xFF10344D),
    onSecondaryContainer = Color(0xFFD0EEFF),
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkOutline,
    outlineVariant = Color(0xFF1E2D45),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = DangerRedBgDark,
    onErrorContainer = Color(0xFFFECACA),
)

val NaltaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun NaltaRoutineTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val isDark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    MaterialTheme(
        colorScheme = if (isDark) DarkColorScheme else LightColorScheme,
        typography = NaltaTypography,
        shapes = NaltaShapes,
        content = content,
    )
}

@Composable
fun groupAccentColor(group: AcademicGroup, isDark: Boolean): Color {
    return when (group) {
        AcademicGroup.HUMANITIES -> if (isDark) Color(0xFF938BFF) else HumanitiesAccent
        AcademicGroup.BUSINESS_STUDIES -> if (isDark) Color(0xFF2DD4BF) else BusinessAccent
        AcademicGroup.SCIENCE -> if (isDark) DarkPrimaryBlue else ScienceAccent
    }
}

@Composable
fun groupContainerColor(group: AcademicGroup, isDark: Boolean): Color {
    return when (group) {
        AcademicGroup.HUMANITIES -> if (isDark) HumanitiesContainerDark else HumanitiesContainerLight
        AcademicGroup.BUSINESS_STUDIES -> if (isDark) BusinessContainerDark else BusinessContainerLight
        AcademicGroup.SCIENCE -> if (isDark) ScienceContainerDark else ScienceContainerLight
    }
}

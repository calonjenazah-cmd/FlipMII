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
import com.example.model.ThemePreference

private val PeluncurDarkColorScheme = darkColorScheme(
    primary = ElectricCobalt,
    onPrimary = Color.White,
    primaryContainer = ElectricCobaltContainer,
    onPrimaryContainer = ElectricCobaltBright,
    secondary = EmeraldAdd,
    onSecondary = Color(0xFF042611),
    secondaryContainer = Color(0xFF102A1B),
    onSecondaryContainer = Color(0xFF86EFAC),
    tertiary = AmberLabs,
    onTertiary = Color(0xFF281900),
    tertiaryContainer = Color(0xFF2E220D),
    onTertiaryContainer = Color(0xFFFDE68A),
    error = CoralRemove,
    onError = Color.White,
    errorContainer = Color(0xFF331418),
    onErrorContainer = CoralRemoveSoft,
    background = ObsidianBlack,
    onBackground = TextPrimaryDark,
    surface = ObsidianSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = ObsidianSurfaceContainer,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceContainer,
    surfaceContainerHigh = ObsidianSurfaceHigh,
    surfaceContainerHighest = Color(0xFF282E3D),
    outline = ObsidianOutline,
    outlineVariant = Color(0xFF1E222D),
)

private val PeluncurLightColorScheme = lightColorScheme(
    primary = ElectricCobaltDeep,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = EmeraldAddDark,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCFCE7),
    onSecondaryContainer = Color(0xFF14532D),
    tertiary = Color(0xFFD97706),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = Color(0xFF78350F),
    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D),
    background = LightCanvas,
    onBackground = TextPrimaryLight,
    surface = LightSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = LightSurfaceContainer,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = LightCanvas,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceHigh,
    surfaceContainerHighest = Color(0xFFD5DCEB),
    outline = LightOutline,
    outlineVariant = Color(0xFFE2E8F0),
)

val PeluncurShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun PeluncurTheme(
    themePreference: ThemePreference = ThemePreference.DARK_AMOLED,
    content: @Composable () -> Unit,
) {
    val useDark = when (themePreference) {
        ThemePreference.DARK_AMOLED -> true
        ThemePreference.LIGHT -> false
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
    }

    MaterialTheme(
        colorScheme = if (useDark) PeluncurDarkColorScheme else PeluncurLightColorScheme,
        typography = PeluncurTypography,
        shapes = PeluncurShapes,
        content = content,
    )
}

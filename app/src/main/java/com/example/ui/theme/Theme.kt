package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class HealthSyncExtraColors(
    val isDark: Boolean,
    val glassSurface: Color,
    val glassBorder: Color,
    val cardElevated: Color,
    val emerald: Color,
    val electricBlue: Color,
    val heart: Color,
    val sleep: Color,
    val energy: Color,
    val hydration: Color,
    val oxygen: Color,
    val weight: Color,
    val emergency: Color,
    val textTertiary: Color,
)

val LocalHealthColors = staticCompositionLocalOf {
    HealthSyncExtraColors(
        isDark = true,
        glassSurface = GlassCard.copy(alpha = 0.85f),
        glassBorder = GlassBorderDark,
        cardElevated = GlassCardElevated,
        emerald = NeonEmerald,
        electricBlue = ElectricBlue,
        heart = HeartCoral,
        sleep = SleepIndigo,
        energy = EnergyAmber,
        hydration = HydrationSky,
        oxygen = OxygenTeal,
        weight = WeightViolet,
        emergency = EmergencyRed,
        textTertiary = TextTertiaryDark,
    )
}

private val HealthDarkColorScheme = darkColorScheme(
    primary = NeonEmerald,
    onPrimary = Color(0xFF031912),
    primaryContainer = Color(0xFF0A3326),
    onPrimaryContainer = NeonEmerald,
    secondary = ElectricBlue,
    onSecondary = Color(0xFF021A24),
    secondaryContainer = Color(0xFF0A2A40),
    onSecondaryContainer = ElectricBlue,
    tertiary = SleepIndigo,
    onTertiary = Color.White,
    tertiaryContainer = SleepIndigoSoft,
    onTertiaryContainer = Color(0xFFD6CEFF),
    background = VoidNavy,
    onBackground = TextPrimaryDark,
    surface = MidnightSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = DeepCard,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLowest = VoidNavy,
    surfaceContainerLow = MidnightSurface,
    surfaceContainer = DeepCard,
    surfaceContainerHigh = GlassCard,
    surfaceContainerHighest = GlassCardElevated,
    outline = GlassBorderDark,
    outlineVariant = Color(0xFF1A2748),
    error = HeartCoral,
    onError = Color.White,
    errorContainer = HeartCoralSoft,
    onErrorContainer = Color(0xFFFFB4C2),
)

private val HealthLightColorScheme = lightColorScheme(
    primary = DeepEmerald,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD7F8EB),
    onPrimaryContainer = Color(0xFF004D30),
    secondary = DeepElectricBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD8F1FF),
    onSecondaryContainer = Color(0xFF00446B),
    tertiary = Color(0xFF6352E0),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFECE9FF),
    onTertiaryContainer = Color(0xFF281C7A),
    background = LightCanvas,
    onBackground = TextPrimaryLight,
    surface = LightSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = Color(0xFFEAF0FA),
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerLowest = LightCanvas,
    surfaceContainerLow = LightSurfaceElevated,
    surfaceContainer = LightSurface,
    surfaceContainerHigh = Color(0xFFF3F6FC),
    surfaceContainerHighest = Color(0xFFE5ECF7),
    outline = LightBorder,
    outlineVariant = Color(0xFFE8EEF8),
    error = Color(0xFFD92D4E),
    onError = Color.White,
    errorContainer = Color(0xFFFFE5EA),
    onErrorContainer = Color(0xFF6B0F23),
)

private val HealthSyncShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun HealthSyncTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) HealthDarkColorScheme else HealthLightColorScheme
    val extras = if (darkTheme) {
        HealthSyncExtraColors(
            isDark = true,
            glassSurface = GlassCard.copy(alpha = 0.88f),
            glassBorder = GlassBorderDark.copy(alpha = 0.75f),
            cardElevated = GlassCardElevated,
            emerald = NeonEmerald,
            electricBlue = ElectricBlue,
            heart = HeartCoral,
            sleep = SleepIndigo,
            energy = EnergyAmber,
            hydration = HydrationSky,
            oxygen = OxygenTeal,
            weight = WeightViolet,
            emergency = EmergencyRed,
            textTertiary = TextTertiaryDark,
        )
    } else {
        HealthSyncExtraColors(
            isDark = false,
            glassSurface = LightSurface.copy(alpha = 0.94f),
            glassBorder = LightBorder,
            cardElevated = Color(0xFFF3F6FC),
            emerald = DeepEmerald,
            electricBlue = DeepElectricBlue,
            heart = Color(0xFFE11D48),
            sleep = Color(0xFF5B4BDB),
            energy = Color(0xFFD97706),
            hydration = Color(0xFF0284C7),
            oxygen = Color(0xFF0D9488),
            weight = Color(0xFF9333EA),
            emergency = Color(0xFFDC2626),
            textTertiary = TextTertiaryLight,
        )
    }

    CompositionLocalProvider(LocalHealthColors provides extras) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = HealthSyncTypography,
            shapes = HealthSyncShapes,
            content = content,
        )
    }
}

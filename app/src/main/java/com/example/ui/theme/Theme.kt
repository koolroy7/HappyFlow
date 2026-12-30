package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val MoonPhaseLightColors = lightColorScheme(
    primary = DeepPlumPrimary,
    onPrimary = Color.White,
    primaryContainer = SoftPlumContainer,
    onPrimaryContainer = OnSoftPlum,
    secondary = TwilightIndigoSecondary,
    onSecondary = Color.White,
    secondaryContainer = MistyIndigoContainer,
    onSecondaryContainer = OnMistyIndigo,
    tertiary = TerracottaTertiary,
    onTertiary = Color.White,
    tertiaryContainer = WarmClayContainer,
    onTertiaryContainer = OnWarmClay,
    background = PearlBackground,
    onBackground = EspressoInk,
    surface = PorcelainSurface,
    onSurface = EspressoInk,
    surfaceVariant = RoseMistContainer,
    onSurfaceVariant = MauveSlate,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF7F2F0),
    surfaceContainer = RoseMistContainer,
    surfaceContainerHigh = BlushVariant,
    surfaceContainerHighest = Color(0xFFE5D8D4),
    outline = Color(0xFFBBA9A4),
    outlineVariant = HairlineLight,
    error = Color(0xFFB3261E),
    onError = Color.White
)

private val MoonPhaseDarkColors = darkColorScheme(
    primary = MoonlitRosePrimary,
    onPrimary = Color(0xFF3E1826),
    primaryContainer = DeepRoseContainer,
    onPrimaryContainer = OnDeepRose,
    secondary = StarlightIndigoSecondary,
    onSecondary = Color(0xFF14243D),
    secondaryContainer = MidnightIndigoContainer,
    onSecondaryContainer = OnMidnightIndigo,
    tertiary = BlushClayTertiary,
    onTertiary = Color(0xFF3A1E17),
    tertiaryContainer = DeepClayContainer,
    onTertiaryContainer = OnDeepClay,
    background = ObsidianPlumBackground,
    onBackground = WarmMoonlight,
    surface = NightVelvetSurface,
    onSurface = WarmMoonlight,
    surfaceVariant = DuskBerryContainer,
    onSurfaceVariant = SilverDusk,
    surfaceContainerLowest = Color(0xFF110D13),
    surfaceContainerLow = Color(0xFF1B151E),
    surfaceContainer = NightVelvetSurface,
    surfaceContainerHigh = DuskBerryContainer,
    surfaceContainerHighest = PlumSurfaceVariant,
    outline = Color(0xFF6B5A6E),
    outlineVariant = HairlineDark,
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410)
)

@Immutable
data class PhaseColorPalette(
    val menstrual: Color,
    val menstrualContainer: Color,
    val follicular: Color,
    val follicularContainer: Color,
    val fertile: Color,
    val fertileContainer: Color,
    val ovulation: Color,
    val ovulationContainer: Color,
    val luteal: Color,
    val lutealContainer: Color,
    val verified: Color,
    val isDark: Boolean
)

val LocalPhaseColors = staticCompositionLocalOf {
    PhaseColorPalette(
        menstrual = PhaseMenstrualLight,
        menstrualContainer = PhaseMenstrualBgLight,
        follicular = PhaseFollicularLight,
        follicularContainer = PhaseFollicularBgLight,
        fertile = PhaseFertileLight,
        fertileContainer = PhaseFertileBgLight,
        ovulation = PhaseOvulationLight,
        ovulationContainer = PhaseOvulationBgLight,
        luteal = PhaseLutealLight,
        lutealContainer = PhaseLutealBgLight,
        verified = VerifiedSage,
        isDark = false
    )
}

val MoonPhaseShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

enum class AppThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Cream"),
    DARK("Midnight")
}

@Composable
fun MoonPhaseTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    forceDarkSystemBars: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        AppThemeMode.SYSTEM -> systemDark
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    val colorScheme = if (useDark) MoonPhaseDarkColors else MoonPhaseLightColors
    val phasePalette = if (useDark) {
        PhaseColorPalette(
            menstrual = PhaseMenstrualDark,
            menstrualContainer = PhaseMenstrualBgDark,
            follicular = PhaseFollicularDark,
            follicularContainer = PhaseFollicularBgDark,
            fertile = PhaseFertileDark,
            fertileContainer = PhaseFertileBgDark,
            ovulation = PhaseOvulationDark,
            ovulationContainer = PhaseOvulationBgDark,
            luteal = PhaseLutealDark,
            lutealContainer = PhaseLutealBgDark,
            verified = VerifiedSageDark,
            isDark = true
        )
    } else {
        PhaseColorPalette(
            menstrual = PhaseMenstrualLight,
            menstrualContainer = PhaseMenstrualBgLight,
            follicular = PhaseFollicularLight,
            follicularContainer = PhaseFollicularBgLight,
            fertile = PhaseFertileLight,
            fertileContainer = PhaseFertileBgLight,
            ovulation = PhaseOvulationLight,
            ovulationContainer = PhaseOvulationBgLight,
            luteal = PhaseLutealLight,
            lutealContainer = PhaseLutealBgLight,
            verified = VerifiedSage,
            isDark = false
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            val lightIcons = useDark || forceDarkSystemBars
            insetsController.isAppearanceLightStatusBars = !lightIcons
            insetsController.isAppearanceLightNavigationBars = !useDark
        }
    }

    CompositionLocalProvider(LocalPhaseColors provides phasePalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MoonPhaseTypography,
            shapes = MoonPhaseShapes,
            content = content
        )
    }
}

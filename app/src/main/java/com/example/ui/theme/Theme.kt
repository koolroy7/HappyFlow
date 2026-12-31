package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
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
import com.example.domain.IndiaRegion
import com.example.domain.IndianSeason

@Immutable
data class SeasonThemeSpec(
    val season: IndianSeason,
    val region: IndiaRegion,
    val swatchPrimary: Color,
    val swatchSecondary: Color,
    val heroTintTop: Color,
    val heroTintMid: Color,
    val particleColor: Color,
    val isDark: Boolean
)

fun seasonSwatchColor(season: IndianSeason): Color = when (season) {
    IndianSeason.SPRING -> Color(0xFFD94B7A)
    IndianSeason.SUMMER -> Color(0xFFE07A22)
    IndianSeason.MONSOON -> Color(0xFF1E8494)
    IndianSeason.AUTUMN -> Color(0xFFC45B2C)
    IndianSeason.PRE_WINTER -> Color(0xFF7D5396)
    IndianSeason.WINTER -> Color(0xFFC22536) // Snowman's bright red muffler!
}

fun seasonSecondarySwatchColor(season: IndianSeason): Color = when (season) {
    IndianSeason.SPRING -> Color(0xFFFFA6C1)
    IndianSeason.SUMMER -> Color(0xFFF5B742)
    IndianSeason.MONSOON -> Color(0xFF66C2D1)
    IndianSeason.AUTUMN -> Color(0xFFE8A048)
    IndianSeason.PRE_WINTER -> Color(0xFFB98CE0)
    IndianSeason.WINTER -> Color(0xFF3E7CB1) // Crisp winter sky blue
}

private fun lightColorsFor(season: IndianSeason): ColorScheme = when (season) {
    IndianSeason.SPRING -> lightColorScheme(
        primary = Color(0xFFC83B68),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFDCE8),
        onPrimaryContainer = Color(0xFF4F0E25),
        secondary = Color(0xFF4C826B),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFE1F3EA),
        onSecondaryContainer = Color(0xFF14382A),
        tertiary = Color(0xFFD66A8E),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFFFE6EE),
        onTertiaryContainer = Color(0xFF4D1A2D),
        background = Color(0xFFFFF5F8),
        onBackground = Color(0xFF2E141F),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF2E141F),
        surfaceVariant = Color(0xFFFDE8F0),
        onSurfaceVariant = Color(0xFF76485A),
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = Color(0xFFFFF9FB),
        surfaceContainer = Color(0xFFFDE8F0),
        surfaceContainerHigh = Color(0xFFFAD7E4),
        surfaceContainerHighest = Color(0xFFF3C5D6),
        outline = Color(0xFFCCA0B0),
        outlineVariant = Color(0xFFF2D5DF),
        error = Color(0xFFB31B34),
        onError = Color.White
    )

    IndianSeason.SUMMER -> lightColorScheme(
        primary = Color(0xFFC85A17),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFE4C7),
        onPrimaryContainer = Color(0xFF4A1E04),
        secondary = Color(0xFFD98A1C),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFFF0CE),
        onSecondaryContainer = Color(0xFF452903),
        tertiary = Color(0xFFC44D58),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFFDE2E5),
        onTertiaryContainer = Color(0xFF46131A),
        background = Color(0xFFFFF8F0),
        onBackground = Color(0xFF331D0F),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF331D0F),
        surfaceVariant = Color(0xFFFCECD9),
        onSurfaceVariant = Color(0xFF7A553B),
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = Color(0xFFFFFBF5),
        surfaceContainer = Color(0xFFFCECD9),
        surfaceContainerHigh = Color(0xFFF7DEC2),
        surfaceContainerHighest = Color(0xFFEFCFAC),
        outline = Color(0xFFCDA986),
        outlineVariant = Color(0xFFF1DAC1),
        error = Color(0xFFB31B34),
        onError = Color.White
    )

    IndianSeason.MONSOON -> lightColorScheme(
        primary = Color(0xFF176B78),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFD1EEF2),
        onPrimaryContainer = Color(0xFF072D33),
        secondary = Color(0xFF3A7B99),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFDCEEF6),
        onSecondaryContainer = Color(0xFF10303E),
        tertiary = Color(0xFFB54967),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFFBE1E8),
        onTertiaryContainer = Color(0xFF461222),
        background = Color(0xFFF1F8F9),
        onBackground = Color(0xFF102A30),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF102A30),
        surfaceVariant = Color(0xFFDDEFF2),
        onSurfaceVariant = Color(0xFF43656C),
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = Color(0xFFF6FBFC),
        surfaceContainer = Color(0xFFDDEFF2),
        surfaceContainerHigh = Color(0xFFCFE6EA),
        surfaceContainerHighest = Color(0xFFBEDCE1),
        outline = Color(0xFF91B8BF),
        outlineVariant = Color(0xFFCCE2E6),
        error = Color(0xFFB31B34),
        onError = Color.White
    )

    IndianSeason.AUTUMN -> lightColorScheme(
        primary = Color(0xFFB54A2B),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFDFD1),
        onPrimaryContainer = Color(0xFF461607),
        secondary = Color(0xFFD17E24),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFFEBD1),
        onSecondaryContainer = Color(0xFF452404),
        tertiary = Color(0xFFA83E58),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFFBE0E6),
        onTertiaryContainer = Color(0xFF43111E),
        background = Color(0xFFFDF6F0),
        onBackground = Color(0xFF331C14),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF331C14),
        surfaceVariant = Color(0xFFF7E5D9),
        onSurfaceVariant = Color(0xFF765244),
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = Color(0xFFFFF9F4),
        surfaceContainer = Color(0xFFF7E5D9),
        surfaceContainerHigh = Color(0xFFF0D7C7),
        surfaceContainerHighest = Color(0xFFE7C7B2),
        outline = Color(0xFFC6A08C),
        outlineVariant = Color(0xFFECD5C7),
        error = Color(0xFFB31B34),
        onError = Color.White
    )

    IndianSeason.PRE_WINTER -> lightColorScheme(
        primary = Color(0xFF6D4482),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFECDEF6),
        onPrimaryContainer = Color(0xFF2B1338),
        secondary = Color(0xFFA84C72),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFBE0EB),
        onSecondaryContainer = Color(0xFF431428),
        tertiary = Color(0xFF4E6F8C),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFDCE9F5),
        onTertiaryContainer = Color(0xFF15293A),
        background = Color(0xFFF7F3FA),
        onBackground = Color(0xFF23172C),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF23172C),
        surfaceVariant = Color(0xFFECE3F3),
        onSurfaceVariant = Color(0xFF624E70),
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = Color(0xFFFAF7FC),
        surfaceContainer = Color(0xFFECE3F3),
        surfaceContainerHigh = Color(0xFFE2D4EC),
        surfaceContainerHighest = Color(0xFFD6C3E4),
        outline = Color(0xFFB19BBF),
        outlineVariant = Color(0xFFDFD2E9),
        error = Color(0xFFB31B34),
        onError = Color.White
    )

    IndianSeason.WINTER -> lightColorScheme(
        primary = Color(0xFFC22536), // Snowman's red muffler!
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFDCE0),
        onPrimaryContainer = Color(0xFF4D0912),
        secondary = Color(0xFF24608F), // Crisp winter sky blue
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFD8EAF8),
        onSecondaryContainer = Color(0xFF0A2840),
        tertiary = Color(0xFF3E7CB1),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFE1EFFB),
        onTertiaryContainer = Color(0xFF112C45),
        background = Color(0xFFF2F7FC),
        onBackground = Color(0xFF132538),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF132538),
        surfaceVariant = Color(0xFFE2EDF7),
        onSurfaceVariant = Color(0xFF475F75),
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = Color(0xFFF6FAFD),
        surfaceContainer = Color(0xFFE2EDF7),
        surfaceContainerHigh = Color(0xFFD4E4F2),
        surfaceContainerHighest = Color(0xFFC4D8EB),
        outline = Color(0xFF93B0C9),
        outlineVariant = Color(0xFFD0DFEC),
        error = Color(0xFFB31B34),
        onError = Color.White
    )
}

private fun darkColorsFor(season: IndianSeason): ColorScheme = when (season) {
    IndianSeason.SPRING -> darkColorScheme(
        primary = Color(0xFFFF8EB1),
        onPrimary = Color(0xFF4F0E25),
        primaryContainer = Color(0xFF5F1E37),
        onPrimaryContainer = Color(0xFFFFDCE8),
        secondary = Color(0xFF8CD1B3),
        onSecondary = Color(0xFF0E3324),
        secondaryContainer = Color(0xFF1D4434),
        onSecondaryContainer = Color(0xFFD3F4E5),
        tertiary = Color(0xFFF4A8BE),
        onTertiary = Color(0xFF441425),
        tertiaryContainer = Color(0xFF4E1F31),
        onTertiaryContainer = Color(0xFFFFE2EB),
        background = Color(0xFF1A0D12),
        onBackground = Color(0xFFFCEEF3),
        surface = Color(0xFF26131A),
        onSurface = Color(0xFFFCEEF3),
        surfaceVariant = Color(0xFF341A24),
        onSurfaceVariant = Color(0xFFD3AEBC),
        surfaceContainerLowest = Color(0xFF13080C),
        surfaceContainerLow = Color(0xFF200F16),
        surfaceContainer = Color(0xFF26131A),
        surfaceContainerHigh = Color(0xFF341A24),
        surfaceContainerHighest = Color(0xFF42212E),
        outline = Color(0xFF805466),
        outlineVariant = Color(0xFF4D2837),
        error = Color(0xFFFFB3BE),
        onError = Color(0xFF60101D)
    )

    IndianSeason.SUMMER -> darkColorScheme(
        primary = Color(0xFFFFB05C),
        onPrimary = Color(0xFF472002),
        primaryContainer = Color(0xFF5C2F0E),
        onPrimaryContainer = Color(0xFFFFE4C7),
        secondary = Color(0xFFF5C969),
        onSecondary = Color(0xFF3F2800),
        secondaryContainer = Color(0xFF4F3810),
        onSecondaryContainer = Color(0xFFFFEFC6),
        tertiary = Color(0xFFF595A0),
        onTertiary = Color(0xFF47121A),
        tertiaryContainer = Color(0xFF4E1F26),
        onTertiaryContainer = Color(0xFFFFE1E5),
        background = Color(0xFF1C120B),
        onBackground = Color(0xFFFDF1E6),
        surface = Color(0xFF291A10),
        onSurface = Color(0xFFFDF1E6),
        surfaceVariant = Color(0xFF382417),
        onSurfaceVariant = Color(0xFFD6B9A3),
        surfaceContainerLowest = Color(0xFF140C07),
        surfaceContainerLow = Color(0xFF22150D),
        surfaceContainer = Color(0xFF291A10),
        surfaceContainerHigh = Color(0xFF382417),
        surfaceContainerHighest = Color(0xFF472E1E),
        outline = Color(0xFF82624C),
        outlineVariant = Color(0xFF4E3524),
        error = Color(0xFFFFB3BE),
        onError = Color(0xFF60101D)
    )

    IndianSeason.MONSOON -> darkColorScheme(
        primary = Color(0xFF6CD4E0),
        onPrimary = Color(0xFF043036),
        primaryContainer = Color(0xFF12464F),
        onPrimaryContainer = Color(0xFFD1F2F6),
        secondary = Color(0xFF8BC2DE),
        onSecondary = Color(0xFF0B2E40),
        secondaryContainer = Color(0xFF1B3F52),
        onSecondaryContainer = Color(0xFFD8EEF8),
        tertiary = Color(0xFFF49AB4),
        onTertiary = Color(0xFF481325),
        tertiaryContainer = Color(0xFF4D1E2E),
        onTertiaryContainer = Color(0xFFFFE1EB),
        background = Color(0xFF0C1A1E),
        onBackground = Color(0xFFECF7F9),
        surface = Color(0xFF14262C),
        onSurface = Color(0xFFECF7F9),
        surfaceVariant = Color(0xFF1D343B),
        onSurfaceVariant = Color(0xFFA9C5CC),
        surfaceContainerLowest = Color(0xFF081215),
        surfaceContainerLow = Color(0xFF102025),
        surfaceContainer = Color(0xFF14262C),
        surfaceContainerHigh = Color(0xFF1D343B),
        surfaceContainerHighest = Color(0xFF27424B),
        outline = Color(0xFF4F7680),
        outlineVariant = Color(0xFF2B4851),
        error = Color(0xFFFFB3BE),
        onError = Color(0xFF60101D)
    )

    IndianSeason.AUTUMN -> darkColorScheme(
        primary = Color(0xFFF59B65),
        onPrimary = Color(0xFF4A1806),
        primaryContainer = Color(0xFF5D2A15),
        onPrimaryContainer = Color(0xFFFFE1D3),
        secondary = Color(0xFFF0BE68),
        onSecondary = Color(0xFF402500),
        secondaryContainer = Color(0xFF523510),
        onSecondaryContainer = Color(0xFFFFEBC7),
        tertiary = Color(0xFFF296AC),
        onTertiary = Color(0xFF461121),
        tertiaryContainer = Color(0xFF4E1E2B),
        onTertiaryContainer = Color(0xFFFFE0E8),
        background = Color(0xFF1C100C),
        onBackground = Color(0xFFFCEEE9),
        surface = Color(0xFF2A1812),
        onSurface = Color(0xFFFCEEE9),
        surfaceVariant = Color(0xFF392119),
        onSurfaceVariant = Color(0xFFD5B5AA),
        surfaceContainerLowest = Color(0xFF140B08),
        surfaceContainerLow = Color(0xFF22130E),
        surfaceContainer = Color(0xFF2A1812),
        surfaceContainerHigh = Color(0xFF392119),
        surfaceContainerHighest = Color(0xFF482B21),
        outline = Color(0xFF815D50),
        outlineVariant = Color(0xFF4E3127),
        error = Color(0xFFFFB3BE),
        onError = Color(0xFF60101D)
    )

    IndianSeason.PRE_WINTER -> darkColorScheme(
        primary = Color(0xFFCFA4E8),
        onPrimary = Color(0xFF341447),
        primaryContainer = Color(0xFF49245E),
        onPrimaryContainer = Color(0xFFEFDDF9),
        secondary = Color(0xFFF096BC),
        onSecondary = Color(0xFF461229),
        secondaryContainer = Color(0xFF542038),
        onSecondaryContainer = Color(0xFFFFDFE9),
        tertiary = Color(0xFF9AC2E6),
        onTertiary = Color(0xFF102A42),
        tertiaryContainer = Color(0xFF1F3850),
        onTertiaryContainer = Color(0xFFDCECF9),
        background = Color(0xFF150F1E),
        onBackground = Color(0xFFF4EFF9),
        surface = Color(0xFF21172E),
        onSurface = Color(0xFFF4EFF9),
        surfaceVariant = Color(0xFF2E2040),
        onSurfaceVariant = Color(0xFFC4B3D1),
        surfaceContainerLowest = Color(0xFF0E0915),
        surfaceContainerLow = Color(0xFF1B1226),
        surfaceContainer = Color(0xFF21172E),
        surfaceContainerHigh = Color(0xFF2E2040),
        surfaceContainerHighest = Color(0xFF3B2A52),
        outline = Color(0xFF6E5A82),
        outlineVariant = Color(0xFF412F54),
        error = Color(0xFFFFB3BE),
        onError = Color(0xFF60101D)
    )

    IndianSeason.WINTER -> darkColorScheme(
        primary = Color(0xFFFF6B7B), // Luminous red muffler accent
        onPrimary = Color(0xFF4E0813),
        primaryContainer = Color(0xFF5E1B26),
        onPrimaryContainer = Color(0xFFFFDCE0),
        secondary = Color(0xFF84C4F5), // Frosty sky blue
        onSecondary = Color(0xFF072B47),
        secondaryContainer = Color(0xFF1A3C5C),
        onSecondaryContainer = Color(0xFFD6ECFD),
        tertiary = Color(0xFFB5DAF8),
        onTertiary = Color(0xFF0D2E47),
        tertiaryContainer = Color(0xFF1D3F5A),
        onTertiaryContainer = Color(0xFFE0F1FC),
        background = Color(0xFF0D1826),
        onBackground = Color(0xFFECF4FC),
        surface = Color(0xFF152538),
        onSurface = Color(0xFFECF4FC),
        surfaceVariant = Color(0xFF1E324B),
        onSurfaceVariant = Color(0xFFAABED4),
        surfaceContainerLowest = Color(0xFF09121C),
        surfaceContainerLow = Color(0xFF111F30),
        surfaceContainer = Color(0xFF152538),
        surfaceContainerHigh = Color(0xFF1E324B),
        surfaceContainerHighest = Color(0xFF284160),
        outline = Color(0xFF527191),
        outlineVariant = Color(0xFF2C4563),
        error = Color(0xFFFFB3BE),
        onError = Color(0xFF60101D)
    )
}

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

val LocalSeasonTheme = staticCompositionLocalOf {
    SeasonThemeSpec(
        season = IndianSeason.WINTER,
        region = IndiaRegion.ALL_INDIA,
        swatchPrimary = seasonSwatchColor(IndianSeason.WINTER),
        swatchSecondary = seasonSecondarySwatchColor(IndianSeason.WINTER),
        heroTintTop = Color(0x5512263C),
        heroTintMid = Color(0x1E12263C),
        particleColor = Color(0xFFFFFFFF),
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
    LIGHT("Light"),
    DARK("Dark")
}

@Composable
fun MoonPhaseTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    season: IndianSeason = IndianSeason.WINTER,
    region: IndiaRegion = IndiaRegion.ALL_INDIA,
    forceDarkSystemBars: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        AppThemeMode.SYSTEM -> systemDark
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    val colorScheme = if (useDark) darkColorsFor(season) else lightColorsFor(season)
    val seasonOverlay = when (season) {
        IndianSeason.SPRING -> Triple(Color(0x523B1325), Color(0x203B1325), Color(0xFFFFB8CF))
        IndianSeason.SUMMER -> Triple(Color(0x523B200B), Color(0x1E4D2A0D), Color(0xFFFFDF8E))
        IndianSeason.MONSOON -> Triple(Color(0x550B2930), Color(0x240F343D), Color(0xFFA9ECF5))
        IndianSeason.AUTUMN -> Triple(Color(0x5536180E), Color(0x203D1C10), Color(0xFFFFC178))
        IndianSeason.PRE_WINTER -> Triple(Color(0x551F122E), Color(0x22261638), Color(0xFFE3C8F7))
        IndianSeason.WINTER -> Triple(Color(0x4D102338), Color(0x18152942), Color(0xFFFFFFFF))
    }
    val seasonSpec = SeasonThemeSpec(
        season = season,
        region = region,
        swatchPrimary = seasonSwatchColor(season),
        swatchSecondary = seasonSecondarySwatchColor(season),
        heroTintTop = seasonOverlay.first,
        heroTintMid = seasonOverlay.second,
        particleColor = seasonOverlay.third,
        isDark = useDark
    )

    val phasePalette = if (useDark) {
        PhaseColorPalette(
            menstrual = PhaseMenstrualDark,
            menstrualContainer = PhaseMenstrualBgDark,
            follicular = if (season == IndianSeason.MONSOON) Color(0xFF6CD4E0) else PhaseFollicularDark,
            follicularContainer = if (season == IndianSeason.MONSOON) Color(0xFF143C44) else PhaseFollicularBgDark,
            fertile = if (season == IndianSeason.WINTER) Color(0xFF84C4F5) else PhaseFertileDark,
            fertileContainer = if (season == IndianSeason.WINTER) Color(0xFF1A3A57) else PhaseFertileBgDark,
            ovulation = PhaseOvulationDark,
            ovulationContainer = PhaseOvulationBgDark,
            luteal = PhaseLutealDark,
            lutealContainer = PhaseLutealBgDark,
            verified = colorScheme.primary,
            isDark = true
        )
    } else {
        PhaseColorPalette(
            menstrual = PhaseMenstrualLight,
            menstrualContainer = PhaseMenstrualBgLight,
            follicular = if (season == IndianSeason.MONSOON) Color(0xFF176B78) else PhaseFollicularLight,
            follicularContainer = if (season == IndianSeason.MONSOON) Color(0xFFD1EEF2) else PhaseFollicularBgLight,
            fertile = if (season == IndianSeason.WINTER) Color(0xFF24608F) else PhaseFertileLight,
            fertileContainer = if (season == IndianSeason.WINTER) Color(0xFFD8EAF8) else PhaseFertileBgLight,
            ovulation = PhaseOvulationLight,
            ovulationContainer = PhaseOvulationBgLight,
            luteal = PhaseLutealLight,
            lutealContainer = PhaseLutealBgLight,
            verified = colorScheme.primary,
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

    CompositionLocalProvider(
        LocalPhaseColors provides phasePalette,
        LocalSeasonTheme provides seasonSpec
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MoonPhaseTypography,
            shapes = MoonPhaseShapes,
            content = content
        )
    }
}

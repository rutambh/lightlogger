package com.plant.lightlogger.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.plant.lightlogger.R

/**
 * Extended design tokens for the "Warm Meadow" visual language.
 *
 * Derived from `tokens.json` plus the expressive surface/border/chart roles used by
 * `reference/juice-design.html`. Material 3 roles stay in GeneratedTheme.kt; these are the
 * extra roles that carry the app's signature look.
 */
@Immutable
data class MeadowColors(
    val isDark: Boolean,
    val canvas: Color,
    val surface: Color,
    val card: Color,
    val cardElevated: Color,
    val pill: Color,
    val pillNeutral: Color,
    val navBackground: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val inkMuted: Color,
    val borderSubtle: Color,
    val borderCard: Color,
    val ctaPrimary: Color,
    val onCtaPrimary: Color,
    val ctaTonal: Color,
    val onCtaTonal: Color,
    val ctaOutlineBorder: Color,
    val ctaOutlineInk: Color,
    val badgeAmberBg: Color,
    val badgeAmberInk: Color,
    val badgeAmberBorder: Color,
    val badgeMeadowBg: Color,
    val badgeMeadowInk: Color,
    val badgeMeadowBorder: Color,
    val meterTrack: Color,
    val chartGrid: Color,
    val chartStroke: Color,
    val chartGlow: Color,
    val solarAmber: Color,
    val sensorGlow: List<Color>,
    val dimLoggingBackground: Color,
    val dimLoggingText: Color,
    val dimLoggingMuted: Color,
)

val LightMeadowColors = MeadowColors(
    isDark = false,
    canvas = Color(0xFFFCFBFC),
    surface = Color(0xFFF6F5F5),
    card = Color(0xFFFEFEFC),
    cardElevated = Color(0xFFF6F7F4),
    pill = Color(0xFFF1F7EC),
    pillNeutral = Color(0xFFF3F4F1),
    navBackground = Color(0xEBFCFBFC),
    inkPrimary = Color(0xFF20251E),
    inkSecondary = Color(0xFF5D635A),
    inkMuted = Color(0xFF6B7169),
    borderSubtle = Color(0xFFE5E7E2),
    borderCard = Color(0xFFE6E8E3),
    ctaPrimary = Color(0xFF2E5E18),
    onCtaPrimary = Color(0xFFFFFFFF),
    ctaTonal = Color(0xFFEBF4E4),
    onCtaTonal = Color(0xFF2E5E18),
    ctaOutlineBorder = Color(0xFFD9DCD6),
    ctaOutlineInk = Color(0xFF252A23),
    badgeAmberBg = Color(0xFFFDF5E2),
    badgeAmberInk = Color(0xFF8A6110),
    badgeAmberBorder = Color(0xFFF2DFB0),
    badgeMeadowBg = Color(0xFFECF5E6),
    badgeMeadowInk = Color(0xFF2E5E18),
    badgeMeadowBorder = Color(0xFFCFE3C2),
    meterTrack = Color(0xFFEAECE8),
    chartGrid = Color(0xFFEAECE7),
    chartStroke = Color(0xFF2E5E18),
    chartGlow = Color(0x382E5E18),
    solarAmber = Color(0xFFAE8016),
    sensorGlow = listOf(Color(0xFFE9F3E0), Color(0xFFFFFFFF), Color(0xFFFAFBF9)),
    dimLoggingBackground = Color(0xFF060806),
    dimLoggingText = Color(0xFFB5C7AE),
    dimLoggingMuted = Color(0xFF7C8E76),
)

val DarkMeadowColors = MeadowColors(
    isDark = true,
    canvas = Color(0xFF11150F),
    surface = Color(0xFF1A2017),
    card = Color(0xFF21281E),
    cardElevated = Color(0xFF283124),
    pill = Color(0x1A9CD67D),
    pillNeutral = Color(0x0DFFFFFF),
    navBackground = Color(0xE011150F),
    inkPrimary = Color(0xFFF3F6F0),
    inkSecondary = Color(0xFFA6B0A0),
    inkMuted = Color(0xFF8B9586),
    borderSubtle = Color(0x1F9CD67D),
    borderCard = Color(0x12FFFFFF),
    ctaPrimary = Color(0xFF9CD67D),
    onCtaPrimary = Color(0xFF11150F),
    ctaTonal = Color(0x299CD67D),
    onCtaTonal = Color(0xFF9CD67D),
    ctaOutlineBorder = Color(0x24FFFFFF),
    ctaOutlineInk = Color(0xFFE5EBE1),
    badgeAmberBg = Color(0x24EFC05B),
    badgeAmberInk = Color(0xFFEFC05B),
    badgeAmberBorder = Color(0x47EFC05B),
    badgeMeadowBg = Color(0x249CD67D),
    badgeMeadowInk = Color(0xFF9CD67D),
    badgeMeadowBorder = Color(0x429CD67D),
    meterTrack = Color(0xFF141912),
    chartGrid = Color(0x12FFFFFF),
    chartStroke = Color(0xFF9CD67D),
    chartGlow = Color(0x739CD67D),
    solarAmber = Color(0xFFEFC05B),
    sensorGlow = listOf(Color(0x7A2E5E18), Color(0xF021281E), Color(0xFF1C2219)),
    dimLoggingBackground = Color(0xFF060806),
    dimLoggingText = Color(0xFFB5C7AE),
    dimLoggingMuted = Color(0xFF7C8E76),
)

val LocalMeadowColors = staticCompositionLocalOf { LightMeadowColors }

@Immutable
data class MeadowType(
    val luxHero: TextStyle,
    val luxLarge: TextStyle,
    val luxMedium: TextStyle,
    val timer: TextStyle,
    val stat: TextStyle,
    val axis: TextStyle,
    val monoBody: TextStyle,
    val overline: TextStyle,
    val appTitle: TextStyle,
    val cardTitle: TextStyle,
    val screenTitle: TextStyle,
)

@OptIn(ExperimentalTextApi::class)
private val StixTwoText = FontFamily(
    Font(
        resId = R.font.stix_two_text,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400)),
    ),
    Font(
        resId = R.font.stix_two_text,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500)),
    ),
    Font(
        resId = R.font.stix_two_text,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600)),
    ),
)

@OptIn(ExperimentalTextApi::class)
private val Arimo = FontFamily(
    Font(
        resId = R.font.arimo,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400)),
    ),
    Font(
        resId = R.font.arimo,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500)),
    ),
    Font(
        resId = R.font.arimo,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600)),
    ),
    Font(
        resId = R.font.arimo,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700)),
    ),
)

private val PlexMono = FontFamily(
    Font(R.font.ibm_plex_mono_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_mono_medium, FontWeight.Medium),
)

private val TrimmedLineHeight = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
)

private val AppTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = StixTwoText,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = (-0.6).sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = StixTwoText,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = (-0.6).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = StixTwoText,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = (-0.5).sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = StixTwoText,
        fontSize = 21.sp,
        lineHeight = 27.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = (-0.4).sp,
    ),
    titleLarge = TextStyle(
        fontFamily = Arimo,
        fontSize = 20.sp,
        lineHeight = 27.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    titleMedium = TextStyle(
        fontFamily = Arimo,
        fontSize = 16.sp,
        lineHeight = 23.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    bodyLarge = TextStyle(
        fontFamily = Arimo,
        fontSize = 16.sp,
        lineHeight = 23.sp,
        fontWeight = FontWeight.Normal,
        lineHeightStyle = TrimmedLineHeight,
    ),
    bodyMedium = TextStyle(
        fontFamily = Arimo,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal,
        lineHeightStyle = TrimmedLineHeight,
    ),
    labelLarge = TextStyle(
        fontFamily = Arimo,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    labelMedium = TextStyle(
        fontFamily = Arimo,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    labelSmall = TextStyle(
        fontFamily = Arimo,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.9.sp,
    ),
)

private fun mono(
    size: Int,
    line: Int,
    weight: FontWeight = FontWeight.Normal,
    tracking: Double = 0.0,
) = TextStyle(
    fontFamily = PlexMono,
    fontSize = size.sp,
    lineHeight = line.sp,
    fontWeight = weight,
    letterSpacing = tracking.sp,
    fontFeatureSettings = "tnum",
)

val MeadowTypography = MeadowType(
    luxHero = mono(56, 56, tracking = -2.4),
    luxLarge = mono(44, 46, tracking = -1.6),
    luxMedium = mono(26, 30, tracking = -0.6),
    timer = mono(40, 44, weight = FontWeight.Medium, tracking = -1.0),
    stat = mono(11, 14, weight = FontWeight.Medium),
    axis = mono(10, 12),
    monoBody = mono(13, 18),
    overline = TextStyle(
        fontFamily = Arimo,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.9.sp,
    ),
    appTitle = TextStyle(
        fontFamily = StixTwoText,
        fontSize = 22.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = (-0.5).sp,
    ),
    cardTitle = TextStyle(
        fontFamily = StixTwoText,
        fontSize = 21.sp,
        lineHeight = 27.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = (-0.4).sp,
    ),
    screenTitle = TextStyle(
        fontFamily = StixTwoText,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = (-0.6).sp,
    ),
)

val LocalMeadowTypography = staticCompositionLocalOf { MeadowTypography }

private fun buildColorScheme(meadow: MeadowColors, dark: Boolean) = if (dark) {
    GeneratedDarkColorScheme.copy(
        background = meadow.canvas,
        onBackground = meadow.inkPrimary,
        surface = meadow.canvas,
        onSurface = meadow.inkPrimary,
        surfaceVariant = meadow.card,
        onSurfaceVariant = meadow.inkSecondary,
        surfaceContainerLowest = meadow.canvas,
        surfaceContainerLow = meadow.surface,
        surfaceContainer = meadow.card,
        surfaceContainerHigh = meadow.cardElevated,
        surfaceContainerHighest = meadow.cardElevated,
        outlineVariant = meadow.borderCard,
        primary = meadow.ctaPrimary,
        onPrimary = meadow.onCtaPrimary,
        primaryContainer = GeneratedDarkColorScheme.primaryContainer,
        onPrimaryContainer = GeneratedDarkColorScheme.onPrimaryContainer,
    )
} else {
    GeneratedLightColorScheme.copy(
        background = meadow.canvas,
        onBackground = meadow.inkPrimary,
        surface = meadow.canvas,
        onSurface = meadow.inkPrimary,
        surfaceVariant = meadow.surface,
        onSurfaceVariant = meadow.inkSecondary,
        surfaceContainerLowest = meadow.canvas,
        surfaceContainerLow = meadow.surface,
        surfaceContainer = meadow.card,
        surfaceContainerHigh = meadow.cardElevated,
        surfaceContainerHighest = meadow.cardElevated,
        outlineVariant = meadow.borderCard,
        primary = meadow.ctaPrimary,
        onPrimary = meadow.onCtaPrimary,
    )
}

@Composable
fun WindowLightLoggerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val meadow = if (darkTheme) DarkMeadowColors else LightMeadowColors
    CompositionLocalProvider(
        LocalMeadowColors provides meadow,
        LocalMeadowTypography provides MeadowTypography,
    ) {
        MaterialTheme(
            colorScheme = buildColorScheme(meadow, darkTheme),
            typography = AppTypography,
            content = content,
        )
    }
}

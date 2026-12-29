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
import com.example.data.preferences.AppThemeStyle
import com.example.data.preferences.AppearanceMode
import com.example.data.preferences.ArabicFontOption

@Immutable
data class BrandTokens(
    val isPremiumIslamic: Boolean,
    val isDark: Boolean,
    val goldAccent: Color,
    val goldSoftContainer: Color,
    val cardBorder: Color,
    val heroTintStart: Color,
    val heroTintEnd: Color,
    val heroContent: Color,
    val statusSuccess: Color,
    val arabicFontFamily: androidx.compose.ui.text.font.FontFamily
)

val LocalBrandTokens = staticCompositionLocalOf {
    BrandTokens(
        isPremiumIslamic = true,
        isDark = true,
        goldAccent = GoldPrimary,
        goldSoftContainer = GoldSoftTint,
        cardBorder = EmeraldBorderDark,
        heroTintStart = EmeraldDeep,
        heroTintEnd = EmeraldMid.copy(alpha = 0.55f),
        heroContent = IvoryText,
        statusSuccess = StatusInstalledDark,
        arabicFontFamily = AmiriFontFamily
    )
}

private val PremiumIslamicDarkScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = EmeraldDeep,
    primaryContainer = EmeraldMid,
    onPrimaryContainer = GoldBright,
    secondary = GoldBright,
    onSecondary = EmeraldDeep,
    secondaryContainer = GoldSoftTint,
    onSecondaryContainer = GoldBright,
    tertiary = StatusInstalledDark,
    background = EmeraldDeep,
    onBackground = IvoryText,
    surface = EmeraldSurfaceDark,
    onSurface = IvoryText,
    surfaceVariant = EmeraldCardDark,
    onSurfaceVariant = IvoryMuted,
    outline = EmeraldBorderDark,
    outlineVariant = EmeraldBorderDark.copy(alpha = 0.5f),
    error = ErrorCrimsonDark
)

private val PremiumIslamicLightScheme = lightColorScheme(
    primary = RoyalEmerald,
    onPrimary = Color.White,
    primaryContainer = RoyalEmeraldContainer,
    onPrimaryContainer = EmeraldDeep,
    secondary = AntiqueGold,
    onSecondary = Color.White,
    secondaryContainer = AntiqueGoldContainer,
    onSecondaryContainer = Color(0xFF3E2D00),
    tertiary = StatusInstalled,
    background = ParchmentBg,
    onBackground = InkEmerald,
    surface = ParchmentSurface,
    onSurface = InkEmerald,
    surfaceVariant = ParchmentVariant,
    onSurfaceVariant = InkEmeraldMuted,
    outline = ParchmentBorder,
    outlineVariant = ParchmentBorder.copy(alpha = 0.6f),
    error = ErrorCrimson
)

private val SimpleCleanLightScheme = lightColorScheme(
    primary = CleanAccentLight,
    onPrimary = Color.White,
    primaryContainer = CleanAccentContainerLight,
    onPrimaryContainer = Color(0xFF0A382E),
    secondary = CleanAccentLight,
    onSecondary = Color.White,
    secondaryContainer = CleanVariantLight,
    onSecondaryContainer = CleanInkLight,
    tertiary = StatusInstalled,
    background = CleanBgLight,
    onBackground = CleanInkLight,
    surface = CleanSurfaceLight,
    onSurface = CleanInkLight,
    surfaceVariant = CleanVariantLight,
    onSurfaceVariant = CleanInkMutedLight,
    outline = CleanBorderLight,
    outlineVariant = CleanBorderLight.copy(alpha = 0.6f),
    error = ErrorCrimson
)

private val SimpleCleanDarkScheme = darkColorScheme(
    primary = CleanAccentDark,
    onPrimary = Color(0xFF04251E),
    primaryContainer = CleanAccentContainerDark,
    onPrimaryContainer = CleanAccentDark,
    secondary = CleanAccentDark,
    onSecondary = Color(0xFF04251E),
    secondaryContainer = CleanVariantDark,
    onSecondaryContainer = CleanInkDark,
    tertiary = StatusInstalledDark,
    background = CleanBgDark,
    onBackground = CleanInkDark,
    surface = CleanSurfaceDark,
    onSurface = CleanInkDark,
    surfaceVariant = CleanVariantDark,
    onSurfaceVariant = CleanInkMutedDark,
    outline = CleanBorderDark,
    outlineVariant = CleanBorderDark.copy(alpha = 0.5f),
    error = ErrorCrimsonDark
)

val AlQuranShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AlQuranDigitalTheme(
    themeStyle: AppThemeStyle = AppThemeStyle.PREMIUM_ISLAMIC,
    appearanceMode: AppearanceMode = AppearanceMode.SYSTEM,
    arabicFont: ArabicFontOption = ArabicFontOption.AMIRI,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (appearanceMode) {
        AppearanceMode.DARK -> true
        AppearanceMode.LIGHT -> false
        AppearanceMode.SYSTEM -> systemDark
    }

    val colorScheme = when (themeStyle) {
        AppThemeStyle.PREMIUM_ISLAMIC -> if (useDark) PremiumIslamicDarkScheme else PremiumIslamicLightScheme
        AppThemeStyle.SIMPLE_CLEAN -> if (useDark) SimpleCleanDarkScheme else SimpleCleanLightScheme
    }

    val arabicFamily = when (arabicFont) {
        ArabicFontOption.AMIRI -> AmiriFontFamily
        ArabicFontOption.NOTO_NASKH -> NotoNaskhArabicFontFamily
    }

    val brandTokens = when (themeStyle) {
        AppThemeStyle.PREMIUM_ISLAMIC -> if (useDark) {
            BrandTokens(
                isPremiumIslamic = true,
                isDark = true,
                goldAccent = GoldPrimary,
                goldSoftContainer = GoldSoftTint,
                cardBorder = EmeraldBorderDark,
                heroTintStart = EmeraldDeep.copy(alpha = 0.92f),
                heroTintEnd = EmeraldDeep.copy(alpha = 0.25f),
                heroContent = IvoryText,
                statusSuccess = StatusInstalledDark,
                arabicFontFamily = arabicFamily
            )
        } else {
            BrandTokens(
                isPremiumIslamic = true,
                isDark = false,
                goldAccent = AntiqueGold,
                goldSoftContainer = AntiqueGoldContainer,
                cardBorder = ParchmentBorder,
                heroTintStart = RoyalEmerald.copy(alpha = 0.94f),
                heroTintEnd = EmeraldDeep.copy(alpha = 0.45f),
                heroContent = IvoryText,
                statusSuccess = StatusInstalled,
                arabicFontFamily = arabicFamily
            )
        }

        AppThemeStyle.SIMPLE_CLEAN -> if (useDark) {
            BrandTokens(
                isPremiumIslamic = false,
                isDark = true,
                goldAccent = CleanAccentDark,
                goldSoftContainer = CleanAccentContainerDark,
                cardBorder = CleanBorderDark,
                heroTintStart = CleanSurfaceDark.copy(alpha = 0.95f),
                heroTintEnd = CleanAccentContainerDark.copy(alpha = 0.55f),
                heroContent = CleanInkDark,
                statusSuccess = StatusInstalledDark,
                arabicFontFamily = arabicFamily
            )
        } else {
            BrandTokens(
                isPremiumIslamic = false,
                isDark = false,
                goldAccent = CleanAccentLight,
                goldSoftContainer = CleanAccentContainerLight,
                cardBorder = CleanBorderLight,
                heroTintStart = CleanSurfaceLight.copy(alpha = 0.92f),
                heroTintEnd = CleanAccentContainerLight.copy(alpha = 0.40f),
                heroContent = CleanInkLight,
                statusSuccess = StatusInstalled,
                arabicFontFamily = arabicFamily
            )
        }
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !useDark
                    isAppearanceLightNavigationBars = !useDark
                }
            }
        }
    }

    CompositionLocalProvider(LocalBrandTokens provides brandTokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AlQuranTypography,
            shapes = AlQuranShapes,
            content = content
        )
    }
}

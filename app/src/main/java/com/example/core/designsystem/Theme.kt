package com.example.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.domain.model.AppLanguage
import com.example.domain.model.ThemeMode

private val NoorLightColorScheme = lightColorScheme(
    primary = Color(0xFF2563A8),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E6F7),
    onPrimaryContainer = Color(0xFF10345D),
    secondary = SuccessJade,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD1FAE5),
    onSecondaryContainer = Color(0xFF064E3B),
    tertiary = GoldWarm,
    onTertiary = Color.White,
    background = LightBgTop,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = Color(0xFFE7EFF8),
    onSurfaceVariant = LightTextSecondary,
    surfaceDim = Color(0xFFDCE6F2),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF7FAFE),
    surfaceContainer = Color(0xFFEEF4FB),
    surfaceContainerHigh = Color(0xFFE5EEF8),
    surfaceContainerHighest = Color(0xFFDCE7F4),
    outline = Color(0xFFB6C8DC),
    outlineVariant = Color(0xFFD1DFEE),
    error = MakruhCrimson,
    onError = Color.White,
)

private val NoorDarkColorScheme = darkColorScheme(
    primary = SkyBlueAccent,
    onPrimary = Color(0xFF091A2E),
    primaryContainer = Color(0xFF233750),
    onPrimaryContainer = SkyBlueLight,
    secondary = TrackerEmerald,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF0B4631),
    onSecondaryContainer = Color(0xFF9BF2C8),
    tertiary = GoldLuminous,
    onTertiary = MidnightNavy,
    background = DarkBgTop,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkTileSurface,
    onSurfaceVariant = DarkTextSecondary,
    surfaceDim = Color(0xFF0B121C),
    surfaceBright = Color(0xFF283548),
    surfaceContainerLowest = Color(0xFF0C141F),
    surfaceContainerLow = Color(0xFF141E2B),
    surfaceContainer = Color(0xFF1B2636),
    surfaceContainerHigh = Color(0xFF232F40),
    surfaceContainerHighest = Color(0xFF2B394E),
    outline = Color(0xFF42546B),
    outlineVariant = Color(0xFF2C3A4E),
    error = MakruhSoftDark,
    onError = Color(0xFF2B0B0A),
)

private val NoorShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

val LocalNoorColors = staticCompositionLocalOf { DarkNoorColors }

object NoorThemeTokens {
    val colors: NoorExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalNoorColors.current
}

@Composable
fun NoorTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    language: AppLanguage = AppLanguage.BANGLA,
    forceDark: Boolean = false,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = forceDark || when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (useDark) NoorDarkColorScheme else NoorLightColorScheme
    val extendedColors = if (useDark) DarkNoorColors else LightNoorColors
    val typography = buildNoorTypography(language == AppLanguage.BANGLA)

    CompositionLocalProvider(LocalNoorColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = NoorShapes,
        ) {
            CompositionLocalProvider(LocalContentColor provides colorScheme.onBackground) {
                content()
            }
        }
    }
}

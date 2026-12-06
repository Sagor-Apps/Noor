package com.example.core.designsystem

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Deep Midnight Slate & Sky-Blue Palette with Emerald Tracker & Soft Gold Accents
val EmeraldDeep = Color(0xFF0A1622)
val EmeraldRich = Color(0xFF1A4B6E)
val EmeraldVibrant = Color(0xFF00B86B)
val EmeraldSoftTint = Color(0xFF5E9ED6)

val MidnightNavy = Color(0xFF0E1622)
val MidnightSlate = Color(0xFF141E2B)

val SkyBlueAccent = Color(0xFF5E9ED6)
val SkyBlueLight = Color(0xFFA7C7E7)
val SkyBlueMid = Color(0xFF5B8EC0)
val TrackerEmerald = Color(0xFF00B86B)
val TrackerEmeraldGlow = Color(0xFF00D67D)

val GoldLuminous = Color(0xFFE8C468)
val GoldWarm = Color(0xFFC89B3C)
val GoldSoftTint = Color(0xFFFFF3D1)

// Light Theme Surfaces
val LightBgTop = Color(0xFFF3F7FC)
val LightBgBottom = Color(0xFFE6EEF7)
val LightSurface = Color(0xFFFFFFFF)
val LightTextPrimary = Color(0xFF0F1D2E)
val LightTextSecondary = Color(0xFF54687F)

// Dark Theme Surfaces (matches sleek midnight-slate aesthetic)
val DarkBgTop = Color(0xFF0E1622)
val DarkBgBottom = Color(0xFF141E2B)
val DarkSurface = Color(0xFF1B2636)
val DarkTileSurface = Color(0xFF232F40)
val DarkTextPrimary = Color(0xFFF3F6FA)
val DarkTextSecondary = Color(0xFFAAB8CC)

// Semantic Colors
val MakruhCrimson = Color(0xFFD9534F)
val MakruhSoftDark = Color(0xFFEF7A76)
val SuccessJade = Color(0xFF059669)

@Immutable
data class NoorExtendedColors(
    val isDark: Boolean,
    val bgGradientTop: Color,
    val bgGradientBottom: Color,
    val glassFillTop: Color,
    val glassFillBottom: Color,
    val glassBorder: Color,
    val glassHighlightBorder: Color,
    val goldAccent: Color,
    val goldContainer: Color,
    val onGoldContainer: Color,
    val patternTint: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val dangerTint: Color,
    val successTint: Color,
    val accentBlue: Color,
    val iconLightTint: Color,
    val iconMidTint: Color,
    val tileContainer: Color,
    val dividerColor: Color,
    val trackerGreen: Color,
    val trackerDotGlow: Color,
    val trackerUncheckedBg: Color,
    val trackerUncheckedBorder: Color,
    val navBarContainer: Color,
    val navBarPill: Color,
)

val LightNoorColors = NoorExtendedColors(
    isDark = false,
    bgGradientTop = LightBgTop,
    bgGradientBottom = LightBgBottom,
    glassFillTop = Color(0xEBFFFFFF),
    glassFillBottom = Color(0xD9F4F8FD),
    glassBorder = Color(0x33286BB5),
    glassHighlightBorder = Color(0x80286BB5),
    goldAccent = Color(0xFF2563A8),
    goldContainer = Color(0x1F2563A8),
    onGoldContainer = Color(0xFF164273),
    patternTint = Color(0x0A1A4B6E),
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    dangerTint = MakruhCrimson,
    successTint = SuccessJade,
    accentBlue = Color(0xFF2563A8),
    iconLightTint = Color(0xFF5A97D1),
    iconMidTint = Color(0xFF225B99),
    tileContainer = Color(0xFFE7EFF8),
    dividerColor = Color(0xFFD1DFEE),
    trackerGreen = SuccessJade,
    trackerDotGlow = Color(0xFF10B981),
    trackerUncheckedBg = Color(0xFFE9F0F8),
    trackerUncheckedBorder = Color(0xFFB6C8DC),
    navBarContainer = Color(0xFFFDFEFF),
    navBarPill = Color(0xFFE3EDF8),
)

val DarkNoorColors = NoorExtendedColors(
    isDark = true,
    bgGradientTop = DarkBgTop,
    bgGradientBottom = DarkBgBottom,
    glassFillTop = Color(0xE61C2738),
    glassFillBottom = Color(0xD916202F),
    glassBorder = Color(0x52314258),
    glassHighlightBorder = Color(0x735E9ED6),
    goldAccent = SkyBlueAccent,
    goldContainer = Color(0x265E9ED6),
    onGoldContainer = SkyBlueLight,
    patternTint = Color(0x088CB8E2),
    textPrimary = DarkTextPrimary,
    textSecondary = DarkTextSecondary,
    dangerTint = MakruhSoftDark,
    successTint = TrackerEmeraldGlow,
    accentBlue = SkyBlueAccent,
    iconLightTint = SkyBlueLight,
    iconMidTint = SkyBlueMid,
    tileContainer = DarkTileSurface,
    dividerColor = Color(0xFF2A3648),
    trackerGreen = TrackerEmerald,
    trackerDotGlow = TrackerEmeraldGlow,
    trackerUncheckedBg = Color(0xFF1E2A3A),
    trackerUncheckedBorder = Color(0xFF394A60),
    navBarContainer = Color(0xFF161F2D),
    navBarPill = Color(0xFF253244),
)

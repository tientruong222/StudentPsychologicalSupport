package com.example.studentpsychologicalsupport.ui.theme

import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Core Brand & 5-Layer Mint Palette (aligned 1:1 with Web portal globals.css)
val TealPrimary = Color(0xFF006766)
val TealPrimaryHover = Color(0xFF004D4C)
val TealLight = Color(0xFFD9F0E8)
val SurfaceLow = Color(0xFFEAF6F2)
val SurfaceContainer = Color(0xFFD9F0E8)
val SurfaceHigh = Color(0xFFCCE8DE)

// Emergency / SOS Red (reserved strictly for SOS, overdue, destructive actions)
val SosRed = Color(0xFFB51822)
val SosRedSoft = Color(0xFFFEE2E2)
val SosRedInk = Color(0xFF930013)
val Terracotta = SosRed
val TerracottaLight = SosRedSoft

// Secondary (Ocean Mint — clearly distinct from Primary Deep Teal)
val SecondaryOcean = Color(0xFF0E7490)
val SecondaryOceanSoft = Color(0xFFE0F2FE)
val SecondaryOceanInk = Color(0xFF0C4A6E)
val SecondaryOceanBorder = Color(0xFFBAE6FD)

// Neutral & Background Colors
val AppBackground = Color(0xFFF0FCF8)
val SurfaceWhite = Color(0xFFFFFFFF)
val SurfaceVariantBg = SurfaceLow
val CardBorder = Color(0xFFD5E7E0)
val CardBorderMuted = Color(0xFFB8D3C9)
val TextPrimary = Color(0xFF121C2C)
val TextMuted = Color(0xFF4A5568)

// Accent & Status Colors (Non-standard M3)
val LinkBlue = SecondaryOcean
val StatusConfirmedBg = Color(0xFFD9F0E8)
val StatusConfirmedText = Color(0xFF004D4C)
val StatusPendingBg = Color(0xFFFEF3C7)
val StatusPendingText = Color(0xFF92400E)
val StatusCompletedBg = SurfaceLow
val StatusCompletedText = TextMuted
val WarningAmber = Color(0xFFB45309)
val WarningAmberSoft = Color(0xFFFFFBEB)
val WarningAmberBorder = Color(0xFFFDE68A)
val SuccessGreen = Color(0xFF065F46)
val SuccessGreenBg = Color(0xFFECFDF5)
val SuccessGreenBorder = Color(0xFF6EE7B7)
val StarGold = Color(0xFFF59E0B)
val CalloutBg = SecondaryOceanSoft
val CalloutText = SecondaryOceanInk
val CalloutBorder = SecondaryOceanBorder

// Material 3 Light ColorScheme
val LightColorScheme = lightColorScheme(
    primary = TealPrimary,
    onPrimary = Color.White,
    primaryContainer = TealLight,
    onPrimaryContainer = TealPrimaryHover,
    secondary = SecondaryOcean,
    onSecondary = Color.White,
    secondaryContainer = SecondaryOceanSoft,
    onSecondaryContainer = SecondaryOceanInk,
    tertiary = SosRed,
    onTertiary = Color.White,
    tertiaryContainer = SosRedSoft,
    onTertiaryContainer = SosRedInk,
    error = SosRed,
    onError = Color.White,
    errorContainer = SosRedSoft,
    onErrorContainer = SosRedInk,
    background = AppBackground,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariantBg,
    onSurfaceVariant = TextMuted,
    surfaceContainerLow = SurfaceLow,
    surfaceContainer = SurfaceContainer,
    surfaceContainerHigh = SurfaceHigh,
    outline = CardBorder,
    outlineVariant = CardBorderMuted
)

// Non-standard application colors accessible through theme
@Immutable
data class AppColors(
    val surfaceLow: Color = SurfaceLow,
    val surfaceContainer: Color = SurfaceContainer,
    val surfaceHigh: Color = SurfaceHigh,
    val secondaryOcean: Color = SecondaryOcean,
    val secondaryOceanSoft: Color = SecondaryOceanSoft,
    val secondaryOceanInk: Color = SecondaryOceanInk,
    val sosRed: Color = SosRed,
    val sosRedSoft: Color = SosRedSoft,
    val sosRedInk: Color = SosRedInk,
    val warningAmber: Color = WarningAmber,
    val warningAmberSoft: Color = WarningAmberSoft,
    val warningAmberBorder: Color = WarningAmberBorder,
    val successGreen: Color = SuccessGreen,
    val successGreenBg: Color = SuccessGreenBg,
    val successGreenBorder: Color = SuccessGreenBorder,
    val starGold: Color = StarGold,
    val textPrimary: Color = TextPrimary,
    val textMuted: Color = TextMuted,
    val cardBorder: Color = CardBorder,
    val cardBorderMuted: Color = CardBorderMuted,
    val statusConfirmedBg: Color = StatusConfirmedBg,
    val statusConfirmedText: Color = StatusConfirmedText,
    val statusPendingBg: Color = StatusPendingBg,
    val statusPendingText: Color = StatusPendingText,
    val statusCompletedBg: Color = StatusCompletedBg,
    val statusCompletedText: Color = StatusCompletedText,
    val calloutBg: Color = CalloutBg,
    val calloutText: Color = CalloutText,
    val calloutBorder: Color = CalloutBorder,
    val terracottaLight: Color = TerracottaLight,
    val link: Color = LinkBlue,
    val primaryHover: Color = TealPrimaryHover
)

val LocalAppColors = staticCompositionLocalOf { AppColors() }

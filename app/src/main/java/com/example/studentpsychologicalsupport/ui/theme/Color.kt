package com.example.studentpsychologicalsupport.ui.theme

import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Core Brand Colors (Single Hex Values)
val TealPrimary = Color(0xFF1E564F)
val TealPrimaryHover = Color(0xFF16403A)
val TealLight = Color(0xFFE6F0EE)
val Terracotta = Color(0xFFBA3814)
val TerracottaLight = Color(0xFFF9ECE7)

// Neutral & Background Colors
val AppBackground = Color(0xFFF8FAF9)
val SurfaceWhite = Color(0xFFFFFFFF)
val SurfaceVariantBg = Color(0xFFF4F6F5)
val CardBorder = Color(0xFFE4EAE7)
val CardBorderMuted = Color(0xFF82918E)
val TextPrimary = Color(0xFF111918)
val TextMuted = Color(0xFF556360)

// Accent & Status Colors (Non-standard M3)
val LinkBlue = Color(0xFF1C5CB8)
val StatusConfirmedBg = Color(0xFFDCF0EA)
val StatusConfirmedText = Color(0xFF1B4B42)
val StatusPendingBg = Color(0xFFFEF3C7)
val StatusPendingText = Color(0xFF92400E)
val StatusCompletedBg = Color(0xFFF3F4F6)
val StatusCompletedText = Color(0xFF4B5563)
val CalloutBg = Color(0xFFE9EFF8)
val CalloutText = Color(0xFF294364)
val CalloutBorder = Color(0xFFDAE4F2)

// Material 3 Light ColorScheme
val LightColorScheme = lightColorScheme(
    primary = TealPrimary,
    onPrimary = Color.White,
    primaryContainer = TealLight,
    onPrimaryContainer = TealPrimary,
    secondary = TealPrimaryHover,
    onSecondary = Color.White,
    secondaryContainer = TealLight,
    onSecondaryContainer = TealPrimary,
    tertiary = Terracotta,
    onTertiary = Color.White,
    tertiaryContainer = TerracottaLight,
    onTertiaryContainer = Terracotta,
    error = Terracotta,
    onError = Color.White,
    errorContainer = TerracottaLight,
    onErrorContainer = Terracotta,
    background = AppBackground,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariantBg,
    onSurfaceVariant = TextMuted,
    outline = CardBorder,
    outlineVariant = CardBorderMuted
)

// Non-standard application colors accessible through theme
@Immutable
data class AppColors(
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
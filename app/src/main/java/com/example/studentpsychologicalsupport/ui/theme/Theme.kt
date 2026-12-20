package com.example.studentpsychologicalsupport.ui.theme

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RippleConfiguration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

// Convenient accessors for custom theme tokens
object AppTheme {
    val colors: AppColors
        @Composable
        @ReadOnlyComposable
        get() = LocalAppColors.current

    val spacing: Spacing
        @Composable
        @ReadOnlyComposable
        get() = LocalSpacing.current
}

// Extension properties on MaterialTheme for idiomatic Compose access
val MaterialTheme.appColors: AppColors
    @Composable
    @ReadOnlyComposable
    get() = LocalAppColors.current

val MaterialTheme.spacing: Spacing
    @Composable
    @ReadOnlyComposable
    get() = LocalSpacing.current

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentPsychologicalSupportTheme(
    content: @Composable () -> Unit
) {
    val appColors = AppColors()
    val appSpacing = Spacing()
    val mintRippleConfig = RippleConfiguration(color = TealPrimary)

    CompositionLocalProvider(
        LocalAppColors provides appColors,
        LocalSpacing provides appSpacing,
        LocalRippleConfiguration provides mintRippleConfig
    ) {
        MaterialTheme(
            colorScheme = LightColorScheme,
            typography = Typography,
            shapes = Shapes,
            content = content
        )
    }
}

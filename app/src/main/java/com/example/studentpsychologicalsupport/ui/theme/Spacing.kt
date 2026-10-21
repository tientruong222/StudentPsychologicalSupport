package com.example.studentpsychologicalsupport.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class Spacing(
    val extraSmall: Dp = 4.dp,
    val small: Dp = 8.dp,
    val medium: Dp = 12.dp,
    val large: Dp = 16.dp,
    val extraLarge: Dp = 20.dp,
    val screenPadding: Dp = 16.dp,
    val screenPaddingHorizontal: Dp = 20.dp,
    val cardPadding: Dp = 16.dp,
    val cardGap: Dp = 12.dp,
    val buttonHeight: Dp = 48.dp,
    val buttonSmallHeight: Dp = 40.dp,
    val inputHeight: Dp = 46.dp,
    val bottomNavHeight: Dp = 64.dp
)

val LocalSpacing = staticCompositionLocalOf { Spacing() }

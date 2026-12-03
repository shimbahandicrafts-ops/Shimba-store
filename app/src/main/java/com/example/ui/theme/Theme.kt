package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ShimbaLightColorScheme = lightColorScheme(
    primary = ShimbaNavy,
    onPrimary = ShimbaWhite,
    primaryContainer = ShimbaNavyElevated,
    onPrimaryContainer = ShimbaGoldLight,
    secondary = ShimbaGold,
    onSecondary = ShimbaNavy,
    secondaryContainer = ShimbaGoldLight,
    onSecondaryContainer = ShimbaNavy,
    tertiary = ShimbaGoldDark,
    onTertiary = ShimbaWhite,
    background = ShimbaCream,
    onBackground = ShimbaInk,
    surface = ShimbaIvory,
    onSurface = ShimbaInk,
    surfaceVariant = ShimbaCream,
    onSurfaceVariant = ShimbaSlate,
    surfaceContainerLowest = ShimbaWhite,
    surfaceContainerLow = ShimbaIvory,
    surfaceContainer = ShimbaCream,
    surfaceContainerHigh = ShimbaOutlineSubtle,
    outline = ShimbaOutline,
    outlineVariant = ShimbaOutlineSubtle,
    error = ShimbaCrimson,
    onError = ShimbaWhite,
    errorContainer = ShimbaCrimsonBg,
    onErrorContainer = ShimbaCrimson
)

private val ShimbaDarkColorScheme = darkColorScheme(
    primary = ShimbaGold,
    onPrimary = ShimbaNavy,
    primaryContainer = ShimbaNavyElevated,
    onPrimaryContainer = ShimbaGoldLight,
    secondary = ShimbaGoldLight,
    onSecondary = ShimbaNavy,
    background = ShimbaNavy,
    onBackground = ShimbaCream,
    surface = ShimbaNavyElevated,
    onSurface = ShimbaCream,
    surfaceVariant = ShimbaNavySoft,
    onSurfaceVariant = ShimbaGoldLight,
    outline = ShimbaGoldDark,
    error = ShimbaCrimson,
    onError = ShimbaWhite
)

val ShimbaShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ShimbaTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ShimbaDarkColorScheme else ShimbaLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = ShimbaTypography,
        shapes = ShimbaShapes,
        content = content
    )
}

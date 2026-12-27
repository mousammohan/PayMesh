package com.mousammohan.paymesh.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PayMeshDarkColorScheme = darkColorScheme(
    primary = AmberPeach,
    onPrimary = BentoInk,
    primaryContainer = BronzeBadgeBg,
    onPrimaryContainer = AmberPeach,
    secondary = AmberPeachBright,
    onSecondary = BentoInk,
    secondaryContainer = BronzeBadgeBg,
    onSecondaryContainer = AmberPeachBright,
    tertiary = BentoMint,
    onTertiary = BentoInk,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = ObsidianBg,
    onSurface = TextPrimary,
    surfaceVariant = CardSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    // Override all Material 3 surface containers so dialogs/sheets never fall back to purple-gray.
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianBgElevated,
    surfaceContainer = CardSurface,
    surfaceContainerHigh = CardSurface,
    surfaceContainerHighest = CardSurfaceElevated,
    outline = HairlineBorderStrong,
    outlineVariant = HairlineBorder,
    error = BentoCoral,
    onError = BentoInk,
    errorContainer = ErrorBg,
    onErrorContainer = BentoCoral
)

val PayMeshShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PayMeshTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PayMeshDarkColorScheme,
        typography = PayMeshTypography,
        shapes = PayMeshShapes,
        content = content
    )
}

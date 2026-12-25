package com.mousammohan.paymesh.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PayMeshDarkColorScheme = darkColorScheme(
    primary = AmberPeach,
    onPrimary = TextOnAmber,
    primaryContainer = BronzeBadgeBg,
    onPrimaryContainer = AmberPeach,
    secondary = AmberPeachBright,
    onSecondary = TextOnAmber,
    secondaryContainer = BronzeBadgeBg,
    onSecondaryContainer = AmberPeachBright,
    tertiary = MintReady,
    onTertiary = TextOnAmber,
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
    error = ErrorCoral,
    onError = TextOnAmber,
    errorContainer = ErrorBg,
    onErrorContainer = ErrorCoral
)

val PayMeshShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(18.dp)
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

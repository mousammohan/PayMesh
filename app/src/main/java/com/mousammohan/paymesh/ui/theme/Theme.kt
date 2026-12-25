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
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = ObsidianBg,
    onSurface = TextPrimary,
    surfaceVariant = CardSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = HairlineBorderStrong,
    outlineVariant = HairlineBorder,
    error = ErrorCoral,
    onError = TextOnAmber,
    errorContainer = ErrorBg,
    onErrorContainer = ErrorCoral
)

val PayMeshShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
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

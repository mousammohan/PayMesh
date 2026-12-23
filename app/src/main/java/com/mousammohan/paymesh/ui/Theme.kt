package com.mousammohan.paymesh.ui

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mousammohan.paymesh.data.Accent
import com.mousammohan.paymesh.data.AppSettings
import com.mousammohan.paymesh.data.ThemeMode
import com.mousammohan.paymesh.domain.PaymentStatus

val Amber = Color(0xFFF7944A)
val Peach = Color(0xFFFAB888)
val Ink = Color(0xFF050403)
val Tile = Color(0xFF181310)
val Edge = Color(0xFF2E221A)
val Paper = Color(0xFFFCDCC3)
val Quiet = Color(0xFFC9B3A1)
val LocalMotion = androidx.compose.runtime.compositionLocalOf { true }

@Composable
fun PayMeshTheme(settings: AppSettings, content: @Composable () -> Unit) {
    val dark = true // Stitch Obsidian Amber is dark-only 1:1
    val primary = when (settings.accent) {
        Accent.MONO -> Paper
        Accent.AMBER -> Peach
        Accent.BLUE -> Color(0xFFF7944A)
        Accent.VIOLET -> Color(0xFFFAB888)
        else -> Amber
    }
    val context = LocalContext.current
    val scheme = when {
        false && settings.dynamicColour && Build.VERSION.SDK_INT >= 31 ->
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        dark -> darkColorScheme(
            primary = primary, onPrimary = Ink, primaryContainer = Color(0xFF241C16), onPrimaryContainer = Peach,
            secondary = Peach, onSecondary = Ink, secondaryContainer = Color(0xFF241C16), onSecondaryContainer = Peach,
            background = Ink, onBackground = Paper, surface = Tile, onSurface = Paper,
            surfaceContainer = Tile, surfaceContainerHigh = Color(0xFF241C16),
            surfaceVariant = Color(0xFF241C16), onSurfaceVariant = Quiet,
            outline = Color(0xFF4A3629), outlineVariant = Edge, error = Color(0xFFE56B62))
        else -> lightColorScheme(primary = Color(0xFF90451C), secondary = Color(0xFF80502F),
            secondaryContainer = Peach, onSecondaryContainer = Ink, surface = Paper, onSurface = Ink,
            background = Paper, onBackground = Ink, onSurfaceVariant = Edge)
    }
    val motion = !settings.reduceMotion && android.animation.ValueAnimator.areAnimatorsEnabled()
    MaterialTheme(
        colorScheme = scheme,
        typography = Typography(
            displaySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium,
                fontSize = 34.sp, lineHeight = 38.sp, letterSpacing = (-0.6).sp,
                fontFeatureSettings = "tnum"),
            headlineMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold,
                fontSize = 26.sp, lineHeight = 32.sp, letterSpacing = (-0.4).sp),
            titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp, lineHeight = 24.sp, letterSpacing = (-0.15).sp),
            titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp, lineHeight = 22.sp, letterSpacing = (-0.1).sp),
            bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 15.sp, lineHeight = 20.sp),
            bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 15.sp, lineHeight = 20.sp),
            bodySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 13.sp, lineHeight = 18.sp),
            labelLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp, lineHeight = 20.sp),
            labelMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium,
                fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.3.sp),
        ),
        shapes = Shapes(
            extraSmall = RoundedCornerShape(12.dp),
            small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(20.dp),
            large = RoundedCornerShape(24.dp),
            extraLarge = RoundedCornerShape(28.dp),
        ),
        content = {
            androidx.compose.runtime.CompositionLocalProvider(
                LocalMotion provides motion,
                androidx.compose.material3.LocalContentColor provides scheme.onBackground,
                content = content,
            )
        },
    )
}

@Composable
fun statusColour(status: PaymentStatus): Color = when (status) {
    PaymentStatus.CONFIRMED -> Color(0xFF55B889)
    PaymentStatus.FAILED, PaymentStatus.CANCELLED -> MaterialTheme.colorScheme.error
    PaymentStatus.NEEDS_REVIEW, PaymentStatus.UNVERIFIED -> Color(0xFFF7944A)
    else -> MaterialTheme.colorScheme.primary
}

fun statusLabel(status: PaymentStatus): String = when (status) {
    PaymentStatus.DRAFT -> "Draft"
    PaymentStatus.QUEUED -> "Queued"
    PaymentStatus.INITIATING -> "Starting"
    PaymentStatus.IN_PROGRESS -> "In progress"
    PaymentStatus.WAITING_CONFIRMATION -> "Waiting for bank SMS"
    PaymentStatus.CONFIRMED -> "Bank SMS matched"
    PaymentStatus.MESSAGE_MATCHED -> "Message matched · verify with bank"
    PaymentStatus.FAILED -> "Failed"
    PaymentStatus.CANCELLED -> "Cancelled"
    PaymentStatus.NEEDS_REVIEW -> "Needs review"
    PaymentStatus.UNVERIFIED -> "Unverified"
}

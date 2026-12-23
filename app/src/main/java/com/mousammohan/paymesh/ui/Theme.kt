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

val Amber = Color(0xFFE58A50)
val Peach = Color(0xFFF5B88C)
val Ink = Color(0xFF090A08)
val Tile = Color(0xFF171613)
val Edge = Color(0xFF342F29)
val Paper = Color(0xFFF7F4EF)
val Quiet = Color(0xFFAAA39A)
val LocalMotion = androidx.compose.runtime.compositionLocalOf { true }

@Composable
fun PayMeshTheme(settings: AppSettings, content: @Composable () -> Unit) {
    val dark = settings.themeMode == ThemeMode.DARK ||
        (settings.themeMode == ThemeMode.SYSTEM && isSystemInDarkTheme())
    val primary = when (settings.accent) {
        Accent.MONO -> Paper
        Accent.AMBER -> Peach
        Accent.BLUE -> Color(0xFFEAA878)
        Accent.VIOLET -> Color(0xFFDCA57B)
        else -> Amber
    }
    val context = LocalContext.current
    val scheme = when {
        settings.dynamicColour && Build.VERSION.SDK_INT >= 31 ->
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        dark -> darkColorScheme(
            primary = primary, onPrimary = Ink, primaryContainer = Color(0xFF422916), onPrimaryContainer = Peach,
            secondary = Peach, onSecondary = Ink, secondaryContainer = Color(0xFF493021), onSecondaryContainer = Peach,
            background = Ink, onBackground = Paper, surface = Tile, onSurface = Paper,
            surfaceContainer = Tile, surfaceContainerHigh = Color(0xFF24211D),
            surfaceVariant = Color(0xFF24211D), onSurfaceVariant = Quiet,
            outline = Color(0xFF857E74), outlineVariant = Edge, error = Color(0xFFE56B62))
        else -> lightColorScheme(primary = Color(0xFF90451C), secondary = Color(0xFF80502F),
            secondaryContainer = Peach, onSecondaryContainer = Ink, surface = Paper, onSurface = Ink,
            background = Paper, onBackground = Ink, onSurfaceVariant = Edge)
    }
    val motion = !settings.reduceMotion && android.animation.ValueAnimator.areAnimatorsEnabled()
    MaterialTheme(
        colorScheme = scheme,
        typography = Typography(
            displaySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium,
                fontSize = 44.sp, lineHeight = 48.sp, letterSpacing = (-1.2).sp,
                fontFeatureSettings = "tnum"),
            headlineMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold,
                fontSize = 30.sp, lineHeight = 36.sp, letterSpacing = (-0.7).sp),
            titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp, lineHeight = 26.sp, letterSpacing = (-0.3).sp),
            titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp, lineHeight = 22.sp, letterSpacing = (-0.1).sp),
            bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 16.sp, lineHeight = 24.sp),
            bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 15.sp, lineHeight = 22.sp),
            bodySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 13.sp, lineHeight = 19.sp),
            labelLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp, lineHeight = 20.sp),
            labelMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium,
                fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.3.sp),
        ),
        shapes = Shapes(
            extraSmall = RoundedCornerShape(8.dp),
            small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(26.dp),
            large = RoundedCornerShape(32.dp),
            extraLarge = RoundedCornerShape(36.dp),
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
    PaymentStatus.NEEDS_REVIEW, PaymentStatus.UNVERIFIED -> Color(0xFFE58A50)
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

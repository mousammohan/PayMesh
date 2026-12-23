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

// Ink / ivory / champagne. One restrained accent, never a cartoon fill.
object PayMeshInk {
    val ink = Color(0xFF0B0F14)
    val inkSoft = Color(0xFF141B23)
    val ivory = Color(0xFFF4F1EA)
    val champagne = Color(0xFFC8A96A)
    val champagneDark = Color(0xFF8A6D3B)
    val mutedOnInk = Color(0xFF9AA7B4)
    val hairlineOnInk = Color(0xFF26313D)
}

private fun accentColour(accent: Accent, dark: Boolean): Color = when (accent) {
    Accent.TEAL -> if (dark) Color(0xFF8FD8C7) else Color(0xFF0E5A4C)
    Accent.BLUE -> if (dark) Color(0xFFA9C3E8) else Color(0xFF24466E)
    Accent.VIOLET -> if (dark) Color(0xFFC9BCE0) else Color(0xFF4B3A63)
    Accent.AMBER -> if (dark) Color(0xFFD9BC85) else Color(0xFF7A5A24)
    Accent.MONO -> if (dark) Color(0xFFF4F1EA) else Color(0xFF0B0F14)
}

@Composable
fun PayMeshTheme(settings: AppSettings, content: @Composable () -> Unit) {
    val dark = when (settings.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val context = LocalContext.current
    val scheme = if (settings.dynamicColour && Build.VERSION.SDK_INT >= 31) {
        if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else if (dark) {
        darkColorScheme(
            primary = accentColour(settings.accent, true),
            onPrimary = Color(0xFF0B0F14),
            primaryContainer = Color(0xFF1B2631), onPrimaryContainer = Color(0xFFF4F1EA),
            secondary = PayMeshInk.champagne, onSecondary = Color(0xFF0B0F14),
            secondaryContainer = Color(0xFF2A2417), onSecondaryContainer = Color(0xFFE8D9B8),
            tertiaryContainer = Color(0xFF33270F), onTertiaryContainer = Color(0xFFF0DDB2),
            background = Color(0xFF070A0E), onBackground = Color(0xFFF2F0E9),
            surface = Color(0xFF0E141B), onSurface = Color(0xFFF2F0E9),
            surfaceVariant = Color(0xFF161F28), onSurfaceVariant = Color(0xFFA7B3BF),
            surfaceContainerLowest = Color(0xFF070A0E), surfaceContainerLow = Color(0xFF0E141B),
            surfaceContainer = Color(0xFF131C25), surfaceContainerHigh = Color(0xFF1A2530),
            surfaceContainerHighest = Color(0xFF212E3A),
            outline = Color(0xFF5B6B78), outlineVariant = Color(0xFF24303C),
            error = Color(0xFFF2B8B5),
        )
    } else {
        lightColorScheme(
            primary = accentColour(settings.accent, false),
            onPrimary = Color(0xFFF8F6F0),
            primaryContainer = Color(0xFFE7E2D6), onPrimaryContainer = Color(0xFF141B23),
            secondary = PayMeshInk.champagneDark, onSecondary = Color.White,
            secondaryContainer = Color(0xFFF0E6D2), onSecondaryContainer = Color(0xFF4A3A1C),
            tertiaryContainer = Color(0xFFF5EAD2), onTertiaryContainer = Color(0xFF4A3510),
            background = Color(0xFFF7F7F5), onBackground = Color(0xFF0E141B),
            surface = Color.White, onSurface = Color(0xFF0E141B),
            surfaceVariant = Color(0xFFEEF0F2), onSurfaceVariant = Color(0xFF5A6672),
            surfaceContainerLowest = Color.White, surfaceContainerLow = Color(0xFFFBFBF9),
            surfaceContainer = Color(0xFFF3F4F2), surfaceContainerHigh = Color(0xFFEBEDEA),
            surfaceContainerHighest = Color(0xFFE3E6E2),
            outline = Color(0xFF8A949E), outlineVariant = Color(0xFFE2E5E8),
            error = Color(0xFFB3261E),
        )
    }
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
            medium = RoundedCornerShape(16.dp),
            large = RoundedCornerShape(24.dp),
            extraLarge = RoundedCornerShape(32.dp),
        ),
        content = content,
    )
}

@Composable
fun statusColour(status: PaymentStatus): Color = when (status) {
    PaymentStatus.CONFIRMED -> Color(0xFF1E7A4F)
    PaymentStatus.FAILED, PaymentStatus.CANCELLED -> MaterialTheme.colorScheme.error
    PaymentStatus.NEEDS_REVIEW, PaymentStatus.UNVERIFIED -> Color(0xFF9A5B00)
    else -> MaterialTheme.colorScheme.primary
}

fun statusLabel(status: PaymentStatus): String = when (status) {
    PaymentStatus.DRAFT -> "Draft"
    PaymentStatus.QUEUED -> "Queued"
    PaymentStatus.INITIATING -> "Starting"
    PaymentStatus.IN_PROGRESS -> "In progress"
    PaymentStatus.WAITING_CONFIRMATION -> "Waiting for bank SMS"
    PaymentStatus.CONFIRMED -> "Bank confirmed"
    PaymentStatus.FAILED -> "Failed"
    PaymentStatus.CANCELLED -> "Cancelled"
    PaymentStatus.NEEDS_REVIEW -> "Needs review"
    PaymentStatus.UNVERIFIED -> "Unverified"
}

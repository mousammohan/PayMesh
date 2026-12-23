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

private fun accentColour(accent: Accent, dark: Boolean): Color = when (accent) {
    Accent.TEAL -> if (dark) Color(0xFF4FD1C5) else Color(0xFF0B6E63)
    Accent.BLUE -> if (dark) Color(0xFF8AB4F8) else Color(0xFF1A56C4)
    Accent.VIOLET -> if (dark) Color(0xFFC4A7F5) else Color(0xFF5B3FA8)
    Accent.AMBER -> if (dark) Color(0xFFFFC46B) else Color(0xFF9A5B00)
    Accent.MONO -> if (dark) Color(0xFFE8E8E8) else Color(0xFF222222)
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
            onPrimary = Color(0xFF06231E),
            primaryContainer = Color(0xFF17453C), onPrimaryContainer = Color(0xFFC6F16D),
            tertiaryContainer = Color(0xFF4A3510), onTertiaryContainer = Color(0xFFFFDFA8),
            background = Color(0xFF0A100E), onBackground = Color(0xFFE6EFEA),
            surface = Color(0xFF121B18), onSurface = Color(0xFFE6EFEA),
            surfaceVariant = Color(0xFF1C2925), onSurfaceVariant = Color(0xFFB9CFC6),
            outline = Color(0xFF5E756C), outlineVariant = Color(0xFF2A3A35),
            error = Color(0xFFFFB4A8),
        )
    } else {
        lightColorScheme(
            primary = accentColour(settings.accent, false),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFD9EDE4), onPrimaryContainer = Color(0xFF0C2B26),
            tertiaryContainer = Color(0xFFFFEBC2), onTertiaryContainer = Color(0xFF4A3510),
            background = Color(0xFFF2F5F1), onBackground = Color(0xFF14201C),
            surface = Color.White, onSurface = Color(0xFF14201C),
            surfaceVariant = Color(0xFFE4ECE6), onSurfaceVariant = Color(0xFF44564F),
            outline = Color(0xFF71857C), outlineVariant = Color(0xFFD2DDD6),
            error = Color(0xFFB3261E),
        )
    }
    MaterialTheme(
        colorScheme = scheme,
        typography = Typography(
            displaySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold,
                fontSize = 36.sp, lineHeight = 40.sp, letterSpacing = (-0.5).sp),
            headlineMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold,
                fontSize = 28.sp, lineHeight = 34.sp, letterSpacing = (-0.3).sp),
            headlineSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold,
                fontSize = 24.sp, lineHeight = 30.sp),
            titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold,
                fontSize = 21.sp, lineHeight = 27.sp),
            titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp, lineHeight = 22.sp),
            bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 16.sp, lineHeight = 24.sp),
            bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 15.sp, lineHeight = 22.sp),
            bodySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 13.sp, lineHeight = 19.sp),
            labelLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp, lineHeight = 20.sp),
        ),
        shapes = Shapes(
            extraSmall = RoundedCornerShape(8.dp),
            small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(18.dp),
            large = RoundedCornerShape(24.dp),
            extraLarge = RoundedCornerShape(28.dp),
        ),
        content = content,
    )
}

@Composable
fun statusColour(status: PaymentStatus): Color = when (status) {
    PaymentStatus.CONFIRMED -> Color(0xFF1B7A43)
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

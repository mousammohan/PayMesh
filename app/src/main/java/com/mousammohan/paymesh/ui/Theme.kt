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
            background = Color(0xFF0E1514), surface = Color(0xFF16201E),
            surfaceVariant = Color(0xFF1E2B28),
        )
    } else {
        lightColorScheme(
            primary = accentColour(settings.accent, false),
            background = Color(0xFFF6F8F7), surface = Color.White,
            surfaceVariant = Color(0xFFE7EFEC),
        )
    }
    MaterialTheme(
        colorScheme = scheme,
        typography = Typography(
            headlineMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 28.sp),
            titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 21.sp),
            titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
        ),
        shapes = Shapes(
            small = RoundedCornerShape(10.dp),
            medium = RoundedCornerShape(16.dp),
            large = RoundedCornerShape(22.dp),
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

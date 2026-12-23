package com.mousammohan.paymesh.data

enum class ThemeMode { SYSTEM, LIGHT, DARK }
enum class Accent { TEAL, BLUE, VIOLET, AMBER, MONO }

data class AppSettings(
    val onboardingDone: Boolean = false,
    val disclaimerAccepted: Boolean = false,
    val bankName: String = "",
    val primarySimSlot: Int = -1,
    val secondarySimSlot: Int = -1,
    val dualSimEnabled: Boolean = false,
    val ussdTested: Boolean = false,
    val ivrTested: Boolean = false,
    val setupSkipped: Boolean = false,
    val ivrNumber: String = "08045163666",
    val ussdCode: String = "*99#",
    val smsGatewayNumber: String = "",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accent: Accent = Accent.TEAL,
    val dynamicColour: Boolean = false,
    val overlayGuideEnabled: Boolean = true,
    val lowerCallVolume: Boolean = false,
    val vibrateOnResult: Boolean = true,
    val installCountOptIn: Boolean = false,
    val launchCount: Int = 0,
)

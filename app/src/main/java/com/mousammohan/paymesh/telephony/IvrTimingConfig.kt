package com.mousammohan.paymesh.telephony

/**
 * User-selectable IVR delay presets so users can adapt auto-DTMF timing
 * to fast or slow bank voice greetings right on the phone without rebuilding.
 */
enum class IvrSpeedPreset(
    val label: String,
    val greetingWaitMs: Long,
    val afterMenuWaitMs: Long,
    val afterMobileWaitMs: Long
) {
    FAST("Fast · 2s", 2000L, 2000L, 2200L),
    STANDARD("Standard · 3.2s", 3200L, 3000L, 3200L),
    SLOW("Slow · 5s", 5000L, 4200L, 4500L),
    EXTRA_SLOW("Extra · 7s", 7000L, 5500L, 5500L)
}

/**
 * Single centralized timing table for 123PAY IVR auto-DTMF.
 */
object IvrTimingConfig {
    const val INITIAL_GREETING_WAIT_MS = 3200L
    const val AFTER_MENU_WAIT_MS = 3000L
    const val AFTER_MOBILE_WAIT_MS = 3200L
    const val INTER_DIGIT_GAP_MS = 140L
    const val CALLBACK_WINDOW_MS = 90_000L
    const val CALLBACK_SHORT_LEG_MS = 30_000L
}

/**
 * Pure helper to match OEM-reformatted tel handles (e.g. +91 / leading 0 / dashes)
 * against the intended 123PAY destination.
 */
object CallHandleMatcher {
    fun digitsOnly(raw: String?): String = raw.orEmpty().filter(Char::isDigit)

    fun matchesDestination(handle: String?, expectedDestination: String): Boolean {
        if (handle.isNullOrBlank()) return true
        val actual = digitsOnly(handle)
        val expected = digitsOnly(expectedDestination)
        if (actual.isEmpty() || expected.isEmpty()) return false
        return actual == expected ||
            actual.endsWith(expected) ||
            expected.endsWith(actual) ||
            (actual.length >= 10 && expected.length >= 10 && actual.takeLast(10) == expected.takeLast(10))
    }
}

package com.mousammohan.paymesh.telephony

/**
 * Single centralized timing table for 123PAY IVR auto-DTMF.
 * Replace these defaults directly once real bank call audio is measured.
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

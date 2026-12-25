package com.mousammohan.paymesh

import com.mousammohan.paymesh.telephony.CallHandleMatcher
import com.mousammohan.paymesh.telephony.SessionWindow
import org.junit.Assert.*
import org.junit.Test

class CallHandleMatcherAndCallbackTest {
    @Test fun matchesOemReformattedHandles() {
        assertTrue(CallHandleMatcher.matchesDestination(null, "08045163666"))
        assertTrue(CallHandleMatcher.matchesDestination("", "08045163666"))
        assertTrue(CallHandleMatcher.matchesDestination("08045163666", "08045163666"))
        assertTrue(CallHandleMatcher.matchesDestination("+918045163666", "08045163666"))
        assertTrue(CallHandleMatcher.matchesDestination("8045163666", "08045163666"))
        assertTrue(CallHandleMatcher.matchesDestination("+91 8045-163-666", "08045163666"))
        assertFalse(CallHandleMatcher.matchesDestination("9876543210", "08045163666"))
    }

    @Test fun extendedCallbackWindowArmsAfterCompletedDetailsWithin90s() {
        val w = SessionWindow(
            start = 0L,
            allowAnswer = true,
            windowMs = 90_000L,
            maxShortLegMs = 30_000L,
            armAfterComplete = true
        )
        w.active(1_000L)
        assertTrue(w.finish(18_000L, complete = true))
        assertTrue(w.consume(25_000L, eligible = true))
        // Single-use: second attempt must fail.
        assertFalse(w.consume(26_000L, eligible = true))
    }

    @Test fun extendedCallbackWindowStillRespectsDeadlineAndOptOut() {
        val expired = SessionWindow(0L, true, 90_000L, 30_000L, armAfterComplete = true)
        expired.active(1_000L)
        assertTrue(expired.finish(20_000L, true))
        assertFalse(expired.consume(90_000L, true))

        val tooLong = SessionWindow(0L, true, 90_000L, 30_000L, armAfterComplete = true)
        tooLong.active(1_000L)
        assertFalse(tooLong.finish(35_000L, true))

        val off = SessionWindow(0L, false, 90_000L, 30_000L, armAfterComplete = true)
        assertFalse(off.finish(5_000L, true))
    }

    @Test fun ivrSpeedPresetsArePositiveAndStrictlyOrdered() {
        val presets = com.mousammohan.paymesh.telephony.IvrSpeedPreset.values()
        assertEquals(4, presets.size)
        for (i in presets.indices) {
            assertTrue(presets[i].greetingWaitMs > 0L)
            assertTrue(presets[i].afterMenuWaitMs > 0L)
            assertTrue(presets[i].afterMobileWaitMs > 0L)
            if (i > 0) {
                assertTrue(presets[i].greetingWaitMs > presets[i - 1].greetingWaitMs)
            }
        }
    }
}

package com.mousammohan.paymesh

import com.mousammohan.paymesh.telephony.SessionWindow
import org.junit.Assert.*
import org.junit.Test

class SessionWindowTest {
    @Test fun firstAttemptOnly() {
        val w = SessionWindow(0, true)
        assertFalse(w.consume(1, true))
        w.active(1000)
        assertTrue(w.finish(12999, false))
        assertTrue(w.consume(89999, true))
        assertFalse(w.consume(89999, true))
        assertFalse(w.finish(89999, false))
    }
    @Test fun repeatActiveCannotExtendShortLeg() {
        val w = SessionWindow(0, true)
        w.active(1000)
        w.active(11000)
        assertFalse(w.finish(13000, false))
    }
    @Test fun ineligibleAttemptDisarmsAndDeadlineIsExclusive() {
        val w = SessionWindow(500, true)
        assertTrue(w.finish(800, false))
        assertFalse(w.consume(900, false))
        assertFalse(w.consume(910, true))
        val other = SessionWindow(500, true)
        assertTrue(other.finish(800, false))
        assertFalse(other.consume(90500, true))
    }
    @Test fun defaultOffAndCompletedSequenceNeverArm() {
        assertFalse(SessionWindow(0, false).finish(1, false))
        assertFalse(SessionWindow(0, true).finish(1, true))
    }
}

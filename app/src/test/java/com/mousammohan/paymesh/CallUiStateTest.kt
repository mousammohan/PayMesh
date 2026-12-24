package com.mousammohan.paymesh

import com.mousammohan.paymesh.telephony.*
import org.junit.Assert.*
import org.junit.Test

class CallUiStateTest {
    @Test fun keypadOnlyAcceptsStandardTonesOnActiveCall() {
        for (phase in VoicePhase.values()) {
            val ui = CallUiState("a", phase)
            for (key in "0123456789*#") assertEquals(phase == VoicePhase.ACTIVE, ui.acceptsTone(key))
            for (key in "ABCD,+; ") assertFalse(ui.acceptsTone(key))
            assertFalse(ui.copy(toneBusy = true).acceptsTone('1'))
        }
    }
    @Test fun staleActionsCannotOperateOnAnotherCall() {
        val ringing = CallUiState("current", VoicePhase.RINGING)
        assertTrue(ringing.allows("current", "answer"))
        assertTrue(ringing.allows("current", "decline"))
        assertFalse(ringing.allows("old", "answer"))
        assertFalse(ringing.allows("current", "end"))
        val active = ringing.copy(phase = VoicePhase.ACTIVE)
        assertFalse(active.allows("current", "decline"))
        assertFalse(active.allows("old", "end"))
        assertTrue(active.allows("current", "end"))
        assertFalse(active.copy(phase = VoicePhase.DISCONNECTED).allows("current", "end"))
    }
}

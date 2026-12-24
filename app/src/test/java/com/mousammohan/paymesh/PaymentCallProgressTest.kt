package com.mousammohan.paymesh

import com.mousammohan.paymesh.telephony.CallPhase.IDLE
import com.mousammohan.paymesh.telephony.CallPhase.OFFHOOK
import com.mousammohan.paymesh.telephony.CallPhase.RINGING as INCOMING
import com.mousammohan.paymesh.telephony.PaymentCallProgress.*
import org.junit.Assert.assertEquals
import org.junit.Test

class PaymentCallProgressTest {
    @Test fun initialIdleIsNotCallCompletion() {
        assertEquals(STARTING, STARTING.next(IDLE))
        assertEquals(ON_CALL, STARTING.next(OFFHOOK))
        assertEquals(PIN_HELP, PIN_HELP.next(OFFHOOK))
        assertEquals(WAITING, PIN_HELP.next(IDLE))
        assertEquals(WAITING, WAITING.next(IDLE))
    }

    @Test fun incomingCallInterruptsHelpAndCannotResumeIt() {
        for (state in listOf(STARTING, ON_CALL, PIN_HELP, WAITING)) {
            val ringing = state.next(INCOMING)
            assertEquals(RINGING, ringing)
            assertEquals(UNVERIFIED, ringing.next(OFFHOOK))
            assertEquals(REVIEW, ringing.next(IDLE))
        }
        assertEquals(UNVERIFIED, WAITING.next(OFFHOOK))
        assertEquals(REVIEW, UNVERIFIED.next(IDLE))
    }
}

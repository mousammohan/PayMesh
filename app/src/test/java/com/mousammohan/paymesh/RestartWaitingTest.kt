package com.mousammohan.paymesh

import com.mousammohan.paymesh.data.IntentCodec
import com.mousammohan.paymesh.domain.HandoffChannel
import com.mousammohan.paymesh.domain.Money
import com.mousammohan.paymesh.domain.PaymentIntent
import com.mousammohan.paymesh.domain.PaymentStatus
import com.mousammohan.paymesh.domain.Rails
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Restart behaviour: a waiting payment survives storage, and a stale one
 *  is flagged for review — it can never become success by restarting. */
class RestartWaitingTest {
    private fun waiting(updated: Long) = PaymentIntent(
        payee = "kirana@okhdfc", amount = Money(25000),
        channel = HandoffChannel.IVR_123PAY,
        status = PaymentStatus.WAITING_CONFIRMATION,
        createdAtMillis = updated, updatedAtMillis = updated,
    )

    @Test fun waitingSurvivesRestartRoundTrip() {
        val back = IntentCodec.decodeAll(
            IntentCodec.encodeAll(listOf(waiting(1_000L)))).single()
        assertEquals(PaymentStatus.WAITING_CONFIRMATION, back.status)
        assertTrue(back.isPending)
        assertFalse(back.isTerminal)
    }

    @Test fun staleWaitingNeedsReviewNeverSuccess() {
        val intent = waiting(0L)
        val afterWindow = Rails.CONFIRMATION_WINDOW_MILLIS +
            Rails.CONFIRMATION_GRACE_MILLIS + 1
        assertTrue(intent.isStalePending(afterWindow,
            Rails.CONFIRMATION_WINDOW_MILLIS, Rails.CONFIRMATION_GRACE_MILLIS))
        assertFalse(intent.isStalePending(60_000L,
            Rails.CONFIRMATION_WINDOW_MILLIS, Rails.CONFIRMATION_GRACE_MILLIS))
    }

    @Test fun confirmedIsNeverStale() {
        val done = waiting(0L).copy(status = PaymentStatus.CONFIRMED)
        assertFalse(done.isStalePending(Long.MAX_VALUE / 2,
            Rails.CONFIRMATION_WINDOW_MILLIS, Rails.CONFIRMATION_GRACE_MILLIS))
    }

    @Test fun legacyBareArrayStillDecodes() {
        val legacy = """[{"id":"a","ref":"PM-ABC234","payee":"x@okhdfc","paise":1000,""" +
            """"channel":"REMOVED_RAIL","source":"QR_CAMERA","status":"CONFIRMED",""" +
            """"created":1,"updated":2}]"""
        val back = IntentCodec.decodeAll(legacy).single()
        assertEquals(PaymentStatus.CONFIRMED, back.status)
        assertEquals(1000L, back.amount.paise)
    }

    @Test fun schemaVersionWritten() {
        assertTrue(IntentCodec.encodeAll(emptyList())
            .contains("\"schema\":${IntentCodec.SCHEMA_VERSION}"))
        assertEquals(0, IntentCodec.decodeAll("""{"schema":1,"intents":[]}""").size)
        org.junit.Assert.assertThrows(java.io.IOException::class.java) { IntentCodec.decodeAll("not json") }
    }
}

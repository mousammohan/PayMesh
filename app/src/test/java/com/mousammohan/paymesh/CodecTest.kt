package com.mousammohan.paymesh

import com.mousammohan.paymesh.data.AppSettings
import com.mousammohan.paymesh.data.IntentCodec
import com.mousammohan.paymesh.domain.HandoffChannel
import com.mousammohan.paymesh.domain.Money
import com.mousammohan.paymesh.domain.PaymentIntent
import com.mousammohan.paymesh.domain.PaymentStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class CodecTest {
    @Test fun intentRoundTrip() {
        val intent = PaymentIntent(payee = "kirana@okhdfc", payeeName = "Kirana Store",
            amount = Money.parse("250.50")!!, channel = HandoffChannel.IVR_123PAY,
            status = PaymentStatus.CONFIRMED, bankReference = "123456789012")
        val back = IntentCodec.decodeAll(IntentCodec.encodeAll(listOf(intent))).single()
        assertEquals(intent.id, back.id); assertEquals(intent.reference, back.reference)
        assertEquals(25050L, back.amount.paise); assertEquals(PaymentStatus.CONFIRMED, back.status)
        assertEquals("123456789012", back.bankReference)
    }
    @Test fun settingsRoundTrip() {
        val s = AppSettings(bankName = "HDFC Bank", ivrTested = true, primarySimSlot = 0)
        val back = IntentCodec.decodeSettings(IntentCodec.encodeSettings(s))
        assertEquals("HDFC Bank", back.bankName); assertEquals(true, back.ivrTested)
        assertEquals(0, back.primarySimSlot)
    }
    @Test fun emptyDecodes() {
        assertEquals(0, IntentCodec.decodeAll("").size)
        assertEquals(AppSettings(), IntentCodec.decodeSettings(""))
    }
}

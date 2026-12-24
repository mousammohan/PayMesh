package com.mousammohan.paymesh

import com.mousammohan.paymesh.data.*
import com.mousammohan.paymesh.domain.*
import com.mousammohan.paymesh.qr.Luma
import com.mousammohan.paymesh.sms.*
import java.io.IOException
import java.nio.ByteBuffer
import org.junit.Assert.*
import org.junit.Test

class IntegrityTest {
    private val payment = PaymentIntent(payee = "shop@bank", amount = Money(12300), channel = HandoffChannel.USSD_99)
    private val waiting = payment.handedOff()
    private val time = waiting.updatedAtMillis
    private val body = "Rs 123 debited to shop@bank. UTR 612345678901"

    @Test fun onlyConfiguredServicesAllowDirectCalls() {
        Rails.IVR_NUMBERS.forEach { assertTrue(Rails.canCallService(it)) }
        listOf("9876543210", "*99#", "112", Rails.IVR_NUMBERS.first() + ",123").forEach {
            assertFalse(Rails.canCallService(it))
        }
    }

    @Test fun states() {
        for (s in PaymentIntent.TERMINAL) for (t in PaymentStatus.entries) assertFalse(PaymentRules.allowed(s,t))
        assertFalse(PaymentRules.allowed(PaymentStatus.QUEUED,PaymentStatus.CONFIRMED))
        assertTrue(PaymentRules.allowed(PaymentStatus.DRAFT,PaymentStatus.QUEUED))
        assertTrue(PaymentRules.allowed(PaymentStatus.QUEUED,PaymentStatus.WAITING_CONFIRMATION))
    }
    @Test fun validatesDomainAndUniqueReference() {
        assertNull(PaymentRules.prepare(payment, listOf(waiting)))
        assertNull(PaymentRules.prepare(payment.copy(amount=Money(500001)), emptyList()))
        assertNull(PaymentRules.prepare(payment.copy(payee="*21#"), emptyList()))
        val second = PaymentRules.prepare(payment.copy(id="2"),listOf(payment.cancelled()))!!
        assertNotEquals(payment.reference,second.reference)
    }
    @Test fun context() {
        fun check(text:String) = MessageReview.automatic(waiting,text,time,time)?.status
        assertEquals(PaymentStatus.CONFIRMED,check(body))
        assertEquals(PaymentStatus.NEEDS_REVIEW,check(body.replace("shop","fake")))
        assertEquals(PaymentStatus.NEEDS_REVIEW,check("Rs 123 paid"))
        assertNull(check("Payment failed"))
        assertNull(check("Rs 124 payment failed to shop@bank"))
        assertNull(check("$body PM-000000"))
        assertNull(check("$body reversed"))
        assertNull(check("$body by card"))
        assertNull(MessageReview.automatic(waiting,body,time,time-10000))
        assertNull(MessageReview.automatic(waiting,body,time+640000,time))
        assertNull(MessageReview.automatic(waiting.cancelled(),body,time,time))
    }
    @Test fun rejectNearMatches() {
        for (prefix in listOf("shop@bank.evil", "91shop@bank", "shop@bank2")) {
            assertEquals(PaymentStatus.NEEDS_REVIEW,
                MessageReview.automatic(waiting,body.replace("shop@bank",prefix),time,time)?.status)
        }
        for (amount in listOf("123.001","1,23"))
            assertNull(ConfirmationParser.extractAmount("Rs $amount debited"))
    }
    @Test fun legacyMatchesCannotInflateTotals() {
        val old = waiting.confirmed()
        val incoming = MessageReview.automatic(waiting,body,time,time)!!
        for (row in listOf(old, incoming)) {
            val saved = IntentCodec.decodeAll(IntentCodec.encodeAll(listOf(row))).single()
            assertEquals(PaymentStatus.CONFIRMED, saved.status)
            assertEquals(if (row == old) PaymentStatus.UNVERIFIED else PaymentStatus.CONFIRMED, saved.displayStatus)
        }
    }
    @Test fun distinctEvents() {
        assertEquals(ConfirmationResult.Reversal,ConfirmationParser.parse("Rs 123 refunded"))
        assertEquals(ConfirmationResult.IncomingOrUnrelated,ConfirmationParser.parse("Rs 123 credited"))
        val hash = ConfirmationParser.fingerprint("AD-HDFCBK",body)
        assertEquals(64,hash.length)
        assertEquals(hash,ConfirmationParser.fingerprint("VM-HDFCBK-S","  "+body.uppercase()))
        assertNotEquals(hash,ConfirmationParser.fingerprint("AD-HDFCBK",body+"x"))
    }
    @Test fun checkedTotals() {
        assertThrows(ArithmeticException::class.java) { Money.ofRupees(Long.MAX_VALUE) }
        assertNull(PaymentRules.total(listOf(payment.copy(amount=Money(Long.MAX_VALUE)),payment)))
        assertNull(Money.parse("1,2,3"))
    }
    @Test fun strictUri() {
        for (text in listOf("upi://payment?pa=a@b", "upi://pay?pa=shop@bank&PA=other@bank",
            "upi://pay?pa=shop@bank&am=2&am=3","upi://pay?pa=shop@bank&am=",
            "upi://pay?pa=shop@bank&pn=%00","upi://pay?pa=shop@bank&pn=%FF",
            "upi://pay?pa=shop@bank#x")) assertTrue(text,UpiQrParser.parse(text) is QrParseResult.Error)
    }
    @Test fun lockAndMetadata() {
        fun qr(q:String) = (UpiQrParser.parse("upi://pay?pa=shop@bank&$q") as QrParseResult.Ok).payment
        assertTrue(qr("am=123").fixedAmount)
        assertFalse(qr("tr=abc").fixedAmount)
        val row=payment.copy(qrReference="abc", merchantCode="5411",source=PaymentSource.QR_GALLERY)
        assertEquals(row, IntentCodec.decodeAll(IntentCodec.encodeAll(listOf(row))).single())
    }
    @Test fun damagedRecordsRejected() {
        for (bad in listOf("""{"schema":8,"intents":[]}""","[{}]", "[null]", "x"))
            assertThrows(IOException::class.java) { IntentCodec.decodeAll(bad) }
        for (bad in listOf("{", """{"schema":55}""","""{"bank":true}""","""{"ivrNumber":"*21#"}"""))
            assertThrows(IOException::class.java) { IntentCodec.decodeSettings(bad) }
    }
    @Test fun changingRouteResetsTests() {
        val prefs = AppSettings(ussdTested=true,ivrTested=true)
        assertFalse(prefs.copy(primarySimSlot=1).afterChange(prefs).ivrTested)
        assertFalse(prefs.copy(ussdCode="*99*22#").afterChange(prefs).ussdTested)
        assertTrue(prefs.copy(ussdCode="*99*22#").afterChange(prefs).ivrTested)
    }
    @Test fun paddedFrames() {
        val frame = ByteBuffer.wrap(byteArrayOf(0,0,1,0,2,0,0,0,3,0,4,0))
        fun read(degrees:Int)=Luma.unpack(frame,6,2,1,0,2,2,degrees)
        assertArrayEquals(byteArrayOf(1,2,3,4),read(0))
        assertArrayEquals(byteArrayOf(3,1,4,2),read(90))
        assertArrayEquals(byteArrayOf(4,3,2,1),read(180))
        assertArrayEquals(byteArrayOf(2,4,1,3),read(270))
        assertNull(Luma.unpack(frame,6,2,1,0,3,2,0))
    }
}

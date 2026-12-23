package com.mousammohan.paymesh

import com.mousammohan.paymesh.data.IntentCodec
import com.mousammohan.paymesh.domain.*
import com.mousammohan.paymesh.sms.MessageReview
import org.junit.Assert.*
import org.junit.Test

class ReviewTest {
    private val row = PaymentIntent(payee = "shop@bank", amount = Money(25050),
        status = PaymentStatus.WAITING_CONFIRMATION, updatedAtMillis = 1000)
    private val body = "Rs 250.50 debited to shop@bank. RRN 612345678901"
    private fun check(text: String = body, sender: String = "AD-HDFCBK-T") =
        MessageReview.problem(sender, text, row, 5010)

    @Test fun validReview() = assertNull(check())
    @Test fun senderMustBeKnown() {
        listOf("", "AD-HDFCBK-P", "AD-NOBANK", "9999999999").forEach { assertNotNull(check(sender = it)) }
        assertNotNull(check("VM-SBIINB $body"))
        assertEquals("AD-HDFCBK-T", MessageReview.senderHint("From: AD-HDFCBK-T: $body"))
    }
    @Test fun exactAmountAndPayee() {
        assertNotNull(check(body.replace("250.50", "250.51")))
        assertNotNull(check(body.replace("shop@", "wrong@")))
    }
    @Test fun rejectUnsafeMessages() {
        listOf("OTP", "pending", "reversed", "not debited", "failed", "mandate").forEach {
            assertNotNull(check("$body $it"))
        }
        assertNotNull(check(body.replace("debited", "credited")))
    }
    @Test fun requireReference() {
        assertNotNull(check(body.substringBefore("RRN")))
        assertNotNull(check(body.replace("6123", "6999")))
        assertNull(check(body.replace("RRN ", "UPI Ref No. ")))
    }
    @Test fun onlyCurrentWaitingRows() {
        assertFalse(MessageReview.eligible(row, 999))
        assertFalse(MessageReview.eligible(row, 631001))
        assertFalse(MessageReview.eligible(row.copy(status = PaymentStatus.CONFIRMED), 1001))
    }
    @Test fun matchedIsSeparateFromConfirmed() {
        val matched = row.copy(status = PaymentStatus.MESSAGE_MATCHED)
        val restored = IntentCodec.decodeAll(IntentCodec.encodeAll(listOf(matched))).single()
        assertEquals(matched, restored)
        assertTrue(restored.isTerminal)
        assertFalse(restored.isPending)
    }
    @Test fun shortcutRejectsUnsafeInput() {
        val prefix = "*99*1*1"
        val phone = "9876543210"
        assertEquals("*99*1*1*9876543210*250#", Rails.mobileShortcut(prefix, phone, Money(25000)))
        assertNull(Rails.mobileShortcut(prefix, phone, Money(25001)))
        assertNull(Rails.mobileShortcut(prefix, phone, Money(500001)))
        assertNull(Rails.mobileShortcut(prefix, "$phone@bank", Money(25000)))
        assertNull(Rails.mobileShortcut("*99*1#*21", phone, Money(25000)))
        assertNull(Rails.normaliseIndianMobile("$phone@bank"))
    }
}

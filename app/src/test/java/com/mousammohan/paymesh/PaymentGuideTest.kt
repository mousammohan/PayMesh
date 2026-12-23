package com.mousammohan.paymesh

import com.mousammohan.paymesh.domain.HandoffChannel
import com.mousammohan.paymesh.domain.Money
import com.mousammohan.paymesh.domain.PaymentGuides
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PaymentGuideTest {

    @Test fun ussdGuideStepsCopyAndSafety() {
        val guide = PaymentGuides.forPayment(
            HandoffChannel.USSD_99, "kirana@okhdfc", "Kirana Store", Money.parse("250.50")!!,
        )
        assertEquals("QR Pay · *99#", guide.railLabel)
        assertEquals("₹250.50", guide.amountDisplay)
        assertEquals("250.50", guide.amountCopyValue)
        assertEquals("Kirana Store", guide.payeeDisplay)
        assertEquals("kirana@okhdfc", guide.payeeCopyValue)
        assertEquals(3, guide.steps.size)
        assertTrue(guide.steps.any { it.copyValue == "kirana@okhdfc" && it.copyLabel == "Copy UPI ID" })
        assertTrue(guide.steps.any { it.copyValue == "250.50" && it.copyLabel == "Copy amount" })
        assertTrue(guide.steps.any { it.detail.contains("PIN in the bank menu only") })
        assertTrue(guide.steps.last().detail.contains("bank SMS"))
        assertTrue(guide.safetyLine.contains("PayMesh never sees it"))
    }

    @Test fun ivrGuideStepsCopyAndSafety() {
        val guide = PaymentGuides.forPayment(
            HandoffChannel.IVR_123PAY, "9876543210", "", Money.ofRupees(4999),
        )
        assertEquals("Phone Pay · 123PAY", guide.railLabel)
        assertEquals("₹4,999", guide.amountDisplay)
        assertEquals("4999", guide.amountCopyValue)
        assertEquals("9876543210", guide.payeeDisplay)
        assertTrue(guide.steps.any { it.copyValue == "9876543210" && it.copyLabel == "Copy number" })
        assertTrue(guide.steps.any { it.detail.contains("PIN on the bank call only") })
        assertTrue(guide.steps.last().title.contains("bank SMS"))
    }

    @Test fun guideNeverAsksPinInPayMesh() {
        for (channel in listOf(HandoffChannel.USSD_99, HandoffChannel.IVR_123PAY)) {
            val guide = PaymentGuides.forPayment(channel, "ab@okbank", "AB", Money.ofRupees(10))
            val all = guide.steps.joinToString(" ") { "${it.title} ${it.detail}" } + guide.safetyLine
            assertFalse(all.contains("enter your UPI PIN in PayMesh", ignoreCase = true))
            assertFalse(all.contains("type your PIN here", ignoreCase = true))
            assertTrue(all.contains("Never type it in PayMesh"))
        }
    }

    @Test fun stepIndexClamps() {
        val guide = PaymentGuides.forPayment(
            HandoffChannel.USSD_99, "ab@okbank", "", Money.ofRupees(10),
        )
        assertEquals(0, guide.clampIndex(-3))
        assertEquals(guide.steps.lastIndex, guide.clampIndex(99))
        assertEquals(guide.steps.first(), guide.stepAt(-1))
        assertEquals(guide.steps.last(), guide.stepAt(99))
    }

    @Test fun amountCopyValuePlain() {
        assertEquals("5000", PaymentGuides.amountCopyValue(Money.ofRupees(5000)))
        assertEquals("100000", PaymentGuides.amountCopyValue(Money.ofRupees(100000)))
        assertEquals("10.05", PaymentGuides.amountCopyValue(Money.parse("10.05")!!))
        assertEquals("0.50", PaymentGuides.amountCopyValue(Money.parse("0.50")!!))
    }
}

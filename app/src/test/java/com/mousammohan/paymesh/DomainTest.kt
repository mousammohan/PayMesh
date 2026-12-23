package com.mousammohan.paymesh

import com.mousammohan.paymesh.domain.HandoffChannel
import com.mousammohan.paymesh.domain.Money
import com.mousammohan.paymesh.domain.QrParseResult
import com.mousammohan.paymesh.domain.Rails
import com.mousammohan.paymesh.domain.UpiQrParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DomainTest {
    @Test fun indianGrouping() {
        assertEquals("₹1,00,000", Money.ofRupees(100000).display())
        assertEquals("₹12,34,567.50", Money.parse("1234567.50")!!.display())
        assertEquals("₹500", Money.ofRupees(500).display())
    }
    @Test fun qrFull() {
        val r = UpiQrParser.parse("upi://pay?pa=kirana@okhdfc&pn=Kirana%20Store&am=250.50&cu=INR&tn=groceries")
        assertTrue(r is QrParseResult.Ok)
        val p = (r as QrParseResult.Ok).payment
        assertEquals("kirana@okhdfc", p.vpa); assertEquals("Kirana Store", p.payeeName)
        assertEquals(25050L, p.amount?.paise)
    }
    @Test fun qrErrors() {
        assertEquals(QrParseResult.Reason.NOT_UPI,
            (UpiQrParser.parse("https://example.com") as QrParseResult.Error).reason)
        assertEquals(QrParseResult.Reason.NO_PAYEE,
            (UpiQrParser.parse("upi://pay?am=10") as QrParseResult.Error).reason)
        assertEquals(QrParseResult.Reason.INVALID_AMOUNT,
            (UpiQrParser.parse("upi://pay?pa=ab@okbank&am=abc") as QrParseResult.Error).reason)
        assertEquals(QrParseResult.Reason.UNSUPPORTED_CURRENCY,
            (UpiQrParser.parse("upi://pay?pa=ab@okbank&cu=USD") as QrParseResult.Error).reason)
    }
    @Test fun dynamicQrAndCardQr() {
        val r = UpiQrParser.parse("upi://pay?pa=shop@okbank&pn=Shop&am=199&tr=BILL123&mc=5411")
        assertTrue(r is QrParseResult.Ok)
        assertEquals(true, (r as QrParseResult.Ok).payment.isDynamic)
        assertEquals(QrParseResult.Reason.CARD_QR,
            (UpiQrParser.parse("00020101021226870010A000000524") as QrParseResult.Error).reason)
    }
    @Test fun mobileNormalise() {
        assertEquals("9876543210", Rails.normaliseIndianMobile("+91 98765 43210"))
        assertEquals("9876543210", Rails.normaliseIndianMobile("09876543210"))
        assertNull(Rails.normaliseIndianMobile("12345"))
        assertNull(Rails.normaliseIndianMobile("5876543210"))
    }
    @Test fun amountCaps() {
        assertTrue(Rails.checkAmount(Money.ofRupees(4999), HandoffChannel.IVR_123PAY) is Rails.AmountCheck.Ok)
        assertTrue(Rails.checkAmount(Money.ofRupees(5000), HandoffChannel.IVR_123PAY) is Rails.AmountCheck.Error)
        assertTrue(Rails.checkAmount(Money.parse("10.50"), HandoffChannel.IVR_123PAY) is Rails.AmountCheck.Error)
        assertTrue(Rails.checkAmount(Money.ofRupees(5000), HandoffChannel.USSD_99) is Rails.AmountCheck.Ok)
        assertTrue(Rails.checkAmount(Money.ofRupees(5001), HandoffChannel.USSD_99) is Rails.AmountCheck.Error)
    }
}

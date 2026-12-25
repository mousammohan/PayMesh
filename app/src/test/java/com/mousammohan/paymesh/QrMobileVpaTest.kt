package com.mousammohan.paymesh

import com.mousammohan.paymesh.domain.QrParseResult
import com.mousammohan.paymesh.domain.UpiQrParser
import org.junit.Assert.*
import org.junit.Test

class QrMobileVpaTest {
    @Test fun extractsMobileFromMobileVpas() {
        val cases = listOf(
            "upi://pay?pa=9876543210@ybl&pn=Tea%20Stall&am=20" to "9876543210",
            "upi://pay?pa=919876543210@paytm" to "9876543210",
            "upi://pay?pa=09876543210@okaxis" to "9876543210"
        )
        for ((raw, expected) in cases) {
            val res = UpiQrParser.parse(raw) as QrParseResult.Ok
            assertTrue(raw, res.payment.isMobileVpa)
            assertFalse(raw, res.payment.isLetterVpa)
            assertEquals(expected, res.payment.extractedMobile())
        }
    }

    @Test fun letterAndInvalidMobileVpasReturnNullWithoutCrash() {
        for (raw in listOf(
            "upi://pay?pa=merchantname@okicici&pn=Shop",
            "upi://pay?pa=tea.shop@oksbi",
            "upi://pay?pa=5876543210@ybl",
            "upi://pay?pa=98765@ybl",
            "upi://pay?pa=9876543210.pay@ybl"
        )) {
            val res = UpiQrParser.parse(raw) as QrParseResult.Ok
            assertNull(raw, res.payment.extractedMobile())
            assertTrue(raw, res.payment.isLetterVpa)
        }
    }

    @Test fun everyQrErrorReasonHasHonestMessage() {
        for (reason in QrParseResult.Reason.values()) {
            assertTrue(reason.name, reason.userMessage().isNotBlank())
        }
    }
}

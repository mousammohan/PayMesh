package com.mousammohan.paymesh

import com.mousammohan.paymesh.data.*
import com.mousammohan.paymesh.data.model.*
import com.mousammohan.paymesh.domain.*
import com.mousammohan.paymesh.sms.MessageReview
import com.mousammohan.paymesh.ui.viewmodel.activityState
import org.junit.Assert.*
import org.junit.Test
import java.time.*

class IntegrationTest {
    private val bank = "State Bank of India"
    private val mobile = PaymentIntent(payee = "9876543210", bankName = bank, amount = Money(15300))
    private val qr = mobile.copy(channel = HandoffChannel.USSD_99, payee = "vendor@bank", amount = Money(1050))

    @Test fun voiceCallsCanOnlyOpenTheSelectedService() {
        assertEquals("08045163666", BankSession.destination(mobile, "08045163666"))
        for (service in listOf("112", "9876543210", "08045163666,1", "*99#")) {
            assertNull(BankSession.destination(mobile, service))
        }
        assertNull(BankSession.destination(mobile.copy(amount = Money(150)), "08045163666"))
    }

    @Test fun qrNeverBecomesADialString() {
        assertNull(BankSession.destination(qr, "*99#"))
        assertNull(BankSession.destination(qr, "08045163666"))
        assertNull(BankSession.destination(qr.copy(channel = HandoffChannel.IVR_123PAY), "08045163666"))
        assertNull(BankSession.destination(mobile.copy(payee = "9876543210,123"), "08045163666"))
    }

    @Test fun senderMatchesBankAtHandoff() {
        val stored = IntentCodec.decodeAll(IntentCodec.encodeAll(listOf(mobile))).single()
        assertTrue(MessageReview.matchesBank("VM-SBIINB-T", stored.bankName))
        for (sender in listOf("VM-SBIINB-P", "AD-HDFCBK", "9876543210", "AD-FAKEBK")) {
            assertFalse(MessageReview.matchesBank(sender, stored.bankName))
        }
        assertFalse(MessageReview.matchesBank("VM-SBIINB", ""))
        for (option in SupportedIndianBanks)
            assertTrue(com.mousammohan.paymesh.sms.ConfirmationParser.BANK_HEADER_CORES.any {
                MessageReview.matchesBank(it, option.name)
            })
    }

    @Test fun appSettingsPreservePrivacyAndResetReadinessOnCarrierChange() {
        val saved = AppSettings(carrier = "Jio", bankName = bank, maskAmount = true, paymentLimit = 2500,
            ussdTested = true, ivrTested = true)
        assertEquals(saved, IntentCodec.decodeSettings(IntentCodec.encodeSettings(saved)))
        val updated = saved.copy(carrier = "Airtel").afterChange(saved)
        assertFalse(updated.ussdTested || updated.ivrTested)
    }

    @Test fun historyNoSuccessFromShareOrLegacyRecord() {
        val rows = listOf(qr.withStatus(PaymentStatus.MESSAGE_MATCHED), mobile.confirmed("612345678901"))
        val state = activityState(AppSettings(), rows, LocalDate.now())
        assertTrue(state.transactions.all { it.verificationSource.contains("Unverified") })
        assertEquals(2, state.waitingTransactions.size)
        assertTrue(state.transactions.none { it.status == TransactionStatus.PAID })
    }

    @Test fun noPhantomDotsAndNoCarryFromLastWeek() {
        val monday = LocalDate.parse("2026-01-05")
        val utc = ZoneOffset.UTC
        val time = monday.atStartOfDay(utc).toInstant().toEpochMilli()
        val state = activityState(AppSettings(), listOf(qr.copy(createdAtMillis = time),
            mobile.copy(createdAtMillis = time - 1), mobile.copy(createdAtMillis = time).failed("Declined")), monday, utc)
        assertEquals(1050L, state.weeklySummary.totalPaise)
        assertEquals(listOf(5, 0, 0, 0, 0, 0, 0), state.weeklySummary.dayDotCounts)
    }
}

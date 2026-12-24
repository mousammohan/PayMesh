package com.mousammohan.paymesh

import com.mousammohan.paymesh.sms.ConfirmationParser
import com.mousammohan.paymesh.sms.ConfirmationResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNull
import org.junit.Test

class ConfirmationParserTest {

    @Test fun successWithReferenceAndAmount() {
        val result = ConfirmationParser.parse("Payment successful. Rs 250.50 paid. Ref PM-7K2QX9")
        assertTrue(result is ConfirmationResult.Success)
        result as ConfirmationResult.Success
        assertEquals("PM-7K2QX9", result.reference)
        assertEquals(25050L, result.amount?.paise)
    }

    @Test fun unsuccessfulIsFailureNotSuccess() {
        val result = ConfirmationParser.parse("Payment unsuccessful, please retry. PM-7K2QX9")
        assertTrue(result is ConfirmationResult.Failure)
    }

    @Test fun otpIsUnrecognised() {
        assertEquals(ConfirmationResult.Unrecognised,
            ConfirmationParser.parse("Your OTP is 123456 for Rs 500 payment"))
    }

    @Test fun promoWithAmountIsNotConfirmation() {
        assertEquals(ConfirmationResult.Unrecognised,
            ConfirmationParser.parse("Congratulations! Win Rs 500 cashback offer. Apply now"))
    }

    @Test fun amountAloneIsNotConfirmation() {
        assertEquals(ConfirmationResult.Unrecognised,
            ConfirmationParser.parse("Your account balance is Rs 500.00"))
    }

    @Test fun debitFirstWhenBothSidesNarrated() {
        val result = ConfirmationParser.parse(
            "A/c XX556 debited for Rs 500.00; KIRANA STORE credited. UTR 123456789012")
        assertTrue(result is ConfirmationResult.Success)
        assertEquals(50000L, (result as ConfirmationResult.Success).amount?.paise)
        assertEquals("123456789012", result.bankReference)
    }

    @Test fun incomingCreditIsNotOutgoingSuccess() {
        assertEquals(ConfirmationResult.IncomingOrUnrelated,
            ConfirmationParser.parse("Rs 500 credited to your account from salary"))
    }

    @Test fun balanceFigureSkippedForTransactionAmount() {
        val result = ConfirmationParser.parse(
            "Rs 250 debited from A/c XX123. Avl Bal Rs 9,999.00")
        assertTrue(result is ConfirmationResult.Success)
        assertEquals(25000L, (result as ConfirmationResult.Success).amount?.paise)
    }

    @Test fun indianGroupedAmount() {
        val result = ConfirmationParser.parse("Rs.1,00,000 debited towards payment")
        assertTrue(result is ConfirmationResult.Success)
        assertEquals(10000000L, (result as ConfirmationResult.Success).amount?.paise)
    }

    @Test fun commaAmountAndBalanceFirst() {
        val result = ConfirmationParser.parse(
            "Avl Bal Rs 12,000.00. Rs 1,000.00 debited from A/c XX556 towards UPI payment")
        assertTrue(result is ConfirmationResult.Success)
        assertEquals(100000L, (result as ConfirmationResult.Success).amount?.paise)
    }

    @Test fun senderPlausibility() {
        assertEquals(true, ConfirmationParser.isPlausibleBankSender("AD-HDFCBK"))
        assertEquals(true, ConfirmationParser.isPlausibleBankSender("VM-SBIINB"))
        assertEquals(false, ConfirmationParser.isPlausibleBankSender("9876543210"))
        assertEquals(false, ConfirmationParser.isPlausibleBankSender(""))
    }

    @Test fun paidInsideOtherWordDoesNotConfirm() {
        assertEquals(ConfirmationResult.Unrecognised,
            ConfirmationParser.parse("Your prepaid recharge of Rs 239 is active"))
    }

    @Test fun sbiStyleNoCurrencyMarker() {
        val r = ConfirmationParser.parse("A/C X1234 debited by 450.0 trf to KIRANA STORE Refno 612345678901")
        assertTrue(r is ConfirmationResult.Success)
        assertEquals(45000L, (r as ConfirmationResult.Success).amount?.paise)
    }
    @Test fun hdfcSentStyle() {
        val r = ConfirmationParser.parse("Sent Rs.450.00 From A/c *1234 To KIRANA STORE Ref 612345678901")
        assertTrue(r is ConfirmationResult.Success)
    }
    @Test fun willBeDebitedRejected() {
        assertEquals(ConfirmationResult.Unrecognised,
            ConfirmationParser.parse("Rs 499 will be debited tomorrow for your mandate"))
    }
    @Test fun senderAllowlistAndPromo() {
        assertEquals(true, ConfirmationParser.isKnownBankSender("VM-SBIINB-S"))
        assertEquals(true, ConfirmationParser.isKnownBankSender("AD-HDFCBK-T"))
        assertEquals(false, ConfirmationParser.isPlausibleBankSender("AD-HDFCBK-P"))
        assertEquals(false, ConfirmationParser.isKnownBankSender("AD-RANDOM"))
    }
    @Test fun rrnPlausibility() {
        assertEquals(true, ConfirmationParser.isPlausibleRrn("612345678901"))
        assertEquals(false, ConfirmationParser.isPlausibleRrn("699945678901"))
        assertEquals(false, ConfirmationParser.isPlausibleRrn("123"))
    }
    @Test fun multipleTransactionAmountsAreAmbiguous() {
        assertEquals(ConfirmationResult.Unrecognised, ConfirmationParser.parse(
            "Rs 250 debited to first@bank. Rs 500 debited to shop@bank. RRN 612345678901"))
        assertNull(ConfirmationParser.extractAmount("Rs 250 paid; Rs 250 transferred"))
    }

    @Test fun negatedOrIncompleteDebitIsNotSuccess() {
        listOf("not yet debited", "has not been debited", "not yet been debited",
            "unable to debit", "not yet successful").forEach { status ->
            assertEquals(status, ConfirmationResult.Unrecognised,
                ConfirmationParser.parse("Rs 250 $status to shop@bank. RRN 612345678901"))
        }
    }

    @Test fun failurePayeeNotAbsorbed() {
        val result = ConfirmationParser.parse("Rs 200 paid to Kirana Store has failed")
        assertTrue(result is ConfirmationResult.Failure)
    }
}

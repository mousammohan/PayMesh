package com.mousammohan.paymesh.sms

import com.mousammohan.paymesh.domain.PaymentIntent
import com.mousammohan.paymesh.domain.PaymentStatus
import com.mousammohan.paymesh.domain.Rails

object MessageReview {
    private val header = Regex("""(?i)^(?:[a-z]{2}-)?[a-z]{6,7}(?:-[ts])?$""")
    private val prefix = Regex("""(?i)^(?:from[: ]+)?([a-z]{2}-[a-z]{6,7}(?:-[a-z])?)(?=[:\s]|$)""")
    private val vpa = Regex("""[a-zA-Z0-9._-]+@[a-zA-Z0-9]+""")

    fun senderHint(text: String) = prefix.find(text.trim())?.groupValues?.get(1).orEmpty()

    fun knownSender(sender: String) =
        header.matches(sender.trim()) && ConfirmationParser.isKnownBankSender(sender)

    private val bankHeaders = mapOf(
        "State Bank of India" to setOf("SBIBNK", "SBIINB", "SBIPSG", "SBIUPI"),
        "HDFC Bank" to setOf("HDFCBK", "HDFCBN"),
        "ICICI Bank" to setOf("ICICIB", "ICICIBK"),
        "Axis Bank" to setOf("AXISBK", "AXSBKT", "AXSBKS"),
        "Kotak Mahindra" to setOf("KOTAKB"),
        "Kotak Mahindra Bank" to setOf("KOTAKB"),
        "Punjab National Bank" to setOf("PNBSMS", "PNBBNK"),
        "Bank of Baroda" to setOf("BOBTXN", "BOBMSG", "BOBSMS"),
        "Canara Bank" to setOf("CANBNK"),
        "Federal Bank" to setOf("FEDBNK"),
        "IndusInd Bank" to setOf("INDUSB"),
        "Union Bank of India" to setOf("UNIONB"),
        "IDFC FIRST Bank" to setOf("IDFCFB")
    )

    fun matchesBank(sender: String, bank: String) = knownSender(sender) &&
        ConfirmationParser.senderCore(sender) in bankHeaders[bank].orEmpty()

    fun eligible(payment: PaymentIntent, now: Long) =
        payment.status == PaymentStatus.WAITING_CONFIRMATION &&
            now - payment.updatedAtMillis in 0L..(Rails.CONFIRMATION_WINDOW_MILLIS + Rails.CONFIRMATION_GRACE_MILLIS)

    fun automatic(row: PaymentIntent, body: String, now: Long, sentAt: Long): PaymentIntent? {
        if (!eligible(row, now) || sentAt !in row.createdAtMillis..now + 60_000L) return null
        val result = ConfirmationParser.parse(body)
        val success = result as? ConfirmationResult.Success
        val failed = result as? ConfirmationResult.Failure
        if ((success?.amount ?: failed?.amount) != row.amount) return null
        val ref = success?.reference ?: failed?.reference
        if (ref != null && ref != row.reference) return null
        val recipient = Regex("""(?i)\b(?:to|towards|beneficiary)\s*[:=-]?\s*(?:vpa\s*[:=-]?\s*)?""" +
            (if ('@' in row.payee) "" else """(?:[+]?91[- ]?)?""") +
            Regex.escape(row.payee) + """(?![a-z0-9@_-]|[.][a-z0-9])""").containsMatchIn(body)
        if (!recipient || (success != null && problemForReference(success.bankReference) != null))
            return row.withStatus(PaymentStatus.NEEDS_REVIEW, "Ambiguous bank message. Check your statement.")
        return if (success != null) row.confirmed(success.bankReference, ConfirmationParser.excerpt(success)).copy(receivedSmsMatch = true)
            else failed?.let { row.failed(it.reason) }
    }

    private fun problemForReference(value: String?): String? {
        val ref = value ?: return "Missing bank reference or RRN."
        if (ref.none { it.isDigit() } || (ref.length == 12 && ref.all { it.isDigit() } &&
                !ConfirmationParser.isPlausibleRrn(ref))) return "Invalid bank reference."
        return null
    }

    fun problem(sender: String, body: String, payment: PaymentIntent, now: Long): String? {
        if (!eligible(payment, now)) return "This payment is no longer waiting. Check your bank statement."
        if (!knownSender(sender)) return "Check the original sender ID. Unknown or promotional sender."
        if (payment.bankName.isNotEmpty() && !matchesBank(sender, payment.bankName)) return "Sender differs from your chosen bank."
        val hint = senderHint(body)
        if (hint.isNotBlank() && !hint.equals(sender.trim(), true)) return "Sender differs from the shared header."
        val result = ConfirmationParser.parse(body)
        if (result is ConfirmationResult.Failure) return "Message reports a failure or reversal. Check with your bank."
        if (result !is ConfirmationResult.Success) return "No completed outgoing debit found."
        if (result.amount != payment.amount) return "Amount does not match this payment."
        if (result.reference != null && result.reference != payment.reference) return "PayMesh reference differs."
        if ('@' in payment.payee && vpa.containsMatchIn(body) &&
            vpa.findAll(body).none { it.value.equals(payment.payee, true) }) return "UPI ID differs."
        if ('@' !in payment.payee && Regex("""\b[6-9][0-9]{9}\b""").findAll(body).any { it.value != payment.payee })
            return "Mobile number differs."
        return problemForReference(result.bankReference)
    }
}

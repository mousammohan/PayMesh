package com.mousammohan.paymesh.sms

import com.mousammohan.paymesh.domain.Money

sealed interface ConfirmationResult {
    data class Success(
        val reference: String?, val amount: Money?,
        val bankReference: String?, val payeeName: String?,
    ) : ConfirmationResult
    data class Failure(val reference: String?, val reason: String, val amount: Money?) : ConfirmationResult
    data object Unrecognised : ConfirmationResult
    /** Money arrived (credit) or unrelated alert: never our outgoing success. */
    data object IncomingOrUnrelated : ConfirmationResult
}

/**
 * Reads a bank confirmation SMS. Rules that keep it honest:
 * - a verb saying money moved is required; an amount alone proves nothing
 * - OTP / promo / balance-only messages are rejected
 * - debit is read before credit, because banks narrate both sides
 * - failure is checked before success ("unsuccessful" contains "success")
 * - balance figures are skipped in favour of the transaction amount
 * The raw body is never stored; callers keep only extracted fields.
 */
object ConfirmationParser {

    private val referencePattern = Regex("""PM-[A-Z0-9]{6}""", RegexOption.IGNORE_CASE)
    private val amountPattern =
        Regex("""(?:Rs\.?|INR|₹)\s*([0-9][0-9,]*(?:\.[0-9]{1,2})?)""", RegexOption.IGNORE_CASE)
    private val bankRefPattern =
        Regex("""(?:ref(?:erence)?(?:\s*(?:no|number|id))?|utr|txn(?:\s*id)?|rrn)\s*[:\-]?\s*([A-Za-z0-9]{8,22})""",
            RegexOption.IGNORE_CASE)
    private val payeePattern =
        Regex("""\bto\s+([A-Za-z][A-Za-z .&'\-]{1,40}?)(?:\s+(?:has|is|was|on|via|ref|utr|txn)\b|[.;,]|$)""",
            RegexOption.IGNORE_CASE)

    private val failureWords = listOf(
        "failed", "declined", "rejected", "unsuccessful", "could not be processed",
        "transaction declined", "payment declined", "not successful", "reversed",
    )
    private val debitWords = listOf(
        "debited", "paid", "sent", "transferred", "payment successful",
        "successfully paid", "txn successful", "transaction successful", "purchase of",
    )
    private val creditWords = listOf("credited", "received", "deposited", "refund")
    private val rejectWords = listOf(
        "otp", "one time password", "offer", "discount", "cashback offer",
        "win ", "congratulations", "apply now", "loan", "pre-approved",
    )

    fun parse(message: String): ConfirmationResult {
        val text = message.lowercase()
        val reference = referencePattern.find(message)?.value?.uppercase()
        val amount = extractAmount(message)
        val bankRef = bankRefPattern.find(message)?.groupValues?.get(1)

        if (rejectWords.any { it in text } && debitWords.none { it in text }) {
            return ConfirmationResult.Unrecognised
        }
        if (failureWords.any { it in text }) {
            return ConfirmationResult.Failure(reference, "Bank reported a failure", amount)
        }
        val hasDebit = debitWords.any { it in text }
        val hasCredit = creditWords.any { it in text }
        if (!hasDebit && hasCredit) return ConfirmationResult.IncomingOrUnrelated
        if (!hasDebit) return ConfirmationResult.Unrecognised
        if (amount == null) return ConfirmationResult.Unrecognised
        val payee = payeePattern.find(message)?.groupValues?.get(1)?.trim()
            ?.replace(Regex("""\s+"""), " ")?.takeIf { it.length in 2..40 }
        return ConfirmationResult.Success(reference, amount, bankRef, payee)
    }

    /** First amount that is not a balance figure. */
    fun extractAmount(message: String): Money? {
        for (match in amountPattern.findAll(message)) {
            val before = message.substring(maxOf(0, match.range.first - 24), match.range.first).lowercase()
            if ("bal" in before || "balance" in before || "avl" in before) continue
            val parsed = Money.parse(match.groupValues[1].replace(",", ""))
            if (parsed != null && parsed.paise > 0) return parsed
        }
        return null
    }

    /** Privacy-safe excerpt built only from extracted fields. */
    fun excerpt(result: ConfirmationResult.Success): String = buildString {
        append("Bank confirmed")
        result.amount?.let { append(" ").append(it.display()) }
        result.payeeName?.let { append(" to ").append(it) }
        result.bankReference?.let { append(" · Ref ").append(it) }
    }

    fun fingerprint(sender: String, message: String): String {
        val normalised = message.lowercase().replace(Regex("""\s+"""), " ").trim()
        return (sender.lowercase() + "|" + normalised).hashCode().toString(16) +
            ":" + normalised.length
    }
}

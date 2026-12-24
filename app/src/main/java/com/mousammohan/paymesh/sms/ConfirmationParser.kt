package com.mousammohan.paymesh.sms

import com.mousammohan.paymesh.domain.Money

sealed interface ConfirmationResult {
    data class Success(
        val reference: String?, val amount: Money?,
        val bankReference: String?, val payeeName: String?,
    ) : ConfirmationResult
    data class Failure(val reference: String?, val reason: String, val amount: Money?) : ConfirmationResult
    data object Reversal : ConfirmationResult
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
        Regex("""(?:Rs\.?|INR|₹)\s*([0-9](?:[0-9,]*[0-9])?(?:\.[0-9]{1,2})?)(?![0-9]|[.,][0-9])""", RegexOption.IGNORE_CASE)
    private val bareAmountPattern =
        Regex("""\b(?:debited by|sent|paid|transferred)\s+(?:rs\.?\s*)?([0-9](?:[0-9,]*[0-9])?(?:\.[0-9]{1,2})?)(?![0-9]|[.,][0-9])""",
            RegexOption.IGNORE_CASE)
    private val bankRefPattern =
        Regex("""(?:ref(?:erence)?(?:\s*(?:number|no\.?|id))?|utr|txn(?:\s*id)?|rrn)\s*[:#\-]?\s*([A-Za-z0-9]{8,22})\b""",
            RegexOption.IGNORE_CASE)
    private val payeePattern =
        Regex("""\bto\s+([A-Za-z][A-Za-z .&'\-]{1,40}?)(?:\s+(?:has|is|was|on|via|ref|utr|txn)\b|[.;,]|$)""",
            RegexOption.IGNORE_CASE)

    private val failureWords = listOf(
        "failed", "declined", "rejected", "unsuccessful", "could not be processed",
        "transaction declined", "payment declined", "not successful", "reversed", "refunded", "refund processed",
    )
    private val debitWords = listOf(
        "debited", "paid", "sent", "transferred", "payment successful",
        "successfully paid", "txn successful", "transaction successful", "purchase of", "spent on", "spent at",
    )
    private val creditWords = listOf("credited", "received", "deposited", "refund")
    private val rejectWords = listOf(
        "otp", "one time password", "offer", "discount", "cashback offer",
        "win ", "congratulations", "apply now", "loan", "pre-approved",
        "will be debited", "will be deducted", "mandate", "bill due", "payment due",
        "emi due", "minimum amount due",
    )

    fun parse(message: String): ConfirmationResult {
        val text = message.lowercase()
        val reference = referencePattern.find(message)?.value?.uppercase()
        if (Regex("""\b(otp|unsent|unpaid|cancelled|canceled|not\s+(?:yet\s+|been\s+|yet\s+been\s+)?(?:transferred|processed|completed|debited|paid|sent|successful)|unable\s+to\s+(?:transfer|process|complete|debit|pay|send)|do not share|pin|pending|processing|scheduled|awaiting|request|initiated|do not pay)\b""").containsMatchIn(text)) {
            return ConfirmationResult.Unrecognised
        }
        if (listOf("refund", "refunded", "reversed", "reversal").any { wordIn(it, text) })
            return ConfirmationResult.Reversal
        if (listOf("card", "atm", "withdrawal").any { wordIn(it, text) })
            return ConfirmationResult.IncomingOrUnrelated
        val amount = extractAmount(message)
        val bankRef = bankRefPattern.find(message)?.groupValues?.get(1)

        val futurePhrases = listOf("will be debited", "will be deducted", "mandate",
            "bill due", "payment due", "emi due", "minimum amount due")
        if (futurePhrases.any { wordIn(it, text) }) return ConfirmationResult.Unrecognised
        if (rejectWords.any { wordIn(it, text) }) {
            return ConfirmationResult.Unrecognised
        }
        if (failureWords.any { wordIn(it, text) }) {
            return ConfirmationResult.Failure(reference, "Bank reported a failure", amount)
        }
        val hasDebit = debitWords.any { wordIn(it, text) }
        val hasCredit = creditWords.any { wordIn(it, text) }
        if (!hasDebit && hasCredit) return ConfirmationResult.IncomingOrUnrelated
        if (!hasDebit) return ConfirmationResult.Unrecognised
        if (amount == null) return ConfirmationResult.Unrecognised
        val payee = payeePattern.find(message)?.groupValues?.get(1)?.trim()
            ?.replace(Regex("""\s+"""), " ")?.takeIf { it.length in 2..40 }
        return ConfirmationResult.Success(reference, amount, bankRef, payee)
    }

    /** Accept only one unambiguous non-balance amount. Multiple transaction
     *  figures cannot be reliably associated with a single payee or RRN. */
    fun extractAmount(message: String): Money? {
        val candidates = amountPattern.findAll(message).filterNot { match ->
            val rawBefore = message.substring(maxOf(0, match.range.first - 24), match.range.first)
            val before = rawBefore.substringAfterLast('.').lowercase()
            "bal" in before || "balance" in before || "avl" in before
        }.toList()
        if (candidates.isNotEmpty()) {
            val candidate = candidates.singleOrNull() ?: return null
            return Money.parse(candidate.groupValues[1])?.takeIf { it.paise > 0 }
        }
        // Some banks omit the currency marker: "debited by 450.0".
        val bare = bareAmountPattern.findAll(message).toList().singleOrNull() ?: return null
        return Money.parse(bare.groupValues[1])?.takeIf { it.paise > 0 }
    }

    /** Privacy-safe excerpt built only from extracted fields. */
    fun excerpt(result: ConfirmationResult.Success): String = buildString {
        append("Bank SMS matched")
        result.amount?.let { append(" ").append(it.display()) }
        result.payeeName?.let { append(" to ").append(it) }
        result.bankReference?.let { append(" · Ref ").append(it) }
    }

    private fun wordIn(phrase: String, text: String): Boolean =
        Regex("""(?<![a-z])""" + Regex.escape(phrase.trim()) + """(?![a-z])""").containsMatchIn(text)

    /**
     * Bank alerts come from DLT-style sender IDs (e.g. AD-HDFCBK, VM-SBIINB)
     * or short codes, not from a personal 10-digit mobile number. A personal
     * number claiming "payment successful" is treated as a spoof attempt.
     */
    /** Known bank DLT header cores. Headers change; unknown bank-like
     *  headers still pass plausibility, promotional (-P) never does. */
    val BANK_HEADER_CORES = setOf(
        "SBIBNK", "SBIINB", "SBIPSG", "SBIUPI", "HDFCBK", "HDFCBN", "ICICIB", "ICICIBK",
        "AXISBK", "AXSBKT", "AXSBKS", "KOTAKB", "PNBSMS", "PNBBNK", "BOBTXN", "BOBMSG",
        "BOBSMS", "CANBNK", "UNIONB", "YESBNK", "IDFCFB", "INDUSB", "CENTBK", "IOBBNK",
        "MAHABK", "PSBBNK", "UCOBNK", "FEDBNK", "RBLBNK", "BANDHN", "AUBANK",
    )

    fun senderCore(sender: String): String {
        var s = sender.trim().uppercase()
        // Strip 2-letter route prefix (AD-, VM-, VK-...) and -T/-S/-P suffix.
        s = s.replace(Regex("""^[A-Z]{2}[-_]"""), "")
        s = s.replace(Regex("""[-_][A-Z]$"""), "")
        return s.filter { it.isLetterOrDigit() }
    }

    fun isKnownBankSender(sender: String): Boolean = senderCore(sender) in BANK_HEADER_CORES

    fun isPlausibleBankSender(sender: String): Boolean {
        val s = sender.trim()
        if (s.isEmpty()) return false
        if (s.uppercase().endsWith("-P") || s.uppercase().endsWith("_P")) return false
        val digits = s.filter { it.isDigit() }
        if (digits.length == 10 && s.all { it.isDigit() || it == '+' || it == ' ' }) return false
        return s.any { it.isLetter() } || digits.length in 4..6
    }

    /** RRN is 12 digits: year digit + day-of-year + sequence. Plausibility
     *  and replay check only; it is forgeable and proves nothing alone. */
    fun isPlausibleRrn(ref: String?): Boolean {
        if (ref == null || ref.length != 12 || !ref.all { it.isDigit() }) return false
        val day = ref.substring(1, 4).toIntOrNull() ?: return false
        return day in 1..366
    }

    fun fingerprint(sender: String, message: String): String {
        val normalised = message.lowercase().replace(Regex("""\s+"""), " ").trim()
        val bytes = (senderCore(sender) + "|" + normalised).toByteArray(Charsets.UTF_8)
        return java.security.MessageDigest.getInstance("SHA-256").digest(bytes)
            .joinToString("") { "%02x".format(it) }
    }
}

package com.mousammohan.paymesh.domain

import java.net.URLDecoder

data class UpiQrPayment(
    val vpa: String,
    val payeeName: String = "",
    val amount: Money? = null,
    val note: String = "",
    val currency: String = "INR",
    val transactionRef: String = "",
    val merchantCode: String = "",
) {
    /** Dynamic per-bill QR: amount is fixed and may expire server-side. */
    val isDynamic: Boolean get() = transactionRef.isNotBlank()
}

sealed interface QrParseResult {
    data class Ok(val payment: UpiQrPayment) : QrParseResult
    data class Error(val reason: Reason) : QrParseResult
    enum class Reason { NOT_UPI, NO_PAYEE, INVALID_VPA, INVALID_AMOUNT, UNSUPPORTED_CURRENCY, MALFORMED, CARD_QR }
}

object UpiQrParser {
    private val vpaPattern = Regex("""^[A-Za-z0-9._\-]{2,}@[A-Za-z]{2,}[A-Za-z0-9]*$""")
    fun isValidVpa(vpa: String): Boolean = vpaPattern.matches(vpa.trim())

    fun parse(raw: String): QrParseResult {
        val text = raw.trim()
        if (text.startsWith("000201")) {
            // EMVCo/BharatQR card payload, not a UPI URI. Never fabricate a VPA.
            return QrParseResult.Error(QrParseResult.Reason.CARD_QR)
        }
        if (!text.lowercase().startsWith("upi://pay")) {
            // A bare VPA typed/pasted by hand is also acceptable input.
            if (isValidVpa(text)) return QrParseResult.Ok(UpiQrPayment(vpa = text))
            return QrParseResult.Error(QrParseResult.Reason.NOT_UPI)
        }
        val query = text.substringAfter('?', "")
        if (query.isEmpty()) return QrParseResult.Error(QrParseResult.Reason.MALFORMED)
        val params = mutableMapOf<String, String>()
        for (pair in query.split('&')) {
            if (pair.isBlank()) continue
            val key = pair.substringBefore('=').lowercase()
            val value = try {
                URLDecoder.decode(pair.substringAfter('=', ""), "UTF-8")
            } catch (e: Exception) { return QrParseResult.Error(QrParseResult.Reason.MALFORMED) }
            params[key] = value
        }
        val vpa = params["pa"]?.trim().orEmpty()
        if (vpa.isEmpty()) return QrParseResult.Error(QrParseResult.Reason.NO_PAYEE)
        if (!isValidVpa(vpa)) return QrParseResult.Error(QrParseResult.Reason.INVALID_VPA)
        val currency = (params["cu"] ?: "INR").uppercase()
        if (currency != "INR") return QrParseResult.Error(QrParseResult.Reason.UNSUPPORTED_CURRENCY)
        val amountText = params["am"]?.trim().orEmpty()
        val amount = if (amountText.isEmpty()) null else Money.parse(amountText)
            ?: return QrParseResult.Error(QrParseResult.Reason.INVALID_AMOUNT)
        if (amount != null && amount.paise <= 0) return QrParseResult.Error(QrParseResult.Reason.INVALID_AMOUNT)
        return QrParseResult.Ok(
            UpiQrPayment(vpa = vpa, payeeName = params["pn"]?.trim().orEmpty(),
                amount = amount, note = params["tn"]?.trim().orEmpty(), currency = currency,
                transactionRef = params["tr"]?.trim().orEmpty(),
                merchantCode = params["mc"]?.trim().orEmpty())
        )
    }
}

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
    val fixedAmount: Boolean get() = amount != null
    val isDynamic: Boolean get() = transactionRef.isNotBlank()

    /**
     * Extracts a 10-digit Indian mobile number from a mobile-based VPA
     * (e.g. `9876543210@ybl`, `919876543210@paytm`, `09876543210@okaxis`).
     * Returns null for letter-based VPAs (e.g. `shopname@okicici`).
     */
    fun extractedMobile(): String? {
        val local = vpa.substringBefore('@').trim()
        if (local.isEmpty() || local.any { !it.isDigit() }) return null
        return Rails.normaliseIndianMobile(local)
    }

    val isMobileVpa: Boolean get() = extractedMobile() != null
    val isLetterVpa: Boolean get() = !isMobileVpa
}

sealed interface QrParseResult {
    data class Ok(val payment: UpiQrPayment) : QrParseResult
    data class Error(val reason: Reason) : QrParseResult
    enum class Reason {
        NOT_UPI, NO_PAYEE, INVALID_VPA, INVALID_AMOUNT, UNSUPPORTED_CURRENCY, MALFORMED, CARD_QR;

        fun userMessage(): String = when (this) {
            CARD_QR -> "This is a BharatQR/card QR, not a UPI payment QR. Ask for a UPI QR or shop mobile number."
            NOT_UPI -> "Not a UPI payment QR. Try another image or enter the shop's mobile number."
            NO_PAYEE -> "This QR has no recipient UPI ID. Ask for a clearer QR or pay by mobile number."
            INVALID_VPA -> "Invalid UPI ID inside QR. Check the QR or pay using a 10-digit mobile number."
            INVALID_AMOUNT -> "This QR contains an invalid amount. Enter the amount manually instead."
            UNSUPPORTED_CURRENCY -> "Only INR (₹) UPI QR codes are supported."
            MALFORMED -> "QR data could not be read cleanly. Try a sharper photo or pay by mobile number."
        }
    }
}

object UpiQrParser {
    private val vpaPattern = Regex("""^[A-Za-z0-9._\-]{2,}@[A-Za-z]{2,}[A-Za-z0-9]*$""")
    fun isValidVpa(vpa: String): Boolean = vpa.length <= 100 && vpaPattern.matches(vpa.trim())

    fun parse(raw: String): QrParseResult {
        if (raw.length > 4096) return QrParseResult.Error(QrParseResult.Reason.MALFORMED)
        val text = raw.trim()
        if (text.startsWith("000201")) {
            // EMVCo/BharatQR card payload, not a UPI URI. Never fabricate a VPA.
            return QrParseResult.Error(QrParseResult.Reason.CARD_QR)
        }
        if (!text.substringBefore('?').equals("upi://pay", true)) {
            // A bare VPA typed/pasted by hand is also acceptable input.
            if (isValidVpa(text)) return QrParseResult.Ok(UpiQrPayment(vpa = text))
            return QrParseResult.Error(QrParseResult.Reason.NOT_UPI)
        }
        if ('#' in text) return QrParseResult.Error(QrParseResult.Reason.MALFORMED)
        val query = text.substringAfter('?', "")
        if (query.isEmpty()) return QrParseResult.Error(QrParseResult.Reason.MALFORMED)
        val params = mutableMapOf<String, String>()
        for (pair in query.split('&')) {
            if (pair.isBlank()) continue
            val key = pair.substringBefore('=').lowercase()
            if (key in params || !key.matches(Regex("[a-z0-9._-]+")) || '=' !in pair)
                return QrParseResult.Error(QrParseResult.Reason.MALFORMED)
            val value = try {
                URLDecoder.decode(pair.substringAfter('=', ""), "UTF-8")
            } catch (e: Exception) { return QrParseResult.Error(QrParseResult.Reason.MALFORMED) }
            if (value.length > 512 || value.any { it.isISOControl() || it == '\uFFFD' ||
                    it.category == CharCategory.FORMAT }) return QrParseResult.Error(QrParseResult.Reason.MALFORMED)
            params[key] = value
        }
        val vpa = params["pa"]?.trim().orEmpty()
        if (vpa.isEmpty()) return QrParseResult.Error(QrParseResult.Reason.NO_PAYEE)
        if (!isValidVpa(vpa)) return QrParseResult.Error(QrParseResult.Reason.INVALID_VPA)
        val currency = (params["cu"] ?: "INR").uppercase()
        if (currency != "INR") return QrParseResult.Error(QrParseResult.Reason.UNSUPPORTED_CURRENCY)
        val amountText = params["am"]?.trim().orEmpty()
        val amount = if ("am" !in params) null else if (!amountText.matches(Regex("""[0-9]+(?:[.][0-9]{1,2})?"""))) return QrParseResult.Error(QrParseResult.Reason.INVALID_AMOUNT) else Money.parse(amountText)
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

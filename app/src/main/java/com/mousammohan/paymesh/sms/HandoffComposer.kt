package com.mousammohan.paymesh.sms

import com.mousammohan.paymesh.domain.HandoffChannel
import com.mousammohan.paymesh.domain.PaymentIntent

/**
 * Turns a queued intent into the short text the user reviews and sends
 * themselves. PayMesh composes; it never sends silently and never includes
 * a PIN or password.
 */
object HandoffComposer {

    fun smsBody(intent: PaymentIntent): String = buildString {
        append("PAY ")
        append(intent.payee.trim())
        append(' ')
        append(amountText(intent))
        append(' ')
        append(intent.reference)
        if (intent.note.isNotBlank()) append(" ").append(intent.note.trim())
    }

    /**
     * A dial string for a USSD-style menu, to be opened in the system
     * dialler for the user to confirm. The service code is configurable
     * because it belongs to the provider, not to PayMesh.
     */
    fun dialString(intent: PaymentIntent, serviceCode: String): String {
        val cleanCode = serviceCode.trim().trim('*', '#')
        return "*$cleanCode*${intent.payee.trim()}*${amountText(intent)}#"
    }

    fun compose(intent: PaymentIntent, serviceCode: String = ""): String =
        when (intent.channel) {
            HandoffChannel.SMS -> smsBody(intent)
            HandoffChannel.DIAL_STRING -> dialString(intent, serviceCode)
            HandoffChannel.USSD_99 -> com.mousammohan.paymesh.domain.Rails.USSD_CODE
            HandoffChannel.IVR_123PAY -> com.mousammohan.paymesh.domain.Rails.IVR_NUMBERS.first()
        }

    private fun amountText(intent: PaymentIntent): String =
        if (intent.amount.remainderPaise == 0L) {
            intent.amount.rupees.toString()
        } else {
            "${intent.amount.rupees}.${intent.amount.remainderPaise.toString().padStart(2, '0')}"
        }
}

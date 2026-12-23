package com.mousammohan.paymesh.domain

/**
 * Builds the 123PAY dial string with DTMF pauses so the bank call does
 * the menu work itself: service number, pause, send-money choice,
 * recipient mobile, pause, whole-rupee amount.
 *
 * Deliberately stops BEFORE any final confirmation choice. The voice
 * must announce the recipient name and the user must hear and accept it
 * before confirming and entering the PIN on the call. Prefilling the
 * confirmation would take that check away.
 *
 * Pure and Android-free so the exact string is locked by unit tests:
 * a malformed string keys the wrong tones into a live payment call.
 * Returns null for anything unsafe; callers fall back to dialling the
 * plain service number with the manual guide, never a block.
 */
object IvrCallString {

    private val servicePattern = Regex("""^0?[1-9][0-9]{9,11}$""")

    fun build(serviceNumber: String, mobile: String, amount: Money): String? {
        val service = serviceNumber.filter { it.isDigit() }
        if (!servicePattern.matches(service)) return null
        val recipient = Rails.normaliseIndianMobile(mobile) ?: return null
        if (!amount.isWholeRupees) return null
        if (amount.rupees < 1 || amount.rupees > Rails.IVR_APP_CAP_RUPEES) return null
        // "," is a dialler pause (about two seconds). Two pauses before
        // the menu choice give the call time to connect and greet.
        return "$service,,,1,,$recipient,,,${amount.rupees}"
    }
}

package com.mousammohan.paymesh.domain

/**
 * The public offline UPI rail PayMesh guides the user into: the 123PAY
 * bank voice call. PayMesh never moves money: the bank session does, and
 * the UPI PIN is entered only inside that session.
 */
object Rails {
    // Widely listed 123PAY IVR numbers; some banks list their own. The user
    // can change the number in Settings and should verify it with their bank.
    val IVR_NUMBERS = listOf("08045163666", "08045163581", "6366200200", "9188123123")
    fun canCallService(number: String) = number in IVR_NUMBERS && number.matches(Regex("[0-9]{10,11}"))

    const val CHARGES_NOTE = "IVR call charges are not officially nil; check with your bank/operator."
    const val IVR_VERIFY_NOTE = "123PAY uses shared NPCI IVR numbers (9188123123 is PNB's). Speak your bank name on the call; verify at call time, support varies by bank."
    const val IVR_LIMIT_RUPEES = 10_000L
    /** PayMesh safety cap, below the official ₹10,000 123PAY limit. Not the rail limit. */
    const val IVR_APP_CAP_RUPEES = 4_999L
    const val CONFIRMATION_WINDOW_MILLIS = 10 * 60 * 1000L
    const val CONFIRMATION_GRACE_MILLIS = 30 * 1000L

    /** Normalises an Indian mobile number to 10 digits, or null. */
    fun normaliseIndianMobile(raw: String): String? {
        if (!raw.trim().matches(Regex("""[+]?[0-9 ()-]+"""))) return null
        var digits = raw.filter { it.isDigit() }
        if (digits.length == 12 && digits.startsWith("91")) digits = digits.drop(2)
        if (digits.length == 11 && digits.startsWith("0")) digits = digits.drop(1)
        if (digits.length != 10) return null
        if (digits.first() !in '6'..'9') return null
        return digits
    }

    sealed interface AmountCheck {
        data object Ok : AmountCheck
        data class Error(val message: String) : AmountCheck
    }

    fun checkAmount(amount: Money?, channel: HandoffChannel): AmountCheck {
        if (amount == null || amount.paise <= 0) return AmountCheck.Error("Enter an amount above ₹0")
        return when (channel) {
            HandoffChannel.IVR_123PAY -> when {
                !amount.isWholeRupees -> AmountCheck.Error("123PAY takes whole rupees only")
                amount.rupees > IVR_APP_CAP_RUPEES ->
                    AmountCheck.Error("Keep 123PAY payments at ₹4,999 or below in PayMesh")
                else -> AmountCheck.Ok
            }
            else -> AmountCheck.Error("Only the 123PAY bank call route is supported")
        }
    }

    fun ivrGuideSteps(mobile: String, amount: Money): List<String> = listOf(
        "Call the 123PAY number from your bank-registered SIM",
        "Choose money transfer and confirm your bank",
        "Enter the recipient mobile number $mobile",
        "Confirm the recipient name the voice announces",
        "Enter ${amount.display()}",
        "Enter your UPI PIN on the call only, then wait for the bank SMS",
    )
}

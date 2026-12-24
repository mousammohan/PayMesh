package com.mousammohan.paymesh.domain

/**
 * The two public offline UPI rails PayMesh guides the user into.
 * PayMesh never moves money: the bank's USSD/IVR session does, and the
 * UPI PIN is entered only inside that session.
 */
object Rails {
    const val USSD_CODE = "*99#"
    const val USSD_LIMIT_RUPEES = 5_000L
    // Widely listed 123PAY IVR numbers; some banks list their own. The user
    // can change the number in Settings and should verify it with their bank.
    val IVR_NUMBERS = listOf("08045163666", "08045163581", "6366200200", "9188123123")
    fun canCallService(number: String) = number in IVR_NUMBERS && number.matches(Regex("[0-9]{10,11}"))

    const val CHARGES_NOTE = "*99# USSD charges are nil since TRAI's 2022 amendment. IVR call charges are not officially nil; check with your bank/operator."
    const val IVR_VERIFY_NOTE = "123PAY uses shared NPCI IVR numbers (9188123123 is PNB's). Speak your bank name on the call; verify at call time, support varies by bank."
    /** Direct *99# language codes, skipping the language menu. */
    val USSD_LANGUAGES = linkedMapOf(
        "English / menu" to "*99#", "Hindi" to "*99*22#", "Tamil" to "*99*23#",
        "Telugu" to "*99*24#", "Malayalam" to "*99*25#", "Kannada" to "*99*26#",
        "Gujarati" to "*99*27#", "Marathi" to "*99*28#", "Bengali" to "*99*29#",
        "Punjabi" to "*99*30#", "Assamese" to "*99*31#", "Oriya" to "*99*32#",
    )
    const val IVR_LIMIT_RUPEES = 10_000L
    /** PayMesh safety cap, below the official ₹10,000 123PAY limit. Not the rail limit. */
    const val IVR_APP_CAP_RUPEES = 4_999L
    const val CONFIRMATION_WINDOW_MILLIS = 10 * 60 * 1000L
    const val CONFIRMATION_GRACE_MILLIS = 30 * 1000L

    fun isJioCarrier(carrierName: String?): Boolean =
        carrierName?.contains("jio", ignoreCase = true) == true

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
            HandoffChannel.USSD_99 -> when {
                amount.rupees > USSD_LIMIT_RUPEES || (amount.rupees == USSD_LIMIT_RUPEES && !amount.isWholeRupees) ->
                    AmountCheck.Error("*99# limit is ₹5,000 per payment")
                else -> AmountCheck.Ok
            }
            else -> AmountCheck.Ok
        }
    }

    // Only a bank-supplied numeric path under Send Money can be extended.
    // Never convert a VPA's numeric-looking local part to a mobile number.
    fun mobileShortcut(prefix: String, mobile: String, amount: Money): String? {
        if (!prefix.matches(Regex("""[*]99[*]1(?:[*][0-9]{1,2}){0,2}"""))) return null
        if (!mobile.matches(Regex("[6-9][0-9]{9}")) || !amount.isWholeRupees ||
            checkAmount(amount, HandoffChannel.USSD_99) !is AmountCheck.Ok) return null
        return "$prefix*$mobile*${amount.rupees}#"
    }

    /**
     * Prefilled *99# send-money codes. Banks that reject the long code fall
     * back to plain *99# from the waiting screen; nothing is blocked.
     * Remark is always "1" (skip); the note never enters the dial string.
     */
    // No remark segment: SBI/Airtel real-device test showed "system
    // error" with a trailing *1 remark; NPCI shortcut ends at amount.
    fun prefilledMobileShortcut(mobile: String, amount: Money): String? {
        val number = normaliseIndianMobile(mobile) ?: return null
        if (!amount.isWholeRupees || checkAmount(amount, HandoffChannel.USSD_99) !is AmountCheck.Ok) return null
        return "*99*1*1*$number*${amount.rupees}#"
    }

    fun prefilledUpiShortcut(vpa: String, amount: Money): String? {
        val id = vpa.trim()
        if (!UpiQrParser.isValidVpa(id)) return null
        if (checkAmount(amount, HandoffChannel.USSD_99) !is AmountCheck.Ok) return null
        val amt = if (amount.isWholeRupees) amount.rupees.toString()
            else "${amount.rupees}.${amount.remainderPaise.toString().padStart(2, '0')}"
        return "*99*1*3*$id*$amt#"
    }

    fun ussdGuideSteps(payeeLabel: String, amount: Money): List<String> = listOf(
        "Dial *99# from your bank-registered SIM",
        if ('@' in payeeLabel) "Choose Send Money, then UPI ID" else "Choose Send Money, then Mobile number",
        "Enter $payeeLabel exactly as shown",
        "Enter ${amount.display()} and check the name the bank shows",
        "Enter your UPI PIN in the bank menu only",
        "Wait for the bank SMS before paying again",
    )

    fun ivrGuideSteps(mobile: String, amount: Money): List<String> = listOf(
        "Call the 123PAY number from your bank-registered SIM",
        "Choose money transfer and confirm your bank",
        "Enter the recipient mobile number $mobile",
        "Confirm the recipient name the voice announces",
        "Enter ${amount.display()}",
        "Enter your UPI PIN on the call only, then wait for the bank SMS",
    )
}

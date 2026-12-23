package com.mousammohan.paymesh.domain

/**
 * Step-by-step guide shown over the bank USSD/IVR session so the payment
 * feels like one flow. PayMesh only displays what it already knows and
 * lets the user copy the payee/amount: it never reads the dialler, never
 * uses accessibility, and never sees or asks for the UPI PIN. The user
 * taps Next themselves; nothing is auto-detected from the bank session.
 */
data class GuideStep(
    val title: String,
    val detail: String,
    /** Value the user may copy and paste/type into the bank session. */
    val copyValue: String? = null,
    val copyLabel: String? = null,
)

data class PaymentGuide(
    val channel: HandoffChannel,
    val railLabel: String,
    val amountDisplay: String,
    val amountCopyValue: String,
    val payeeDisplay: String,
    val payeeCopyValue: String,
    val steps: List<GuideStep>,
) {
    val safetyLine: String =
        "PIN only in the bank session. PayMesh never sees it. " +
            "Success is the bank SMS, not the call ending."

    /** Clamp a user-tapped step index into range. */
    fun stepAt(index: Int): GuideStep = steps[index.coerceIn(0, steps.lastIndex)]
    fun clampIndex(index: Int): Int = index.coerceIn(0, steps.lastIndex)
}

object PaymentGuides {

    /** Plain amount for typing/pasting into a bank menu: no ₹, no commas. */
    fun amountCopyValue(amount: Money): String =
        if (amount.isWholeRupees) amount.rupees.toString()
        else "${amount.rupees}.${amount.remainderPaise.toString().padStart(2, '0')}"

    fun forIntent(intent: PaymentIntent): PaymentGuide =
        forPayment(intent.channel, intent.payee, intent.payeeName, intent.amount)

    fun forPayment(
        channel: HandoffChannel,
        payee: String,
        payeeName: String,
        amount: Money,
    ): PaymentGuide {
        val amountText = amount.display()
        val amountCopy = amountCopyValue(amount)
        val payeeDisplay = payeeName.ifBlank { payee }
        val steps = when (channel) {
            HandoffChannel.USSD_99 -> listOf(
                GuideStep(
                    "Check the name",
                    "Payee and amount are prefilled in the *99# code. " +
                        "The bank shows a name: it must match $payeeDisplay, " +
                        "and the amount must be $amountText. If the prefilled " +
                        "code fails, dial plain *99# from the waiting screen " +
                        "and enter $payee yourself.",
                    copyValue = payee, copyLabel = "Copy UPI ID",
                ),
                GuideStep(
                    "PIN in the bank menu",
                    "Enter your UPI PIN in the bank menu only. " +
                        "Never type it in PayMesh or tell anyone. " +
                        "If the menu then asks, choose 2 to exit.",
                    copyValue = amountCopy, copyLabel = "Copy amount",
                ),
                GuideStep(
                    "Wait for the bank SMS",
                    "Tap End & return below. PayMesh waits for the bank SMS " +
                        "before calling this paid. Do not pay again meanwhile.",
                ),
            )
            else -> listOf(
                GuideStep(
                    "Details sent on the call",
                    "Menu choice, number $payee and amount $amountText are " +
                        "keyed in automatically as tones. If the voice asks " +
                        "for them again, enter them yourself.",
                    copyValue = payee, copyLabel = "Copy number",
                ),
                GuideStep(
                    "Check the name, then confirm",
                    "The voice announces a name: it must match " +
                        "$payeeDisplay before you confirm. Wrong name: " +
                        "hang up, do not enter the PIN.",
                    copyValue = amountCopy, copyLabel = "Copy amount",
                ),
                GuideStep(
                    "PIN on the bank call",
                    "Enter your UPI PIN on the bank call only. " +
                        "Never type it in PayMesh or tell anyone.",
                ),
                GuideStep(
                    "Wait for the bank SMS",
                    "Tap End & return below. PayMesh waits for the bank SMS " +
                        "before calling this paid. Do not pay again meanwhile.",
                ),
            )
        }
        return PaymentGuide(
            channel = channel,
            railLabel = if (channel == HandoffChannel.USSD_99) "QR Pay · *99#" else "Phone Pay · 123PAY",
            amountDisplay = amountText,
            amountCopyValue = amountCopy,
            payeeDisplay = payeeDisplay,
            payeeCopyValue = payee,
            steps = steps,
        )
    }
}

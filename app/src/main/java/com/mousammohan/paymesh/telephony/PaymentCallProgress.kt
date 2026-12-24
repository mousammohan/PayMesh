package com.mousammohan.paymesh.telephony

// Phone state cannot authenticate a caller or identify an IVR prompt.
enum class PaymentCallProgress(val title: String, val guidance: String) {
    STARTING("Connecting", "Use the Phone app to follow the bank’s instructions."),
    ON_CALL("Processing", "When prompted, use the call keypad to enter the number and amount below. Check both against what you hear before approving."),
    PIN_HELP("Enter UPI PIN on the call", "Only on the bank call you started, check the recipient and amount first. If prompted, use the Phone app’s keypad. Never say your PIN aloud."),
    WAITING("Waiting for confirmation", "The call ended. Check your bank statement before paying again. If you expect a callback, use the Phone app to answer."),
    RINGING("Incoming call", "Use the Phone app to answer or decline. PayMesh cannot verify who is calling. Never share your PIN."),
    UNVERIFIED("Call in progress", "PayMesh cannot verify this call. Do not enter a PIN or approve a payment based on caller ID."),
    REVIEW("Waiting for confirmation", "Check your bank statement. A call ending does not confirm payment. Do not retry while the result is unclear.");

    fun next(event: CallPhase): PaymentCallProgress = when (event) {
        CallPhase.RINGING -> RINGING
        CallPhase.OFFHOOK -> when (this) {
            STARTING, ON_CALL -> ON_CALL
            PIN_HELP -> PIN_HELP
            else -> UNVERIFIED
        }
        CallPhase.IDLE -> when (this) {
            STARTING, WAITING -> this
            ON_CALL, PIN_HELP -> WAITING
            else -> REVIEW
        }
    }
}

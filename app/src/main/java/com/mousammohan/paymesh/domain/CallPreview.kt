package com.mousammohan.paymesh.domain

/** Display only. Never use these transitions for a live call or payment. */
enum class CallPreview(val title: String, val action: String? = null) {
    CONNECT("Connecting"),
    FILL("Filling details"),
    FIRST("Enter UPI PIN on the bank call", "Simulate PIN step"),
    WAIT("Waiting for confirmation"),
    CALLBACK("Incoming confirmation call", "Continue · simulate answering"),
    REVIEW("Check recipient and amount", "Confirm demo details"),
    SECOND("Confirm UPI PIN on the bank call", "Simulate confirmation"),
    VERIFY("Verifying"),
    RESULT("Demo complete");

    fun advance(tapped: Boolean): CallPreview {
        if (this == RESULT || tapped != (action != null)) return this
        return values()[ordinal + 1]
    }
}

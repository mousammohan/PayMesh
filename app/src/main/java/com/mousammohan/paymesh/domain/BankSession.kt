package com.mousammohan.paymesh.domain

/** A bank call may use only the selected service, never a QR or recipient as its destination. */
object BankSession {
    fun destination(payment: PaymentIntent, service: String): String? {
        if (payment.channel != HandoffChannel.IVR_123PAY) return null
        if (Rails.normaliseIndianMobile(payment.payee) != payment.payee) return null
        if (Rails.checkAmount(payment.amount, payment.channel) !is Rails.AmountCheck.Ok) return null
        return service.takeIf(Rails::canCallService)
    }
}

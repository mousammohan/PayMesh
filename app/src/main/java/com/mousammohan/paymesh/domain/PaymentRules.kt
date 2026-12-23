package com.mousammohan.paymesh.domain

object PaymentRules {
    fun prepare(row: PaymentIntent, rows: List<PaymentIntent>): PaymentIntent? {
        if (row.status != PaymentStatus.DRAFT || rows.any { it.isPending || it.id == row.id }) return null
        if (Rails.checkAmount(row.amount, row.channel) !is Rails.AmountCheck.Ok) return null
        val mobile = Rails.normaliseIndianMobile(row.payee) == row.payee
        when (row.channel) {
            HandoffChannel.IVR_123PAY -> if (!mobile) return null
            HandoffChannel.USSD_99 -> if (!mobile && !UpiQrParser.isValidVpa(row.payee)) return null
            else -> return null
        }
        var ref = row.reference
        repeat(10) {
            if (rows.none { it.reference == ref }) return row.copy(reference = ref).queued()
            ref = ReferenceGenerator.next()
        }
        return null
    }

    fun allowed(from: PaymentStatus, to: PaymentStatus) = when (from) {
        PaymentStatus.DRAFT -> to == PaymentStatus.QUEUED
        PaymentStatus.QUEUED, PaymentStatus.INITIATING, PaymentStatus.IN_PROGRESS ->
            to in setOf(PaymentStatus.WAITING_CONFIRMATION, PaymentStatus.NEEDS_REVIEW, PaymentStatus.CANCELLED)
        PaymentStatus.WAITING_CONFIRMATION -> to in PaymentIntent.TERMINAL
        else -> false
    }

    fun total(rows: List<PaymentIntent>): Money? = try {
        Money(rows.fold(0L) { n, row -> Math.addExact(n, row.amount.paise) })
    } catch (_: ArithmeticException) { null }
}

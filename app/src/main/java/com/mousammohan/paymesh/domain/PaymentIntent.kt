package com.mousammohan.paymesh.domain

import java.util.UUID
import java.security.SecureRandom

enum class PaymentStatus {
    DRAFT, QUEUED, INITIATING, IN_PROGRESS, WAITING_CONFIRMATION,
    CONFIRMED, FAILED, CANCELLED, NEEDS_REVIEW, UNVERIFIED, MESSAGE_MATCHED
}

/** IVR_123PAY is the only payment rail. SMS/DIAL_STRING remain solely so
 *  old stored records decode; the UI never offers them, and records on a
 *  removed rail decode as IVR_123PAY history. */
enum class HandoffChannel { SMS, DIAL_STRING, IVR_123PAY }
enum class PaymentSource { MANUAL, QR_CAMERA, QR_GALLERY, CONTACT }

data class PaymentIntent(
    val id: String = UUID.randomUUID().toString(),
    val reference: String = ReferenceGenerator.next(),
    val payee: String,
    val payeeName: String = "",
    val amount: Money,
    val note: String = "",
    val channel: HandoffChannel = HandoffChannel.IVR_123PAY,
    val source: PaymentSource = PaymentSource.MANUAL,
    val status: PaymentStatus = PaymentStatus.DRAFT,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = createdAtMillis,
    val failureReason: String? = null,
    val bankReference: String? = null,
    val confirmationExcerpt: String? = null,
    val qrReference: String = "",
    val merchantCode: String = "",
    val manuallyConfirmed: Boolean = false,
    // Older builds allowed pasted messages to set CONFIRMED without provenance.
    val receivedSmsMatch: Boolean = false,
    val bankName: String = "",
) {
    val displayStatus: PaymentStatus get() =
        if (status == PaymentStatus.CONFIRMED && (!receivedSmsMatch || manuallyConfirmed))
            PaymentStatus.UNVERIFIED else status
    val isPending: Boolean get() = status in PENDING
    /** Pending past the confirmation window+grace: after a restart this must
     *  become NEEDS_REVIEW, never success. */
    fun isStalePending(nowMillis: Long, windowMillis: Long, graceMillis: Long): Boolean =
        isPending && nowMillis - updatedAtMillis > windowMillis + graceMillis
    val isTerminal: Boolean get() = status in TERMINAL
    fun withStatus(s: PaymentStatus, reason: String? = failureReason): PaymentIntent =
        copy(status = s, failureReason = reason, updatedAtMillis = System.currentTimeMillis())
    fun queued() = withStatus(PaymentStatus.QUEUED)
    fun handedOff() = withStatus(PaymentStatus.WAITING_CONFIRMATION)
    fun confirmed(bankRef: String? = bankReference, excerpt: String? = confirmationExcerpt) =
        copy(status = PaymentStatus.CONFIRMED, bankReference = bankRef,
            confirmationExcerpt = excerpt, updatedAtMillis = System.currentTimeMillis())
    fun failed(reason: String) = withStatus(PaymentStatus.FAILED, reason)
    fun cancelled() = withStatus(PaymentStatus.CANCELLED)
    companion object {
        val PENDING = setOf(PaymentStatus.QUEUED, PaymentStatus.INITIATING,
            PaymentStatus.IN_PROGRESS, PaymentStatus.WAITING_CONFIRMATION)
        val TERMINAL = setOf(PaymentStatus.CONFIRMED, PaymentStatus.MESSAGE_MATCHED, PaymentStatus.FAILED,
            PaymentStatus.CANCELLED, PaymentStatus.NEEDS_REVIEW, PaymentStatus.UNVERIFIED)
    }
}

object ReferenceGenerator {
    private const val ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789"
    private val random = SecureRandom()
    fun next(): String {
        val body = (1..6).map { ALPHABET[random.nextInt(ALPHABET.length)] }.joinToString("")
        return "PM-$body"
    }
}

package com.mousammohan.paymesh.sms

import android.content.Context
import com.mousammohan.paymesh.data.PayMeshRepository
import com.mousammohan.paymesh.domain.PaymentIntent
import com.mousammohan.paymesh.domain.PaymentStatus
import java.io.IOException

object SmsIngestion {
    suspend fun incoming(repo: PayMeshRepository, id: String, sender: String, body: String,
                         sentAt: Long): PaymentIntent? {
        if (body.length !in 1..4096 || !MessageReview.knownSender(sender)) return null
        return repo.finish(id, automatic = true, fingerprint = ConfirmationParser.fingerprint(sender, body)) { row ->
            val now = System.currentTimeMillis()
            if (sentAt !in row.updatedAtMillis..now || !MessageReview.matchesBank(sender, row.bankName) ||
                MessageReview.problem(sender, body, row, now) != null) return@finish null
            val match = MessageReview.automatic(row, body, now, sentAt) ?: return@finish null
            if (!match.receivedSmsMatch || match.status != PaymentStatus.CONFIRMED) return@finish null
            // SMS headers are forgeable. Preserve evidence without claiming settlement.
            match.copy(status = PaymentStatus.MESSAGE_MATCHED, confirmationExcerpt = "Incoming SMS matched · Verify with bank")
        }
    }

    suspend fun match(repo: PayMeshRepository, id: String, sender: String, body: String): PaymentIntent? =
        repo.finish(id, fingerprint = ConfirmationParser.fingerprint(sender, body)) { row ->
            if (MessageReview.problem(sender, body, row, System.currentTimeMillis()) != null) return@finish null
            val result = ConfirmationParser.parse(body) as ConfirmationResult.Success
            row.withStatus(PaymentStatus.MESSAGE_MATCHED).copy(
                bankReference = result.bankReference,
                confirmationExcerpt = "Sender supplied: ${sender.trim().uppercase()} · ${row.amount.display()} · Verify with bank",
            )
        }

    suspend fun cancelPending(context: Context, intentId: String) {
        PayMeshRepository(context).finish(intentId) { it.withStatus(PaymentStatus.CANCELLED) }
    }
}

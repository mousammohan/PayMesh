package com.mousammohan.paymesh.sms

import android.content.Context
import com.mousammohan.paymesh.data.PayMeshRepository
import com.mousammohan.paymesh.domain.PaymentIntent
import com.mousammohan.paymesh.domain.PaymentStatus
import java.io.IOException

object SmsIngestion {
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

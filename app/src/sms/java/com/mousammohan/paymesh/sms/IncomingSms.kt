package com.mousammohan.paymesh.sms

import android.content.Context
import com.mousammohan.paymesh.data.PayMeshRepository
import com.mousammohan.paymesh.domain.PaymentIntent
import com.mousammohan.paymesh.domain.PaymentStatus
import com.mousammohan.paymesh.notify.ResultNotifier
import java.io.IOException

object IncomingSms {
    suspend fun ingest(context: Context, sender: String, body: String, sentAt: Long = System.currentTimeMillis()): Boolean {
        if (!MessageReview.knownSender(sender) || body.length !in 1..4096) return false
        val repo = PayMeshRepository(context)
        try {
            val id = repo.smsWindowIntentId() ?: return false
            val done = repo.finish(id, automatic = true,
                fingerprint = ConfirmationParser.fingerprint(sender, body)) { row ->
                MessageReview.automatic(row, body, System.currentTimeMillis(), sentAt)
            } ?: return false
            runCatching { ResultNotifier.notifyResult(context, done, repo.currentSettings().vibrateOnResult) }
            return true
        } catch (_: IOException) {
            return false
        }
    }

}

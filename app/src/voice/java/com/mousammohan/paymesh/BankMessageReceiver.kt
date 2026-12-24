package com.mousammohan.paymesh

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.mousammohan.paymesh.data.PayMeshRepository
import com.mousammohan.paymesh.sms.*
import kotlinx.coroutines.*

class BankMessageReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        val app = context.applicationContext
        val token = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                withTimeoutOrNull(8000L) {
                    val repo = PayMeshRepository(app)
                    val id = repo.smsWindowIntentId() ?: return@withTimeoutOrNull
                    val parts = Telephony.Sms.Intents.getMessagesFromIntent(intent) ?: return@withTimeoutOrNull
                    val sender = parts.firstOrNull()?.originatingAddress ?: return@withTimeoutOrNull
                    if (!MessageReview.knownSender(sender) || parts.size > 32 ||
                        parts.any { it.originatingAddress != sender || it.messageBody == null }) return@withTimeoutOrNull
                    SmsIngestion.incoming(repo, id, sender, parts.joinToString("") { it.messageBody },
                        parts.minOf { it.timestampMillis })
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Malformed broadcast or inaccessible storage. Leave the record pending.
            } finally {
                token.finish()
            }
        }
    }
}

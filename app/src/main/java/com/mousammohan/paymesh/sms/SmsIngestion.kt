package com.mousammohan.paymesh.sms

import android.content.Context
import com.mousammohan.paymesh.data.PayMeshRepository
import com.mousammohan.paymesh.domain.PaymentStatus
import com.mousammohan.paymesh.notify.ResultNotifier

/**
 * The one path from an incoming SMS to a payment outcome.
 * Success requires: open window, no duplicate, a money-moved verb, and an
 * amount matching the pending payment to the paise. Anything else leaves
 * the window open for the real confirmation.
 */
object SmsIngestion {

    suspend fun ingest(context: Context, sender: String, body: String): Boolean {
        val repo = PayMeshRepository(context)
        if (!ConfirmationParser.isPlausibleBankSender(sender)) return false
        val windowId = repo.smsWindowIntentId() ?: return false
        if (!repo.claimSms(ConfirmationParser.fingerprint(sender, body))) return false
        val intent = repo.currentIntents().firstOrNull { it.id == windowId } ?: return false
        if (!intent.isPending) return false

        return when (val result = ConfirmationParser.parse(body)) {
            is ConfirmationResult.Success -> {
                if (result.amount == null || result.amount.paise != intent.amount.paise) {
                    false // not this payment's confirmation; window stays open
                } else if (result.bankReference != null &&
                    !repo.claimSms("rrn:" + result.bankReference)
                ) {
                    false // replayed confirmation reference; never confirm twice
                } else {
                    val done = intent.confirmed(result.bankReference, ConfirmationParser.excerpt(result))
                        .copy(payeeName = intent.payeeName.ifBlank { result.payeeName.orEmpty() })
                    repo.saveIntent(done)
                    repo.closeSmsWindow()
                    ResultNotifier.notifyResult(context, done, repo.currentSettings().vibrateOnResult)
                    true
                }
            }
            is ConfirmationResult.Failure -> {
                if (result.amount != null && result.amount.paise != intent.amount.paise) {
                    false
                } else {
                    val done = intent.failed(result.reason)
                    repo.saveIntent(done)
                    repo.closeSmsWindow()
                    ResultNotifier.notifyResult(context, done, repo.currentSettings().vibrateOnResult)
                    true
                }
            }
            else -> false
        }
    }

    /** Paste-a-confirmation path, same amount rule, no window needed. */
    suspend fun ingestPasted(context: Context, intentId: String, body: String): String {
        val repo = PayMeshRepository(context)
        val intent = repo.currentIntents().firstOrNull { it.id == intentId }
            ?: return "Payment not found"
        return when (val result = ConfirmationParser.parse(body)) {
            is ConfirmationResult.Success -> {
                if (result.amount?.paise != intent.amount.paise) {
                    "Amount in that message does not match ${intent.amount.display()}, so nothing was marked paid."
                } else {
                    repo.saveIntent(intent.confirmed(result.bankReference, ConfirmationParser.excerpt(result)))
                    repo.closeSmsWindow()
                    "Bank confirmation matched. Marked confirmed."
                }
            }
            is ConfirmationResult.Failure -> {
                repo.saveIntent(intent.failed(result.reason)); repo.closeSmsWindow()
                "Bank reported a failure. Marked failed."
            }
            ConfirmationResult.IncomingOrUnrelated ->
                "That looks like money coming in, not this payment going out."
            ConfirmationResult.Unrecognised ->
                "Could not recognise a bank confirmation in that text."
        }
    }

    suspend fun cancelPending(context: Context, intentId: String) {
        val repo = PayMeshRepository(context)
        val intent = repo.currentIntents().firstOrNull { it.id == intentId } ?: return
        if (intent.isPending) repo.saveIntent(intent.withStatus(PaymentStatus.CANCELLED))
        repo.closeSmsWindow()
    }
}

package com.mousammohan.paymesh.notify

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.core.app.NotificationCompat
import com.mousammohan.paymesh.MainActivity
import com.mousammohan.paymesh.domain.PaymentIntent
import com.mousammohan.paymesh.domain.PaymentStatus

object ResultNotifier {
    private const val CHANNEL_ID = "paymesh_results"

    fun notifyResult(context: Context, intent: PaymentIntent, vibrate: Boolean) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Payment results", NotificationManager.IMPORTANCE_HIGH)
                    .apply { description = "Bank-confirmed payment outcomes" }
            )
        }
        val title = when (intent.status) {
            PaymentStatus.CONFIRMED -> "Payment confirmed by your bank"
            PaymentStatus.FAILED -> "Payment failed"
            else -> "Payment update"
        }
        val body = "${intent.amount.display()} to ${intent.payeeName.ifBlank { intent.payee }}"
        val open = PendingIntent.getActivity(
            context, intent.id.hashCode(),
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(MainActivity.EXTRA_INTENT_ID, intent.id)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_phone_call)
            .setContentTitle(title).setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true).setContentIntent(open)
            .build()
        runCatching { manager.notify(intent.id.hashCode(), notification) }
        if (vibrate) {
            runCatching {
                val vibrator = context.getSystemService(Vibrator::class.java)
                vibrator?.vibrate(VibrationEffect.createOneShot(180, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        }
    }
}

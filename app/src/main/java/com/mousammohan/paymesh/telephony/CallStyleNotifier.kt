package com.mousammohan.paymesh.telephony

import android.app.*
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.Person
import com.mousammohan.paymesh.R

object CallStyleNotifier {
    private const val FLAGS = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    fun open(context: Context) = Intent(context, ExternalDialActivity::class.java)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)

    fun openPayment(context: Context): Intent = Intent()
        .setClassName(context, "com.mousammohan.paymesh.MainActivity")
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)

    fun build(context: Context, state: CallUiState): Notification {
        val nm = requireNotNull(context.getSystemService(NotificationManager::class.java))
        // Suppress ringing sound & full-screen popup on PayMesh payment calls/callbacks:
        // backend dialer runs silently while MainActivity shows Processing only.
        val silentPayment = state.paymentCall || state.autoAnswered || PaymentCallAssist.isWaitingForCallback()
        val ringing = state.phase == VoicePhase.RINGING && !silentPayment
        val channel = if (ringing) "incoming" else "ongoing"
        nm.createNotificationChannel(NotificationChannel(channel,
            if (ringing) "Incoming calls" else "Current call",
            if (ringing) NotificationManager.IMPORTANCE_HIGH else NotificationManager.IMPORTANCE_LOW
        ).apply {
            if (ringing) {
                setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE),
                    AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE).build())
                enableVibration(true)
            } else {
                setSound(null, null)
                enableVibration(false)
            }
        })
        fun action(name: String) = PendingIntent.getBroadcast(context, 0,
            Intent(context, CallNotificationActionReceiver::class.java)
                .setAction(name).setIdentifier(state.id).putExtra("token", state.id), FLAGS)
        val targetIntent = if (silentPayment) openPayment(context) else open(context)
        val open = PendingIntent.getActivity(context, 0, targetIntent, FLAGS)
        val person = Person.Builder().setName(if (silentPayment) "PayMesh bank call" else state.number).build()
        val style = if (ringing) NotificationCompat.CallStyle.forIncomingCall(person,
            action("decline"), action("answer"))
        else NotificationCompat.CallStyle.forOngoingCall(person, action("end"))
        val builder = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setContentIntent(open).setStyle(style).setOngoing(true).setOnlyAlertOnce(true)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
        if (silentPayment) builder.setContentText("Processing 123PAY call inside PayMesh")
        else if (state.incoming) builder.setContentText(if (state.autoAnswered) AUTO_NOTICE else CALLER_WARNING)
        if (ringing && (Build.VERSION.SDK_INT < 34 || nm.canUseFullScreenIntent()))
            builder.setFullScreenIntent(open, true)
        return builder.build().apply {
            if (ringing) flags = flags or Notification.FLAG_INSISTENT
        }
    }
}

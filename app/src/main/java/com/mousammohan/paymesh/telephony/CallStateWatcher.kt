package com.mousammohan.paymesh.telephony

import android.content.Context
import android.os.Build
import android.telephony.PhoneStateListener
import android.telephony.TelephonyCallback
import android.telephony.TelephonyManager


enum class CallPhase { IDLE, RINGING, OFFHOOK }

/**
 * Watches call state so the guide can react. A call ending is never treated
 * as a payment confirmation; only the bank SMS decides the outcome.
 */
class CallStateWatcher(context: Context, private val onPhase: (CallPhase) -> Unit) {
    private val executor = context.mainExecutor
    private val telephony = context.getSystemService(TelephonyManager::class.java)
    private var callback: TelephonyCallback? = null
    @Suppress("DEPRECATION")
    private var listener: PhoneStateListener? = null

    fun start() {
        if (listener != null || callback != null) return
        val tm = telephony ?: return
        if (Build.VERSION.SDK_INT >= 31) {
            val cb = object : TelephonyCallback(), TelephonyCallback.CallStateListener {
                override fun onCallStateChanged(state: Int) = onPhase(map(state))
            }
            callback = cb
            runCatching { tm.registerTelephonyCallback(executor, cb) }
        } else {
            @Suppress("DEPRECATION")
            val l = object : PhoneStateListener() {
                @Deprecated("Deprecated in Java")
                override fun onCallStateChanged(state: Int, phoneNumber: String?) = onPhase(map(state))
            }
            listener = l
            @Suppress("DEPRECATION")
            runCatching { tm.listen(l, PhoneStateListener.LISTEN_CALL_STATE) }
        }
    }

    fun stop() {
        val tm = telephony ?: return
        if (Build.VERSION.SDK_INT >= 31) {
            callback?.let { runCatching { tm.unregisterTelephonyCallback(it) } }
        } else {
            @Suppress("DEPRECATION")
            runCatching { tm.listen(listener, PhoneStateListener.LISTEN_NONE) }
        }
        callback = null; listener = null
    }

    private fun map(state: Int): CallPhase = when (state) {
        TelephonyManager.CALL_STATE_OFFHOOK -> CallPhase.OFFHOOK
        TelephonyManager.CALL_STATE_RINGING -> CallPhase.RINGING
        else -> CallPhase.IDLE
    }
}

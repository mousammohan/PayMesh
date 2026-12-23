package com.mousammohan.paymesh.debug

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.mousammohan.paymesh.sms.SmsIngestion
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Debug builds only: replay a bank SMS through the real ingestion path.
 * adb shell am broadcast -a com.mousammohan.paymesh.DEBUG_SMS \
 *   --es sender AD-HDFCBK --es body 'Rs 250 debited ...'
 * Absent from release builds.
 */
class DebugSmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val sender = intent.getStringExtra("sender") ?: "AD-TESTBK"
        val body = intent.getStringExtra("body") ?: return
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try { SmsIngestion.ingest(context.applicationContext, sender, body) }
            finally { pending.finish() }
        }
    }
}

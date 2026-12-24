package com.mousammohan.paymesh.telephony

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class CallNotificationActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (DialerRoleHelper.isInAppDialerReady(context))
            InAppCallController.act(intent.getStringExtra("token"), intent.action)
    }
}

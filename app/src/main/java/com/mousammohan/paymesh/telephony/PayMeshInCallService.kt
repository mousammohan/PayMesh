@file:Suppress("DEPRECATION")
package com.mousammohan.paymesh.telephony

import android.app.NotificationManager
import android.content.pm.ServiceInfo
import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.InCallService
import com.mousammohan.paymesh.AppForegroundTracker

class PayMeshInCallService : InCallService() {
    private var notificationId = 0
    private var lastToken = ""
    companion object {
        internal var embedded = false
    }
    override fun onCallAdded(call: Call) {
        InAppCallController.attach(this, call)
        if (!AppForegroundTracker.isInForeground || !embedded)
            onBringToForeground(false)
    }
    override fun onBringToForeground(showDialpad: Boolean) {
        if (InAppCallController.state.value.live)
            runCatching { startActivity(CallStyleNotifier.open(this).putExtra("pad", showDialpad)) }
    }
    @Suppress("OVERRIDE_DEPRECATION") // Audio state callback for the Android 10–13 compatibility path.
    override fun onCallAudioStateChanged(audioState: CallAudioState) {
        InAppCallController.audio(audioState)
    }
    override fun onCallRemoved(call: Call) = InAppCallController.detach(call)

    internal fun render(ui: CallUiState) {
        if (!ui.live) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            notificationId = 0
            lastToken = ""
            return
        }
        val id = if (ui.phase == VoicePhase.RINGING) 401 else 402
        val old = notificationId
        if (id == old && lastToken == ui.id && id == 401) return
        val notification = CallStyleNotifier.build(this, ui)
        if (android.os.Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) !=
            android.content.pm.PackageManager.PERMISSION_GRANTED) onBringToForeground(false)
        // Android requires the foreground notification even if the user revoked alerts.
        try {
            startForeground(id, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_PHONE_CALL)
        } catch (_: SecurityException) {
            onBringToForeground(false)
            return
        } catch (_: IllegalStateException) {
            onBringToForeground(false)
            return
        }
        if (old != 0 && old != id) getSystemService(NotificationManager::class.java)?.cancel(old)
        notificationId = id
        lastToken = ui.id
    }
    override fun onDestroy() {
        InAppCallController.clear(this)
        stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }
}

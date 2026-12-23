package com.mousammohan.paymesh.telephony

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PersistableBundle
import com.mousammohan.paymesh.domain.Rails

/** Opens the system dialler / messaging app. The user always confirms there. */
object Dialer {

    fun dialUssd(context: Context, code: String = Rails.USSD_CODE): Boolean = dial(context, code)

    fun dialIvr(context: Context, number: String): Boolean = dial(context, number)

    fun dial(context: Context, number: String): Boolean {
        val uri = Uri.parse("tel:" + Uri.encode(number))
        val intent = Intent(Intent.ACTION_DIAL, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(intent); true }.getOrDefault(false)
    }

    /** Direct call, only used after the user taps Call and permission is granted. */
    fun call(context: Context, number: String): Boolean {
        val uri = Uri.parse("tel:" + Uri.encode(number))
        val intent = Intent(Intent.ACTION_CALL, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(intent); true }.getOrDefault(false)
    }

    fun composeSms(context: Context, gatewayNumber: String, body: String): Boolean {
        val uri = Uri.parse("smsto:" + Uri.encode(gatewayNumber))
        val intent = Intent(Intent.ACTION_SENDTO, uri).apply {
            putExtra("sms_body", body)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(intent); true }.getOrDefault(false)
    }

    /** Copies a payee ID marked sensitive (hidden from clipboard previews on
     *  Android 13+). Callers clear it when the flow ends. */
    fun copyText(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(ClipboardManager::class.java) ?: return
        val clip = ClipData.newPlainText(label, text)
        if (Build.VERSION.SDK_INT >= 33) {
            clip.description.extras = PersistableBundle().apply {
                putBoolean("android.content.extra.IS_SENSITIVE", true)
            }
        }
        clipboard.setPrimaryClip(clip)
    }

    /** Wipes a copied payee ID once the flow ends. */
    fun clearClipboard(context: Context) {
        val clipboard = context.getSystemService(ClipboardManager::class.java) ?: return
        runCatching { clipboard.clearPrimaryClip() }
    }
}

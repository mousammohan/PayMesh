package com.mousammohan.paymesh.telephony

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.PersistableBundle
import com.mousammohan.paymesh.domain.Rails

/** Direct bank-session handoff. With CALL_PHONE granted, Continue dials
 *  straight into the system USSD dialog / in-call screen — no dialler app
 *  opens and there is no extra call tap. The USSD/PIN screen itself is
 *  Android/bank-owned and cannot be embedded in PayMesh; the guide
 *  overlay floats over it. Without permission we fall back to the
 *  prefilled dialler. */
object Dialer {

    fun dialUssd(context: Context, code: String = Rails.USSD_CODE): Boolean = dialDirect(context, code)

    fun dialIvr(context: Context, number: String): Boolean = dialDirect(context, number)

    fun hasCallPermission(context: Context): Boolean =
        context.checkSelfPermission(android.Manifest.permission.CALL_PHONE) ==
            android.content.pm.PackageManager.PERMISSION_GRANTED

    /** One-action: direct call/USSD, no visible dialler. Fallback only
     *  when CALL_PHONE is not granted. */
    fun dialDirect(context: Context, number: String): Boolean =
        if (hasCallPermission(context)) call(context, number) else dial(context, number)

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
    private var owned: Pair<String, String>? = null
    fun copyText(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(ClipboardManager::class.java) ?: return
        val clip = ClipData.newPlainText(label, text)
        val id = java.util.UUID.randomUUID().toString()
        clip.description.extras = PersistableBundle().apply {
            putBoolean("android.content.extra.IS_SENSITIVE", true)
            putString("paymesh.clip", id)
        }
        runCatching { clipboard.setPrimaryClip(clip); owned = id to text }
    }

    /** Wipes a copied payee ID once the flow ends. */
    fun clearClipboard(context: Context) {
        val clipboard = context.getSystemService(ClipboardManager::class.java) ?: return
        val last = owned ?: return
        owned = null
        runCatching {
            val clip = clipboard.primaryClip ?: return
            if (clip.description.extras?.getString("paymesh.clip") == last.first &&
                clip.getItemAt(0).text?.toString() == last.second) clipboard.clearPrimaryClip()
        }
    }
}

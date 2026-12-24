package com.mousammohan.paymesh.telephony

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.telecom.TelecomManager
import com.mousammohan.paymesh.domain.*

object DialerRoleHelper {
    private fun manager(context: Context): RoleManager? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
            context.getSystemService(RoleManager::class.java)?.takeIf { it.isRoleAvailable(RoleManager.ROLE_DIALER) }
        else null

    fun isInAppDialerReady(context: Context) = manager(context)?.isRoleHeld(RoleManager.ROLE_DIALER) == true
    fun buildRoleRequestIntent(context: Context): Intent? =
        manager(context)?.createRequestRoleIntent(RoleManager.ROLE_DIALER)
}

object Dialer {
    @JvmOverloads
    fun service(context: Context, number: String, simSlot: Int = -1): Boolean {
        if (!Rails.canCallService(number)) return false
        return place(context, number, simSlot)
    }

    @JvmOverloads
    fun payment(context: Context, row: PaymentIntent, number: String, simSlot: Int = -1): Boolean {
        val target = BankSession.destination(row, number) ?: return false
        return service(context, target, simSlot)
    }

    // Only called after the user presses Call in the standalone dial pad.
    internal fun manual(context: Context, number: String): Boolean =
        number.matches(Regex("[+]?[0-9*#]{1,40}")) && place(context, number, -1)

    private fun place(context: Context, number: String, slot: Int): Boolean {
        if (context.checkSelfPermission(android.Manifest.permission.CALL_PHONE) !=
            PackageManager.PERMISSION_GRANTED) return false
        val uri = Uri.fromParts("tel", number, null)
        return runCatching {
            if (DialerRoleHelper.isInAppDialerReady(context)) {
                val args = Bundle()
                if (slot >= 0) {
                    val account = SimInfo.resolvePhoneAccountHandle(context, slot) ?: return false
                    args.putParcelable(TelecomManager.EXTRA_PHONE_ACCOUNT_HANDLE, account)
                }
                val telecom = context.getSystemService(TelecomManager::class.java) ?: return false
                telecom.placeCall(uri, args)
            } else context.startActivity(Intent(Intent.ACTION_CALL, uri))
            true
        }.getOrDefault(false)
    }
}

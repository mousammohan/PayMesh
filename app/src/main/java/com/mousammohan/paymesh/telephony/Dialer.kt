package com.mousammohan.paymesh.telephony

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.mousammohan.paymesh.domain.*

object Dialer {
    fun service(context: Context, number: String): Boolean {
        if (!Rails.canCallService(number)) return false
        if (context.checkSelfPermission(android.Manifest.permission.CALL_PHONE) !=
            android.content.pm.PackageManager.PERMISSION_GRANTED) return false
        val call = Intent(Intent.ACTION_CALL, Uri.fromParts("tel", number, null))
        return runCatching { context.startActivity(call); true }.getOrDefault(false)
    }

    fun payment(context: Context, row: PaymentIntent, number: String): Boolean {
        val target = BankSession.destination(row, number) ?: return false
        return service(context, target)
    }
}

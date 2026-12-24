package com.mousammohan.paymesh.telephony

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.telephony.SubscriptionManager
import androidx.core.content.ContextCompat

data class SimCard(
    val slot: Int,
    val carrierName: String,
    val displayName: String,
    val isDefaultVoice: Boolean,
) {
    val label: String get() = "SIM ${slot + 1} · ${carrierName.ifBlank { displayName }}"
}

object SimInfo {
    fun hasPhonePermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE) ==
            PackageManager.PERMISSION_GRANTED

    fun activeSims(context: Context): List<SimCard> {
        if (context.checkSelfPermission(Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) return emptyList()
        val manager = context.getSystemService(SubscriptionManager::class.java) ?: return emptyList()
        return runCatching {
            val defaultVoiceId = SubscriptionManager.getDefaultVoiceSubscriptionId()
            manager.activeSubscriptionInfoList.orEmpty().map { info ->
                SimCard(
                    slot = info.simSlotIndex,
                    carrierName = info.carrierName?.toString().orEmpty(),
                    displayName = info.displayName?.toString().orEmpty(),
                    isDefaultVoice = info.subscriptionId == defaultVoiceId,
                )
            }.sortedBy { it.slot }
        }.getOrDefault(emptyList())
    }

    /**
     * Warnings before dialling: a 123PAY call leaves on the default voice
     * SIM, which must be the bank-registered one.
     */
    fun warnings(sims: List<SimCard>, selectedSlot: Int): List<String> {
        val warnings = mutableListOf<String>()
        val selected = sims.firstOrNull { it.slot == selectedSlot }
        if (selected != null && !selected.isDefaultVoice && sims.size > 1) {
            warnings.add("Calls leave on your default voice SIM, which is not the SIM you selected. " +
                "123PAY must be called from the number registered with your bank.")
        }
        if (sims.isNotEmpty() && selected == null) {
            warnings.add("No active bank SIM selected. Check the registered SIM in the dialler.")
        }
        if (sims.isEmpty()) {
            warnings.add("SIM details unavailable. Make sure you dial from the number registered with your bank.")
        }
        return warnings
    }

    fun resolvePhoneAccountHandle(context: Context, selectedSlot: Int): android.telecom.PhoneAccountHandle? {
        if (!hasPhonePermission(context)) return null
        return runCatching {
            val telecom = context.getSystemService(android.telecom.TelecomManager::class.java)
                ?: return null
            // Dual-SIM fallback: exact slot, else Android's default outgoing
            // account, else the first call-capable account. Never strand the
            // call inside PayMesh for want of a handle; Telecom can still ask
            // via STATE_SELECT_PHONE_ACCOUNT when no account is supplied.
            val exact = if (selectedSlot < 0) null else runCatching {
                val sub = context.getSystemService(SubscriptionManager::class.java)
                    ?.getActiveSubscriptionInfoForSimSlotIndex(selectedSlot)
                val tm = context.getSystemService(android.telephony.TelephonyManager::class.java)
                if (sub == null || tm == null) null
                else telecom.callCapablePhoneAccounts.singleOrNull { account ->
                    if (android.os.Build.VERSION.SDK_INT >= 30)
                        tm.createForPhoneAccountHandle(account)?.subscriptionId == sub.subscriptionId
                    else account.id == sub.subscriptionId.toString() ||
                        (account.id.isNotBlank() && account.id == sub.iccId)
                }
            }.getOrNull()
            exact ?: telecom.getDefaultOutgoingPhoneAccount("tel")
                ?: telecom.callCapablePhoneAccounts.firstOrNull()
        }.getOrNull()
    }
}

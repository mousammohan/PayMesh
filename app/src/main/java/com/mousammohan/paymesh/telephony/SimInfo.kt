package com.mousammohan.paymesh.telephony

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.telephony.SubscriptionManager
import androidx.core.content.ContextCompat
import com.mousammohan.paymesh.domain.Rails

data class SimCard(
    val slot: Int,
    val carrierName: String,
    val displayName: String,
    val isDefaultVoice: Boolean,
) {
    val isJio: Boolean get() = Rails.isJioCarrier(carrierName)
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
     * Warnings before dialling: Jio cannot use *99# USSD, and a 123PAY call
     * leaves on the default voice SIM, which must be the bank-registered one.
     */
    fun warnings(sims: List<SimCard>, selectedSlot: Int, ussd: Boolean): List<String> {
        val warnings = mutableListOf<String>()
        val selected = sims.firstOrNull { it.slot == selectedSlot }
        if (ussd && selected?.isJio == true) {
            warnings.add("*99# USSD does not work on Jio. Use the 123PAY call route instead.")
        }
        if (!ussd && selected != null && !selected.isDefaultVoice && sims.size > 1) {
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
        if (selectedSlot < 0 || !hasPhonePermission(context)) return null
        return runCatching {
            val sub = context.getSystemService(SubscriptionManager::class.java)
                ?.getActiveSubscriptionInfoForSimSlotIndex(selectedSlot) ?: return null
            val tm = context.getSystemService(android.telephony.TelephonyManager::class.java) ?: return null
            val telecom = context.getSystemService(android.telecom.TelecomManager::class.java) ?: return null
            telecom.callCapablePhoneAccounts.singleOrNull { account ->
                if (android.os.Build.VERSION.SDK_INT >= 30)
                    tm.createForPhoneAccountHandle(account)?.subscriptionId == sub.subscriptionId
                else account.id == sub.subscriptionId.toString() ||
                    (account.id.isNotBlank() && account.id == sub.iccId)
            }
        }.getOrNull()
    }
}

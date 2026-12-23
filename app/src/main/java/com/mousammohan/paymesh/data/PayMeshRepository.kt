package com.mousammohan.paymesh.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.mousammohan.paymesh.domain.PaymentIntent
import com.mousammohan.paymesh.domain.PaymentStatus
import com.mousammohan.paymesh.domain.Rails
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "paymesh_store")

/**
 * Single local store. History is encrypted at rest; settings are not
 * sensitive. No network, no account, nothing leaves the phone.
 */
class PayMeshRepository(private val context: Context) {
    private val historyKey = stringPreferencesKey("history_enc_v1")
    private val settingsKey = stringPreferencesKey("settings_v1")
    private val windowKey = stringPreferencesKey("sms_window_v1")
    private val claimedKey = stringPreferencesKey("sms_claimed_v1")

    val intents: Flow<List<PaymentIntent>> = context.dataStore.data.map { prefs ->
        val raw = prefs[historyKey] ?: return@map emptyList()
        val plain = CryptoBox.decrypt(raw) ?: return@map emptyList()
        IntentCodec.decodeAll(plain).sortedByDescending { it.createdAtMillis }
    }

    val settings: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        IntentCodec.decodeSettings(prefs[settingsKey].orEmpty())
    }

    suspend fun currentIntents(): List<PaymentIntent> = intents.first()
    suspend fun currentSettings(): AppSettings = settings.first()

    suspend fun saveIntent(intent: PaymentIntent) {
        val all = currentIntents().toMutableList()
        val idx = all.indexOfFirst { it.id == intent.id }
        if (idx >= 0) all[idx] = intent else all.add(intent)
        writeHistory(all)
    }

    suspend fun deleteIntent(id: String) =
        writeHistory(currentIntents().filterNot { it.id == id })

    suspend fun clearHistory() = writeHistory(emptyList())

    suspend fun clearAllData() {
        context.dataStore.edit { it.clear() }
    }

    private suspend fun writeHistory(all: List<PaymentIntent>) {
        val encrypted = CryptoBox.encrypt(IntentCodec.encodeAll(all)) ?: return
        context.dataStore.edit { it[historyKey] = encrypted }
    }

    suspend fun updateSettings(transform: (AppSettings) -> AppSettings) {
        val next = transform(currentSettings())
        context.dataStore.edit { it[settingsKey] = IntentCodec.encodeSettings(next) }
    }

    /** SMS confirmation window: only messages arriving inside it are eligible. */
    suspend fun openSmsWindow(intentId: String) {
        val until = System.currentTimeMillis() + Rails.CONFIRMATION_WINDOW_MILLIS +
            Rails.CONFIRMATION_GRACE_MILLIS
        context.dataStore.edit { it[windowKey] = "$intentId|$until" }
    }

    suspend fun closeSmsWindow() {
        context.dataStore.edit { it.remove(windowKey) }
    }

    /** Returns the intent id the window belongs to, if still open. */
    suspend fun smsWindowIntentId(): String? {
        val raw = context.dataStore.data.first()[windowKey] ?: return null
        val parts = raw.split("|")
        if (parts.size != 2) return null
        val until = parts[1].toLongOrNull() ?: return null
        return if (System.currentTimeMillis() <= until) parts[0] else null
    }

    /** Dedup: claim a normalised SMS fingerprint once. */
    suspend fun claimSms(fingerprint: String): Boolean {
        val prefs = context.dataStore.data.first()
        val claimed = prefs[claimedKey]?.split("\n")?.filter { it.isNotBlank() } ?: emptyList()
        if (fingerprint in claimed) return false
        val next = (claimed + fingerprint).takeLast(50).joinToString("\n")
        context.dataStore.edit { it[claimedKey] = next }
        return true
    }

    /** Stale pending rows from a killed process become NEEDS_REVIEW, never success. */
    suspend fun reconcileStalePending() {
        val now = System.currentTimeMillis()
        val all = currentIntents()
        var changed = false
        val next = all.map { intent ->
            if (intent.isPending &&
                now - intent.updatedAtMillis > Rails.CONFIRMATION_WINDOW_MILLIS + Rails.CONFIRMATION_GRACE_MILLIS
            ) {
                changed = true
                intent.withStatus(PaymentStatus.NEEDS_REVIEW,
                    "No bank confirmation arrived. Check your bank before paying again.")
            } else intent
        }
        if (changed) writeHistory(next)
    }
}

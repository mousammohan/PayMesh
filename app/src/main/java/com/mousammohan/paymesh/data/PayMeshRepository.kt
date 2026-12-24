package com.mousammohan.paymesh.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.MutablePreferences
import java.io.IOException
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.mousammohan.paymesh.domain.PaymentIntent
import com.mousammohan.paymesh.domain.PaymentStatus
import com.mousammohan.paymesh.domain.PaymentRules
import kotlinx.coroutines.flow.distinctUntilChanged
import com.mousammohan.paymesh.domain.Rails
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "paymesh_store")

/**
 * Single local store. History is encrypted at rest; settings are not
 * sensitive. No network, no account, nothing leaves the phone.
 */
class PayMeshRepository internal constructor(
    private val preferences: androidx.datastore.core.DataStore<Preferences>,
    private val encrypt: (String) -> String?,
    private val decrypt: (String) -> String,
) {
    constructor(context: Context) : this(context.dataStore, CryptoBox::encrypt, CryptoBox::decrypt)
    private val historyKey = stringPreferencesKey("history_enc_v1")
    private val settingsKey = stringPreferencesKey("settings_v1")
    private val windowKey = stringPreferencesKey("opt_in_sms_window_v2")
    private val claimedKey = stringPreferencesKey("sms_claimed_v1")

    private val encryptedClaims = stringPreferencesKey("claims_enc_v2")

    private fun history(prefs: Preferences): List<PaymentIntent> {
        val raw = prefs[historyKey] ?: return emptyList()
        val plain = decrypt(raw)
        if (plain.isBlank()) throw IOException("Empty encrypted record")
        return IntentCodec.decodeAll(plain).sortedByDescending { it.createdAtMillis }
    }

    private fun store(prefs: MutablePreferences, rows: List<PaymentIntent>) {
        prefs[historyKey] = encrypt(IntentCodec.encodeAll(rows))
            ?: throw IOException("History encryption failed")
    }

    val intents: Flow<List<PaymentIntent>> = preferences.data.distinctUntilChanged { a, b -> a[historyKey] == b[historyKey] }.map(::history).flowOn(Dispatchers.IO)

    val settings: Flow<AppSettings> = preferences.data.map { prefs ->
        IntentCodec.decodeSettings(prefs[settingsKey]?.also { if (it.isBlank()) throw IOException("Empty settings") }.orEmpty())
    }

    suspend fun currentIntents(): List<PaymentIntent> = intents.first()
    suspend fun currentSettings(): AppSettings = settings.first()

    suspend fun begin(payment: PaymentIntent): PaymentIntent? {
        var queued: PaymentIntent? = null
        preferences.edit { prefs ->
            val rows = history(prefs)
            val next = PaymentRules.prepare(payment, rows) ?: return@edit
            store(prefs, rows + next)
            queued = next
        }
        return queued
    }

    suspend fun handoff(id: String, opened: Boolean, auto: Boolean) {
        preferences.edit { prefs ->
            val rows = history(prefs)
            val row = rows.firstOrNull { it.id == id && it.status == PaymentStatus.QUEUED } ?: return@edit
            val next = if (opened) row.handedOff() else
                row.withStatus(PaymentStatus.NEEDS_REVIEW, "Dialler unavailable. No bank session opened.")
            store(prefs, rows.map { if (it.id == id) next else it })
            if (auto && opened) {
                val until = next.updatedAtMillis + Rails.CONFIRMATION_WINDOW_MILLIS + Rails.CONFIRMATION_GRACE_MILLIS
                prefs[windowKey] = "$id|$until"
            }
        }
    }

    suspend fun deleteIntent(id: String) {
        preferences.edit { prefs ->
            val rows = history(prefs)
            if (rows.any { it.id == id && it.isPending }) throw IOException("Payment pending")
            store(prefs, rows.filterNot { it.id == id })
            if (prefs[windowKey]?.substringBefore('|') == id) prefs.remove(windowKey)
        }
    }

    suspend fun clearHistory() {
        preferences.edit { if (history(it).any { row -> row.isPending }) throw IOException("Payment pending")
            it.remove(historyKey); it.remove(windowKey) }
    }

    suspend fun clearAllData() {
        preferences.edit { if (history(it).any { row -> row.isPending }) throw IOException("Payment pending")
            it.clear() }
    }

    suspend fun updateSettings(transform: (AppSettings) -> AppSettings) {
        preferences.edit { prefs ->
            val current = IntentCodec.decodeSettings(prefs[settingsKey]?.also { if (it.isBlank()) throw IOException("Empty settings") }.orEmpty())
            prefs[settingsKey] = IntentCodec.encodeSettings(transform(current).afterChange(current))
        }
    }

    suspend fun stopMatching(id: String) {
        preferences.edit { prefs ->
            if (prefs[windowKey]?.substringBefore('|') == id) prefs.remove(windowKey)
        }
    }

    /** Returns the intent id the window belongs to, if still open. */
    suspend fun smsWindowIntentId(): String? {
        val raw = preferences.data.first()[windowKey] ?: return null
        val parts = raw.split("|")
        if (parts.size != 2) return null
        val until = parts[1].toLongOrNull() ?: return null
        return if (System.currentTimeMillis() <= until) parts[0] else null
    }

    /** Validate against the latest row and commit the result and replay guard together. */
    suspend fun finish(id: String, automatic: Boolean = false, fingerprint: String? = null,
                       change: (PaymentIntent) -> PaymentIntent?): PaymentIntent? {
        var saved: PaymentIntent? = null
        preferences.edit { prefs ->
            val rows = history(prefs)
            val row = rows.firstOrNull { it.id == id && it.isPending } ?: return@edit
            val active = prefs[windowKey]?.substringBefore('|') == id
            if (automatic && (!active || (prefs[windowKey]?.substringAfter('|')?.toLongOrNull() ?: 0) < System.currentTimeMillis())) return@edit
            val next = change(row) ?: return@edit
            if (!PaymentRules.allowed(row.status, next.status) || !next.isTerminal || row.id != next.id) return@edit
            val ref = next.bankReference?.uppercase()
            if (ref != null || fingerprint != null) {
                val claims = prefs[encryptedClaims]?.let {
                    decrypt(it)
                } ?: prefs[claimedKey].orEmpty()
                val keys = listOfNotNull(ref?.let { "rrn:$it" }, fingerprint)
                if ((ref != null && rows.any { it.bankReference.equals(ref, true) }) ||
                    claims.lines().any { old -> keys.any { it.equals(old, true) } }) return@edit
                prefs[encryptedClaims] = encrypt((claims.lines() + keys).takeLast(1000).joinToString("\n"))
                    ?: throw IOException("Replay protection unavailable")
                prefs.remove(claimedKey)
            }
            store(prefs, rows.map { if (it.id == id) next else it })
            if (active) prefs.remove(windowKey)
            saved = next
        }
        return saved
    }

    suspend fun reconcileStalePending() {
        preferences.edit { prefs ->
            val now = System.currentTimeMillis()
            val rows = history(prefs)
            val next = rows.map {
                if (it.isStalePending(now, Rails.CONFIRMATION_WINDOW_MILLIS, Rails.CONFIRMATION_GRACE_MILLIS))
                    it.withStatus(PaymentStatus.NEEDS_REVIEW, "Check your bank before paying again.")
                else it
            }
            if (rows != next) store(prefs, next)
            if (next.none { it.isPending && it.id == prefs[windowKey]?.substringBefore('|') }) prefs.remove(windowKey)
        }
    }
}

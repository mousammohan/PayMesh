package com.mousammohan.paymesh.data

import com.mousammohan.paymesh.domain.HandoffChannel
import com.mousammohan.paymesh.domain.Money
import com.mousammohan.paymesh.domain.PaymentIntent
import com.mousammohan.paymesh.domain.PaymentSource
import com.mousammohan.paymesh.domain.PaymentStatus
import org.json.JSONArray
import org.json.JSONObject

/** Plain JSON codec for local storage. Never stores a PIN or raw SMS body. */
object IntentCodec {
    /** Storage schema. Bump only with a decode path for older versions. */
    const val SCHEMA_VERSION = 1

    fun encodeAll(intents: List<PaymentIntent>): String {
        val arr = JSONArray()
        intents.forEach { arr.put(encode(it)) }
        return JSONObject().apply {
            put("schema", SCHEMA_VERSION); put("intents", arr)
        }.toString()
    }
    fun decodeAll(text: String): List<PaymentIntent> {
        if (text.isBlank()) return emptyList()
        // Current: {"schema":1,"intents":[...]}. Legacy: bare [...] array.
        val arr = if (text.trimStart().startsWith("{")) {
            runCatching { JSONObject(text).optJSONArray("intents") }.getOrNull()
                ?: return emptyList()
        } else {
            runCatching { JSONArray(text) }.getOrNull() ?: return emptyList()
        }
        return (0 until arr.length()).mapNotNull { i ->
            runCatching { decode(arr.getJSONObject(i)) }.getOrNull()
        }
    }
    private fun encode(i: PaymentIntent): JSONObject = JSONObject().apply {
        put("id", i.id); put("ref", i.reference); put("payee", i.payee)
        put("payeeName", i.payeeName); put("paise", i.amount.paise); put("note", i.note)
        put("channel", i.channel.name); put("source", i.source.name); put("status", i.status.name)
        put("created", i.createdAtMillis); put("updated", i.updatedAtMillis)
        put("failure", i.failureReason ?: JSONObject.NULL)
        put("bankRef", i.bankReference ?: JSONObject.NULL)
        put("excerpt", i.confirmationExcerpt ?: JSONObject.NULL)
        put("manual", i.manuallyConfirmed)
    }
    private fun decode(o: JSONObject): PaymentIntent = PaymentIntent(
        id = o.getString("id"), reference = o.getString("ref"), payee = o.getString("payee"),
        payeeName = o.optString("payeeName"), amount = Money(o.getLong("paise")),
        note = o.optString("note"),
        channel = enumOr(o.optString("channel"), HandoffChannel.IVR_123PAY),
        source = enumOr(o.optString("source"), PaymentSource.MANUAL),
        status = enumOr(o.optString("status"), PaymentStatus.UNVERIFIED),
        createdAtMillis = o.optLong("created"), updatedAtMillis = o.optLong("updated"),
        failureReason = o.optString("failure").ifBlank { null },
        bankReference = o.optString("bankRef").ifBlank { null },
        confirmationExcerpt = o.optString("excerpt").ifBlank { null },
        manuallyConfirmed = o.optBoolean("manual"),
    )
    private inline fun <reified T : Enum<T>> enumOr(name: String, fallback: T): T =
        enumValues<T>().firstOrNull { it.name == name } ?: fallback

    fun encodeSettings(s: AppSettings): String = JSONObject().apply {
        put("schema", SCHEMA_VERSION)
        put("onboarding", s.onboardingDone); put("disclaimer", s.disclaimerAccepted)
        put("bank", s.bankName); put("sim1", s.primarySimSlot); put("sim2", s.secondarySimSlot)
        put("dualSim", s.dualSimEnabled); put("ussdTested", s.ussdTested); put("ivrTested", s.ivrTested)
        put("skipped", s.setupSkipped); put("ivrNumber", s.ivrNumber); put("ussdCode", s.ussdCode); put("gateway", s.smsGatewayNumber)
        put("theme", s.themeMode.name); put("accent", s.accent.name); put("dynamic", s.dynamicColour)
        put("overlay", s.overlayGuideEnabled); put("lowerVolume", s.lowerCallVolume)
        put("vibrate", s.vibrateOnResult); put("installOptIn", s.installCountOptIn)
        put("launches", s.launchCount)
    }.toString()

    fun decodeSettings(text: String): AppSettings {
        if (text.isBlank()) return AppSettings()
        val o = runCatching { JSONObject(text) }.getOrNull() ?: return AppSettings()
        return AppSettings(
            onboardingDone = o.optBoolean("onboarding"), disclaimerAccepted = o.optBoolean("disclaimer"),
            bankName = o.optString("bank"), primarySimSlot = o.optInt("sim1", -1),
            secondarySimSlot = o.optInt("sim2", -1), dualSimEnabled = o.optBoolean("dualSim"),
            ussdTested = o.optBoolean("ussdTested"), ivrTested = o.optBoolean("ivrTested"),
            setupSkipped = o.optBoolean("skipped"),
            ivrNumber = o.optString("ivrNumber", "08045163666").ifBlank { "08045163666" },
            ussdCode = o.optString("ussdCode", "*99#").ifBlank { "*99#" },
            smsGatewayNumber = o.optString("gateway"),
            themeMode = enumOr(o.optString("theme"), ThemeMode.SYSTEM),
            accent = enumOr(o.optString("accent"), Accent.TEAL),
            dynamicColour = o.optBoolean("dynamic"), overlayGuideEnabled = o.optBoolean("overlay", true),
            lowerCallVolume = o.optBoolean("lowerVolume"), vibrateOnResult = o.optBoolean("vibrate", true),
            installCountOptIn = o.optBoolean("installOptIn"), launchCount = o.optInt("launches"),
        )
    }
}

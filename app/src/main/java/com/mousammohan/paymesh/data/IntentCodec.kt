package com.mousammohan.paymesh.data

import com.mousammohan.paymesh.domain.HandoffChannel
import com.mousammohan.paymesh.domain.Money
import com.mousammohan.paymesh.domain.PaymentIntent
import com.mousammohan.paymesh.domain.PaymentSource
import com.mousammohan.paymesh.domain.PaymentStatus
import java.io.IOException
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
        return guarded {
            val arr = if (text.trimStart().startsWith("[")) JSONArray(text)
                else checkedObject(text).getJSONArray("intents")
            val rows = (0 until arr.length()).map { i ->
                val item = arr.getJSONObject(i)
                for (key in listOf("id", "ref", "payee", "channel", "source", "status")) {
                    require(item.get(key) is String && item.getString(key).isNotBlank())
                }
                for (field in listOf("paise","created","updated")) {
                    require(item.get(field) is Int || item.get(field) is Long)
                }
                require(item.getLong("paise") > 0)
                require(item.getLong("created") >= 0 && item.getLong("updated") >= 0)
                decode(item)
            }
            require(rows.distinctBy { it.id }.size == rows.size)
            rows
        }
    }

    private inline fun <T> guarded(block: () -> T): T = try {
        block()
    } catch (e: IOException) { throw e }
    catch (_: Exception) { throw IOException("Malformed local record") }

    private fun checkedObject(text: String): JSONObject = JSONObject(text).also {
        if (it.has("schema") && it.get("schema").toString() != SCHEMA_VERSION.toString())
            throw IOException("Unsupported local data version")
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
        put("receivedSmsMatch", i.receivedSmsMatch)
        put("bankName", i.bankName)
        put("qrRef", i.qrReference); put("merchant", i.merchantCode)
    }
    private fun decode(o: JSONObject): PaymentIntent = PaymentIntent(
        id = o.getString("id"), reference = o.getString("ref"), payee = o.getString("payee"),
        payeeName = o.optString("payeeName"), amount = Money(o.getLong("paise")),
        note = o.optString("note"),
        channel = enumOr(o.optString("channel"), HandoffChannel.IVR_123PAY),
        source = enumOr(o.optString("source"), PaymentSource.MANUAL),
        status = enumOr(o.optString("status"), PaymentStatus.UNVERIFIED),
        createdAtMillis = o.optLong("created"), updatedAtMillis = o.optLong("updated"),
        failureReason = o.optString("failure").takeUnless { o.isNull("failure") || it.isBlank() },
        bankReference = o.optString("bankRef").takeUnless { o.isNull("bankRef") || it.isBlank() },
        confirmationExcerpt = o.optString("excerpt").takeUnless { o.isNull("excerpt") || it.isBlank() },
        qrReference = o.optString("qrRef"), merchantCode = o.optString("merchant"),
        manuallyConfirmed = o.optBoolean("manual"),
        bankName = o.optString("bankName"),
        receivedSmsMatch = o.opt("receivedSmsMatch") == true,
    )
    private inline fun <reified T : Enum<T>> enumOr(name: String, fallback: T): T =
        if (name.isEmpty()) fallback else enumValueOf<T>(name)

    fun encodeSettings(s: AppSettings): String = JSONObject().apply {
        put("schema", SCHEMA_VERSION)
        put("onboarding", s.onboardingDone); put("disclaimer", s.disclaimerAccepted)
        put("bank", s.bankName); put("sim1", s.primarySimSlot); put("sim2", s.secondarySimSlot)
        put("carrier", s.carrier); put("masked", s.maskAmount); put("limit", s.paymentLimit); put("readUntil", s.readUntil)
        put("dualSim", s.dualSimEnabled); put("ussdTested", s.ussdTested); put("ivrTested", s.ivrTested)
        put("skipped", s.setupSkipped); put("ivrNumber", s.ivrNumber); put("ussdCode", s.ussdCode); put("gateway", s.smsGatewayNumber)
        put("theme", s.themeMode.name); put("accent", s.accent.name); put("dynamic", s.dynamicColour)
        put("overlay", s.overlayGuideEnabled); put("lowerVolume", s.lowerCallVolume)
        put("vibrate", s.vibrateOnResult); put("installOptIn", s.installCountOptIn)
        put("launches", s.launchCount); put("reduceMotion", s.reduceMotion)
    }.toString()

    fun decodeSettings(text: String): AppSettings {
        if (text.isBlank()) return AppSettings()
        return guarded {
            val o = checkedObject(text)
            val defaults = JSONObject(encodeSettings(AppSettings()))
            for (key in defaults.keys()) {
                if (o.has(key)) require(o.get(key).javaClass == defaults.get(key).javaClass)
            }
            AppSettings(
            reduceMotion = o.optBoolean("reduceMotion"),
            onboardingDone = o.optBoolean("onboarding"), disclaimerAccepted = o.optBoolean("disclaimer"),
            bankName = o.optString("bank"), primarySimSlot = o.optInt("sim1", -1),
            carrier = o.optString("carrier"), maskAmount = o.optBoolean("masked"),
            paymentLimit = o.optInt("limit", 5000).coerceIn(500, 5000), readUntil = o.optString("readUntil","0"),
            secondarySimSlot = o.optInt("sim2", -1), dualSimEnabled = o.optBoolean("dualSim"),
            ussdTested = o.optBoolean("ussdTested"), ivrTested = o.optBoolean("ivrTested"),
            setupSkipped = o.optBoolean("skipped"),
            ivrNumber = o.optString("ivrNumber", "08045163666").ifBlank { "08045163666" },
            ussdCode = o.optString("ussdCode", "*99#").ifBlank { "*99#" },
            smsGatewayNumber = o.optString("gateway"),
            themeMode = if (!o.has("reduceMotion") && !o.optBoolean("onboarding") && o.optString("theme") == "SYSTEM")
                ThemeMode.DARK else enumOr(o.optString("theme"), ThemeMode.DARK),
            accent = enumOr(o.optString("accent"), Accent.TEAL),
            dynamicColour = o.optBoolean("dynamic"), overlayGuideEnabled = o.optBoolean("overlay", false),
            lowerCallVolume = o.optBoolean("lowerVolume"), vibrateOnResult = o.optBoolean("vibrate", true),
            installCountOptIn = o.optBoolean("installOptIn"), launchCount = o.optInt("launches"),
        ).also {
                require(it.ussdCode in com.mousammohan.paymesh.domain.Rails.USSD_LANGUAGES.values)
                require(it.ivrNumber in com.mousammohan.paymesh.domain.Rails.IVR_NUMBERS)
            }
        }
    }
}

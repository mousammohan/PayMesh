package com.mousammohan.paymesh.domain

import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.security.SecureRandom

/**
 * Offline PayMesh user-to-user receiving identity.
 * Contains ONLY identity fields needed to identify a PayMesh user and autofill
 * recipient details — NEVER stores or encodes UPI PIN, account numbers, OTP, or credentials.
 */
data class PayMeshIdentity(
    val receiveId: String,
    val displayName: String,
    val mobileDigits: String = "",
) {
    fun encodeQrPayload(): String {
        val cleanName = displayName.trim().ifBlank { "PayMesh User" }.take(40)
        val encName = URLEncoder.encode(cleanName, StandardCharsets.UTF_8.name())
        val base = "$SCHEME://v1?id=${receiveId.uppercase()}&name=$encName"
        val cleanMobile = Rails.normaliseIndianMobile(mobileDigits)
        return if (cleanMobile != null) "$base&num=$cleanMobile" else base
    }

    sealed interface ParseResult {
        data class Valid(val identity: PayMeshIdentity) : ParseResult
        data object OrdinaryUpiQr : ParseResult
        data class Invalid(val reason: String) : ParseResult
    }

    companion object {
        const val SCHEME = "paymesh"
        private const val ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        private val ID_REGEX = Regex("^PM-[A-HJ-NP-Z2-9]{4}-[A-HJ-NP-Z2-9]{4}$")
        private val rng = SecureRandom()

        fun isValidId(id: String): Boolean = ID_REGEX.matches(id.trim().uppercase())

        fun generateReceiveId(): String {
            fun chunk() = buildString(4) {
                repeat(4) { append(ALPHABET[rng.nextInt(ALPHABET.length)]) }
            }
            return "PM-${chunk()}-${chunk()}"
        }

        fun ensureIdentity(
            existingId: String,
            existingName: String,
            existingMobile: String = "",
        ): PayMeshIdentity {
            val id = if (isValidId(existingId)) existingId.uppercase() else generateReceiveId()
            val name = existingName.trim().ifBlank { "PayMesh User" }.take(40)
            val mobile = Rails.normaliseIndianMobile(existingMobile).orEmpty()
            return PayMeshIdentity(receiveId = id, displayName = name, mobileDigits = mobile)
        }

        fun parse(raw: String): ParseResult {
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) return ParseResult.Invalid("QR code is empty")
            if (trimmed.startsWith("upi://", ignoreCase = true)) {
                return ParseResult.OrdinaryUpiQr
            }
            if (!trimmed.startsWith("$SCHEME://v1?", ignoreCase = true)) {
                return ParseResult.Invalid("Not a PayMesh receiving QR code")
            }
            val query = trimmed.substringAfter('?', "")
            val params = mutableMapOf<String, String>()
            query.split('&').forEach { part ->
                val idx = part.indexOf('=')
                if (idx > 0) {
                    val key = part.substring(0, idx).lowercase()
                    val value = runCatching {
                        URLDecoder.decode(part.substring(idx + 1), StandardCharsets.UTF_8.name())
                    }.getOrDefault("")
                    params[key] = value
                }
            }
            val id = params["id"].orEmpty().trim().uppercase()
            if (!isValidId(id)) {
                return ParseResult.Invalid("Invalid PayMesh receiving number")
            }
            val name = params["name"].orEmpty().trim().take(40)
            if (name.isBlank()) {
                return ParseResult.Invalid("Missing recipient display name")
            }
            val num = params["num"].orEmpty().trim()
            val validMobile = if (num.isBlank()) "" else Rails.normaliseIndianMobile(num)
                ?: return ParseResult.Invalid("Invalid mobile number in PayMesh QR")
            return ParseResult.Valid(PayMeshIdentity(receiveId = id, displayName = name, mobileDigits = validMobile))
        }
    }
}

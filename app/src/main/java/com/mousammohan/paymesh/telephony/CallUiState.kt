package com.mousammohan.paymesh.telephony

const val CALLER_WARNING = "Incoming call · Caller ID is unverified"
enum class VoicePhase { IDLE, DIALING, RINGING, ACTIVE, HELD, DISCONNECTED }
enum class ToneDuration(val millis: Long) { STANDARD(180), LONG(240) }
data class CallUiState(
    val id: String = "",
    val phase: VoicePhase = VoicePhase.IDLE,
    val number: String = "Unknown caller",
    val incoming: Boolean = false,
    val muted: Boolean = false,
    val speaker: Boolean = false,
    val toneBusy: Boolean = false,
    val autoAnswered: Boolean = false,
    val accountLabels: List<String> = emptyList(),
    val paymentCall: Boolean = false,
    val audioBoosted: Boolean = false,
    val volumePercent: Int = 0
) {
    val live get() = phase != VoicePhase.IDLE && phase != VoicePhase.DISCONNECTED
    fun acceptsTone(key: Char) = phase == VoicePhase.ACTIVE && !toneBusy &&
        (key in '0'..'9' || key == '*' || key == '#')
    fun allows(token: String?, action: String?): Boolean =
        live && id.isNotEmpty() && token == id && when (action) {
            "answer", "decline" -> phase == VoicePhase.RINGING
            "end" -> phase != VoicePhase.RINGING
            "resume" -> phase == VoicePhase.HELD
            else -> false
        }
}

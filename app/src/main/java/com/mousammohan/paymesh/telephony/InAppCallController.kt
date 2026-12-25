@file:Suppress("DEPRECATION")
package com.mousammohan.paymesh.telephony

import android.content.Context
import android.media.AudioManager
import android.os.Build
import android.os.OutcomeReceiver
import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.CallEndpoint
import android.telecom.CallEndpointException
import android.telecom.TelecomManager
import android.telecom.VideoProfile
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import java.util.UUID

fun Call.compatState(): Int = if (Build.VERSION.SDK_INT >= 31) details.state else state

// Telecom callbacks, notification actions and UI events all run on the main thread.
object InAppCallController {
    private val mutable = MutableStateFlow(CallUiState())
    val state = mutable.asStateFlow()
    private val duration = MutableStateFlow(ToneDuration.STANDARD)
    val cadence = duration.asStateFlow()
    private val speedPref = MutableStateFlow(IvrSpeedPreset.STANDARD)
    val ivrSpeed = speedPref.asStateFlow()
    private val answerPref = MutableStateFlow(true)
    private val fillPref = MutableStateFlow(true)
    val autoAnswer = answerPref.asStateFlow()
    val autoFill = fillPref.asStateFlow()
    private fun prefs(context: Context) = context.applicationContext
        .getSharedPreferences("paymesh_dialer_prefs", Context.MODE_PRIVATE)
    fun loadPreferences(context: Context) {
        val p = prefs(context)
        answerPref.value = p.getBoolean("auto_answer_session", true)
        fillPref.value = p.getBoolean("auto_fill_ivr", true)
        disclosurePref.value = p.getBoolean("dialer_disclosure_accepted", false)
        duration.value = ToneDuration.values().firstOrNull { it.name == p.getString("dtmf_cadence", null) }
            ?: ToneDuration.STANDARD
        speedPref.value = IvrSpeedPreset.values().firstOrNull { it.name == p.getString("ivr_speed_preset", null) }
            ?: IvrSpeedPreset.STANDARD
    }
    fun setIvrSpeed(context: Context, preset: IvrSpeedPreset) {
        speedPref.value = preset
        prefs(context).edit().putString("ivr_speed_preset", preset.name).apply()
    }
    private val disclosurePref = MutableStateFlow(false)
    val disclosureAccepted = disclosurePref.asStateFlow()
    fun acceptDisclosure(context: Context) {
        disclosurePref.value = true
        prefs(context).edit().putBoolean("dialer_disclosure_accepted", true).apply()
    }
    fun setAutoAnswer(context: Context, enabled: Boolean) {
        if (!enabled) PaymentCallAssist.reset()
        answerPref.value = enabled
        prefs(context).edit().putBoolean("auto_answer_session", enabled).apply()
    }
    fun setAutoFill(context: Context, enabled: Boolean) {
        if (!enabled) PaymentCallAssist.reset()
        fillPref.value = enabled
        prefs(context).edit().putBoolean("auto_fill_ivr", enabled).apply()
    }
    fun select(context: Context, value: ToneDuration) {
        duration.value = value
        prefs(context).edit().putString("dtmf_cadence", value.name).apply()
    }

    private var service: PayMeshInCallService? = null
    private var availableEndpoints: List<Any> = emptyList()
    private val ids = linkedMapOf<Call, String>()
    private var accounts = emptyList<android.telecom.PhoneAccountHandle>()
    private var selected: Call? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    internal val lock = Mutex()
    internal fun canSend(call: Call) = selected === call && ids.size == 1 &&
        call.compatState() == Call.STATE_ACTIVE && service?.let { DialerRoleHelper.isInAppDialerReady(it) } == true
    private var tone: Job? = null
    private val volumeSnapshot = VolumeSnapshot()
    private var paymentAudioAppliedForId: String = ""
    private var userManuallyMuted = false
    private val callback = object : Call.Callback() {
        override fun onStateChanged(call: Call, state: Int) = refresh()
        override fun onDetailsChanged(call: Call, details: Call.Details) = refresh()
    }

    internal fun attach(owner: PayMeshInCallService, call: Call) {
        if (service !== owner) service?.let { clear(it) }
        service = owner
        if (call !in ids) {
            ids[call] = UUID.randomUUID().toString()
            call.registerCallback(callback)
            PaymentCallAssist.added(owner, call, ids.size == 1)
        }
        refresh()
    }

    internal fun detach(call: Call) {
        if (ids.remove(call) == null) return
        PaymentCallAssist.removed(call)
        call.unregisterCallback(callback)
        refresh()
    }

    internal fun clear(owner: PayMeshInCallService) {
        if (owner !== service) return
        restorePaymentAudio(owner)
        paymentAudioAppliedForId = ""
        userManuallyMuted = false
        service = null
        if (ids.isNotEmpty()) PaymentCallAssist.reset()
        ids.keys.forEach { it.unregisterCallback(callback); PaymentCallAssist.removed(it) }
        ids.clear()
        refresh()
        mutable.value = CallUiState()
    }

    private fun refresh() {
        val calls = ids.keys.filter { it.compatState() !in listOf(Call.STATE_DISCONNECTED, Call.STATE_DISCONNECTING) }
        val next = calls.lastOrNull { it.compatState() == Call.STATE_RINGING }
            ?: calls.lastOrNull { it.compatState() != Call.STATE_HOLDING } ?: calls.lastOrNull()
        if (selected !== next || next?.compatState() != Call.STATE_ACTIVE) tone?.cancel()
        selected = next
        accounts = if (next?.compatState() == Call.STATE_SELECT_PHONE_ACCOUNT)
            next.details.extras?.getParcelableArrayList<android.telecom.PhoneAccountHandle>(
                Call.AVAILABLE_PHONE_ACCOUNTS).orEmpty() else emptyList()
        if (next == null) {
            restorePaymentAudio(service)
            paymentAudioAppliedForId = ""
            userManuallyMuted = false
            availableEndpoints = emptyList()
            mutable.value = CallUiState(phase = VoicePhase.DISCONNECTED)
        } else {
            val details = next.details
            val display = details.handle?.schemeSpecificPart?.takeIf {
                details.handlePresentation == TelecomManager.PRESENTATION_ALLOWED && it.isNotBlank()
            } ?: "Unknown caller"
            val phase = when (next.compatState()) {
                Call.STATE_ACTIVE -> VoicePhase.ACTIVE
                Call.STATE_RINGING -> VoicePhase.RINGING
                Call.STATE_HOLDING -> VoicePhase.HELD
                else -> VoicePhase.DIALING
            }
            val callId = ids.getValue(next)
            val isPayment = PaymentCallAssist.isPaymentCall(next)
            val currentPct = currentVoiceVolumePercent(service)
            mutable.value = CallUiState(
                callId, phase, display,
                details.callDirection == Call.Details.DIRECTION_INCOMING || phase == VoicePhase.RINGING,
                autoAnswered = PaymentCallAssist.answered === next,
                toneBusy = tone?.isActive == true,
                accountLabels = accounts.mapIndexed { index, handle ->
                    val label = runCatching {
                        service?.getSystemService(TelecomManager::class.java)?.getPhoneAccount(handle)?.label
                    }.getOrNull()
                    "Line ${index + 1}" + (label?.let { " · $it" } ?: "")
                },
                paymentCall = isPayment,
                audioBoosted = isPayment && paymentAudioAppliedForId == callId,
                volumePercent = currentPct
            )
            if (isPayment && phase == VoicePhase.ACTIVE) {
                applyPaymentAudio(service, callId)
            }
            audio(service?.callAudioState)
        }
        PaymentCallAssist.update(next, mutable.value.id)
        service?.render(mutable.value)
    }

    internal fun audio(audio: CallAudioState?) {
        if (audio != null && mutable.value.live) {
            val ui = mutable.value
            // Keep bank payment calls unmuted unless user explicitly tapped mute.
            if (ui.paymentCall && ui.phase == VoicePhase.ACTIVE && audio.isMuted && !userManuallyMuted) {
                runCatching { service?.setMuted(false) }
            }
            mutable.update {
                it.copy(
                    muted = audio.isMuted,
                    speaker = audio.route == CallAudioState.ROUTE_SPEAKER,
                    volumePercent = currentVoiceVolumePercent(service)
                )
            }
        }
    }

    private fun currentVoiceVolumePercent(ctx: Context?): Int {
        val am = ctx?.getSystemService(AudioManager::class.java) ?: return 0
        return runCatching {
            val cur = am.getStreamVolume(AudioManager.STREAM_VOICE_CALL)
            val max = am.getStreamMaxVolume(AudioManager.STREAM_VOICE_CALL)
            CallAudioPolicy.volumePercent(cur, max)
        }.getOrDefault(0)
    }

    @androidx.annotation.RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    internal fun endpointsAvailable(endpoints: List<CallEndpoint>) {
        availableEndpoints = endpoints
        val ui = mutable.value
        if (ui.live && ui.paymentCall && ui.phase == VoicePhase.ACTIVE && !ui.speaker) {
            requestSpeakerRoute(service, toSpeaker = true)
        }
    }

    @androidx.annotation.RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    internal fun endpointChanged(endpoint: CallEndpoint) {
        if (!mutable.value.live) return
        val onSpeaker = endpoint.endpointType == CallEndpoint.TYPE_SPEAKER
        mutable.update {
            it.copy(
                speaker = onSpeaker,
                volumePercent = currentVoiceVolumePercent(service)
            )
        }
    }

    @androidx.annotation.RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    internal fun muteChanged(isMuted: Boolean) {
        if (!mutable.value.live) return
        val ui = mutable.value
        if (ui.paymentCall && ui.phase == VoicePhase.ACTIVE && isMuted && !userManuallyMuted) {
            runCatching { service?.setMuted(false) }
        }
        mutable.update {
            it.copy(
                muted = isMuted,
                volumePercent = currentVoiceVolumePercent(service)
            )
        }
    }

    private fun requestSpeakerRoute(owner: PayMeshInCallService?, toSpeaker: Boolean) {
        if (owner == null) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val eps = availableEndpoints.filterIsInstance<CallEndpoint>()
            val target = if (toSpeaker) {
                eps.firstOrNull { it.endpointType == CallEndpoint.TYPE_SPEAKER }
            } else {
                eps.firstOrNull { it.endpointType == CallEndpoint.TYPE_WIRED_HEADSET }
                    ?: eps.firstOrNull { it.endpointType == CallEndpoint.TYPE_BLUETOOTH }
                    ?: eps.firstOrNull { it.endpointType == CallEndpoint.TYPE_EARPIECE }
            }
            if (target != null) {
                runCatching {
                    owner.requestCallEndpointChange(
                        target,
                        owner.mainExecutor,
                        object : OutcomeReceiver<Void, CallEndpointException> {
                            override fun onResult(result: Void?) = Unit
                            override fun onError(error: CallEndpointException) {
                                runCatching {
                                    owner.setAudioRoute(
                                        if (toSpeaker) CallAudioState.ROUTE_SPEAKER
                                        else CallAudioState.ROUTE_WIRED_OR_EARPIECE
                                    )
                                }
                            }
                        }
                    )
                }
                return
            }
        }
        runCatching {
            owner.setAudioRoute(
                if (toSpeaker) CallAudioState.ROUTE_SPEAKER
                else CallAudioState.ROUTE_WIRED_OR_EARPIECE
            )
        }
    }

    private fun applyPaymentAudio(owner: PayMeshInCallService?, callId: String) {
        if (owner == null || paymentAudioAppliedForId == callId) return
        paymentAudioAppliedForId = callId
        userManuallyMuted = false
        runCatching { owner.setMuted(false) }
        requestSpeakerRoute(owner, toSpeaker = true)
        val am = owner.getSystemService(AudioManager::class.java)
        var pct = 0
        if (am != null) {
            runCatching {
                val current = am.getStreamVolume(AudioManager.STREAM_VOICE_CALL)
                val max = am.getStreamMaxVolume(AudioManager.STREAM_VOICE_CALL)
                volumeSnapshot.captureIfAbsent(current)
                val target = CallAudioPolicy.targetVoiceVolume(current, max)
                if (target > current) {
                    am.setStreamVolume(AudioManager.STREAM_VOICE_CALL, target, 0)
                }
                pct = CallAudioPolicy.volumePercent(
                    am.getStreamVolume(AudioManager.STREAM_VOICE_CALL),
                    max
                )
            }
        }
        mutable.update { it.copy(audioBoosted = true, speaker = true, muted = false, volumePercent = pct) }
    }

    private fun restorePaymentAudio(ctx: Context?) {
        val prev = volumeSnapshot.consumeForRestore() ?: return
        val am = ctx?.getSystemService(AudioManager::class.java) ?: return
        runCatching { am.setStreamVolume(AudioManager.STREAM_VOICE_CALL, prev, 0) }
    }

    fun ensureSpeakerAndVolume(id: String) {
        if (id != state.value.id || selected?.compatState() != Call.STATE_ACTIVE) return
        paymentAudioAppliedForId = ""
        applyPaymentAudio(service, id)
    }

    fun act(token: String?, action: String?) {
        val call = selected ?: return
        if (!mutable.value.allows(token, action)) return
        if (action == "end" || action == "decline") PaymentCallAssist.reset()
        val ringing = call.compatState() == Call.STATE_RINGING
        when (action) {
            "answer" -> if (ringing) call.answer(VideoProfile.STATE_AUDIO_ONLY)
            "decline" -> if (ringing) call.reject(false, null)
            "end" -> if (!ringing) call.disconnect()
            "resume" -> if (call.compatState() == Call.STATE_HOLDING) call.unhold()
        }
    }

    fun chooseLine(ui: CallUiState, index: Int) {
        val call = selected ?: return
        if (ui != state.value || call.compatState() != Call.STATE_SELECT_PHONE_ACCOUNT) return
        accounts.getOrNull(index)?.let { call.phoneAccountSelected(it, false) }
    }

    fun mute(id: String) {
        if (id == state.value.id && selected?.compatState() == Call.STATE_ACTIVE) {
            val nextMuted = !state.value.muted
            userManuallyMuted = nextMuted
            service?.setMuted(nextMuted)
        }
    }
    fun speaker(id: String) {
        if (id != state.value.id || selected?.compatState() != Call.STATE_ACTIVE) return
        requestSpeakerRoute(service, toSpeaker = !state.value.speaker)
    }

    // Do not queue key presses. Only the call and duration survive the suspension.
    fun tap(id: String, key: Char) {
        val call = selected ?: return
        if (state.value.id != id || !state.value.acceptsTone(key) ||
            call.compatState() != Call.STATE_ACTIVE || PaymentCallAssist.state.value.filling || !lock.tryLock()) return
        if (runCatching { call.playDtmfTone(key) }.isFailure) {
            lock.unlock()
            return
        }
        mutable.update { it.copy(toneBusy = true) }
        tone = scope.launch {
            try {
                try { delay(duration.value.millis) }
                finally { runCatching { call.stopDtmfTone() } }
                delay(140L)
            } finally {
                lock.unlock()
                mutable.update { it.copy(toneBusy = false) }
            }
        }
    }
}

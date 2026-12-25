package com.mousammohan.paymesh.telephony

import android.app.KeyguardManager
import android.content.Context
import android.os.SystemClock.elapsedRealtime
import android.telecom.*
import com.mousammohan.paymesh.AppForegroundTracker
import com.mousammohan.paymesh.domain.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.withLock
import java.util.UUID

internal const val SESSION_KEY = "com.mousammohan.paymesh.SESSION"
internal const val AUTO_NOTICE = "Auto-answered during active session · Caller ID is unverified"
internal data class AssistUi(val id: String = "", val status: String = "",
    val filling: Boolean = false, val canSkip: Boolean = false, val waiting: Boolean = false)

internal object PaymentCallAssist {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val ui = MutableStateFlow(AssistUi())
    val state = ui.asStateFlow()
    var paymentVisible = false
    private var window: SessionWindow? = null
    private var token: String? = null
    private var destination = ""
    private var outbound: Call? = null
    private var account: PhoneAccountHandle? = null
    private var details: Pair<String, Long>? = null
    private var expiry: Job? = null
    private var fill: Job? = null
    private var gate: CompletableDeferred<Unit>? = null
    private var started = false
    private var completed = false
    var answered: Call? = null
        private set

    fun isPaymentCall(call: Call): Boolean = outbound === call || answered === call
    fun isWaitingForCallback(): Boolean = ui.value.waiting && window != null

    fun arm(context: Context, row: PaymentIntent, number: String): String? {
        reset()
        val ctrl = InAppCallController
        if ((!ctrl.autoAnswer.value && !ctrl.autoFill.value) ||
            !DialerRoleHelper.isInAppDialerReady(context) || ctrl.state.value.live) return null
        destination = BankSession.destination(row, number) ?: return null
        if (!row.payee.matches(Regex("[0-9]{10}")) || row.amount.rupees !in 1..Rails.IVR_APP_CAP_RUPEES) return null
        // Single-use 90s callback window: covers real 123PAY legs up to 30s
        // including after DTMF details finish, then disarms on 1 answer / timeout / cancel.
        window = SessionWindow(
            start = elapsedRealtime(),
            allowAnswer = ctrl.autoAnswer.value,
            windowMs = IvrTimingConfig.CALLBACK_WINDOW_MS,
            maxShortLegMs = IvrTimingConfig.CALLBACK_SHORT_LEG_MS,
            armAfterComplete = true
        )
        token = UUID.randomUUID().toString()
        if (ctrl.autoFill.value) details = row.payee to row.amount.rupees
        expiry = scope.launch { delay(IvrTimingConfig.CALLBACK_WINDOW_MS); reset() }
        return token
    }

    private fun isConference(call: Call): Boolean =
        call.parent != null || call.children.isNotEmpty() || call.details.hasProperty(Call.Details.PROPERTY_CONFERENCE)

    private fun matches(call: Call): Boolean {
        if (isConference(call)) return false
        val d = call.details
        val state = call.compatState()
        val isOutgoing = d.callDirection == Call.Details.DIRECTION_OUTGOING ||
            (d.callDirection != Call.Details.DIRECTION_INCOMING &&
                state in listOf(Call.STATE_DIALING, Call.STATE_CONNECTING, Call.STATE_SELECT_PHONE_ACCOUNT))
        if (!isOutgoing) return false
        val extras = d.intentExtras
        val key = extras?.getString(SESSION_KEY)
            ?: extras?.getBundle(TelecomManager.EXTRA_OUTGOING_CALL_EXTRAS)?.getString(SESSION_KEY)
        val handle = d.handle?.schemeSpecificPart
        val handleOk = CallHandleMatcher.matchesDestination(handle, destination)
        // Primary match: session token matches (handle blank or matches normalized destination).
        if (key != null && key == token && handleOk) return true
        // OEM fallback: some Android 10-14 ROMs strip EXTRA_OUTGOING_CALL_EXTRAS on placeCall().
        // Inside our freshly armed single-use payment window, bind the single outgoing call
        // whose normalized handle matches our 123PAY number (or is blank).
        return token != null && handleOk && !ui.value.waiting
    }

    fun added(service: PayMeshInCallService, call: Call, single: Boolean) {
        val w = window ?: return
        if (!single || !w.valid(elapsedRealtime()) || !DialerRoleHelper.isInAppDialerReady(service)) {
            reset()
            return
        }
        if (outbound == null && !ui.value.waiting && matches(call)) {
            outbound = call
            return
        }
        // Callback may be rerouted to another line/number: eligibility is
        // the armed single-use window, not the account handle or caller ID.
        val eligible = ui.value.waiting && call.compatState() == Call.STATE_RINGING &&
            call.details.callDirection == Call.Details.DIRECTION_INCOMING &&
            AppForegroundTracker.isInForeground && paymentVisible &&
            service.getSystemService(KeyguardManager::class.java)?.isKeyguardLocked == false
        val savedDetails = details
        val answer = w.consume(elapsedRealtime(), eligible)
        reset()
        if (answer && call.compatState() == Call.STATE_RINGING) {
            // Keep answered reference & recovery details so InAppCallController +
            // PayMeshInCallService treat this callback as a silent payment call
            // (Processing UI, auto speaker >= 70%, unmuted, NO system dialer popup).
            answered = call
            details = savedDetails
            runCatching { call.answer(VideoProfile.STATE_AUDIO_ONLY) }.onFailure {
                answered = null
                details = null
            }.onSuccess {
                runCatching {
                    service.startActivity(android.content.Intent()
                        .setClassName(service, "com.mousammohan.paymesh.MainActivity")
                        .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK or
                            android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP))
                }
            }
        }
    }

    fun removed(call: Call) {
        if (answered === call) {
            answered = null
            details = null
            ui.value = AssistUi()
            return
        }
        if (outbound !== call) return
        fill?.cancel()
        outbound = null
        token = null
        destination = ""
        if (window?.finish(elapsedRealtime(), completed) == true) {
            ui.value = AssistUi(status = "Waiting for bank callback · Auto-answer armed", waiting = true)
        } else {
            details = null
            reset()
        }
    }

    fun update(call: Call?, id: String) {
        val bound = outbound ?: return
        if (bound.compatState() in listOf(Call.STATE_DISCONNECTING, Call.STATE_DISCONNECTED)) {
            removed(bound)
            return
        }
        // Keep bound by object identity once matched: OEMs frequently mutate
        // call.details extras/handles mid-call, which must never abort auto-fill.
        if (bound !== call || isConference(bound) || window?.valid(elapsedRealtime()) != true) {
            reset()
            return
        }
        account = bound.details.accountHandle
        if (bound.compatState() != Call.STATE_ACTIVE) {
            if (started) reset()
            return
        }
        window?.active(elapsedRealtime())
        if (started || details == null) return
        started = true
        run(id, null)
    }

    fun reset() {
        expiry?.cancel()
        fill?.cancel()
        window = null
        token = null
        outbound = null
        account = null
        details = null
        destination = ""
        started = false
        completed = false
        gate = null
        ui.value = AssistUi()
    }

    fun stop() {
        fill?.cancel()
        completed = true
        if (ui.value.id.isNotEmpty()) ui.value = AssistUi(ui.value.id, "Stopped · Use the keypad when prompted")
    }

    fun skip(id: String) { if (ui.value.id == id && ui.value.canSkip) gate?.complete(Unit) }

    private suspend fun pause(id: String, text: String, ms: Long) {
        val signal = CompletableDeferred<Unit>()
        gate = signal
        ui.value = AssistUi(id, text, filling = true, canSkip = true)
        try { withTimeoutOrNull(ms) { signal.await() } } finally { gate = null }
    }

    // A manual override cancels the remaining sequence. No automatic retries.
    fun run(id: String, mobileOnly: Boolean?, menuOnly: Boolean = false) {
        val call = outbound ?: answered ?: return
        val values = details ?: return
        val ctrl = InAppCallController
        val isManualRecovery = menuOnly || mobileOnly != null
        if (ctrl.state.value.id != id || !ctrl.canSend(call)) return
        if (!isManualRecovery && !ctrl.autoFill.value) return
        fill?.cancel()
        if (isManualRecovery) completed = true
        fill = scope.launch {
            try {
                suspend fun send(label: String, digits: String) {
                    ui.value = AssistUi(id, label, filling = true)
                    val cadence = ctrl.cadence.value
                    ctrl.lock.withLock {
                        for (digit in digits) {
                            ensureActive()
                            check((outbound === call || answered === call) && ctrl.canSend(call))
                            if (!isManualRecovery) check(ctrl.autoFill.value)
                            try {
                                call.playDtmfTone(digit)
                                delay(cadence.millis)
                            } finally { call.stopDtmfTone() }
                            delay(IvrTimingConfig.INTER_DIGIT_GAP_MS)
                        }
                    }
                }
                if (menuOnly) {
                    send("Sending menu option (1)", "1")
                } else {
                    val timing = ctrl.ivrSpeed.value
                    if (mobileOnly == null) {
                        pause(id, "Listening for bank greeting… Next: menu (1)", timing.greetingWaitMs)
                        send("Sending menu option (1)", "1")
                        pause(id, "Waiting for prompt… Next: mobile number", timing.afterMenuWaitMs)
                    }
                    if (mobileOnly != false) send("Sending recipient mobile", values.first)
                    if (mobileOnly == null) pause(id, "Waiting for prompt… Next: amount", timing.afterMobileWaitMs)
                    if (mobileOnly != true) send("Sending amount", values.second.toString())
                }
                completed = true
                ui.value = AssistUi(id, "Details sent · Listen to bank name & tap when asked for UPI PIN")
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (_: RuntimeException) {
                completed = true
                ui.value = AssistUi(id, "Interrupted · Check the prompt before using the keypad")
            }
        }
    }
}

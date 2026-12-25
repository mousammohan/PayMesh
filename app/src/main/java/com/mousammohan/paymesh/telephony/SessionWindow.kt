package com.mousammohan.paymesh.telephony

// All times use elapsedRealtime. A callback never inherits outbound data.
internal class SessionWindow(
    private val start: Long,
    private val allowAnswer: Boolean,
    private val windowMs: Long = IvrTimingConfig.CALLBACK_WINDOW_MS,
    private val maxShortLegMs: Long = 12_000L,
    private val armAfterComplete: Boolean = false
) {
    private var activeAt: Long? = null
    private var ended = false
    private var armed = false
    fun valid(now: Long) = now - start in 0L until windowMs
    fun active(now: Long) { if (!ended && activeAt == null) activeAt = now }
    fun finish(now: Long, complete: Boolean): Boolean {
        if (ended) return false
        ended = true
        val short = activeAt?.let { now - it in 0L until maxShortLegMs } ?: true
        val eligibleByCompletion = !complete || armAfterComplete
        armed = allowAnswer && eligibleByCompletion && short && valid(now)
        return armed
    }
    fun consume(now: Long, eligible: Boolean): Boolean {
        val allowed = armed && eligible && valid(now)
        armed = false
        return allowed
    }
}

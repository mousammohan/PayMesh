package com.mousammohan.paymesh.telephony

import kotlin.math.ceil

/**
 * Pure, testable audio policy for active 123PAY bank voice calls:
 * - Speaker ON, mic unmuted
 * - Voice call volume raised to at least 70% of device max (never lowered)
 * - Original volume saved once and restored exactly once after the call ends
 */
object CallAudioPolicy {
    const val MIN_VOLUME_FRACTION = 0.70

    fun targetVoiceVolume(
        currentVolume: Int,
        maxVolume: Int,
        minFraction: Double = MIN_VOLUME_FRACTION
    ): Int {
        if (maxVolume <= 0) return 0
        val floor = ceil(maxVolume * minFraction).toInt().coerceIn(0, maxVolume)
        return maxOf(currentVolume.coerceIn(0, maxVolume), floor)
    }

    fun volumePercent(volume: Int, maxVolume: Int): Int {
        if (maxVolume <= 0) return 0
        return ((volume.coerceIn(0, maxVolume) * 100.0) / maxVolume).toInt().coerceIn(0, 100)
    }
}

/** Saves the pre-call voice volume once and yields it exactly once for restore. */
class VolumeSnapshot {
    private var savedVolume: Int? = null
    val hasSaved: Boolean get() = savedVolume != null

    fun captureIfAbsent(currentVolume: Int) {
        if (savedVolume == null && currentVolume >= 0) savedVolume = currentVolume
    }

    fun consumeForRestore(): Int? {
        val value = savedVolume
        savedVolume = null
        return value
    }

    fun clear() {
        savedVolume = null
    }
}

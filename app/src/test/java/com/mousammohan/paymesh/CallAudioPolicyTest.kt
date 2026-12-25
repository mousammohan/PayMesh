package com.mousammohan.paymesh

import com.mousammohan.paymesh.telephony.CallAudioPolicy
import com.mousammohan.paymesh.telephony.VolumeSnapshot
import org.junit.Assert.*
import org.junit.Test

class CallAudioPolicyTest {
    @Test fun targetVolumeRaisesToAtLeast70PercentWithoutLowering() {
        assertEquals(0, CallAudioPolicy.targetVoiceVolume(0, 0))
        // max=15 -> 70% is 10.5 -> ceil = 11
        assertEquals(11, CallAudioPolicy.targetVoiceVolume(2, 15))
        assertEquals(11, CallAudioPolicy.targetVoiceVolume(11, 15))
        assertEquals(14, CallAudioPolicy.targetVoiceVolume(14, 15))
        assertEquals(15, CallAudioPolicy.targetVoiceVolume(15, 15))
        // max=5 -> 70% is 3.5 -> ceil = 4
        assertEquals(4, CallAudioPolicy.targetVoiceVolume(1, 5))
        // max=7 -> 70% is 4.9 -> ceil = 5
        assertEquals(5, CallAudioPolicy.targetVoiceVolume(0, 7))
        // Clamps out-of-range input
        assertEquals(15, CallAudioPolicy.targetVoiceVolume(99, 15))
    }

    @Test fun volumePercentRoundsSafely() {
        assertEquals(0, CallAudioPolicy.volumePercent(0, 0))
        assertEquals(0, CallAudioPolicy.volumePercent(0, 10))
        assertEquals(73, CallAudioPolicy.volumePercent(11, 15))
        assertEquals(100, CallAudioPolicy.volumePercent(20, 15))
    }

    @Test fun volumeSnapshotCapturesOnceAndRestoresOnce() {
        val snap = VolumeSnapshot()
        assertFalse(snap.hasSaved)
        assertNull(snap.consumeForRestore())
        snap.captureIfAbsent(3)
        snap.captureIfAbsent(11) // must not overwrite original 3
        assertTrue(snap.hasSaved)
        assertEquals(3, snap.consumeForRestore())
        assertFalse(snap.hasSaved)
        assertNull(snap.consumeForRestore())
    }
}

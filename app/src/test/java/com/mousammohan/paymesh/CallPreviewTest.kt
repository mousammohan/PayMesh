package com.mousammohan.paymesh

import com.mousammohan.paymesh.domain.CallPreview
import org.junit.Assert.assertEquals
import org.junit.Test

class CallPreviewTest {
    @Test fun previewRequiresManualStepsAndStops() {
        var stage = CallPreview.CONNECT
        val taps = listOf(CallPreview.FIRST, CallPreview.CALLBACK, CallPreview.REVIEW, CallPreview.SECOND)
        for (expected in CallPreview.values()) {
            assertEquals(expected, stage)
            val tap = expected in taps
            assertEquals(stage, stage.advance(!tap))
            stage = stage.advance(tap)
        }
        assertEquals(CallPreview.RESULT, stage)
    }
}

package com.mousammohan.paymesh.qr

import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.mousammohan.paymesh.domain.PayMeshIdentity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class QrDecoderFlowPayTest {
    @Test
    fun decodesPayMeshQrWithPaddedRowStride() {
        val identity = PayMeshIdentity("PM-ABCD-2345", "Sharma Chai", "9876543210")
        val payload = identity.encodeQrPayload()
        val size = 240
        val rowStride = size + 32 // simulate Camera2 padded Y-plane stride
        val matrix = MultiFormatWriter().encode(payload, BarcodeFormat.QR_CODE, size, size)
        val yPlane = ByteArray(rowStride * size) { 0xFF.toByte() }
        for (y in 0 until size) {
            for (x in 0 until size) {
                yPlane[y * rowStride + x] = if (matrix[x, y]) 0x10.toByte() else 0xF0.toByte()
            }
        }
        val decoded = QrDecoder.decodeYPlane(yPlane, rowStride, size, size)
        assertNotNull("Expected direct Y-plane decode to succeed with padded rowStride", decoded)
        assertEquals(payload, decoded)
    }

    @Test
    fun decodesInvertedPayMeshQr() {
        val payload = PayMeshIdentity("PM-WXYZ-6789", "Dark Mode QR").encodeQrPayload()
        val size = 220
        val matrix = MultiFormatWriter().encode(payload, BarcodeFormat.QR_CODE, size, size)
        val inverted = ByteArray(size * size)
        for (y in 0 until size) {
            for (x in 0 until size) {
                // Light modules on dark background
                inverted[y * size + x] = if (matrix[x, y]) 0xF5.toByte() else 0x12.toByte()
            }
        }
        val decoded = QrDecoder.decodeYuv(inverted, size, size)
        assertEquals(payload, decoded)
    }
}

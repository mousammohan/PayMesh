package com.mousammohan.paymesh

import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import com.mousammohan.paymesh.qr.QrDecoder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QrDecoderTest {
    @Test fun normalAndInvertedFramesDecode() {
        val value = "upi://pay?pa=shop@bank&am=25"
        val matrix = QRCodeWriter().encode(value, BarcodeFormat.QR_CODE, 160, 160)
        val pixels = ByteArray(matrix.width * matrix.height) { i ->
            if (matrix[i % matrix.width, i / matrix.width]) 0.toByte() else 255.toByte()
        }
        assertEquals(value, QrDecoder.decodeYuv(pixels, matrix.width, matrix.height))
        val inverted = ByteArray(pixels.size) { (255 - (pixels[it].toInt() and 255)).toByte() }
        assertEquals(value, QrDecoder.decodeYuv(inverted, matrix.width, matrix.height))
    }

    @Test fun invalidFrameDimensionsAreRejectedWithoutAllocation() {
        assertNull(QrDecoder.decodeYuv(byteArrayOf(0), 0, 1))
        assertNull(QrDecoder.decodeYuv(byteArrayOf(0), 2, 2))
        assertNull(QrDecoder.decodeYuv(byteArrayOf(0), Int.MAX_VALUE, Int.MAX_VALUE))
        assertNull(QrDecoder.decodeYuv(ByteArray(4_194_305), 4_194_305, 1))
    }
}

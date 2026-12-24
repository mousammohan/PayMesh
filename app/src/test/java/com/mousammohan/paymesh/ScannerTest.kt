package com.mousammohan.paymesh

import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import com.mousammohan.paymesh.domain.QrParseResult
import com.mousammohan.paymesh.domain.UpiQrParser
import com.mousammohan.paymesh.qr.QrDecoder
import org.junit.Assert.*
import org.junit.Test

class ScannerTest {
    @Test fun decodeAndValidateRealQrPixels() {
        val uri = "upi://pay?pa=test@bank&am=123.45&cu=INR&pn=Test%20Store"
        val code = QRCodeWriter().encode(uri, BarcodeFormat.QR_CODE, 320, 320)
        val pixels = ByteArray(320 * 320) { i -> if (code[i % 320, i / 320]) 0 else -1 }
        for (frame in listOf(pixels, ByteArray(pixels.size) { pixels[it].toInt().inv().toByte() },
            ByteArray(pixels.size) { pixels[(it % 320) * 320 + 319 - it / 320] })) {
            val decoded = QrDecoder.decodeYuv(frame, 320, 320)
            assertEquals(uri, decoded)
            val payment = (UpiQrParser.parse(decoded!!) as QrParseResult.Ok).payment
            assertEquals(12345L, payment.amount?.paise)
            assertTrue(payment.fixedAmount)
            assertEquals("Test Store", payment.payeeName)
        }
        assertNull(QrDecoder.decodeYuv(byteArrayOf(0), 320, 320))
    }
}

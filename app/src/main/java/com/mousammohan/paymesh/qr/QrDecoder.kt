package com.mousammohan.paymesh.qr

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.LuminanceSource
import com.google.zxing.MultiFormatReader
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.ReaderException
import com.google.zxing.common.GlobalHistogramBinarizer
import com.google.zxing.common.HybridBinarizer
import java.io.InputStream

/**
 * Shared ZXing QR decode pipeline inspired by FlowPay's QRCodeAnalyzer:
 * - Reads CameraX Y-plane directly (no wasteful manual rotation — ZXing's
 *   finder-pattern homography detects QR codes at any angle).
 * - Tries both HybridBinarizer and GlobalHistogramBinarizer on normal and
 *   inverted luminance sources (handles glare, dark-mode screens, and stickers).
 */
object QrDecoder {
    private val hints: Map<DecodeHintType, Any> = mapOf(
        DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE),
        DecodeHintType.TRY_HARDER to true,
        DecodeHintType.CHARACTER_SET to "UTF-8",
    )

    private fun decodeSource(source: LuminanceSource): String? {
        val reader = MultiFormatReader()
        val attempts = listOf(
            BinaryBitmap(HybridBinarizer(source)),
            BinaryBitmap(GlobalHistogramBinarizer(source)),
        )
        for (bitmap in attempts) {
            try {
                return reader.decode(bitmap, hints).text
            } catch (_: ReaderException) {
                // No QR code found with this binarizer — try the next.
            } catch (_: IllegalArgumentException) {
                // Malformed frame dimensions — ignore safely.
            } finally {
                reader.reset()
            }
        }
        return null
    }

    /**
     * Direct CameraX YUV_420_888 Y-plane decoder (FlowPay-style).
     * Handles arbitrary rowStride padding cleanly without dropping frames.
     */
    fun decodeYPlane(data: ByteArray, rowStride: Int, width: Int, height: Int): String? {
        if (width <= 0 || height <= 0 || rowStride < width || data.size < width * height) return null
        val safeHeight = minOf(height, data.size / rowStride).coerceAtLeast(1)
        val source = PlanarYUVLuminanceSource(
            data,
            rowStride,
            safeHeight,
            0,
            0,
            width,
            safeHeight,
            false
        )
        return decodeSource(source) ?: decodeSource(source.invert())
    }

    fun decodeYuv(data: ByteArray, width: Int, height: Int): String? {
        if (width <= 0 || height <= 0 || width.toLong() * height != data.size.toLong() ||
            data.size > 4_194_304) return null
        val source = PlanarYUVLuminanceSource(data, width, height, 0, 0, width, height, false)
        return decodeSource(source) ?: decodeSource(source.invert())
    }

    fun decodeBitmap(bitmap: Bitmap): String? {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= 0 || h <= 0 || w.toLong() * h > 4_194_304L) return null
        val pixels = IntArray(w * h)
        bitmap.getPixels(pixels, 0, w, 0, 0, w, h)
        val source = RGBLuminanceSource(w, h, pixels)
        decodeSource(source)?.let { return it }
        decodeSource(source.invert())?.let { return it }
        return null
    }

    /** Decodes a picked image, downsampling large photos first. */
    fun decodeStream(input: InputStream): String? {
        val stream = java.io.ByteArrayOutputStream()
        val chunk = ByteArray(16384)
        while (true) {
            val count = input.read(chunk)
            if (count < 0) break
            if (count == 0 || stream.size() + count > 8 * 1024 * 1024) return null
            stream.write(chunk, 0, count)
        }
        val bytes = stream.toByteArray()
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth !in 1..32768 || bounds.outHeight !in 1..32768) return null
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / sample > 1600) sample *= 2
        val bitmap = BitmapFactory.decodeByteArray(
            bytes, 0, bytes.size,
            BitmapFactory.Options().apply { inSampleSize = sample }
        ) ?: return null
        return try { decodeBitmap(bitmap) } finally { bitmap.recycle() }
    }
}

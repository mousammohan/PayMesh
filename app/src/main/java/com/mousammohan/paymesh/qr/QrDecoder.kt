package com.mousammohan.paymesh.qr

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import java.io.InputStream

/** One ZXing decode path shared by the live camera and gallery images. */
object QrDecoder {
    private val reader = MultiFormatReader().apply {
        setHints(mapOf(
            DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE),
            DecodeHintType.TRY_HARDER to true,
        ))
    }

    @Synchronized
    fun decodeYuv(data: ByteArray, width: Int, height: Int): String? {
        // Try normal, inverted and rotated frames: camera orientation and
        // dark QR stickers were causing missed scans on real phones.
        if (width <= 0 || height <= 0 || width.toLong() * height != data.size.toLong() ||
            data.size > 4_194_304) return null
        for (attempt in 0..2) {
            val bytes = when (attempt) {
                0 -> data
                1 -> invert(data)
                else -> rotate90(data, width, height)
            }
            val dims = if (attempt == 2) height to width else width to height
            val text = runCatching {
                val source = PlanarYUVLuminanceSource(bytes, dims.first, dims.second, 0, 0, dims.first, dims.second, false)
                reader.decodeWithState(BinaryBitmap(HybridBinarizer(source))).text
            }.getOrNull().also { reader.reset() }
            if (text != null) return text
        }
        return null
    }
    private fun invert(data: ByteArray) = ByteArray(data.size) { (255 - data[it].toInt().and(0xFF)).toByte() }
    private fun rotate90(data: ByteArray, w: Int, h: Int): ByteArray {
        val out = ByteArray(data.size)
        for (y in 0 until h) for (x in 0 until w) out[x * h + (h - 1 - y)] = data[y * w + x]
        return out
    }

    @Synchronized
    fun decodeBitmap(bitmap: Bitmap): String? = runCatching {
        val pixels = IntArray(bitmap.width * bitmap.height)
        bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        val source = RGBLuminanceSource(bitmap.width, bitmap.height, pixels)
        reader.decodeWithState(BinaryBitmap(HybridBinarizer(source))).text
    }.getOrNull().also { reader.reset() }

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
        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size,
            BitmapFactory.Options().apply { inSampleSize = sample }) ?: return null
        return try { decodeBitmap(bitmap) } finally { bitmap.recycle() }
    }
}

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
    fun decodeBitmap(bitmap: Bitmap): String? {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= 0 || h <= 0 || w.toLong() * h > 4_194_304L) return null
        val pixels = IntArray(w * h)
        bitmap.getPixels(pixels, 0, w, 0, 0, w, h)
        // Try normal, inverted (dark-mode screenshots), and 90°/180°/270° rotated frames.
        fun tryPixels(buf: IntArray, width: Int, height: Int): String? = runCatching {
            val source = RGBLuminanceSource(width, height, buf)
            reader.decodeWithState(BinaryBitmap(HybridBinarizer(source))).text
        }.getOrNull().also { reader.reset() }

        tryPixels(pixels, w, h)?.let { return it }
        val inverted = IntArray(pixels.size) { i ->
            val p = pixels[i]
            val a = p and -0x1000000
            val r = 255 - ((p shr 16) and 0xFF)
            val g = 255 - ((p shr 8) and 0xFF)
            val b = 255 - (p and 0xFF)
            a or (r shl 16) or (g shl 8) or b
        }
        tryPixels(inverted, w, h)?.let { return it }
        fun rotate90Argb(src: IntArray, srcW: Int, srcH: Int): IntArray {
            val out = IntArray(src.size)
            for (y in 0 until srcH) for (x in 0 until srcW) {
                out[x * srcH + (srcH - 1 - y)] = src[y * srcW + x]
            }
            return out
        }
        val rot90 = rotate90Argb(pixels, w, h)
        tryPixels(rot90, h, w)?.let { return it }
        val rot180 = rotate90Argb(rot90, h, w)
        tryPixels(rot180, w, h)?.let { return it }
        val rot270 = rotate90Argb(rot180, w, h)
        tryPixels(rot270, h, w)?.let { return it }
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
        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size,
            BitmapFactory.Options().apply { inSampleSize = sample }) ?: return null
        return try { decodeBitmap(bitmap) } finally { bitmap.recycle() }
    }
}

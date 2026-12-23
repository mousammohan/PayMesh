package com.mousammohan.paymesh.qr

import java.nio.ByteBuffer

object Luma {
    fun unpack(input: ByteBuffer, rowStride: Int, pixelStride: Int, left: Int, top: Int,
               width: Int, height: Int, rotation: Int): ByteArray? {
        if (width < 1 || height < 1 || width.toLong()*height > 4_194_304 ||
            left < 0 || top < 0 || rowStride < 1 || pixelStride < 1 ||
            rotation !in listOf(0,90,180,270)) return null
        val end = (left.toLong()+width-1)*pixelStride
        if (end >= rowStride || (top.toLong()+height-1)*rowStride+end >= input.remaining()) return null
        val out = ByteArray(width * height)
        val buffer = input.duplicate()
        val base = input.position() + top*rowStride + left*pixelStride
        for (y in 0 until height) {
            val start = base + y*rowStride
            if (rotation==0 && pixelStride==1) {
                buffer.position(start)
                buffer.get(out,y*width,width)
            } else for (x in 0 until width) {
                val index = when(rotation) {
                    90 -> x*height+height-1-y
                    180 -> out.lastIndex-(y*width+x)
                    270 -> (width-1-x)*height+y
                    else -> y*width+x
                }
                out[index] = buffer.get(start+x*pixelStride)
            }
        }
        return out
    }
}

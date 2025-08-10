package com.alexaded.easylang.core.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.ByteArrayOutputStream

object Image {

    /** Compress a Bitmap to JPEG bytes (quality 0..100). */
    fun bitmapToJpegBytes(bitmap: Bitmap, quality: Int = 90): ByteArray {
        val out = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality.coerceIn(0, 100), out)
        return out.toByteArray()
    }

    /** Decode JPEG/PNG bytes to a Bitmap, returns null if decode fails. */
    fun decodeBitmap(bytes: ByteArray): Bitmap? =
        try { BitmapFactory.decodeByteArray(bytes, 0, bytes.size) } catch (_: Exception) { null }
}

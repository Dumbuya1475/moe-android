package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import java.io.ByteArrayOutputStream
import java.io.File

object AvatarSyncHelper {

    const val MAX_AVATAR_BASE64_LENGTH = 70_000
    private const val THUMB_SIZE_PX = 128

    /**
     * Reads a local avatar image file, center-crops/scales it to 128x128 JPEG,
     * and encodes it to Base64 capped safely under Firestore's rule limit.
     */
    fun encodeAvatarFileToBase64(filePath: String?): String? {
        if (filePath.isNullOrBlank()) return null
        val file = File(filePath)
        if (!file.exists() || !file.isFile) return null
        return runCatching {
            val original = BitmapFactory.decodeFile(file.absolutePath) ?: return null
            val scaled = scaleCenterSquare(original, THUMB_SIZE_PX)
            var quality = 70
            var bytes = compressJpeg(scaled, quality)
            var encoded = Base64.encodeToString(bytes, Base64.NO_WRAP)
            while (encoded.length > MAX_AVATAR_BASE64_LENGTH && quality > 25) {
                quality -= 15
                bytes = compressJpeg(scaled, quality)
                encoded = Base64.encodeToString(bytes, Base64.NO_WRAP)
            }
            if (scaled !== original) scaled.recycle()
            original.recycle()
            encoded.takeIf { it.length <= MAX_AVATAR_BASE64_LENGTH }
        }.getOrNull()
    }

    /**
     * Decodes a synced Base64 avatar JPEG back into internal storage and returns its path.
     */
    fun saveAvatarBase64ToFile(
        context: Context,
        childId: String,
        base64: String?,
    ): String? {
        if (base64.isNullOrBlank() || base64.length > MAX_AVATAR_BASE64_LENGTH) return null
        return runCatching {
            val bytes = Base64.decode(base64, Base64.NO_WRAP)
            if (bytes.isEmpty()) return null
            val dir = File(context.filesDir, "child_avatars").apply { mkdirs() }
            val safeId = childId.replace(Regex("[^A-Za-z0-9_\\-]"), "_").ifBlank { "child" }
            val dest = File(dir, "$safeId.jpg")
            dest.writeBytes(bytes)
            dest.absolutePath
        }.getOrNull()
    }

    fun isBase64WithinLimit(encoded: String?): Boolean {
        return encoded == null || encoded.length <= MAX_AVATAR_BASE64_LENGTH
    }

    private fun scaleCenterSquare(source: Bitmap, size: Int): Bitmap {
        val minDim = minOf(source.width, source.height).coerceAtLeast(1)
        val x = (source.width - minDim) / 2
        val y = (source.height - minDim) / 2
        val squared = Bitmap.createBitmap(source, x, y, minDim, minDim)
        val scaled = Bitmap.createScaledBitmap(squared, size, size, true)
        if (squared !== source && squared !== scaled) squared.recycle()
        return scaled
    }

    private fun compressJpeg(bitmap: Bitmap, quality: Int): ByteArray {
        return ByteArrayOutputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality.coerceIn(10, 95), out)
            out.toByteArray()
        }
    }
}

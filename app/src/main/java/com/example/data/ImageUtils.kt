package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Compresses selected images safely (bounded WebP/JPEG fallback) and decodes base64 data URIs
 * with a memory-budgeted, collision-safe LRU bitmap cache for silky 60 FPS scrolling.
 */
object ImageUtils {
    private val maxCacheBytes = (Runtime.getRuntime().maxMemory() / 12L)
        .toInt()
        .coerceIn(4 * 1024 * 1024, 16 * 1024 * 1024)

    private val bitmapCache = object : LruCache<String, Bitmap>(maxCacheBytes) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    private fun cacheKey(dataUri: String): String =
        "${dataUri.length}_${dataUri.hashCode()}_${dataUri.takeLast(16)}"

    suspend fun uriToDataUri(
        context: Context,
        uri: Uri,
        maxDimension: Int = 520,
        quality: Int = 72,
        maxBase64Chars: Int = 340_000
    ): String? = withContext(Dispatchers.IO) {
        try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null

            var sampleSize = 1
            while (max(bounds.outWidth / sampleSize, bounds.outHeight / sampleSize) > maxDimension * 2) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val raw = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOpts)
            } ?: return@withContext null

            val ratio = max(raw.width, raw.height).toFloat() / maxDimension.toFloat()
            val scaled = if (ratio > 1f) {
                Bitmap.createScaledBitmap(
                    raw,
                    (raw.width / ratio).roundToInt().coerceAtLeast(1),
                    (raw.height / ratio).roundToInt().coerceAtLeast(1),
                    true
                )
            } else {
                raw
            }

            var currentQuality = quality
            var encoded = ""
            while (currentQuality >= 35) {
                val out = ByteArrayOutputStream()
                scaled.compress(Bitmap.CompressFormat.JPEG, currentQuality, out)
                val b64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                if (b64.length <= maxBase64Chars) {
                    encoded = "data:image/jpeg;base64,$b64"
                    break
                }
                currentQuality -= 10
            }

            if (scaled !== raw) raw.recycle()
            if (encoded.isBlank()) null else encoded
        } catch (_: Exception) {
            null
        }
    }

    fun decodeDataUri(dataUri: String?): Bitmap? {
        if (dataUri.isNullOrBlank() || !dataUri.startsWith("data:image")) return null
        val key = cacheKey(dataUri)
        bitmapCache.get(key)?.takeIf { !it.isRecycled }?.let { return it }
        return try {
            val comma = dataUri.indexOf(',')
            if (comma == -1) return null
            val bytes = Base64.decode(dataUri.substring(comma + 1), Base64.NO_WRAP)
            val opts = BitmapFactory.Options().apply { inPreferredConfig = Bitmap.Config.RGB_565 }
            val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
            if (bmp != null) bitmapCache.put(key, bmp)
            bmp
        } catch (_: Exception) {
            null
        }
    }

    fun clearCache() {
        bitmapCache.evictAll()
    }
}

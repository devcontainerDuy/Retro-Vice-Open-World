package com.example.ui

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import java.util.concurrent.ConcurrentHashMap

/**
 * Low-memory bitmap loader using inSampleSize + RGB_565 to slash RAM usage by >90%
 * on 1GB RAM Android devices (e.g., 1024x1024 portraits decoded at 128x128 RGB_565 = ~32KB).
 */
object LowMemBitmapCache {
    private val cache = ConcurrentHashMap<String, ImageBitmap>()

    fun loadSampled(
        resources: Resources,
        @DrawableRes resId: Int,
        reqWidth: Int,
        reqHeight: Int,
    ): ImageBitmap? {
        val key = "$resId:${reqWidth}x$reqHeight"
        cache[key]?.let { return it }

        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeResource(resources, resId, bounds)

            val sampleSize = calculateInSampleSize(bounds, reqWidth, reqHeight)
            val opts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.RGB_565
                inDither = true
            }
            val raw = BitmapFactory.decodeResource(resources, resId, opts) ?: return null
            val imageBitmap = raw.asImageBitmap()
            // Keep cache strictly bounded
            if (cache.size >= 6) {
                cache.clear()
            }
            cache[key] = imageBitmap
            imageBitmap
        } catch (_: OutOfMemoryError) {
            cache.clear()
            null
        } catch (_: Throwable) {
            null
        }
    }

    fun clear() {
        cache.clear()
    }

    private fun calculateInSampleSize(
        options: BitmapFactory.Options,
        reqWidth: Int,
        reqHeight: Int,
    ): Int {
        val height = options.outHeight
        val width = options.outWidth
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2
            while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize.coerceAtLeast(1)
    }
}

@Composable
fun rememberSampledImageBitmap(
    @DrawableRes resId: Int,
    reqWidth: Int,
    reqHeight: Int,
): ImageBitmap? {
    val context = LocalContext.current
    return remember(resId, reqWidth, reqHeight) {
        LowMemBitmapCache.loadSampled(context.resources, resId, reqWidth, reqHeight)
    }
}

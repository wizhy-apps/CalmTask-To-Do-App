package `in`.wizhy.calmtask.domain.util

import android.app.ActivityManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.util.LruCache
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Local-only storage helper for custom Task Group logo images picked via Android Photo Picker.
 * Center-crops images to 256x256 and saves them silently inside app-private storage as WebP.
 * Requires zero storage permissions and zero network dependencies.
 */
object ProjectLogoStorage {
    private const val DIR_NAME = "project_logos"
    private const val TARGET_SIZE_PX = 256
    private const val WEBP_QUALITY = 85
    private const val DEFAULT_CACHE_SIZE = 24
    private const val LOW_RAM_CACHE_SIZE = 12

    @Volatile
    private var bitmapCache = object : LruCache<String, Bitmap>(DEFAULT_CACHE_SIZE) {}

    /**
     * Sizes the in-memory bitmap cache based on device RAM class (12 on low-RAM devices, 24 otherwise).
     * Safe to call once from Application.onCreate().
     */
    fun configure(context: Context) {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val targetSize = if (am?.isLowRamDevice == true) LOW_RAM_CACHE_SIZE else DEFAULT_CACHE_SIZE
        bitmapCache.resize(targetSize)
    }

    suspend fun saveFromUri(
        context: Context,
        sourceUri: Uri,
        logoId: String = UUID.randomUUID().toString()
    ): String? = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val boundsOptions = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            resolver.openInputStream(sourceUri)?.use { input ->
                BitmapFactory.decodeStream(input, null, boundsOptions)
            } ?: return@withContext null

            if (boundsOptions.outWidth <= 0 || boundsOptions.outHeight <= 0) {
                return@withContext null
            }

            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = calculateInSampleSize(
                    width = boundsOptions.outWidth,
                    height = boundsOptions.outHeight,
                    targetSize = TARGET_SIZE_PX
                )
            }
            val rawBitmap = resolver.openInputStream(sourceUri)?.use { input ->
                BitmapFactory.decodeStream(input, null, decodeOptions)
            } ?: return@withContext null

            val cropped = centerCropSquare(rawBitmap, TARGET_SIZE_PX)
            val dir = File(context.filesDir, DIR_NAME).apply { mkdirs() }
            val outFile = File(dir, "logo_${logoId}_${System.currentTimeMillis()}.webp")

            val format = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Bitmap.CompressFormat.WEBP_LOSSY
            } else {
                @Suppress("DEPRECATION")
                Bitmap.CompressFormat.WEBP
            }

            FileOutputStream(outFile).use { fos ->
                cropped.compress(format, WEBP_QUALITY, fos)
            }

            if (rawBitmap !== cropped) rawBitmap.recycle()
            val path = outFile.absolutePath
            bitmapCache.put(path, cropped)
            path
        }.getOrNull()
    }

    fun getCachedBitmap(path: String?): Bitmap? {
        if (path.isNullOrBlank()) return null
        return bitmapCache.get(path)?.takeUnless { it.isRecycled }
    }

    fun loadBitmap(path: String?): Bitmap? {
        if (path.isNullOrBlank()) return null
        bitmapCache.get(path)?.let { if (!it.isRecycled) return it }
        val file = File(path)
        if (!file.exists()) return null
        val decoded = runCatching { BitmapFactory.decodeFile(path) }.getOrNull() ?: return null
        bitmapCache.put(path, decoded)
        return decoded
    }

    suspend fun deleteLogo(path: String?) = withContext(Dispatchers.IO) {
        if (path.isNullOrBlank()) return@withContext
        bitmapCache.remove(path)
        runCatching { File(path).delete() }
    }

    private fun centerCropSquare(source: Bitmap, targetSize: Int): Bitmap {
        val side = minOf(source.width, source.height)
        val x = (source.width - side) / 2
        val y = (source.height - side) / 2
        val square = if (source.width == source.height && x == 0 && y == 0) {
            source
        } else {
            Bitmap.createBitmap(source, x, y, side, side)
        }
        val scaled = if (square.width == targetSize) {
            square
        } else {
            Bitmap.createScaledBitmap(square, targetSize, targetSize, true)
        }
        if (square !== source && square !== scaled) square.recycle()
        return scaled
    }

    private fun calculateInSampleSize(width: Int, height: Int, targetSize: Int): Int {
        val shortSide = minOf(width, height)
        var inSampleSize = 1
        while (shortSide / (inSampleSize * 2) >= targetSize) {
            inSampleSize *= 2
        }
        return inSampleSize
    }
}

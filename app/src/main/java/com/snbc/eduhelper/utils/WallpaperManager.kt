package com.snbc.eduhelper.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Log
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileOutputStream
import android.graphics.Color as AndroidColor

object WallpaperManager {

    private const val TAG = "WallpaperManager"
    private const val WALLPAPER_FILE_NAME = "custom_wallpaper.jpg"
    private const val MAX_DECODE_DIMENSION = 3840

    fun getWallpaperFile(context: Context): File? {
        val file = context.filesDir.resolve(WALLPAPER_FILE_NAME)
        return if (file.exists() && file.length() > 0) file else null
    }

    fun hasWallpaper(context: Context): Boolean {
        return getWallpaperFile(context) != null
    }

    fun getWallpaperBitmap(context: Context, maxDimension: Int = 1920): Bitmap? {
        val file = getWallpaperFile(context) ?: return null
        return try {
            val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, boundsOptions)
            val origW = boundsOptions.outWidth
            val origH = boundsOptions.outHeight
            if (origW <= 0 || origH <= 0) return null

            var sampleSize = 1
            while ((origW / sampleSize) > maxDimension || (origH / sampleSize) > maxDimension) {
                sampleSize *= 2
            }
            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            BitmapFactory.decodeFile(file.absolutePath, decodeOptions)
        } catch (e: OutOfMemoryError) {
            Log.e(TAG, "OOM while loading wallpaper bitmap", e)
            null
        } catch (e: Exception) {
            Log.e(TAG, "Error loading wallpaper bitmap", e)
            null
        }
    }

    fun clearWallpaper(context: Context): Boolean {
        val file = context.filesDir.resolve(WALLPAPER_FILE_NAME)
        return if (file.exists()) {
            file.delete()
        } else {
            true
        }
    }

    suspend fun decodeUriToBitmap(context: Context, uri: Uri): ImageBitmap? = withContext(Dispatchers.IO) {
        try {
            // Read all bytes once to prevent PhotoPicker multiple-open stream revocation
            val imageBytes = context.contentResolver.openInputStream(uri)?.use { stream ->
                stream.readBytes()
            }

            if (imageBytes == null || imageBytes.isEmpty()) {
                Log.e(TAG, "decodeUriToBitmap: Failed to read bytes from URI or stream was empty")
                return@withContext null
            }

            // 1. Check bounds and compute sample size to prevent OOM
            val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size, boundsOptions)

            val origWidth = boundsOptions.outWidth
            val origHeight = boundsOptions.outHeight
            if (origWidth <= 0 || origHeight <= 0) {
                Log.e(TAG, "decodeUriToBitmap: Invalid dimensions ${origWidth}x$origHeight")
                return@withContext null
            }

            var inSampleSize = 1
            while ((origWidth / inSampleSize) > MAX_DECODE_DIMENSION || (origHeight / inSampleSize) > MAX_DECODE_DIMENSION) {
                inSampleSize *= 2
            }

            // 2. Decode sampled bitmap from in-memory byte array
            val decodeOptions = BitmapFactory.Options().apply {
                this.inSampleSize = inSampleSize
                this.inPreferredConfig = Bitmap.Config.ARGB_8888
            }

            var bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size, decodeOptions)
            if (bitmap == null) {
                Log.e(TAG, "decodeUriToBitmap: BitmapFactory returned null bitmap")
                return@withContext null
            }

            // 3. Handle EXIF Rotation from in-memory stream
            val orientation = getExifOrientationFromBytes(imageBytes)
            if (orientation != 0) {
                val matrix = Matrix().apply { postRotate(orientation.toFloat()) }
                val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
                if (rotated != bitmap) {
                    bitmap.recycle()
                    bitmap = rotated
                }
            }

            bitmap.asImageBitmap()
        } catch (e: Exception) {
            Log.e(TAG, "decodeUriToBitmap: Exception occurred", e)
            null
        }
    }

    suspend fun saveWallpaper(context: Context, bytes: ByteArray): Boolean = withContext(Dispatchers.IO) {
        try {
            val file = context.filesDir.resolve(WALLPAPER_FILE_NAME)
            if (file.exists()) {
                file.delete()
            }
            FileOutputStream(file).use { output ->
                output.write(bytes)
                output.flush()
            }
            true
        } catch (e: Exception) {
            Log.e(TAG, "saveWallpaper: Failed to write bytes", e)
            false
        }
    }

    private fun getExifOrientationFromBytes(bytes: ByteArray): Int {
        return try {
            ByteArrayInputStream(bytes).use { stream ->
                val exif = ExifInterface(stream)
                when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270
                    else -> 0
                }
            }
        } catch (e: Exception) {
            0
        }
    }

    /** Extracts a vibrant dominant seed color from the saved custom wallpaper for Monet theming. */
    suspend fun extractSeedColor(context: Context): Color? = withContext(Dispatchers.IO) {
        val bitmap = getWallpaperBitmap(context, maxDimension = 96) ?: return@withContext null
        try {
            val width = bitmap.width
            val height = bitmap.height
            val pixels = IntArray(width * height)
            bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

            val binWeights = FloatArray(24)
            val binRed = FloatArray(24)
            val binGreen = FloatArray(24)
            val binBlue = FloatArray(24)
            val hsv = FloatArray(3)
            var fallbackRed = 0f
            var fallbackGreen = 0f
            var fallbackBlue = 0f
            var fallbackCount = 0

            for (pixel in pixels) {
                val alpha = AndroidColor.alpha(pixel)
                if (alpha < 128) continue
                val r = AndroidColor.red(pixel).toFloat()
                val g = AndroidColor.green(pixel).toFloat()
                val b = AndroidColor.blue(pixel).toFloat()
                fallbackRed += r
                fallbackGreen += g
                fallbackBlue += b
                fallbackCount++

                AndroidColor.colorToHSV(pixel, hsv)
                val saturation = hsv[1]
                val brightness = hsv[2]
                if (saturation < 0.15f || brightness !in 0.18f..0.95f) continue

                val bin = (hsv[0] / 15f).toInt().coerceIn(0, 23)
                val weight = saturation * (0.5f + 0.5f * brightness)
                binWeights[bin] += weight
                binRed[bin] += r * weight
                binGreen[bin] += g * weight
                binBlue[bin] += b * weight
            }

            var bestBin = -1
            var bestWeight = 0f
            for (i in binWeights.indices) {
                if (binWeights[i] > bestWeight) {
                    bestWeight = binWeights[i]
                    bestBin = i
                }
            }

            when {
                bestBin >= 0 && bestWeight > 0f -> Color(
                    red = (binRed[bestBin] / bestWeight / 255f).coerceIn(0f, 1f),
                    green = (binGreen[bestBin] / bestWeight / 255f).coerceIn(0f, 1f),
                    blue = (binBlue[bestBin] / bestWeight / 255f).coerceIn(0f, 1f),
                )
                fallbackCount > 0 -> Color(
                    red = (fallbackRed / fallbackCount / 255f).coerceIn(0f, 1f),
                    green = (fallbackGreen / fallbackCount / 255f).coerceIn(0f, 1f),
                    blue = (fallbackBlue / fallbackCount / 255f).coerceIn(0f, 1f),
                )
                else -> null
            }
        } catch (e: Exception) {
            Log.e(TAG, "extractSeedColor: Failed to extract wallpaper seed color", e)
            null
        } finally {
            bitmap.recycle()
        }
    }
}

/*
 * AllinOneBaby — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest.core

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.math.min

/**
 * 100% Offline local storage & EXIF-aware square cropping for child profile avatars.
 * Stored inside app-private filesDir so baby photos never leave the device.
 */
object ChildPhotoStore {

    private const val AVATAR_SIZE_PX = 512

    suspend fun importProfilePhoto(context: Context, sourceUri: Uri): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val bytes = context.contentResolver.openInputStream(sourceUri)?.use { it.readBytes() }
                    ?: error("Could not read selected photo")

                // Read EXIF orientation from raw bytes before decoding
                val rotationDegrees = runCatching {
                    val exif = ExifInterface(ByteArrayInputStream(bytes))
                    when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                        else -> 0f
                    }
                }.getOrDefault(0f)

                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
                require(bounds.outWidth > 0 && bounds.outHeight > 0) { "Invalid image format" }

                var sample = 1
                while (bounds.outWidth / sample > AVATAR_SIZE_PX * 3 && bounds.outHeight / sample > AVATAR_SIZE_PX * 3) {
                    sample *= 2
                }
                val decodeOpts = BitmapFactory.Options().apply {
                    inSampleSize = sample
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
                val raw = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts)
                    ?: error("Could not decode image")

                val oriented = if (rotationDegrees != 0f) {
                    val m = Matrix().apply { postRotate(rotationDegrees) }
                    Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, m, true).also {
                        if (it !== raw) raw.recycle()
                    }
                } else raw

                // Center-crop square and scale cleanly to 512x512
                val side = min(oriented.width, oriented.height)
                val cropX = ((oriented.width - side) / 2).coerceAtLeast(0)
                val cropY = ((oriented.height - side) / 2).coerceAtLeast(0)
                val square = Bitmap.createBitmap(oriented, cropX, cropY, side, side).also {
                    if (it !== oriented) oriented.recycle()
                }
                val finalBmp = if (side != AVATAR_SIZE_PX) {
                    Bitmap.createScaledBitmap(square, AVATAR_SIZE_PX, AVATAR_SIZE_PX, true).also {
                        if (it !== square) square.recycle()
                    }
                } else square

                val dir = File(context.filesDir, "profile_photos").apply { mkdirs() }
                val outFile = File(dir, "avatar_${System.currentTimeMillis()}.jpg")
                FileOutputStream(outFile).use { fos ->
                    finalBmp.compress(Bitmap.CompressFormat.JPEG, 92, fos)
                }
                finalBmp.recycle()
                outFile.absolutePath
            }
        }

    fun loadAvatarBitmap(path: String, maxSide: Int = 512): Bitmap? {
        if (path.isBlank()) return null
        return TimelapseVideoEncoder.decodeOrientedBitmap(path, maxSide = maxSide)
    }

    fun deleteIfOwned(context: Context, path: String) {
        if (path.isBlank()) return
        runCatching {
            val file = File(path)
            val ownedDir = File(context.filesDir, "profile_photos")
            if (file.exists() && file.canonicalPath.startsWith(ownedDir.canonicalPath)) {
                file.delete()
            }
        }
    }
}

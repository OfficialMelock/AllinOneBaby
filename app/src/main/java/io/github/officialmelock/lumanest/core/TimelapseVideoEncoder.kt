/*
 * AllinOneBaby — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest.core

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import io.github.officialmelock.lumanest.data.local.BabyPhotoEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max

/**
 * 100% Offline Hardware H.264 MP4 Time-Lapse Video Generator using Android's native
 * MediaCodec Surface input + MediaMuxer (zero native binary bloat, zero internet).
 * Renders chronological baby close-ups into a crisp 720x960 portrait MP4 with
 * optional smooth crossfade transitions, baby-age badge, and date stamp.
 */
object TimelapseVideoEncoder {

    private const val WIDTH = 720
    private const val HEIGHT = 960
    private const val FPS = 30
    private const val BITRATE = 3_800_000

    /**
     * Loads a local image file with EXIF rotation applied and safely scaled to avoid OOM.
     */
    fun decodeOrientedBitmap(path: String, maxSide: Int = 1080): Bitmap? {
        val file = File(path)
        if (!file.exists()) return null

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sampleSize = 1
        while (bounds.outWidth / sampleSize > maxSide * 2 || bounds.outHeight / sampleSize > maxSide * 2) {
            sampleSize *= 2
        }

        val opts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val raw = BitmapFactory.decodeFile(path, opts) ?: return null

        val rotation = runCatching {
            val exif = ExifInterface(path)
            when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        }.getOrDefault(0f)

        if (rotation == 0f) return raw
        val matrix = Matrix().apply { postRotate(rotation) }
        val rotated = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
        if (rotated !== raw) raw.recycle()
        return rotated
    }

    /**
     * Copies any picked gallery URI or captured photo cleanly into app-private storage
     * as a properly oriented JPEG so it stays safe offline forever.
     */
    suspend fun copyAndNormalizePhoto(
        context: Context,
        sourcePathOrBytes: ByteArray,
        rotationDegrees: Float = 0f,
        mirrorHorizontal: Boolean = false
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, "baby_photos").apply { mkdirs() }
            val outFile = File(dir, "photo_${System.currentTimeMillis()}.jpg")

            val raw = BitmapFactory.decodeByteArray(sourcePathOrBytes, 0, sourcePathOrBytes.size)
                ?: error("Could not decode image")
            val scale = minOf(1f, 1440f / max(raw.width, raw.height).toFloat())
            val matrix = Matrix().apply {
                if (scale < 1f) postScale(scale, scale)
                if (mirrorHorizontal) postScale(-1f, 1f)
                if (rotationDegrees != 0f) postRotate(rotationDegrees)
            }
            val finalBmp = if (!matrix.isIdentity) {
                Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true).also {
                    if (it !== raw) raw.recycle()
                }
            } else raw

            FileOutputStream(outFile).use { fos ->
                finalBmp.compress(Bitmap.CompressFormat.JPEG, 90, fos)
            }
            finalBmp.recycle()
            outFile
        }
    }

    suspend fun exportTimelapseMp4(
        context: Context,
        childName: String,
        photosAsc: List<BabyPhotoEntity>,
        secondsPerPhoto: Float,
        showDateOverlay: Boolean,
        lang: AppLanguage,
        onProgress: (Float) -> Unit = {}
    ): Result<File> = withContext(Dispatchers.Default) {
        runCatching {
            require(photosAsc.size >= 2) { "At least 2 photos are required for a time-lapse video." }

            val outDir = File(context.cacheDir, "timelapse").apply { mkdirs() }
            val safeName = childName.replace(Regex("[^A-Za-z0-9_-]"), "_").ifBlank { "Baby" }
            val outFile = File(outDir, "${BrandIdentity.APP_NAME}_Timelapse_${safeName}_${System.currentTimeMillis()}.mp4")

            val format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, WIDTH, HEIGHT).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
                setInteger(MediaFormat.KEY_BIT_RATE, BITRATE)
                setInteger(MediaFormat.KEY_FRAME_RATE, FPS)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
            }

            val encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
            encoder.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            val inputSurface = encoder.createInputSurface()
            encoder.start()

            val muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            var trackIndex = -1
            var muxerStarted = false
            val bufferInfo = MediaCodec.BufferInfo()

            fun drainEncoder(endOfStream: Boolean) {
                if (endOfStream) encoder.signalEndOfInputStream()
                while (true) {
                    val status = encoder.dequeueOutputBuffer(bufferInfo, 10_000L)
                    when {
                        status == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                            if (!endOfStream) break
                        }
                        status == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                            if (!muxerStarted) {
                                trackIndex = muxer.addTrack(encoder.outputFormat)
                                muxer.start()
                                muxerStarted = true
                            }
                        }
                        status >= 0 -> {
                            val encodedData = encoder.getOutputBuffer(status)
                            if (encodedData != null && bufferInfo.size > 0 &&
                                (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 &&
                                muxerStarted
                            ) {
                                encodedData.position(bufferInfo.offset)
                                encodedData.limit(bufferInfo.offset + bufferInfo.size)
                                muxer.writeSampleData(trackIndex, encodedData, bufferInfo)
                            }
                            encoder.releaseOutputBuffer(status, false)
                            if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) break
                        }
                    }
                }
            }

            val holdFrames = (secondsPerPhoto.coerceIn(0.15f, 1.5f) * FPS).toInt().coerceAtLeast(4)
            val fadeFrames = (holdFrames / 3).coerceIn(2, 6)

            val pillBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(178, 30, 32, 30)
            }
            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 30f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            }
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(225, 240, 244, 240)
                textSize = 22f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }
            val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(165, 255, 255, 255)
                textSize = 18f
                textAlign = Paint.Align.RIGHT
            }
            val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

            fun centerCropToFrame(src: Bitmap): Bitmap {
                val out = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
                val c = Canvas(out)
                c.drawColor(Color.rgb(24, 24, 26))
                val scale = max(WIDTH.toFloat() / src.width, HEIGHT.toFloat() / src.height)
                val dw = src.width * scale
                val dh = src.height * scale
                val left = (WIDTH - dw) / 2f
                val top = (HEIGHT - dh) / 2f
                c.drawBitmap(src, null, RectF(left, top, left + dw, top + dh), bmpPaint)
                return out
            }

            try {
                val frames = photosAsc.mapNotNull { entity ->
                    val decoded = decodeOrientedBitmap(entity.filePath, maxSide = 1080) ?: return@mapNotNull null
                    val cropped = centerCropToFrame(decoded)
                    decoded.recycle()
                    entity to cropped
                }
                require(frames.size >= 2) { "Could not decode enough valid photos." }

                val totalSteps = frames.size * holdFrames
                var renderedSteps = 0

                for (i in frames.indices) {
                    val (photo, bmp) = frames[i]
                    val nextBmp = if (i + 1 < frames.size) frames[i + 1].second else null
                    val dateLabel = DateTimeUtils.formatDateTime(photo.takenAtMillis, lang).substringBefore(" ·")
                    val ageText = photo.ageLabelSnapshot.ifBlank { dateLabel }

                    for (f in 0 until holdFrames) {
                        val canvas = inputSurface.lockCanvas(null)
                        try {
                            bmpPaint.alpha = 255
                            canvas.drawBitmap(bmp, 0f, 0f, bmpPaint)

                            // Subtle smooth crossfade into next day's face!
                            if (nextBmp != null && f >= holdFrames - fadeFrames) {
                                val frac = (f - (holdFrames - fadeFrames) + 1).toFloat() / (fadeFrames + 1).toFloat()
                                bmpPaint.alpha = (frac * 255f).toInt().coerceIn(0, 255)
                                canvas.drawBitmap(nextBmp, 0f, 0f, bmpPaint)
                                bmpPaint.alpha = 255
                            }

                            if (showDateOverlay) {
                                val pillRect = RectF(28f, HEIGHT - 122f, WIDTH - 28f, HEIGHT - 32f)
                                canvas.drawRoundRect(pillRect, 24f, 24f, pillBgPaint)
                                canvas.drawText(
                                    "$childName · ${if (lang == AppLanguage.DE) "Tag" else "Day"} ${i + 1}",
                                    52f,
                                    HEIGHT - 78f,
                                    titlePaint
                                )
                                canvas.drawText(
                                    "$ageText  ·  $dateLabel",
                                    52f,
                                    HEIGHT - 48f,
                                    subPaint
                                )
                                canvas.drawText(
                                    BrandIdentity.APP_NAME,
                                    WIDTH - 48f,
                                    HEIGHT - 50f,
                                    brandPaint
                                )
                            }
                        } finally {
                            inputSurface.unlockCanvasAndPost(canvas)
                        }
                        drainEncoder(endOfStream = false)
                        renderedSteps++
                        if (renderedSteps % 6 == 0) {
                            onProgress((renderedSteps.toFloat() / totalSteps.toFloat()).coerceIn(0f, 0.98f))
                        }
                    }
                }

                drainEncoder(endOfStream = true)
                frames.forEach { it.second.recycle() }
                onProgress(1f)
            } finally {
                runCatching { encoder.stop() }
                runCatching { encoder.release() }
                runCatching { inputSurface.release() }
                if (muxerStarted) runCatching { muxer.stop() }
                runCatching { muxer.release() }
            }

            outFile
        }
    }

    fun shareMp4(context: Context, mp4File: File, childName: String, lang: AppLanguage) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", mp4File)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "video/mp4"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(
                Intent.EXTRA_SUBJECT,
                lang.pick("Wachstums-Zeitraffer · $childName", "Growth Time-Lapse · $childName")
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(
            Intent.createChooser(
                intent,
                lang.pick("Zeitraffer-Video teilen / speichern", "Share / Save Time-Lapse Video")
            )
        )
    }
}

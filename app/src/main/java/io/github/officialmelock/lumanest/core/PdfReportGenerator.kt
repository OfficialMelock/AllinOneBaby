/*
 * LumaNest — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest.core

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import io.github.officialmelock.lumanest.data.knowledge.MedicalScheduleCatalog
import io.github.officialmelock.lumanest.data.local.CheckupRecordEntity
import io.github.officialmelock.lumanest.data.local.ChildEntity
import io.github.officialmelock.lumanest.data.local.GrowthEntryEntity
import io.github.officialmelock.lumanest.data.local.HealthLogEntity
import io.github.officialmelock.lumanest.data.local.IllnessEpisodeEntity
import java.io.File
import java.io.FileOutputStream
import kotlin.math.min

/**
 * Generates an ultra-clean offline Pediatrician Summary PDF with exact medication &
 * temperature timestamps, checkup/vaccine status, growth log, and hard-baked Official Melock footer.
 */
object PdfReportGenerator {

    fun generateAndSharePediatricianReport(
        context: Context,
        child: ChildEntity,
        episodes: List<IllnessEpisodeEntity>,
        healthLogs: List<HealthLogEntity>,
        checkups: List<CheckupRecordEntity>,
        growthEntries: List<GrowthEntryEntity>,
        lang: AppLanguage
    ): Result<File> = runCatching {
        val pdf = PdfDocument()
        val pageWidth = 595 // A4 @ 72dpi
        val pageHeight = 842
        val margin = 42f

        val headerBgPaint = Paint().apply { color = Color.parseColor("#FAF6F0") }
        val sagePaint = Paint().apply { color = Color.parseColor("#6F9580") }
        val dividerPaint = Paint().apply {
            color = Color.parseColor("#E5DDD3")
            strokeWidth = 1f
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#2B2623")
            textSize = 20f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#3F6250")
            textSize = 13f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#2B2623")
            textSize = 10f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#6E655E")
            textSize = 9f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }

        var pageNumber = 1
        var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
        var canvas = page.canvas
        var y = 0f

        fun drawFooter() {
            val footerY = pageHeight - 28f
            canvas.drawLine(margin, footerY - 12f, pageWidth - margin, footerY - 12f, dividerPaint)
            canvas.drawText(
                "${BrandIdentity.APP_NAME} · ${BrandIdentity.COPYRIGHT_SHORT} · ${BrandIdentity.GITHUB_URL}",
                margin,
                footerY,
                mutedPaint
            )
            val pageStr = lang.pick("Seite $pageNumber", "Page $pageNumber")
            canvas.drawText(pageStr, pageWidth - margin - mutedPaint.measureText(pageStr), footerY, mutedPaint)
        }

        fun ensureSpace(needed: Float) {
            if (y + needed > pageHeight - 54f) {
                drawFooter()
                pdf.finishPage(page)
                pageNumber++
                page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                canvas = page.canvas
                y = 48f
            }
        }

        // Top banner with optional circular child profile photo on the right!
        val avatarBitmap: Bitmap? = if (child.photoPath.isNotBlank()) {
            runCatching { ChildPhotoStore.loadAvatarBitmap(child.photoPath, maxSide = 360) }.getOrNull()
        } else null
        val bannerHeight = if (avatarBitmap != null) 104f else 96f

        canvas.drawRect(0f, 0f, pageWidth.toFloat(), bannerHeight, headerBgPaint)
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 6f, sagePaint)

        val headerTitle = lang.pick("Kinderarzt-Bericht · ${child.name}", "Pediatrician Report · ${child.name}")
        val maxTitleChars = if (avatarBitmap != null) 34 else 44
        canvas.drawText(
            if (headerTitle.length > maxTitleChars) headerTitle.take(maxTitleChars - 1) + "…" else headerTitle,
            margin,
            44f,
            titlePaint
        )
        canvas.drawText(
            lang.pick(
                "Erstellt am ${DateTimeUtils.formatDateTime(System.currentTimeMillis(), lang)} · 100 % Offline",
                "Generated ${DateTimeUtils.formatDateTime(System.currentTimeMillis(), lang)} · 100% Offline"
            ),
            margin,
            66f,
            mutedPaint
        )
        canvas.drawText(
            "${BrandIdentity.APP_NAME} by ${BrandIdentity.OWNER_NAME}",
            margin,
            82f,
            mutedPaint
        )

        if (avatarBitmap != null) {
            val radius = 34f
            val cx = pageWidth - margin - radius
            val cy = 55f
            val whiteRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
            val borderRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#6F9580")
                style = Paint.Style.STROKE
                strokeWidth = 2f
            }
            val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

            // Center-crop square slice to preserve aspect ratio cleanly
            val side = min(avatarBitmap.width, avatarBitmap.height)
            val srcLeft = (avatarBitmap.width - side) / 2
            val srcTop = (avatarBitmap.height - side) / 2
            val srcRect = android.graphics.Rect(srcLeft, srcTop, srcLeft + side, srcTop + side)
            val dstRect = RectF(cx - radius, cy - radius, cx + radius, cy + radius)

            canvas.drawCircle(cx, cy, radius + 2.5f, whiteRingPaint)
            canvas.save()
            val clipPath = Path().apply { addCircle(cx, cy, radius, Path.Direction.CW) }
            canvas.clipPath(clipPath)
            canvas.drawBitmap(avatarBitmap, srcRect, dstRect, bmpPaint)
            canvas.restore()
            canvas.drawCircle(cx, cy, radius + 2f, borderRingPaint)
            avatarBitmap.recycle()
        }
        y = bannerHeight + 24f

        // 1. Child profile summary
        canvas.drawText(lang.pick("1. Stammdaten", "1. Child Profile"), margin, y, sectionPaint)
        y += 18f
        val profileLines = buildList {
            add(
                lang.pick(
                    "Name: ${child.name}   |   Geburtsdatum: ${DateTimeUtils.formatDate(child.birthDateEpochDay, lang)} (${DateTimeUtils.formatBabyAge(child.birthDateEpochDay, lang)})",
                    "Name: ${child.name}   |   Birth Date: ${DateTimeUtils.formatDate(child.birthDateEpochDay, lang)} (${DateTimeUtils.formatBabyAge(child.birthDateEpochDay, lang)})"
                )
            )
            add(
                lang.pick(
                    "Geburtsmaße: ${child.birthWeightGrams} g · ${child.birthHeightCm} cm · Kopf ${child.birthHeadCm} cm",
                    "Birth stats: ${child.birthWeightGrams} g · ${child.birthHeightCm} cm · Head ${child.birthHeadCm} cm"
                )
            )
            if (child.bloodType.isNotBlank() || child.allergies.isNotBlank()) {
                add(
                    lang.pick(
                        "Blutgruppe: ${child.bloodType.ifBlank { "—" }}   |   Allergien: ${child.allergies.ifBlank { "Keine bekannt" }}",
                        "Blood Type: ${child.bloodType.ifBlank { "—" }}   |   Allergies: ${child.allergies.ifBlank { "None known" }}"
                    )
                )
            }
            if (child.pediatricianName.isNotBlank()) {
                add(
                    lang.pick(
                        "Kinderarzt: ${child.pediatricianName} ${if (child.pediatricianPhone.isNotBlank()) "(${child.pediatricianPhone})" else ""}",
                        "Pediatrician: ${child.pediatricianName} ${if (child.pediatricianPhone.isNotBlank()) "(${child.pediatricianPhone})" else ""}"
                    )
                )
            }
        }
        profileLines.forEach { line ->
            canvas.drawText(line.take(96), margin, y, bodyPaint)
            y += 15f
        }
        y += 10f

        // 2. Recent Illness Episodes
        if (episodes.isNotEmpty()) {
            ensureSpace(40f)
            canvas.drawText(lang.pick("2. Krankheitsverläufe", "2. Illness Episodes"), margin, y, sectionPaint)
            y += 18f
            episodes.take(8).forEach { ep ->
                ensureSpace(24f)
                val statusStr = if (ep.endTimeMillis == null) lang.pick("Aktiv", "Active")
                else lang.pick("Beendet ${DateTimeUtils.formatDateTime(ep.endTimeMillis, lang)}", "Ended ${DateTimeUtils.formatDateTime(ep.endTimeMillis, lang)}")
                canvas.drawText(
                    "• ${ep.title} (${DateTimeUtils.formatDateTime(ep.startTimeMillis, lang)} · $statusStr)",
                    margin,
                    y,
                    bodyPaint
                )
                y += 14f
                if (ep.symptoms.isNotBlank()) {
                    canvas.drawText("   ${lang.pick("Symptome", "Symptoms")}: ${ep.symptoms.take(82)}", margin, y, mutedPaint)
                    y += 13f
                }
            }
            y += 8f
        }

        // 3. Temperature & Medication Timeline (Last 30 entries)
        ensureSpace(44f)
        canvas.drawText(
            lang.pick("3. Fieber- & Medikamenten-Protokoll (Zeitgenau)", "3. Fever & Medication Log (Exact Timestamps)"),
            margin,
            y,
            sectionPaint
        )
        y += 18f
        if (healthLogs.isEmpty()) {
            canvas.drawText(lang.pick("Keine Einträge vorhanden.", "No entries recorded."), margin, y, mutedPaint)
            y += 16f
        } else {
            healthLogs.take(35).forEach { log ->
                ensureSpace(26f)
                val ts = DateTimeUtils.formatDateTime(log.timestampMillis, lang)
                val desc = when (log.type) {
                    "TEMPERATURE" -> lang.pick(
                        "Fieber/Temp: ${"%.1f".format(log.temperatureCelsius ?: 0f)} °C",
                        "Temp: ${"%.1f".format(log.temperatureCelsius ?: 0f)} °C"
                    )
                    "MEDICATION" -> {
                        val ing = if (log.activeIngredient.isNotBlank()) " (${log.activeIngredient})" else ""
                        lang.pick(
                            "Medikament: ${log.medicationName}$ing — ${log.dosageAmount} ${log.dosageUnit}",
                            "Medicine: ${log.medicationName}$ing — ${log.dosageAmount} ${log.dosageUnit}"
                        )
                    }
                    "DOCTOR_VISIT" -> lang.pick("Arztbesuch", "Doctor Visit")
                    else -> lang.pick("Symptom / Notiz", "Symptom / Note")
                }
                canvas.drawText("$ts   ·   $desc".take(96), margin, y, bodyPaint)
                y += 14f
                if (log.notes.isNotBlank()) {
                    canvas.drawText("   ${log.notes.take(88)}", margin, y, mutedPaint)
                    y += 12f
                }
            }
        }
        y += 10f

        // 4. Completed U-Checkups & Vaccinations
        val doneCheckups = checkups.filter { it.status == "DONE" }
        val catalogByCode = MedicalScheduleCatalog.allItems.associateBy { it.code }
        ensureSpace(44f)
        canvas.drawText(
            lang.pick("4. Erledigte U-Untersuchungen & Impfungen", "4. Completed Checkups & Vaccinations"),
            margin,
            y,
            sectionPaint
        )
        y += 18f
        if (doneCheckups.isEmpty()) {
            canvas.drawText(lang.pick("Noch keine als erledigt markiert.", "None marked completed yet."), margin, y, mutedPaint)
            y += 16f
        } else {
            doneCheckups.forEach { rec ->
                ensureSpace(18f)
                val label = catalogByCode[rec.scheduleCode]?.title?.get(lang) ?: rec.scheduleCode
                val dateStr = rec.completedDateEpochDay?.let { DateTimeUtils.formatDate(it, lang) } ?: "—"
                val batch = if (rec.batchNumber.isNotBlank()) " · Lot: ${rec.batchNumber}" else ""
                canvas.drawText("✓ $label — $dateStr$batch".take(96), margin, y, bodyPaint)
                y += 14f
            }
        }
        y += 10f

        // 5. Latest Growth Measurements
        if (growthEntries.isNotEmpty()) {
            ensureSpace(44f)
            canvas.drawText(lang.pick("5. Wachstumsverlauf", "5. Growth Measurements"), margin, y, sectionPaint)
            y += 18f
            growthEntries.takeLast(8).reversed().forEach { g ->
                ensureSpace(16f)
                val d = DateTimeUtils.formatDate(g.dateEpochDay, lang)
                val w = g.weightGrams?.let { "$it g" } ?: "—"
                val h = g.heightCm?.let { "${"%.1f".format(it)} cm" } ?: "—"
                val hc = g.headCircumferenceCm?.let { "${"%.1f".format(it)} cm" } ?: "—"
                canvas.drawText("$d  ·  $w  ·  $h  ·  ${lang.pick("Kopf", "Head")}: $hc", margin, y, bodyPaint)
                y += 14f
            }
        }

        drawFooter()
        pdf.finishPage(page)

        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        val safeName = child.name.replace(Regex("[^A-Za-z0-9_-]"), "_").ifBlank { "Baby" }
        val outFile = File(dir, "AllinOneBaby_Report_${safeName}.pdf")
        FileOutputStream(outFile).use { fos -> pdf.writeTo(fos) }
        pdf.close()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(
                Intent.EXTRA_SUBJECT,
                lang.pick("Kinderarzt-Bericht · ${child.name} (AllinOneBaby)", "Pediatrician Report · ${child.name} (AllinOneBaby)")
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(
            Intent.createChooser(
                shareIntent,
                lang.pick("Arztbericht öffnen oder teilen", "Open or share pediatrician report")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
        outFile
    }
}

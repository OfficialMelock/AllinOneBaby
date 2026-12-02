/*
 * LumaNest — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.officialmelock.lumanest.core.BiText
import io.github.officialmelock.lumanest.core.DateTimeUtils
import io.github.officialmelock.lumanest.core.LocalAppLanguage
import io.github.officialmelock.lumanest.core.tr
import io.github.officialmelock.lumanest.data.local.GrowthEntryEntity
import io.github.officialmelock.lumanest.data.local.HealthLogEntity
import io.github.officialmelock.lumanest.data.local.ToothRecordEntity
import io.github.officialmelock.lumanest.ui.theme.LocalPastelPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Interactive Fever & Medication Timeline Chart showing temperature readings alongside
 * 38.0°C / 38.5°C reference guidelines and lavender markers where medicine was given!
 */
@Composable
fun FeverTimelineChart(
    logs: List<HealthLogEntity>,
    modifier: Modifier = Modifier
) {
    val palette = LocalPastelPalette.current
    val lang = LocalAppLanguage.current

    val tempLogs = logs.filter { it.type == "TEMPERATURE" && it.temperatureCelsius != null }
        .sortedBy { it.timestampMillis }
        .takeLast(14)
    val medLogs = logs.filter { it.type == "MEDICATION" }
        .sortedBy { it.timestampMillis }

    if (tempLogs.isEmpty()) return

    val minT = 35.8f
    val maxT = (tempLogs.maxOf { it.temperatureCelsius ?: 38f } + 0.6f).coerceAtLeast(40.2f)
    val firstTs = tempLogs.first().timestampMillis
    val lastTs = tempLogs.last().timestampMillis.coerceAtLeast(firstTs + 60_000L)

    LuxuryCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = tr("Fieber- & Medi-Verlauf", "Fever & Med Curve"),
                style = MaterialTheme.typography.titleMedium,
                color = palette.inkPrimary
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                LegendDot(color = palette.peach, label = "°C")
                LegendDot(color = palette.lavender, label = tr("Medizin", "Med"))
            }
        }
        Spacer(Modifier.height(12.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(155.dp)
        ) {
            val padLeft = 10.dp.toPx()
            val padRight = 10.dp.toPx()
            val padTop = 10.dp.toPx()
            val padBottom = 14.dp.toPx()
            val chartW = (size.width - padLeft - padRight).coerceAtLeast(1f)
            val chartH = (size.height - padTop - padBottom).coerceAtLeast(1f)

            fun yForTemp(temp: Float): Float {
                val frac = ((temp - minT) / (maxT - minT)).coerceIn(0f, 1f)
                return padTop + chartH * (1f - frac)
            }

            fun xForTs(ts: Long): Float {
                if (tempLogs.size == 1) return padLeft + chartW / 2f
                val frac = ((ts - firstTs).toFloat() / (lastTs - firstTs).toFloat()).coerceIn(0f, 1f)
                return padLeft + chartW * frac
            }

            // Soft 38.0°C elevated line & 38.5°C fever threshold dashed lines
            val y38 = yForTemp(38.0f)
            drawLine(
                color = palette.oat.copy(alpha = 0.55f),
                start = Offset(padLeft, y38),
                end = Offset(padLeft + chartW, y38),
                strokeWidth = 1.2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
            )
            val y385 = yForTemp(38.5f)
            drawLine(
                color = palette.coralAlert.copy(alpha = 0.55f),
                start = Offset(padLeft, y385),
                end = Offset(padLeft + chartW, y385),
                strokeWidth = 1.2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
            )

            // Draw lavender medication vertical pins inside same time window
            medLogs.filter { it.timestampMillis in firstTs..lastTs }.forEach { med ->
                val mx = xForTs(med.timestampMillis)
                drawLine(
                    color = palette.lavender.copy(alpha = 0.45f),
                    start = Offset(mx, padTop),
                    end = Offset(mx, padTop + chartH),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f))
                )
                drawCircle(
                    color = palette.lavender,
                    radius = 4.5.dp.toPx(),
                    center = Offset(mx, padTop + 5.dp.toPx())
                )
            }

            // Build line + gradient area
            val points = tempLogs.map { Offset(xForTs(it.timestampMillis), yForTemp(it.temperatureCelsius!!)) }
            if (points.size >= 2) {
                val fillPath = Path().apply {
                    moveTo(points.first().x, padTop + chartH)
                    points.forEach { lineTo(it.x, it.y) }
                    lineTo(points.last().x, padTop + chartH)
                    close()
                }
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(palette.peach.copy(alpha = 0.25f), Color.Transparent),
                        startY = padTop,
                        endY = padTop + chartH
                    )
                )

                val linePath = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    for (i in 1 until points.size) {
                        lineTo(points[i].x, points[i].y)
                    }
                }
                drawPath(
                    path = linePath,
                    color = palette.peach,
                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            points.forEachIndexed { idx, pt ->
                val tVal = tempLogs[idx].temperatureCelsius ?: 37f
                val dotColor = when {
                    tVal >= 38.5f -> palette.coralAlert
                    tVal >= 37.8f -> palette.oat
                    else -> palette.sage
                }
                drawCircle(color = palette.card, radius = 6.dp.toPx(), center = pt)
                drawCircle(color = dotColor, radius = 4.dp.toPx(), center = pt)
            }
        }

        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = DateTimeUtils.formatTime(tempLogs.first().timestampMillis),
                style = MaterialTheme.typography.labelSmall,
                color = palette.inkMuted
            )
            Text(
                text = tr("Linien: 38,0 °C · 38,5 °C", "Lines: 38.0 °C · 38.5 °C"),
                style = MaterialTheme.typography.labelSmall,
                color = palette.inkMuted
            )
            Text(
                text = "${"%.1f".format(tempLogs.last().temperatureCelsius)} °C (${DateTimeUtils.formatTime(tempLogs.last().timestampMillis)})",
                style = MaterialTheme.typography.labelSmall,
                color = palette.inkSecondary
            )
        }
    }
}

/**
 * Growth Curve Canvas showing baby weight trajectory (grams -> kg) over measurements
 * with a gentle WHO infant reference corridor.
 */
@Composable
fun GrowthWeightChart(
    birthWeightGrams: Int,
    birthEpochDay: Long,
    entries: List<GrowthEntryEntity>,
    modifier: Modifier = Modifier
) {
    val palette = LocalPastelPalette.current
    val pointsData = buildList {
        add(0.0 to birthWeightGrams / 1000f)
        entries.filter { it.weightGrams != null }.sortedBy { it.dateEpochDay }.forEach { e ->
            val m = ((e.dateEpochDay - birthEpochDay).coerceAtLeast(0L) / 30.4375)
            add(m to (e.weightGrams!! / 1000f))
        }
    }

    val maxMonth = (pointsData.maxOfOrNull { it.first } ?: 6.0).coerceAtLeast(6.0).coerceAtMost(36.0)
    val maxKg = (pointsData.maxOfOrNull { it.second } ?: 8f).coerceAtLeast(9.5f) + 1.2f

    LuxuryCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = tr("Gewichtskurve (kg)", "Weight Curve (kg)"),
                style = MaterialTheme.typography.titleMedium,
                color = palette.inkPrimary
            )
            LegendDot(color = palette.sage, label = tr("WHO-Bereich", "WHO Band"))
        }
        Spacer(Modifier.height(10.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(155.dp)
        ) {
            val pad = 12.dp.toPx()
            val w = size.width - pad * 2
            val h = size.height - pad * 2

            fun xForM(m: Double): Float = pad + ((m / maxMonth).toFloat().coerceIn(0f, 1f)) * w
            fun yForKg(kg: Float): Float = pad + h * (1f - (kg / maxKg).coerceIn(0f, 1f))

            // Approximate WHO P15..P85 soft sage band for 0..maxMonth
            val steps = 16
            val bandPath = Path()
            for (s in 0..steps) {
                val m = maxMonth * s / steps
                val upperKg = (3.9 + 0.72 * m - 0.014 * m * m).coerceAtLeast(4.0).toFloat()
                val pt = Offset(xForM(m), yForKg(upperKg))
                if (s == 0) bandPath.moveTo(pt.x, pt.y) else bandPath.lineTo(pt.x, pt.y)
            }
            for (s in steps downTo 0) {
                val m = maxMonth * s / steps
                val lowerKg = (2.8 + 0.50 * m - 0.010 * m * m).coerceAtLeast(2.5).toFloat()
                bandPath.lineTo(xForM(m), yForKg(lowerKg))
            }
            bandPath.close()
            drawPath(bandPath, color = palette.sageSoft.copy(alpha = 0.85f))

            val pts = pointsData.map { Offset(xForM(it.first), yForKg(it.second)) }
            if (pts.size >= 2) {
                val path = Path().apply {
                    moveTo(pts.first().x, pts.first().y)
                    pts.drop(1).forEach { lineTo(it.x, it.y) }
                }
                drawPath(path, color = palette.sage, style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round))
            }
            pts.forEach { pt ->
                drawCircle(color = palette.card, radius = 6.dp.toPx(), center = pt)
                drawCircle(color = palette.sageDeep, radius = 4.dp.toPx(), center = pt)
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(tr("Geburt", "Birth"), style = MaterialTheme.typography.labelSmall, color = palette.inkMuted)
            Text(
                tr("Aktuell: ${"%.2f".format(pointsData.last().second)} kg", "Latest: ${"%.2f".format(pointsData.last().second)} kg"),
                style = MaterialTheme.typography.labelSmall,
                color = palette.sageDeep
            )
            Text("${maxMonth.toInt()} ${tr("Mon.", "mo")}", style = MaterialTheme.typography.labelSmall, color = palette.inkMuted)
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    val palette = LocalPastelPalette.current
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = palette.inkMuted)
    }
}

/**
 * Interactive 20-Tooth Primary Deciduous Dental Chart.
 * Tap any tooth to record or remove its eruption date!
 */
data class BabyToothSpec(
    val code: String,
    val shortLabel: String,
    val name: BiText,
    val typicalMonths: BiText
)

object BabyTeethCatalog {
    val upperJaw = listOf(
        BabyToothSpec("U_L5", "M2", BiText("Oberkiefer Backenzahn 2 (links)", "Upper 2nd Molar (L)"), BiText("25–33 Mon.", "25–33 mo")),
        BabyToothSpec("U_L4", "M1", BiText("Oberkiefer Backenzahn 1 (links)", "Upper 1st Molar (L)"), BiText("13–19 Mon.", "13–19 mo")),
        BabyToothSpec("U_L3", "E", BiText("Oberkiefer Eckzahn (links)", "Upper Canine (L)"), BiText("16–22 Mon.", "16–22 mo")),
        BabyToothSpec("U_L2", "S2", BiText("Oberkiefer Schneidezahn 2 (links)", "Upper Lateral Incisor (L)"), BiText("9–13 Mon.", "9–13 mo")),
        BabyToothSpec("U_L1", "S1", BiText("Oberkiefer Schneidezahn 1 (links)", "Upper Central Incisor (L)"), BiText("8–12 Mon.", "8–12 mo")),
        BabyToothSpec("U_R1", "S1", BiText("Oberkiefer Schneidezahn 1 (rechts)", "Upper Central Incisor (R)"), BiText("8–12 Mon.", "8–12 mo")),
        BabyToothSpec("U_R2", "S2", BiText("Oberkiefer Schneidezahn 2 (rechts)", "Upper Lateral Incisor (R)"), BiText("9–13 Mon.", "9–13 mo")),
        BabyToothSpec("U_R3", "E", BiText("Oberkiefer Eckzahn (rechts)", "Upper Canine (R)"), BiText("16–22 Mon.", "16–22 mo")),
        BabyToothSpec("U_R4", "M1", BiText("Oberkiefer Backenzahn 1 (rechts)", "Upper 1st Molar (R)"), BiText("13–19 Mon.", "13–19 mo")),
        BabyToothSpec("U_R5", "M2", BiText("Oberkiefer Backenzahn 2 (rechts)", "Upper 2nd Molar (R)"), BiText("25–33 Mon.", "25–33 mo"))
    )

    val lowerJaw = listOf(
        BabyToothSpec("L_L5", "M2", BiText("Unterkiefer Backenzahn 2 (links)", "Lower 2nd Molar (L)"), BiText("23–31 Mon.", "23–31 mo")),
        BabyToothSpec("L_L4", "M1", BiText("Unterkiefer Backenzahn 1 (links)", "Lower 1st Molar (L)"), BiText("14–18 Mon.", "14–18 mo")),
        BabyToothSpec("L_L3", "E", BiText("Unterkiefer Eckzahn (links)", "Lower Canine (L)"), BiText("17–23 Mon.", "17–23 mo")),
        BabyToothSpec("L_L2", "S2", BiText("Unterkiefer Schneidezahn 2 (links)", "Lower Lateral Incisor (L)"), BiText("10–16 Mon.", "10–16 mo")),
        BabyToothSpec("L_L1", "S1", BiText("Unterkiefer Schneidezahn 1 (links)", "Lower Central Incisor (L)"), BiText("6–10 Mon.", "6–10 mo")),
        BabyToothSpec("L_R1", "S1", BiText("Unterkiefer Schneidezahn 1 (rechts)", "Lower Central Incisor (R)"), BiText("6–10 Mon.", "6–10 mo")),
        BabyToothSpec("L_R2", "S2", BiText("Unterkiefer Schneidezahn 2 (rechts)", "Lower Lateral Incisor (R)"), BiText("10–16 Mon.", "10–16 mo")),
        BabyToothSpec("L_R3", "E", BiText("Unterkiefer Eckzahn (rechts)", "Lower Canine (R)"), BiText("17–23 Mon.", "17–23 mo")),
        BabyToothSpec("L_R4", "M1", BiText("Unterkiefer Backenzahn 1 (rechts)", "Lower 1st Molar (R)"), BiText("14–18 Mon.", "14–18 mo")),
        BabyToothSpec("L_R5", "M2", BiText("Unterkiefer Backenzahn 2 (rechts)", "Lower 2nd Molar (R)"), BiText("23–31 Mon.", "23–31 mo"))
    )
}

@Composable
fun InteractiveTeethingChart(
    records: List<ToothRecordEntity>,
    onToggleTooth: (BabyToothSpec, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPastelPalette.current
    val eruptedMap = records.associateBy { it.toothCode }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = tr("Oberkiefer (Antippen zum Markieren)", "Upper Jaw (Tap to toggle)"),
            style = MaterialTheme.typography.labelMedium,
            color = palette.inkSecondary,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        ToothArchRow(
            specs = BabyTeethCatalog.upperJaw,
            eruptedCodes = eruptedMap.keys,
            isUpper = true,
            onTap = { spec -> onToggleTooth(spec, !eruptedMap.containsKey(spec.code)) }
        )

        Spacer(Modifier.height(4.dp))

        ToothArchRow(
            specs = BabyTeethCatalog.lowerJaw,
            eruptedCodes = eruptedMap.keys,
            isUpper = false,
            onTap = { spec -> onToggleTooth(spec, !eruptedMap.containsKey(spec.code)) }
        )
        Text(
            text = tr("Unterkiefer · ${records.size} / 20 Milchzähnchen", "Lower Jaw · ${records.size} / 20 Baby Teeth"),
            style = MaterialTheme.typography.labelMedium,
            color = palette.sageDeep,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ToothArchRow(
    specs: List<BabyToothSpec>,
    eruptedCodes: Set<String>,
    isUpper: Boolean,
    onTap: (BabyToothSpec) -> Unit
) {
    val palette = LocalPastelPalette.current
    val archOffsets = listOf(22.dp, 12.dp, 5.dp, 1.dp, 0.dp, 0.dp, 1.dp, 5.dp, 12.dp, 22.dp)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = if (isUpper) Alignment.Top else Alignment.Bottom
    ) {
        specs.forEachIndexed { idx, spec ->
            val erupted = eruptedCodes.contains(spec.code)
            val padOffset = archOffsets[idx]
            Surface(
                modifier = Modifier
                    .padding(top = if (isUpper) padOffset else 0.dp, bottom = if (!isUpper) padOffset else 0.dp)
                    .size(width = 29.dp, height = 38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onTap(spec) },
                shape = RoundedCornerShape(10.dp),
                color = if (erupted) palette.sage else palette.linen,
                border = BorderStroke(1.dp, if (erupted) palette.sageDeep else palette.hairline)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = spec.shortLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (erupted) Color.White else palette.inkMuted
                    )
                }
            }
        }
    }
}

/**
 * Crisp Canvas-drawn High-Contrast Visual Stimulation Cards (0–6 months).
 * Black, pure white, and bold newborn-focus red motifs!
 */
@Composable
fun HighContrastCardCanvas(
    patternIndex: Int,
    modifier: Modifier = Modifier
) {
    val red = Color(0xFFD62828)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(0.86f)
            .clip(RoundedCornerShape(28.dp))
            .background(Color.White)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val minDim = size.minDimension

            when (patternIndex % 6) {
                0 -> {
                    // Concentric Bullseye with bold red center
                    val rings = 7
                    for (r in rings downTo 1) {
                        val radius = minDim * 0.44f * (r.toFloat() / rings)
                        val color = when {
                            r == 1 -> red
                            r % 2 == 0 -> Color.Black
                            else -> Color.White
                        }
                        drawCircle(color = color, radius = radius, center = Offset(cx, cy))
                    }
                }
                1 -> {
                    // High-contrast Checkerboard with red central circle
                    val cols = 5
                    val cell = size.width / cols
                    val rows = (size.height / cell).toInt() + 1
                    for (r in 0 until rows) {
                        for (c in 0 until cols) {
                            if ((r + c) % 2 == 0) {
                                drawRect(Color.Black, Offset(c * cell, r * cell), Size(cell, cell))
                            }
                        }
                    }
                    drawCircle(color = Color.White, radius = minDim * 0.22f, center = Offset(cx, cy))
                    drawCircle(color = red, radius = minDim * 0.14f, center = Offset(cx, cy))
                }
                2 -> {
                    // Friendly High-Contrast Smiling Face (newborns love faces!)
                    drawCircle(Color.Black, radius = minDim * 0.42f, center = Offset(cx, cy), style = Stroke(14.dp.toPx()))
                    drawCircle(Color.Black, radius = minDim * 0.08f, center = Offset(cx - minDim * 0.15f, cy - minDim * 0.10f))
                    drawCircle(Color.White, radius = minDim * 0.025f, center = Offset(cx - minDim * 0.17f, cy - minDim * 0.12f))
                    drawCircle(Color.Black, radius = minDim * 0.08f, center = Offset(cx + minDim * 0.15f, cy - minDim * 0.10f))
                    drawCircle(Color.White, radius = minDim * 0.025f, center = Offset(cx + minDim * 0.13f, cy - minDim * 0.12f))
                    drawCircle(red, radius = minDim * 0.055f, center = Offset(cx, cy + minDim * 0.02f))
                    drawArc(
                        color = Color.Black,
                        startAngle = 20f,
                        sweepAngle = 140f,
                        useCenter = false,
                        topLeft = Offset(cx - minDim * 0.20f, cy - minDim * 0.02f),
                        size = Size(minDim * 0.40f, minDim * 0.28f),
                        style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                3 -> {
                    // Sunburst Rays
                    val rayCount = 12
                    for (i in 0 until rayCount) {
                        if (i % 2 == 0) {
                            val a1 = (i * 360.0 / rayCount) * PI / 180.0
                            val a2 = ((i + 1) * 360.0 / rayCount) * PI / 180.0
                            val dist = minDim * 0.85f
                            val path = Path().apply {
                                moveTo(cx, cy)
                                lineTo(cx + (cos(a1) * dist).toFloat(), cy + (sin(a1) * dist).toFloat())
                                lineTo(cx + (cos(a2) * dist).toFloat(), cy + (sin(a2) * dist).toFloat())
                                close()
                            }
                            drawPath(path, color = Color.Black)
                        }
                    }
                    drawCircle(Color.White, radius = minDim * 0.18f, center = Offset(cx, cy))
                    drawCircle(red, radius = minDim * 0.11f, center = Offset(cx, cy))
                }
                4 -> {
                    // Bold Contrast Waves
                    val bands = 8
                    val bandH = size.height / bands
                    for (b in 0 until bands) {
                        if (b % 2 == 0) {
                            val p = Path()
                            val baseY = b * bandH
                            p.moveTo(0f, baseY)
                            val steps = 32
                            for (s in 0..steps) {
                                val x = size.width * s / steps
                                val y = baseY + sin(s * PI * 2.0 / 16.0).toFloat() * (bandH * 0.32f)
                                p.lineTo(x, y)
                            }
                            p.lineTo(size.width, baseY + bandH)
                            p.lineTo(0f, baseY + bandH)
                            p.close()
                            drawPath(p, color = if (b == 4) red else Color.Black)
                        }
                    }
                }
                else -> {
                    // Geometric Star + Polka Dots on deep black canvas
                    drawRect(Color.Black, Offset.Zero, size)
                    val starPath = Path()
                    val pts = 10
                    val outerR = minDim * 0.36f
                    val innerR = minDim * 0.16f
                    for (i in 0 until pts) {
                        val angle = (-90.0 + i * 36.0) * PI / 180.0
                        val r = if (i % 2 == 0) outerR else innerR
                        val x = cx + (cos(angle) * r).toFloat()
                        val y = cy + (sin(angle) * r).toFloat()
                        if (i == 0) starPath.moveTo(x, y) else starPath.lineTo(x, y)
                    }
                    starPath.close()
                    drawPath(starPath, color = Color.White)
                    drawCircle(red, radius = minDim * 0.08f, center = Offset(cx, cy))
                    val cornerOffset = minDim * 0.34f
                    listOf(
                        Offset(cx - cornerOffset, cy - cornerOffset),
                        Offset(cx + cornerOffset, cy - cornerOffset),
                        Offset(cx - cornerOffset, cy + cornerOffset),
                        Offset(cx + cornerOffset, cy + cornerOffset)
                    ).forEach { drawCircle(Color.White, radius = minDim * 0.055f, center = it) }
                }
            }
        }
    }
}

/*
 * AllinOneBaby — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.officialmelock.lumanest.core.BiText
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

data class ContrastCardSpec(
    val index: Int,
    val title: BiText,
    val stage: BiText
)

/**
 * 28 curated newborn-to-6-month high-contrast visual stimulation cards
 * (0-2M pure black/white geometry, 2-4M friendly faces & animals, 4-6M red/gold focal accents).
 */
object ContrastCardsCatalog {
    val cards: List<ContrastCardSpec> = listOf(
        ContrastCardSpec(0, BiText("Zielscheibe", "Bullseye Rings"), BiText("0–2 Mon.", "0–2 Mo")),
        ContrastCardSpec(1, BiText("Schachbrett", "Checkerboard"), BiText("0–2 Mon.", "0–2 Mo")),
        ContrastCardSpec(2, BiText("Lächelndes Gesicht", "Smiling Face"), BiText("0–3 Mon.", "0–3 Mo")),
        ContrastCardSpec(3, BiText("Sonnenstrahlen", "Sunburst Rays"), BiText("0–2 Mon.", "0–2 Mo")),
        ContrastCardSpec(4, BiText("Kontrastwellen", "Ocean Waves"), BiText("0–3 Mon.", "0–3 Mo")),
        ContrastCardSpec(5, BiText("Sternennacht", "Starry Night"), BiText("0–3 Mon.", "0–3 Mo")),
        ContrastCardSpec(6, BiText("Hypnose-Spirale", "Magic Spiral"), BiText("0–3 Mon.", "0–3 Mo")),
        ContrastCardSpec(7, BiText("Halbmond & Sterne", "Crescent Moon"), BiText("0–3 Mon.", "0–3 Mo")),
        ContrastCardSpec(8, BiText("Schmetterling", "Butterfly"), BiText("1–4 Mon.", "1–4 Mo")),
        ContrastCardSpec(9, BiText("Süße Eule", "Little Owl"), BiText("1–4 Mon.", "1–4 Mo")),
        ContrastCardSpec(10, BiText("Diagonale Streifen", "Bold Stripes"), BiText("0–2 Mon.", "0–2 Mo")),
        ContrastCardSpec(11, BiText("Panda-Gesicht", "Panda Face"), BiText("1–4 Mon.", "1–4 Mo")),
        ContrastCardSpec(12, BiText("Kontrast-Herz", "Bold Heart"), BiText("2–5 Mon.", "2–5 Mo")),
        ContrastCardSpec(13, BiText("Segelboot", "Sailboat"), BiText("2–5 Mon.", "2–5 Mo")),
        ContrastCardSpec(14, BiText("Windrad", "Pinwheel"), BiText("0–3 Mon.", "0–3 Mo")),
        ContrastCardSpec(15, BiText("Punkte-Feld", "Polka Dots"), BiText("0–2 Mon.", "0–2 Mo")),
        ContrastCardSpec(16, BiText("Kätzchen", "Friendly Cat"), BiText("1–4 Mon.", "1–4 Mo")),
        ContrastCardSpec(17, BiText("Kleiner Wal", "Happy Whale"), BiText("2–5 Mon.", "2–5 Mo")),
        ContrastCardSpec(18, BiText("Gänseblümchen", "Blooming Daisy"), BiText("2–5 Mon.", "2–5 Mo")),
        ContrastCardSpec(19, BiText("Zickzack-Berge", "Zigzag Peaks"), BiText("0–3 Mon.", "0–3 Mo")),
        ContrastCardSpec(20, BiText("Kleiner Bär", "Teddy Bear"), BiText("1–4 Mon.", "1–4 Mo")),
        ContrastCardSpec(21, BiText("Heißluftballon", "Hot Air Balloon"), BiText("2–6 Mon.", "2–6 Mo")),
        ContrastCardSpec(22, BiText("Rakete im All", "Space Rocket"), BiText("2–6 Mon.", "2–6 Mo")),
        ContrastCardSpec(23, BiText("Marienkäfer (Rot)", "Ladybug (Red)"), BiText("3–6 Mon.", "3–6 Mo")),
        ContrastCardSpec(24, BiText("Roter Apfel", "Red Apple"), BiText("3–6 Mon.", "3–6 Mo")),
        ContrastCardSpec(25, BiText("Biene & Streifen", "Happy Bee"), BiText("3–6 Mon.", "3–6 Mo")),
        ContrastCardSpec(26, BiText("Wölkchen & Tropfen", "Cloud & Drops"), BiText("2–5 Mon.", "2–5 Mo")),
        ContrastCardSpec(27, BiText("Rauten-Muster", "Diamond Grid"), BiText("0–3 Mon.", "0–3 Mo"))
    )
}

@Composable
fun ContrastCardArtCanvas(
    patternIndex: Int,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 28.dp,
    borderColor: Color = Color(0xFF1A1A1A),
    borderWidth: Dp = 2.dp
) {
    Surface(
        modifier = modifier.aspectRatio(1f),
        shape = RoundedCornerShape(cornerRadius),
        color = Color.White,
        border = BorderStroke(borderWidth, borderColor)
    ) {
        Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawContrastPattern(patternIndex)
            }
        }
    }
}

private fun DrawScope.drawContrastPattern(patternIndex: Int) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val d = min(size.width, size.height)
    val red = Color(0xFFD62828)
    val gold = Color(0xFFF4B400)
    val strokeBold = d * 0.042f
    val strokeMed = d * 0.028f

    when (patternIndex % 28) {
        0 -> { // Bullseye Rings
            val rings = 7
            for (i in rings downTo 1) {
                val r = (d * 0.48f) * (i.toFloat() / rings)
                val col = when {
                    i == 1 -> red
                    i % 2 == 1 -> Color.Black
                    else -> Color.White
                }
                drawCircle(color = col, radius = r, center = Offset(cx, cy))
            }
        }
        1 -> { // Checkerboard
            val cells = 6
            val cell = d / cells
            for (r in 0 until cells) {
                for (c in 0 until cells) {
                    if ((r + c) % 2 == 0) {
                        drawRect(Color.Black, Offset(c * cell, r * cell), Size(cell + 0.5f, cell + 0.5f))
                    }
                }
            }
            drawCircle(Color.White, d * 0.21f, Offset(cx, cy))
            drawCircle(red, d * 0.13f, Offset(cx, cy))
        }
        2 -> { // Smiling Face
            drawCircle(Color.Black, d * 0.41f, Offset(cx, cy), style = Stroke(strokeBold))
            drawCircle(Color.Black, d * 0.082f, Offset(cx - d * 0.15f, cy - d * 0.10f))
            drawCircle(Color.White, d * 0.026f, Offset(cx - d * 0.17f, cy - d * 0.12f))
            drawCircle(Color.Black, d * 0.082f, Offset(cx + d * 0.15f, cy - d * 0.10f))
            drawCircle(Color.White, d * 0.026f, Offset(cx + d * 0.13f, cy - d * 0.12f))
            drawCircle(red, d * 0.052f, Offset(cx, cy + d * 0.02f))
            drawArc(
                color = Color.Black, startAngle = 20f, sweepAngle = 140f, useCenter = false,
                topLeft = Offset(cx - d * 0.20f, cy - d * 0.02f),
                size = Size(d * 0.40f, d * 0.28f),
                style = Stroke(strokeBold, cap = StrokeCap.Round)
            )
        }
        3 -> { // Sunburst Rays
            val rays = 12
            for (i in 0 until rays step 2) {
                val a1 = (i * 360.0 / rays) * PI / 180.0
                val a2 = ((i + 1) * 360.0 / rays) * PI / 180.0
                val dist = d * 0.85f
                val p = Path().apply {
                    moveTo(cx, cy)
                    lineTo(cx + (cos(a1) * dist).toFloat(), cy + (sin(a1) * dist).toFloat())
                    lineTo(cx + (cos(a2) * dist).toFloat(), cy + (sin(a2) * dist).toFloat())
                    close()
                }
                drawPath(p, Color.Black)
            }
            drawCircle(Color.White, d * 0.19f, Offset(cx, cy))
            drawCircle(red, d * 0.11f, Offset(cx, cy))
        }
        4 -> { // Ocean Waves
            val bands = 8
            val bh = size.height / bands
            for (b in 0 until bands step 2) {
                val p = Path()
                val baseY = b * bh
                p.moveTo(0f, baseY)
                for (s in 0..32) {
                    val x = size.width * s / 32f
                    val y = baseY + sin(s * PI * 2.0 / 16.0).toFloat() * (bh * 0.34f)
                    p.lineTo(x, y)
                }
                p.lineTo(size.width, baseY + bh)
                p.lineTo(0f, baseY + bh)
                p.close()
                drawPath(p, if (b == 4) red else Color.Black)
            }
        }
        5 -> { // Starry Night
            drawRect(Color.Black, Offset.Zero, size)
            drawStarShape(Offset(cx, cy), d * 0.34f, d * 0.15f, Color.White)
            drawCircle(red, d * 0.075f, Offset(cx, cy))
            val co = d * 0.33f
            listOf(Offset(cx - co, cy - co), Offset(cx + co, cy - co), Offset(cx - co, cy + co), Offset(cx + co, cy + co))
                .forEach { drawCircle(Color.White, d * 0.055f, it) }
        }
        6 -> { // Magic Spiral
            val p = Path()
            val turns = 4.2f
            val steps = 220
            for (i in 0..steps) {
                val t = i.toFloat() / steps
                val angle = t * turns * 2.0 * PI
                val r = t * d * 0.45f
                val x = cx + (cos(angle) * r).toFloat()
                val y = cy + (sin(angle) * r).toFloat()
                if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
            }
            drawPath(p, Color.Black, style = Stroke(d * 0.052f, cap = StrokeCap.Round))
            drawCircle(red, d * 0.06f, Offset(cx, cy))
        }
        7 -> { // Crescent Moon & Stars
            drawRect(Color.Black, Offset.Zero, size)
            drawCircle(Color.White, d * 0.32f, Offset(cx - d * 0.04f, cy))
            drawCircle(Color.Black, d * 0.27f, Offset(cx + d * 0.09f, cy - d * 0.05f))
            drawStarShape(Offset(cx + d * 0.22f, cy - d * 0.16f), d * 0.10f, d * 0.045f, Color.White)
            drawStarShape(Offset(cx + d * 0.26f, cy + d * 0.14f), d * 0.07f, d * 0.032f, gold)
            drawCircle(Color.White, d * 0.03f, Offset(cx - d * 0.32f, cy - d * 0.30f))
            drawCircle(Color.White, d * 0.035f, Offset(cx - d * 0.28f, cy + d * 0.32f))
        }
        8 -> { // Butterfly
            // Upper & lower wings
            drawCircle(Color.Black, d * 0.21f, Offset(cx - d * 0.20f, cy - d * 0.10f))
            drawCircle(Color.Black, d * 0.21f, Offset(cx + d * 0.20f, cy - d * 0.10f))
            drawCircle(Color.Black, d * 0.15f, Offset(cx - d * 0.16f, cy + d * 0.15f))
            drawCircle(Color.Black, d * 0.15f, Offset(cx + d * 0.16f, cy + d * 0.15f))
            // Wing eye spots
            drawCircle(Color.White, d * 0.095f, Offset(cx - d * 0.21f, cy - d * 0.11f))
            drawCircle(Color.White, d * 0.095f, Offset(cx + d * 0.21f, cy - d * 0.11f))
            drawCircle(red, d * 0.048f, Offset(cx - d * 0.21f, cy - d * 0.11f))
            drawCircle(red, d * 0.048f, Offset(cx + d * 0.21f, cy - d * 0.11f))
            drawCircle(Color.White, d * 0.06f, Offset(cx - d * 0.16f, cy + d * 0.15f))
            drawCircle(Color.White, d * 0.06f, Offset(cx + d * 0.16f, cy + d * 0.15f))
            // Body & antennae
            drawRoundRect(Color.Black, Offset(cx - d * 0.045f, cy - d * 0.22f), Size(d * 0.09f, d * 0.48f), CornerRadius(d * 0.05f))
            drawLine(Color.Black, Offset(cx - d * 0.02f, cy - d * 0.20f), Offset(cx - d * 0.12f, cy - d * 0.35f), strokeMed, StrokeCap.Round)
            drawLine(Color.Black, Offset(cx + d * 0.02f, cy - d * 0.20f), Offset(cx + d * 0.12f, cy - d * 0.35f), strokeMed, StrokeCap.Round)
            drawCircle(Color.Black, d * 0.032f, Offset(cx - d * 0.12f, cy - d * 0.35f))
            drawCircle(Color.Black, d * 0.032f, Offset(cx + d * 0.12f, cy - d * 0.35f))
        }
        9 -> { // Little Owl
            drawOval(Color.Black, Offset(cx - d * 0.30f, cy - d * 0.30f), Size(d * 0.60f, d * 0.66f))
            // Ear tufts
            val leftEar = Path().apply { moveTo(cx - d * 0.26f, cy - d * 0.18f); lineTo(cx - d * 0.28f, cy - d * 0.38f); lineTo(cx - d * 0.10f, cy - d * 0.28f); close() }
            val rightEar = Path().apply { moveTo(cx + d * 0.26f, cy - d * 0.18f); lineTo(cx + d * 0.28f, cy - d * 0.38f); lineTo(cx + d * 0.10f, cy - d * 0.28f); close() }
            drawPath(leftEar, Color.Black); drawPath(rightEar, Color.Black)
            // Huge contrast eyes
            drawCircle(Color.White, d * 0.13f, Offset(cx - d * 0.13f, cy - d * 0.08f))
            drawCircle(Color.White, d * 0.13f, Offset(cx + d * 0.13f, cy - d * 0.08f))
            drawCircle(Color.Black, d * 0.068f, Offset(cx - d * 0.12f, cy - d * 0.08f))
            drawCircle(Color.Black, d * 0.068f, Offset(cx + d * 0.12f, cy - d * 0.08f))
            drawCircle(Color.White, d * 0.022f, Offset(cx - d * 0.14f, cy - d * 0.10f))
            drawCircle(Color.White, d * 0.022f, Offset(cx + d * 0.10f, cy - d * 0.10f))
            // Beak & belly stripes
            val beak = Path().apply { moveTo(cx, cy + d * 0.08f); lineTo(cx - d * 0.055f, cy - d * 0.01f); lineTo(cx + d * 0.055f, cy - d * 0.01f); close() }
            drawPath(beak, gold)
            drawOval(Color.White, Offset(cx - d * 0.16f, cy + d * 0.11f), Size(d * 0.32f, d * 0.20f))
            drawLine(Color.Black, Offset(cx - d * 0.11f, cy + d * 0.18f), Offset(cx + d * 0.11f, cy + d * 0.18f), strokeMed, StrokeCap.Round)
            drawLine(Color.Black, Offset(cx - d * 0.08f, cy + d * 0.24f), Offset(cx + d * 0.08f, cy + d * 0.24f), strokeMed, StrokeCap.Round)
        }
        10 -> { // Bold Diagonal Stripes
            val sw = d * 0.12f
            for (i in -6..10 step 2) {
                val x0 = i * sw
                val p = Path().apply {
                    moveTo(x0, 0f)
                    lineTo(x0 + sw, 0f)
                    lineTo(x0 + sw - size.height, size.height)
                    lineTo(x0 - size.height, size.height)
                    close()
                }
                drawPath(p, Color.Black)
            }
        }
        11 -> { // Panda Face
            drawCircle(Color.Black, d * 0.13f, Offset(cx - d * 0.27f, cy - d * 0.26f))
            drawCircle(Color.Black, d * 0.13f, Offset(cx + d * 0.27f, cy - d * 0.26f))
            drawCircle(Color.White, d * 0.35f, Offset(cx, cy + d * 0.02f))
            drawCircle(Color.Black, d * 0.35f, Offset(cx, cy + d * 0.02f), style = Stroke(strokeBold))
            // Eye patches
            drawOval(Color.Black, Offset(cx - d * 0.24f, cy - d * 0.14f), Size(d * 0.17f, d * 0.21f))
            drawOval(Color.Black, Offset(cx + d * 0.07f, cy - d * 0.14f), Size(d * 0.17f, d * 0.21f))
            drawCircle(Color.White, d * 0.042f, Offset(cx - d * 0.14f, cy - d * 0.05f))
            drawCircle(Color.White, d * 0.042f, Offset(cx + d * 0.14f, cy - d * 0.05f))
            // Nose & smile
            drawOval(Color.Black, Offset(cx - d * 0.065f, cy + d * 0.06f), Size(d * 0.13f, d * 0.085f))
            drawArc(Color.Black, 10f, 160f, false, Offset(cx - d * 0.10f, cy + d * 0.10f), Size(d * 0.20f, d * 0.14f), style = Stroke(strokeMed, cap = StrokeCap.Round))
        }
        12 -> { // Bold Contrast Heart
            drawRect(Color.Black, Offset.Zero, size)
            val hp = Path().apply {
                moveTo(cx, cy + d * 0.34f)
                cubicTo(cx - d * 0.44f, cy + d * 0.06f, cx - d * 0.42f, cy - d * 0.34f, cx, cy - d * 0.14f)
                cubicTo(cx + d * 0.42f, cy - d * 0.34f, cx + d * 0.44f, cy + d * 0.06f, cx, cy + d * 0.34f)
                close()
            }
            drawPath(hp, Color.White)
            val inner = Path().apply {
                moveTo(cx, cy + d * 0.20f)
                cubicTo(cx - d * 0.26f, cy + d * 0.03f, cx - d * 0.25f, cy - d * 0.20f, cx, cy - d * 0.08f)
                cubicTo(cx + d * 0.25f, cy - d * 0.20f, cx + d * 0.26f, cy + d * 0.03f, cx, cy + d * 0.20f)
                close()
            }
            drawPath(inner, red)
        }
        13 -> { // Sailboat on Waves
            // Mast & Sails
            drawLine(Color.Black, Offset(cx, cy - d * 0.34f), Offset(cx, cy + d * 0.12f), strokeMed, StrokeCap.Round)
            val sail1 = Path().apply { moveTo(cx + d * 0.02f, cy - d * 0.32f); lineTo(cx + d * 0.30f, cy + d * 0.08f); lineTo(cx + d * 0.02f, cy + d * 0.08f); close() }
            val sail2 = Path().apply { moveTo(cx - d * 0.02f, cy - d * 0.24f); lineTo(cx - d * 0.24f, cy + d * 0.08f); lineTo(cx - d * 0.02f, cy + d * 0.08f); close() }
            drawPath(sail1, Color.Black)
            drawPath(sail2, Color.Black, style = Stroke(strokeMed))
            // Hull
            val hull = Path().apply {
                moveTo(cx - d * 0.32f, cy + d * 0.12f)
                lineTo(cx + d * 0.32f, cy + d * 0.12f)
                lineTo(cx + d * 0.22f, cy + d * 0.27f)
                lineTo(cx - d * 0.22f, cy + d * 0.27f)
                close()
            }
            drawPath(hull, Color.Black)
            drawCircle(red, d * 0.045f, Offset(cx + d * 0.08f, cy - d * 0.33f))
            // Wave lines
            drawLine(Color.Black, Offset(d * 0.08f, cy + d * 0.35f), Offset(d * 0.92f, cy + d * 0.35f), strokeBold, StrokeCap.Round)
        }
        14 -> { // Pinwheel
            val blades = 8
            for (i in 0 until blades step 2) {
                val a1 = (i * 360.0 / blades) * PI / 180.0
                val a2 = ((i + 1) * 360.0 / blades) * PI / 180.0
                val p = Path().apply {
                    moveTo(cx, cy)
                    lineTo(cx + (cos(a1) * d * 0.44f).toFloat(), cy + (sin(a1) * d * 0.44f).toFloat())
                    lineTo(cx + (cos((a1 + a2) / 2.0) * d * 0.32f).toFloat(), cy + (sin((a1 + a2) / 2.0) * d * 0.32f).toFloat())
                    close()
                }
                drawPath(p, Color.Black)
            }
            drawCircle(Color.Black, d * 0.44f, Offset(cx, cy), style = Stroke(strokeMed))
            drawCircle(Color.White, d * 0.11f, Offset(cx, cy))
            drawCircle(red, d * 0.06f, Offset(cx, cy))
        }
        15 -> { // Bold Polka Dots
            val grid = 4
            val step = d / (grid + 0.5f)
            for (r in 0 until grid) {
                for (c in 0 until grid) {
                    val x = step * 0.75f + c * step
                    val y = step * 0.75f + r * step
                    val rad = if ((r + c) % 2 == 0) d * 0.092f else d * 0.052f
                    drawCircle(if (r == 1 && c == 2) red else Color.Black, rad, Offset(x, y))
                }
            }
        }
        16 -> { // Friendly Cat
            val earL = Path().apply { moveTo(cx - d * 0.28f, cy - d * 0.08f); lineTo(cx - d * 0.28f, cy - d * 0.36f); lineTo(cx - d * 0.04f, cy - d * 0.22f); close() }
            val earR = Path().apply { moveTo(cx + d * 0.28f, cy - d * 0.08f); lineTo(cx + d * 0.28f, cy - d * 0.36f); lineTo(cx + d * 0.04f, cy - d * 0.22f); close() }
            drawPath(earL, Color.Black); drawPath(earR, Color.Black)
            drawCircle(Color.Black, d * 0.30f, Offset(cx, cy + d * 0.03f))
            drawCircle(Color.White, d * 0.075f, Offset(cx - d * 0.11f, cy - d * 0.02f))
            drawCircle(Color.White, d * 0.075f, Offset(cx + d * 0.11f, cy - d * 0.02f))
            drawCircle(Color.Black, d * 0.036f, Offset(cx - d * 0.11f, cy - d * 0.02f))
            drawCircle(Color.Black, d * 0.036f, Offset(cx + d * 0.11f, cy - d * 0.02f))
            val nose = Path().apply { moveTo(cx, cy + d * 0.11f); lineTo(cx - d * 0.045f, cy + d * 0.06f); lineTo(cx + d * 0.045f, cy + d * 0.06f); close() }
            drawPath(nose, red)
            // Whiskers
            listOf(-1f, 1f).forEach { s ->
                drawLine(Color.White, Offset(cx + s * d * 0.12f, cy + d * 0.10f), Offset(cx + s * d * 0.36f, cy + d * 0.06f), strokeMed * 0.7f, StrokeCap.Round)
                drawLine(Color.White, Offset(cx + s * d * 0.12f, cy + d * 0.14f), Offset(cx + s * d * 0.36f, cy + d * 0.16f), strokeMed * 0.7f, StrokeCap.Round)
            }
        }
        17 -> { // Happy Whale
            drawOval(Color.Black, Offset(cx - d * 0.34f, cy - d * 0.12f), Size(d * 0.56f, d * 0.38f))
            // Tail
            val tail = Path().apply {
                moveTo(cx + d * 0.16f, cy + d * 0.08f)
                lineTo(cx + d * 0.38f, cy - d * 0.08f)
                lineTo(cx + d * 0.34f, cy + d * 0.16f)
                lineTo(cx + d * 0.38f, cy + d * 0.24f)
                close()
            }
            drawPath(tail, Color.Black)
            // Eye & Belly
            drawCircle(Color.White, d * 0.055f, Offset(cx - d * 0.18f, cy + d * 0.02f))
            drawCircle(Color.Black, d * 0.026f, Offset(cx - d * 0.19f, cy + d * 0.02f))
            drawArc(Color.White, 10f, 150f, false, Offset(cx - d * 0.30f, cy + d * 0.05f), Size(d * 0.34f, d * 0.18f), style = Stroke(strokeMed, cap = StrokeCap.Round))
            // Water spout drops
            drawLine(Color.Black, Offset(cx - d * 0.08f, cy - d * 0.14f), Offset(cx - d * 0.08f, cy - d * 0.32f), strokeMed, StrokeCap.Round)
            drawCircle(Color.Black, d * 0.05f, Offset(cx - d * 0.18f, cy - d * 0.30f))
            drawCircle(Color.Black, d * 0.05f, Offset(cx + d * 0.02f, cy - d * 0.30f))
        }
        18 -> { // Blooming Daisy
            val petals = 8
            for (i in 0 until petals) {
                val a = (i * 360.0 / petals) * PI / 180.0
                val px = cx + (cos(a) * d * 0.25f).toFloat()
                val py = cy + (sin(a) * d * 0.25f).toFloat()
                drawCircle(Color.Black, d * 0.125f, Offset(px, py))
                drawCircle(Color.White, d * 0.055f, Offset(px, py))
            }
            drawCircle(Color.White, d * 0.17f, Offset(cx, cy))
            drawCircle(gold, d * 0.13f, Offset(cx, cy))
            drawCircle(Color.Black, d * 0.13f, Offset(cx, cy), style = Stroke(strokeMed))
        }
        19 -> { // Zigzag Mountain Peaks
            val rows = 5
            val rh = size.height / rows
            for (r in 0 until rows) {
                val p = Path()
                val yBase = r * rh + rh * 0.5f
                val peaks = 6
                val pw = size.width / peaks
                p.moveTo(0f, yBase)
                for (k in 0..peaks) {
                    val x = k * pw
                    val y = if (k % 2 == 0) yBase - rh * 0.28f else yBase + rh * 0.28f
                    p.lineTo(x, y)
                }
                drawPath(p, if (r == 2) red else Color.Black, style = Stroke(d * 0.065f, cap = StrokeCap.Round))
            }
        }
        20 -> { // Teddy Bear Face
            drawCircle(Color.Black, d * 0.14f, Offset(cx - d * 0.26f, cy - d * 0.24f))
            drawCircle(Color.Black, d * 0.14f, Offset(cx + d * 0.26f, cy - d * 0.24f))
            drawCircle(Color.White, d * 0.06f, Offset(cx - d * 0.26f, cy - d * 0.24f))
            drawCircle(Color.White, d * 0.06f, Offset(cx + d * 0.26f, cy - d * 0.24f))
            drawCircle(Color.Black, d * 0.33f, Offset(cx, cy + d * 0.03f))
            drawCircle(Color.White, d * 0.065f, Offset(cx - d * 0.12f, cy - d * 0.05f))
            drawCircle(Color.White, d * 0.065f, Offset(cx + d * 0.12f, cy - d * 0.05f))
            drawCircle(Color.Black, d * 0.032f, Offset(cx - d * 0.12f, cy - d * 0.05f))
            drawCircle(Color.Black, d * 0.032f, Offset(cx + d * 0.12f, cy - d * 0.05f))
            drawOval(Color.White, Offset(cx - d * 0.15f, cy + d * 0.04f), Size(d * 0.30f, d * 0.22f))
            drawOval(Color.Black, Offset(cx - d * 0.06f, cy + d * 0.07f), Size(d * 0.12f, d * 0.08f))
            drawLine(Color.Black, Offset(cx, cy + d * 0.14f), Offset(cx, cy + d * 0.21f), strokeMed * 0.8f, StrokeCap.Round)
        }
        21 -> { // Hot Air Balloon
            drawCircle(Color.Black, d * 0.29f, Offset(cx, cy - d * 0.10f))
            drawOval(Color.White, Offset(cx - d * 0.12f, cy - d * 0.38f), Size(d * 0.24f, d * 0.56f))
            drawOval(red, Offset(cx - d * 0.055f, cy - d * 0.37f), Size(d * 0.11f, d * 0.54f))
            drawLine(Color.Black, Offset(cx - d * 0.10f, cy + d * 0.17f), Offset(cx - d * 0.07f, cy + d * 0.27f), strokeMed)
            drawLine(Color.Black, Offset(cx + d * 0.10f, cy + d * 0.17f), Offset(cx + d * 0.07f, cy + d * 0.27f), strokeMed)
            drawRoundRect(Color.Black, Offset(cx - d * 0.10f, cy + d * 0.26f), Size(d * 0.20f, d * 0.14f), CornerRadius(d * 0.03f))
        }
        22 -> { // Space Rocket
            drawRect(Color.Black, Offset.Zero, size)
            val body = Path().apply {
                moveTo(cx, cy - d * 0.38f)
                cubicTo(cx + d * 0.22f, cy - d * 0.14f, cx + d * 0.18f, cy + d * 0.18f, cx + d * 0.14f, cy + d * 0.24f)
                lineTo(cx - d * 0.14f, cy + d * 0.24f)
                cubicTo(cx - d * 0.18f, cy + d * 0.18f, cx - d * 0.22f, cy - d * 0.14f, cx, cy - d * 0.38f)
                close()
            }
            drawPath(body, Color.White)
            // Fins
            val finL = Path().apply { moveTo(cx - d * 0.16f, cy + d * 0.06f); lineTo(cx - d * 0.30f, cy + d * 0.28f); lineTo(cx - d * 0.14f, cy + d * 0.24f); close() }
            val finR = Path().apply { moveTo(cx + d * 0.16f, cy + d * 0.06f); lineTo(cx + d * 0.30f, cy + d * 0.28f); lineTo(cx + d * 0.14f, cy + d * 0.24f); close() }
            drawPath(finL, red); drawPath(finR, red)
            drawCircle(Color.Black, d * 0.09f, Offset(cx, cy - d * 0.04f))
            drawCircle(Color.White, d * 0.04f, Offset(cx, cy - d * 0.04f))
            // Flame
            val flame = Path().apply { moveTo(cx - d * 0.08f, cy + d * 0.25f); lineTo(cx, cy + d * 0.42f); lineTo(cx + d * 0.08f, cy + d * 0.25f); close() }
            drawPath(flame, gold)
        }
        23 -> { // Cute Ladybug (Red Accent)
            drawCircle(Color.Black, d * 0.14f, Offset(cx, cy - d * 0.24f))
            drawCircle(red, d * 0.31f, Offset(cx, cy + d * 0.06f))
            drawCircle(Color.Black, d * 0.31f, Offset(cx, cy + d * 0.06f), style = Stroke(strokeBold))
            drawLine(Color.Black, Offset(cx, cy - d * 0.24f), Offset(cx, cy + d * 0.37f), strokeBold)
            listOf(
                Offset(cx - d * 0.14f, cy - d * 0.04f),
                Offset(cx + d * 0.14f, cy - d * 0.04f),
                Offset(cx - d * 0.16f, cy + d * 0.14f),
                Offset(cx + d * 0.16f, cy + d * 0.14f),
                Offset(cx - d * 0.09f, cy + d * 0.25f),
                Offset(cx + d * 0.09f, cy + d * 0.25f)
            ).forEach { drawCircle(Color.Black, d * 0.055f, it) }
            drawCircle(Color.White, d * 0.03f, Offset(cx - d * 0.05f, cy - d * 0.27f))
            drawCircle(Color.White, d * 0.03f, Offset(cx + d * 0.05f, cy - d * 0.27f))
        }
        24 -> { // Red Apple
            drawCircle(red, d * 0.26f, Offset(cx - d * 0.10f, cy + d * 0.08f))
            drawCircle(red, d * 0.26f, Offset(cx + d * 0.10f, cy + d * 0.08f))
            drawCircle(Color.Black, d * 0.26f, Offset(cx - d * 0.10f, cy + d * 0.08f), style = Stroke(strokeMed))
            drawCircle(Color.Black, d * 0.26f, Offset(cx + d * 0.10f, cy + d * 0.08f), style = Stroke(strokeMed))
            drawCircle(red, d * 0.24f, Offset(cx, cy + d * 0.08f))
            // Stem & Leaf
            drawLine(Color.Black, Offset(cx, cy - d * 0.15f), Offset(cx, cy - d * 0.34f), strokeBold, StrokeCap.Round)
            drawOval(Color.Black, Offset(cx + d * 0.02f, cy - d * 0.35f), Size(d * 0.22f, d * 0.12f))
            drawCircle(Color.White, d * 0.055f, Offset(cx - d * 0.16f, cy - d * 0.02f))
        }
        25 -> { // Happy Bee & Gold Stripes
            // Wings
            drawOval(Color.Black, Offset(cx - d * 0.18f, cy - d * 0.34f), Size(d * 0.18f, d * 0.24f), style = Stroke(strokeMed))
            drawOval(Color.Black, Offset(cx + d * 0.02f, cy - d * 0.34f), Size(d * 0.18f, d * 0.24f), style = Stroke(strokeMed))
            // Body
            drawOval(gold, Offset(cx - d * 0.34f, cy - d * 0.16f), Size(d * 0.68f, d * 0.42f))
            drawRect(Color.Black, Offset(cx - d * 0.12f, cy - d * 0.15f), Size(d * 0.09f, d * 0.40f))
            drawRect(Color.Black, Offset(cx + d * 0.07f, cy - d * 0.15f), Size(d * 0.09f, d * 0.40f))
            drawOval(Color.Black, Offset(cx - d * 0.34f, cy - d * 0.16f), Size(d * 0.68f, d * 0.42f), style = Stroke(strokeBold))
            drawCircle(Color.Black, d * 0.05f, Offset(cx - d * 0.22f, cy + d * 0.01f))
            drawCircle(Color.White, d * 0.018f, Offset(cx - d * 0.23f, cy - d * 0.005f))
        }
        26 -> { // Smiling Cloud & Raindrops
            drawCircle(Color.Black, d * 0.17f, Offset(cx - d * 0.18f, cy - d * 0.08f))
            drawCircle(Color.Black, d * 0.21f, Offset(cx, cy - d * 0.16f))
            drawCircle(Color.Black, d * 0.17f, Offset(cx + d * 0.19f, cy - d * 0.08f))
            drawRoundRect(Color.Black, Offset(cx - d * 0.22f, cy - d * 0.10f), Size(d * 0.44f, d * 0.20f), CornerRadius(d * 0.08f))
            drawCircle(Color.White, d * 0.042f, Offset(cx - d * 0.09f, cy - d * 0.08f))
            drawCircle(Color.White, d * 0.042f, Offset(cx + d * 0.09f, cy - d * 0.08f))
            drawArc(Color.White, 15f, 150f, false, Offset(cx - d * 0.09f, cy - d * 0.05f), Size(d * 0.18f, d * 0.10f), style = Stroke(strokeMed * 0.8f, cap = StrokeCap.Round))
            // Raindrops
            listOf(-0.22f, 0f, 0.22f).forEachIndexed { i, dx ->
                val dy = if (i == 1) 0.28f else 0.22f
                drawCircle(if (i == 1) red else Color.Black, d * 0.055f, Offset(cx + d * dx, cy + d * dy))
            }
        }
        else -> { // 27: Diamond Grid
            val cols = 4
            val step = d / cols
            for (r in 0 until cols) {
                for (c in 0 until cols) {
                    val x = (c + 0.5f) * step
                    val y = (r + 0.5f) * step
                    val half = step * 0.44f
                    val dp = Path().apply {
                        moveTo(x, y - half)
                        lineTo(x + half, y)
                        lineTo(x, y + half)
                        lineTo(x - half, y)
                        close()
                    }
                    drawPath(dp, if ((r + c) % 2 == 0) Color.Black else Color.White)
                    if ((r + c) % 2 == 1) {
                        drawPath(dp, Color.Black, style = Stroke(strokeMed * 0.7f))
                        drawCircle(if (r == 1 && c == 2) red else Color.Black, step * 0.14f, Offset(x, y))
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawStarShape(center: Offset, outerR: Float, innerR: Float, color: Color) {
    val p = Path()
    for (i in 0 until 10) {
        val angle = (-90.0 + i * 36.0) * PI / 180.0
        val r = if (i % 2 == 0) outerR else innerR
        val x = center.x + (cos(angle) * r).toFloat()
        val y = center.y + (sin(angle) * r).toFloat()
        if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
    }
    p.close()
    drawPath(p, color)
}

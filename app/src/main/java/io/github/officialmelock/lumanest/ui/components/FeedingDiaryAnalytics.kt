/*
 * AllinOneBaby — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material.icons.automirrored.outlined.TrendingFlat
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BabyChangingStation
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.LocalDrink
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.officialmelock.lumanest.core.AppLanguage
import io.github.officialmelock.lumanest.core.DateTimeUtils
import io.github.officialmelock.lumanest.core.LocalAppLanguage
import io.github.officialmelock.lumanest.core.tr
import io.github.officialmelock.lumanest.data.local.CareLogEntity
import io.github.officialmelock.lumanest.data.local.FeedingEntryEntity
import io.github.officialmelock.lumanest.domain.DailyCareSummary
import io.github.officialmelock.lumanest.domain.DiaryChartMetric
import io.github.officialmelock.lumanest.domain.DiaryInsight
import io.github.officialmelock.lumanest.domain.FeedingAnalyticsEngine
import io.github.officialmelock.lumanest.domain.PeriodAnalytics
import io.github.officialmelock.lumanest.ui.theme.LocalPastelPalette
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Header for the Visual Feeding Diary & Analytics section with 7d / 14d / 30d timeframe switcher.
 */
@Composable
fun FeedingDiaryRangeHeader(
    selectedRangeDays: Int,
    totalEntriesCount: Int,
    onSelectRange: (Int) -> Unit
) {
    val palette = LocalPastelPalette.current
    val countSubtitle = if (totalEntriesCount == 1) {
        tr("1 Eintrag im Tagebuch", "1 diary entry saved")
    } else {
        tr("$totalEntriesCount Einträge im Tagebuch", "$totalEntriesCount diary entries saved")
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tr("Tagebuch & Auswertungen", "Visual Diary & Analytics"),
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.inkPrimary
                )
                Text(
                    text = countSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary
                )
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.linen)
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                listOf(7, 14, 30).forEach { days ->
                    val selected = selectedRangeDays == days
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(11.dp))
                            .background(if (selected) palette.card else Color.Transparent)
                            .clickable { onSelectRange(days) }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tr("${days}T", "${days}d"),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) palette.sageDeep else palette.inkSecondary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

/**
 * 2x2 Daily Averages & Trend Cockpit Card showing exact multi-day averages + whether
 * baby is currently drinking/nursing/sleeping more or less than usual!
 */
@Composable
fun PeriodAverageCockpitCard(
    analytics: PeriodAnalytics
) {
    val palette = LocalPastelPalette.current
    val rangeLabel = tr("Ø ${analytics.rangeDays} Tage", "${analytics.rangeDays}d Avg")

    LuxuryCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconCircle(
                    icon = Icons.Outlined.Insights,
                    tint = palette.sageDeep,
                    background = palette.sageSoft,
                    size = 34.dp,
                    iconSize = 18.dp
                )
                Column {
                    Text(
                        text = tr("Tagesdurchschnitt & Trend", "Daily Averages & Trend"),
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.inkPrimary
                    )
                    Text(
                        text = if (analytics.activeDaysCount > 0) {
                            tr(
                                "Basis: ${analytics.activeDaysCount} aktive Tage im Zeitraum",
                                "Based on ${analytics.activeDaysCount} active logged days"
                            )
                        } else {
                            tr("Wird ab dem ersten Eintrag live berechnet", "Auto-calculated from your logged days")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.inkMuted
                    )
                }
            }
            PastelBadge(text = rangeLabel, accentColor = palette.sageDeep, softBg = palette.sageSoft)
        }

        Spacer(Modifier.height(12.dp))

        // Row 1: Milk ml & Nursing min
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AverageMetricTile(
                title = tr("Ø Milch / Tag", "Avg Bottle / Day"),
                value = if (analytics.avgMilkBottleMlPerDay > 0.0) "${analytics.avgMilkBottleMlPerDay.roundToInt()} ml" else "—",
                subLabel = tr("Pre & Muttermilch", "Formula & Milk"),
                trendPct = analytics.milkTrendPct,
                accent = palette.sageDeep,
                softBg = palette.sageSoft.copy(alpha = if (palette.isDark) 0.55f else 0.72f),
                modifier = Modifier.weight(1f)
            )
            AverageMetricTile(
                title = tr("Ø Stillzeit / Tag", "Avg Nursing / Day"),
                value = if (analytics.avgNursingMinutesPerDay > 0.0) {
                    val mins = analytics.avgNursingMinutesPerDay.roundToInt().coerceAtLeast(1)
                    if (mins >= 60) "${mins / 60}h ${mins % 60}m" else "$mins Min."
                } else "—",
                subLabel = if (analytics.hasNursingSplit) {
                    val lPct = (analytics.leftBreastShare * 100f).roundToInt()
                    tr("L $lPct% · R ${100 - lPct}%", "L $lPct% · R ${100 - lPct}%")
                } else {
                    tr("Links & Rechts", "Left & Right")
                },
                trendPct = analytics.nursingTrendPct,
                accent = palette.peachDeep,
                softBg = palette.peachSoft.copy(alpha = if (palette.isDark) 0.55f else 0.72f),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(10.dp))

        // Row 2: Meals + Gap & Sleep + Diapers
        val gapText = analytics.avgFeedGapMinutes?.let { g ->
            val h = g / 60
            val m = g % 60
            if (h > 0) tr("Ø alle ${h}h ${m}m", "Every ${h}h ${m}m") else tr("Ø alle ${m}m", "Every ${m}m")
        } ?: tr("Abstand ab 2 Mahlz.", "Gap from 2+ feeds")

        val sleepAvgText = if (analytics.avgSleepMinutesPerDay > 0.0) {
            val totalMin = analytics.avgSleepMinutesPerDay.roundToInt()
            val h = totalMin / 60
            val m = totalMin % 60
            if (h > 0) "${h}h ${m}m" else "${m}m"
        } else "—"

        val diaperSub = if (analytics.avgDiapersPerDay > 0.0) {
            tr(
                "Ø ${"%.1f".format(analytics.avgDiapersPerDay)} Windeln (${"%.1f".format(analytics.avgWetDiapersPerDay)} Pipi)",
                "Avg ${"%.1f".format(analytics.avgDiapersPerDay)} diapers (${"%.1f".format(analytics.avgWetDiapersPerDay)} wet)"
            )
        } else {
            tr("Schlaf & Windeln", "Sleep & Diapers")
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AverageMetricTile(
                title = tr("Ø Mahlzeiten", "Avg Meals / Day"),
                value = if (analytics.avgFeedsPerDay > 0.0) "${"%.1f".format(analytics.avgFeedsPerDay)} / Tag" else "—",
                subLabel = gapText,
                trendPct = analytics.feedsTrendPct,
                accent = palette.oatDeep,
                softBg = palette.oatSoft.copy(alpha = if (palette.isDark) 0.55f else 0.72f),
                modifier = Modifier.weight(1f)
            )
            AverageMetricTile(
                title = tr("Ø Schlaf / Tag", "Avg Sleep / Day"),
                value = sleepAvgText,
                subLabel = diaperSub,
                trendPct = analytics.sleepTrendPct,
                accent = palette.lavenderDeep,
                softBg = palette.lavenderSoft.copy(alpha = if (palette.isDark) 0.55f else 0.72f),
                modifier = Modifier.weight(1f)
            )
        }

        // Visual Left/Right Breast Balance Bar when nursing is logged
        if (analytics.hasNursingSplit) {
            Spacer(Modifier.height(12.dp))
            val lPct = (analytics.leftBreastShare * 100f).roundToInt()
            val rPct = 100 - lPct
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        text = tr("Still-Balance · Links $lPct %", "Nursing Balance · Left $lPct%"),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.peachDeep
                    )
                    Text(
                        text = tr("Rechts $rPct %", "Right $rPct%"),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.sageDeep
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(palette.linen)
                ) {
                    if (analytics.leftBreastShare > 0.01f) {
                        Box(
                            modifier = Modifier
                                .weight(analytics.leftBreastShare.coerceIn(0.02f, 0.98f))
                                .height(8.dp)
                                .background(palette.peach)
                        )
                    }
                    if (analytics.leftBreastShare < 0.99f) {
                        Box(
                            modifier = Modifier
                                .weight((1f - analytics.leftBreastShare).coerceIn(0.02f, 0.98f))
                                .height(8.dp)
                                .background(palette.sage)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AverageMetricTile(
    title: String,
    value: String,
    subLabel: String,
    trendPct: Int?,
    accent: Color,
    softBg: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalPastelPalette.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = softBg,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.22f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = palette.inkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subLabel,
                style = MaterialTheme.typography.labelSmall,
                color = palette.inkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (trendPct != null) {
                TrendDeltaBadge(trendPct = trendPct)
            }
        }
    }
}

@Composable
private fun TrendDeltaBadge(trendPct: Int) {
    val palette = LocalPastelPalette.current
    val (icon, text, color, bg) = when {
        trendPct >= 10 -> QuadTuple(
            Icons.AutoMirrored.Outlined.TrendingUp,
            "+$trendPct% vs Ø",
            palette.peachDeep,
            palette.card.copy(alpha = 0.85f)
        )
        trendPct <= -10 -> QuadTuple(
            Icons.AutoMirrored.Outlined.TrendingDown,
            "$trendPct% vs Ø",
            palette.coralAlert,
            palette.card.copy(alpha = 0.85f)
        )
        else -> QuadTuple(
            Icons.AutoMirrored.Outlined.TrendingFlat,
            tr("Stabil (${if (trendPct >= 0) "+$trendPct" else "$trendPct"}%)", "Steady (${if (trendPct >= 0) "+$trendPct" else "$trendPct"}%)"),
            palette.sageDeep,
            palette.card.copy(alpha = 0.85f)
        )
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(13.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = color,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

/**
 * Interactive Multi-Day Rounded Bar Chart with Dashed Average Reference Line!
 * Tap any day column to inspect that exact day's full breakdown & 24-hour rhythm timeline.
 */
@Composable
fun InteractiveTrendBarChartCard(
    analytics: PeriodAnalytics,
    selectedMetric: DiaryChartMetric,
    selectedDate: LocalDate,
    onSelectMetric: (DiaryChartMetric) -> Unit,
    onSelectDate: (LocalDate) -> Unit
) {
    val palette = LocalPastelPalette.current
    val lang = LocalAppLanguage.current
    val days = analytics.dailySummariesAsc
    if (days.isEmpty()) return

    val (barColor, barSoft, unitLabel) = when (selectedMetric) {
        DiaryChartMetric.MILK_ML -> Triple(palette.sage, palette.sageSoft, "ml")
        DiaryChartMetric.NURSING_MIN -> Triple(palette.peach, palette.peachSoft, "m")
        DiaryChartMetric.FEEDS_COUNT -> Triple(palette.oat, palette.oatSoft, "×")
        DiaryChartMetric.SLEEP_HOURS -> Triple(palette.lavender, palette.lavenderSoft, "h")
        DiaryChartMetric.DIAPERS -> Triple(palette.oatDeep, palette.oatSoft, "×")
    }

    val values = days.map { FeedingAnalyticsEngine.metricValueForDay(it, selectedMetric) }
    val avgVal = FeedingAnalyticsEngine.metricAverage(analytics, selectedMetric)
    val maxVal = (values.maxOrNull() ?: 0f).coerceAtLeast(avgVal).coerceAtLeast(1f) * 1.18f

    val selectedIndex = days.indexOfFirst { it.date == selectedDate }.let { if (it >= 0) it else days.lastIndex }
    val selectedDaySummary = days[selectedIndex]
    val selectedVal = values[selectedIndex]
    val selectedDelta = FeedingAnalyticsEngine.deltaPctAgainstAverage(selectedVal, avgVal)

    fun formatMetricValue(v: Float): String = when (selectedMetric) {
        DiaryChartMetric.MILK_ML -> "${v.roundToInt()} ml"
        DiaryChartMetric.NURSING_MIN -> "${v.roundToInt()} Min."
        DiaryChartMetric.FEEDS_COUNT -> "${v.roundToInt()}×"
        DiaryChartMetric.SLEEP_HOURS -> "${"%.1f".format(v)} Std."
        DiaryChartMetric.DIAPERS -> "${v.roundToInt()}×"
    }

    fun formatAvgLabel(v: Float): String = when (selectedMetric) {
        DiaryChartMetric.MILK_ML -> "Ø ${v.roundToInt()} ml"
        DiaryChartMetric.NURSING_MIN -> "Ø ${v.roundToInt()}m"
        DiaryChartMetric.FEEDS_COUNT -> "Ø ${"%.1f".format(v)}"
        DiaryChartMetric.SLEEP_HOURS -> "Ø ${"%.1f".format(v)}h"
        DiaryChartMetric.DIAPERS -> "Ø ${"%.1f".format(v)}"
    }

    LuxuryCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tr("Verlauf & Durchschnittslinie", "History & Average Line"),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.inkPrimary
                )
                Text(
                    text = tr("Tippe auf einen Balken für Details", "Tap any day bar for full breakdown"),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.inkMuted
                )
            }
            if (avgVal > 0f) {
                PastelBadge(text = formatAvgLabel(avgVal), accentColor = barColor, softBg = barSoft)
            }
        }

        Spacer(Modifier.height(10.dp))

        // Metric Selector Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                DiaryChartMetric.MILK_ML to tr("Milch (ml)", "Milk (ml)"),
                DiaryChartMetric.NURSING_MIN to tr("Stillen", "Nursing"),
                DiaryChartMetric.FEEDS_COUNT to tr("Mahlzeiten", "Meals"),
                DiaryChartMetric.SLEEP_HOURS to tr("Schlaf", "Sleep"),
                DiaryChartMetric.DIAPERS to tr("Windeln", "Diapers")
            ).forEach { (metric, label) ->
                FilterChip(
                    selected = selectedMetric == metric,
                    onClick = { onSelectMetric(metric) },
                    label = { Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false) }
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Highlight Banner for Selected Bar
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = palette.linen,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatFriendlyDayTitle(selectedDaySummary.date, lang),
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.inkPrimary
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (selectedVal > 0f) formatMetricValue(selectedVal) else "0 $unitLabel",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = barColor
                    )
                    if (selectedDelta != null) {
                        TrendDeltaBadge(trendPct = selectedDelta)
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Custom Compose Canvas Bar Chart with Dashed Average Reference Line & Tap Selection
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(162.dp)
                .pointerInput(days) {
                    detectTapGestures { tapOffset ->
                        val count = days.size.coerceAtLeast(1)
                        val slotW = size.width.toFloat() / count
                        val idx = (tapOffset.x / slotW).toInt().coerceIn(0, count - 1)
                        onSelectDate(days[idx].date)
                    }
                }
        ) {
            val padTop = 10.dp.toPx()
            val padBottom = 8.dp.toPx()
            val chartH = (size.height - padTop - padBottom).coerceAtLeast(1f)
            val count = days.size.coerceAtLeast(1)
            val slotW = size.width / count
            val barWidthFraction = when {
                count <= 7 -> 0.54f
                count <= 14 -> 0.62f
                else -> 0.68f
            }
            val barW = (slotW * barWidthFraction).coerceAtLeast(4.dp.toPx())
            val cornerR = (barW / 2.2f).coerceAtMost(10.dp.toPx())

            // Subtle horizontal guide lines at 25%, 50%, 75%, 100%
            listOf(0f, 0.33f, 0.66f, 1f).forEach { frac ->
                val gy = padTop + chartH * (1f - frac)
                drawLine(
                    color = palette.hairline.copy(alpha = 0.65f),
                    start = Offset(0f, gy),
                    end = Offset(size.width, gy),
                    strokeWidth = 1.dp.toPx()
                )
            }

            // Bars
            values.forEachIndexed { idx, v ->
                val isSelected = idx == selectedIndex
                val xCenter = slotW * idx + slotW / 2f
                val left = xCenter - barW / 2f

                // Soft selection backdrop column
                if (isSelected) {
                    drawRoundRect(
                        color = barSoft.copy(alpha = if (palette.isDark) 0.45f else 0.7f),
                        topLeft = Offset(slotW * idx + 2.dp.toPx(), padTop),
                        size = Size((slotW - 4.dp.toPx()).coerceAtLeast(2f), chartH),
                        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                    )
                }

                val hFrac = (v / maxVal).coerceIn(0f, 1f)
                val barH = if (v > 0f) (chartH * hFrac).coerceAtLeast(6.dp.toPx()) else 3.dp.toPx()
                val top = padTop + chartH - barH

                val barBrush = if (v > 0f) {
                    Brush.verticalGradient(
                        colors = if (isSelected) {
                            listOf(barColor, barColor.copy(alpha = 0.78f))
                        } else {
                            listOf(barColor.copy(alpha = 0.78f), barColor.copy(alpha = 0.38f))
                        },
                        startY = top,
                        endY = padTop + chartH
                    )
                } else {
                    Brush.verticalGradient(
                        colors = listOf(palette.hairline, palette.hairline)
                    )
                }

                drawRoundRect(
                    brush = barBrush,
                    topLeft = Offset(left, top),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(cornerR, cornerR)
                )

                // Bright indicator dot above the selected active bar
                if (isSelected && v > 0f) {
                    drawCircle(
                        color = palette.card,
                        radius = 4.5.dp.toPx(),
                        center = Offset(xCenter, (top - 5.dp.toPx()).coerceAtLeast(4.dp.toPx()))
                    )
                    drawCircle(
                        color = barColor,
                        radius = 3.dp.toPx(),
                        center = Offset(xCenter, (top - 5.dp.toPx()).coerceAtLeast(4.dp.toPx()))
                    )
                }
            }

            // Dashed Average Reference Line across the entire chart
            if (avgVal > 0f) {
                val avgY = padTop + chartH * (1f - (avgVal / maxVal).coerceIn(0f, 1f))
                drawLine(
                    color = palette.inkPrimary.copy(alpha = if (palette.isDark) 0.75f else 0.65f),
                    start = Offset(0f, avgY),
                    end = Offset(size.width, avgY),
                    strokeWidth = 1.6.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        // X-Axis Day Labels Row
        Row(modifier = Modifier.fillMaxWidth()) {
            val locale = if (lang == AppLanguage.DE) Locale.GERMAN else Locale.ENGLISH
            days.forEachIndexed { idx, day ->
                val isSelected = idx == selectedIndex
                val showLabel = when {
                    days.size <= 7 -> true
                    days.size <= 14 -> idx % 2 == 0 || idx == days.lastIndex || isSelected
                    else -> idx == 0 || idx % 6 == 0 || idx == days.lastIndex || isSelected
                }
                val label = when {
                    days.size <= 7 -> day.date.dayOfWeek.getDisplayName(TextStyle.SHORT, locale).take(2)
                    else -> "${day.date.dayOfMonth}."
                }
                Text(
                    text = if (showLabel) label else "",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) barColor else palette.inkMuted,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelectDate(day.date) }
                )
            }
        }
    }
}

/**
 * Full Single-Day Evaluation + Visual 24-Hour Rhythm Timeline (Feeding, Sleep Blocks & Diapers).
 */
@Composable
fun SelectedDay24hTimelineCard(
    day: DailyCareSummary,
    canGoOlder: Boolean,
    canGoNewer: Boolean,
    onPrevDay: () -> Unit,
    onNextDay: () -> Unit
) {
    val palette = LocalPastelPalette.current
    val lang = LocalAppLanguage.current
    val zoneId = ZoneId.systemDefault()
    val isToday = day.date == LocalDate.now()

    val sleepStr = if (day.sleepMinutes > 0) {
        val h = day.sleepMinutes / 60
        val m = day.sleepMinutes % 60
        if (h > 0) "${h}h ${m}m" else "${m}m"
    } else "0m"

    LuxuryCard {
        // Date Stepper Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onPrevDay,
                enabled = canGoOlder,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.ChevronLeft,
                    contentDescription = tr("Vorheriger Tag", "Previous day"),
                    tint = if (canGoOlder) palette.inkPrimary else palette.hairline
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = formatFriendlyDayTitle(day.date, lang),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.inkPrimary
                )
                Text(
                    text = tr("24-Stunden Tages-Rhythmus", "24-Hour Day Rhythm"),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.inkMuted
                )
            }
            IconButton(
                onClick = onNextDay,
                enabled = canGoNewer,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = tr("Nächster Tag", "Next day"),
                    tint = if (canGoNewer) palette.inkPrimary else palette.hairline
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Full Day Compact KPIs
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            DayChipStat(
                label = tr("Flasche", "Bottle"),
                value = "${day.milkBottleMl} ml",
                accent = palette.sageDeep,
                bg = palette.sageSoft,
                modifier = Modifier.weight(1f)
            )
            DayChipStat(
                label = tr("Stillen", "Nursing"),
                value = "${day.nursingMinutesRounded}m",
                accent = palette.peachDeep,
                bg = palette.peachSoft,
                modifier = Modifier.weight(1f)
            )
            DayChipStat(
                label = tr("Schlaf", "Sleep"),
                value = sleepStr,
                accent = palette.lavenderDeep,
                bg = palette.lavenderSoft,
                modifier = Modifier.weight(1f)
            )
            DayChipStat(
                label = tr("Windeln", "Diapers"),
                value = "${day.totalDiapers}",
                accent = palette.oatDeep,
                bg = palette.oatSoft,
                modifier = Modifier.weight(1f)
            )
        }

        if (day.totalDiapers > 0 || day.avgFeedGapMinutes != null) {
            Spacer(Modifier.height(8.dp))
            val detailParts = buildList {
                if (day.avgFeedGapMinutes != null) {
                    val h = day.avgFeedGapMinutes / 60
                    val m = day.avgFeedGapMinutes % 60
                    add(tr("Ø Abstand: ${h}h ${m}m", "Avg gap: ${h}h ${m}m"))
                }
                if (day.totalDiapers > 0) {
                    add(
                        tr(
                            "Windeln: ${day.diaperWetCount} Pipi · ${day.diaperDirtyCount} Stuhl · ${day.diaperBothCount} Beides",
                            "Diapers: ${day.diaperWetCount} Wet · ${day.diaperDirtyCount} Dirty · ${day.diaperBothCount} Both"
                        )
                    )
                }
            }
            Text(
                text = detailParts.joinToString("  |  "),
                style = MaterialTheme.typography.labelSmall,
                color = palette.inkSecondary
            )
        }

        Spacer(Modifier.height(12.dp))

        // Visual 24-Hour Multi-Lane Timeline Canvas
        val dayStartMs = day.date.atStartOfDay(zoneId).toInstant().toEpochMilli()
        val dayDurationMs = 86_400_000f

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(88.dp)
        ) {
            val laneCount = 3
            val laneGap = 8.dp.toPx()
            val laneH = (size.height - laneGap * (laneCount - 1)) / laneCount

            fun xForMs(ms: Long): Float {
                val frac = ((ms - dayStartMs) / dayDurationMs).coerceIn(0f, 1f)
                return frac * size.width
            }

            // Draw 3 soft track lanes
            for (l in 0 until laneCount) {
                val top = l * (laneH + laneGap)
                drawRoundRect(
                    color = palette.linen,
                    topLeft = Offset(0f, top),
                    size = Size(size.width, laneH),
                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                )
            }

            // Subtle 6h vertical markers (06:00, 12:00, 18:00)
            listOf(0.25f, 0.50f, 0.75f).forEach { frac ->
                val x = size.width * frac
                drawLine(
                    color = palette.hairline,
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f))
                )
            }

            // Lane 0: Feedings (Nursing = Peach, Bottle = Sage, Solids = Oat)
            val lane0CenterY = laneH / 2f
            day.feedEntries.forEach { f ->
                val x = xForMs(f.timestampMillis)
                val color = when {
                    f.type.startsWith("BREAST") -> palette.peach
                    f.type == "SOLID_FOOD" -> palette.oat
                    else -> palette.sage
                }
                if (f.durationSeconds > 180) {
                    val w = ((f.durationSeconds * 1000f / dayDurationMs) * size.width).coerceAtLeast(8.dp.toPx())
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(x.coerceAtMost(size.width - w), lane0CenterY - 6.dp.toPx()),
                        size = Size(w, 12.dp.toPx()),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                } else {
                    drawCircle(color = color, radius = 5.5.dp.toPx(), center = Offset(x, lane0CenterY))
                }
            }

            // Lane 1: Sleep duration blocks (Lavender)
            val lane1Top = laneH + laneGap
            day.careEntries.filter { it.kind == "SLEEP" }.forEach { cl ->
                val startX = xForMs(cl.startTimeMillis)
                val endMs = cl.endTimeMillis ?: (cl.startTimeMillis + 15 * 60_000L)
                val endX = xForMs(endMs)
                val blockW = (endX - startX).coerceAtLeast(9.dp.toPx())
                drawRoundRect(
                    color = palette.lavender,
                    topLeft = Offset(startX.coerceAtMost(size.width - blockW), lane1Top + 4.dp.toPx()),
                    size = Size(blockW, (laneH - 8.dp.toPx()).coerceAtLeast(6.dp.toPx())),
                    cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx())
                )
            }

            // Lane 2: Diaper markers (Wet = Sage, Dirty = Oat, Both = Peach)
            val lane2CenterY = 2 * (laneH + laneGap) + laneH / 2f
            day.careEntries.filter { it.kind.startsWith("DIAPER") }.forEach { cl ->
                val x = xForMs(cl.startTimeMillis)
                val color = when (cl.kind) {
                    "DIAPER_WET" -> palette.sage
                    "DIAPER_DIRTY" -> palette.oat
                    else -> palette.peach
                }
                drawCircle(color = color, radius = 5.dp.toPx(), center = Offset(x, lane2CenterY))
            }

            // Subtle "Now" indicator line when viewing Today
            if (isToday) {
                val nowX = xForMs(System.currentTimeMillis())
                drawLine(
                    color = palette.coralAlert.copy(alpha = 0.7f),
                    start = Offset(nowX, 0f),
                    end = Offset(nowX, size.height),
                    strokeWidth = 1.6.dp.toPx()
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        // Hour ticks row
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf("00:00", "06:00", "12:00", "18:00", "24:00").forEach { hr ->
                Text(text = hr, style = MaterialTheme.typography.labelSmall, color = palette.inkMuted)
            }
        }

        Spacer(Modifier.height(8.dp))

        // Legend Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TimelineLegendDot(palette.peach, tr("Stillen", "Nursing"))
            TimelineLegendDot(palette.sage, tr("Flasche / Pipi", "Bottle / Wet"))
            TimelineLegendDot(palette.oat, tr("Beikost / Stuhl", "Solids / Dirty"))
            TimelineLegendDot(palette.lavender, tr("Schlaf", "Sleep"))
        }
    }
}

@Composable
private fun DayChipStat(
    label: String,
    value: String,
    accent: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = bg.copy(alpha = 0.75f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = accent, maxLines = 1)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = accent.copy(alpha = 0.85f), maxLines = 1)
        }
    }
}

@Composable
private fun TimelineLegendDot(color: Color, label: String) {
    val palette = LocalPastelPalette.current
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = palette.inkSecondary, maxLines = 1, softWrap = false)
    }
}

/**
 * Smart Insights List ("Wissenswertes & Muster") surfacing trend shifts, spacing, hydration & sleep highlights.
 */
@Composable
fun SmartDiaryInsightsCard(
    insights: List<DiaryInsight>
) {
    if (insights.isEmpty()) return
    val palette = LocalPastelPalette.current
    val lang = LocalAppLanguage.current

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(
            title = tr("Wissenswertes & Muster", "Smart Insights & Patterns"),
            subtitle = tr("Automatische Auswertung deiner Einträge", "Automatically derived from your diary")
        )
        insights.forEach { insight ->
            val (accent, soft) = when (insight.accent) {
                "CORAL" -> palette.coralAlert to palette.coralSoft
                else -> palette.accentPair(insight.accent)
            }
            LuxuryCard(
                containerColor = soft.copy(alpha = if (palette.isDark) 0.42f else 0.55f),
                borderColor = accent.copy(alpha = 0.30f),
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                    PastelBadge(text = insight.badge.get(lang), accentColor = accent, softBg = palette.card)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = insight.title.get(lang),
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.inkPrimary
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = insight.body.get(lang),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary
                )
            }
        }
    }
}

enum class DiaryLogFilter {
    ALL, FEEDING, SLEEP, DIAPERS
}

private sealed class UnifiedDiaryEvent(val timestampMillis: Long) {
    class Feed(val entity: FeedingEntryEntity) : UnifiedDiaryEvent(entity.timestampMillis)
    class Care(val entity: CareLogEntity) : UnifiedDiaryEvent(entity.startTimeMillis)
}

/**
 * Day-grouped expandable card showing all unified feeding, sleep & diaper events for a single calendar day.
 */
@Composable
fun DiaryDayGroupCard(
    day: DailyCareSummary,
    filter: DiaryLogFilter,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onDeleteFeeding: (FeedingEntryEntity) -> Unit,
    onDeleteCareLog: (CareLogEntity) -> Unit
) {
    val palette = LocalPastelPalette.current
    val lang = LocalAppLanguage.current

    val events = buildList<UnifiedDiaryEvent> {
        if (filter == DiaryLogFilter.ALL || filter == DiaryLogFilter.FEEDING) {
            day.feedEntries.forEach { add(UnifiedDiaryEvent.Feed(it)) }
        }
        if (filter == DiaryLogFilter.ALL || filter == DiaryLogFilter.SLEEP) {
            day.careEntries.filter { it.kind == "SLEEP" }.forEach { add(UnifiedDiaryEvent.Care(it)) }
        }
        if (filter == DiaryLogFilter.ALL || filter == DiaryLogFilter.DIAPERS) {
            day.careEntries.filter { it.kind.startsWith("DIAPER") }.forEach { add(UnifiedDiaryEvent.Care(it)) }
        }
    }.sortedByDescending { it.timestampMillis }

    if (events.isEmpty()) return

    val summaryChips = buildList {
        if (day.milkBottleMl > 0) add("${day.milkBottleMl} ml")
        if (day.nursingTotalSeconds > 0) add(tr("${day.nursingMinutesRounded}m Stillen", "${day.nursingMinutesRounded}m nurse"))
        if (day.solidsCount > 0) add(tr("${day.solidsCount}× Brei", "${day.solidsCount}× solids"))
        if (day.sleepMinutes > 0) {
            val h = day.sleepMinutes / 60
            val m = day.sleepMinutes % 60
            add(if (h > 0) "${h}h ${m}m" else "${m}m")
        }
        if (day.totalDiapers > 0) add(tr("${day.totalDiapers} Wind.", "${day.totalDiapers} diap."))
    }.joinToString(" · ")

    LuxuryCard(contentPadding = PaddingValues(14.dp)) {
        // Collapsible Day Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggleExpand),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = formatFriendlyDayTitle(day.date, lang),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.inkPrimary
                )
                if (summaryChips.isNotBlank()) {
                    Text(
                        text = summaryChips,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.sageDeep,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                PastelBadge(
                    text = "${events.size}",
                    accentColor = palette.inkSecondary,
                    softBg = palette.linen
                )
                Icon(
                    imageVector = if (isExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = null,
                    tint = palette.inkMuted
                )
            }
        }

        if (isExpanded) {
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                events.forEach { ev ->
                    when (ev) {
                        is UnifiedDiaryEvent.Feed -> {
                            val f = ev.entity
                            val (title, detail, accent, soft) = when (f.type) {
                                "BREAST_LEFT" -> QuadTuple(
                                    tr("Stillen · Links", "Nursing · Left"),
                                    DateTimeUtils.formatDurationSeconds(f.durationSeconds.toLong()),
                                    palette.peachDeep,
                                    palette.peachSoft
                                )
                                "BREAST_RIGHT" -> QuadTuple(
                                    tr("Stillen · Rechts", "Nursing · Right"),
                                    DateTimeUtils.formatDurationSeconds(f.durationSeconds.toLong()),
                                    palette.peachDeep,
                                    palette.peachSoft
                                )
                                "BOTTLE_BREASTMILK" -> QuadTuple(
                                    tr("Fläschchen · Muttermilch", "Bottle · Breastmilk"),
                                    "${f.amountMl} ml",
                                    palette.sageDeep,
                                    palette.sageSoft
                                )
                                "WATER_TEA" -> QuadTuple(
                                    tr("Wasser / Babytee", "Water / Tea"),
                                    "${f.amountMl} ml",
                                    palette.sageDeep,
                                    palette.sageSoft
                                )
                                "SOLID_FOOD" -> QuadTuple(
                                    tr("Beikost / Brei", "Solid Food"),
                                    f.foodItems.ifBlank { tr("Mahlzeit", "Meal") },
                                    palette.oatDeep,
                                    palette.oatSoft
                                )
                                else -> QuadTuple(
                                    tr("Fläschchen · Pre-Nahrung", "Bottle · Formula"),
                                    "${f.amountMl} ml",
                                    palette.sageDeep,
                                    palette.sageSoft
                                )
                            }
                            val icon = when {
                                f.type.startsWith("BREAST") -> Icons.Outlined.Spa
                                f.type == "SOLID_FOOD" -> Icons.Outlined.Restaurant
                                else -> Icons.Outlined.LocalDrink
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = palette.linen,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    IconCircle(icon = icon, tint = accent, background = soft, size = 34.dp, iconSize = 18.dp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(title, style = MaterialTheme.typography.titleSmall, color = palette.inkPrimary)
                                            PastelBadge(text = DateTimeUtils.formatTime(f.timestampMillis), accentColor = accent, softBg = soft)
                                        }
                                        Text(detail, style = MaterialTheme.typography.bodySmall, color = palette.inkPrimary)
                                        if (f.reaction != "NONE" && f.type == "SOLID_FOOD") {
                                            val rLabel = when (f.reaction) {
                                                "LIKED" -> tr("Hat gut geschmeckt ♥", "Loved it ♥")
                                                "DISLIKED" -> tr("Eher skeptisch", "Unsure / disliked")
                                                "MILD_REACTION" -> tr("Leichte Reaktion beobachten", "Watch mild reaction")
                                                "ALLERGY_ALERT" -> tr("Allergie-Hinweis!", "Allergy alert!")
                                                else -> ""
                                            }
                                            if (rLabel.isNotBlank()) {
                                                Text(
                                                    text = rLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (f.reaction.contains("ALLERGY") || f.reaction.contains("REACTION")) palette.coralAlert else palette.sageDeep
                                                )
                                            }
                                        }
                                        if (f.notes.isNotBlank()) {
                                            Text(f.notes, style = MaterialTheme.typography.labelSmall, color = palette.inkSecondary)
                                        }
                                    }
                                    IconButton(onClick = { onDeleteFeeding(f) }, modifier = Modifier.size(28.dp)) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = palette.inkMuted, modifier = Modifier.size(17.dp))
                                    }
                                }
                            }
                        }

                        is UnifiedDiaryEvent.Care -> {
                            val cl = ev.entity
                            val isSleep = cl.kind == "SLEEP"
                            val (title, subtitle, accent, soft) = when (cl.kind) {
                                "SLEEP" -> {
                                    val durMin = if (cl.endTimeMillis != null) ((cl.endTimeMillis - cl.startTimeMillis) / 60_000L).coerceAtLeast(1) else 0L
                                    val durStr = if (durMin >= 60) "${durMin / 60}h ${durMin % 60}m" else "$durMin Min."
                                    val endClock = cl.endTimeMillis?.let { " – ${DateTimeUtils.formatTime(it)}" }.orEmpty()
                                    QuadTuple(
                                        tr("Schläfchen · $durStr", "Sleep · $durStr"),
                                        "${DateTimeUtils.formatTime(cl.startTimeMillis)}$endClock",
                                        palette.lavenderDeep,
                                        palette.lavenderSoft
                                    )
                                }
                                "DIAPER_WET" -> QuadTuple(
                                    tr("Windel · Pipi", "Diaper · Wet"),
                                    cl.notes,
                                    palette.sageDeep,
                                    palette.sageSoft
                                )
                                "DIAPER_DIRTY" -> QuadTuple(
                                    tr("Windel · Stuhlgang", "Diaper · Dirty"),
                                    cl.notes,
                                    palette.oatDeep,
                                    palette.oatSoft
                                )
                                else -> QuadTuple(
                                    tr("Windel · Pipi & Stuhl", "Diaper · Wet & Dirty"),
                                    cl.notes,
                                    palette.peachDeep,
                                    palette.peachSoft
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = palette.linen,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    IconCircle(
                                        icon = if (isSleep) Icons.Outlined.Bedtime else Icons.Outlined.BabyChangingStation,
                                        tint = accent,
                                        background = soft,
                                        size = 34.dp,
                                        iconSize = 18.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(title, style = MaterialTheme.typography.titleSmall, color = palette.inkPrimary)
                                            PastelBadge(text = DateTimeUtils.formatTime(cl.startTimeMillis), accentColor = accent, softBg = soft)
                                        }
                                        if (subtitle.isNotBlank()) {
                                            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = palette.inkSecondary)
                                        }
                                    }
                                    IconButton(onClick = { onDeleteCareLog(cl) }, modifier = Modifier.size(28.dp)) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = palette.inkMuted, modifier = Modifier.size(17.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatFriendlyDayTitle(date: LocalDate, lang: AppLanguage): String {
    val today = LocalDate.now()
    val dateStr = DateTimeUtils.formatShortDate(date.toEpochDay(), lang)
    return when (date) {
        today -> if (lang == AppLanguage.DE) "Heute · $dateStr" else "Today · $dateStr"
        today.minusDays(1) -> if (lang == AppLanguage.DE) "Gestern · $dateStr" else "Yesterday · $dateStr"
        else -> {
            val locale = if (lang == AppLanguage.DE) Locale.GERMAN else Locale.ENGLISH
            val dow = date.dayOfWeek.getDisplayName(TextStyle.SHORT, locale)
            "$dow · ${DateTimeUtils.formatDate(date.toEpochDay(), lang)}"
        }
    }
}

private data class QuadTuple<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)

/*
 * AllinOneBaby — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest.domain

import io.github.officialmelock.lumanest.core.BiText
import io.github.officialmelock.lumanest.data.local.CareLogEntity
import io.github.officialmelock.lumanest.data.local.FeedingEntryEntity
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Complete daily summary combining feeding (nursing, bottles, solids), sleep & diapers.
 */
data class DailyCareSummary(
    val date: LocalDate,
    val milkBottleMl: Int,
    val waterTeaMl: Int,
    val nursingLeftSeconds: Int,
    val nursingRightSeconds: Int,
    val nursingTotalSeconds: Int,
    val nursingCount: Int,
    val bottleCount: Int,
    val solidsCount: Int,
    val totalFeeds: Int,
    val avgFeedGapMinutes: Int?,
    val sleepMinutes: Int,
    val longestSleepMinutes: Int,
    val napCount: Int,
    val diaperWetCount: Int,
    val diaperDirtyCount: Int,
    val diaperBothCount: Int,
    val feedEntries: List<FeedingEntryEntity>,
    val careEntries: List<CareLogEntity>
) {
    val nursingMinutesFloat: Float get() = nursingTotalSeconds / 60f
    val nursingMinutesRounded: Int get() = if (nursingTotalSeconds > 0) (nursingTotalSeconds / 60f).roundToInt().coerceAtLeast(1) else 0
    val sleepHoursFloat: Float get() = sleepMinutes / 60f
    val totalDiapers: Int get() = diaperWetCount + diaperDirtyCount + diaperBothCount
    val wetDiapersTotal: Int get() = diaperWetCount + diaperBothCount
    val dirtyDiapersTotal: Int get() = diaperDirtyCount + diaperBothCount
    val hasFeedingData: Boolean get() = feedEntries.isNotEmpty()
    val hasAnyData: Boolean get() = feedEntries.isNotEmpty() || careEntries.isNotEmpty()
}

data class DiaryInsight(
    val id: String,
    val badge: BiText,
    val title: BiText,
    val body: BiText,
    val accent: String // SAGE, PEACH, LAVENDER, OAT, CORAL
)

data class PeriodAnalytics(
    val rangeDays: Int,
    val dailySummariesAsc: List<DailyCareSummary>,
    val allLoggedDaysDesc: List<DailyCareSummary>,
    val activeDaysCount: Int,
    val avgMilkBottleMlPerDay: Double,
    val avgNursingMinutesPerDay: Double,
    val avgFeedsPerDay: Double,
    val avgFeedGapMinutes: Int?,
    val avgSleepMinutesPerDay: Double,
    val avgDiapersPerDay: Double,
    val avgWetDiapersPerDay: Double,
    val leftBreastShare: Float, // 0f..1f
    val hasNursingSplit: Boolean,
    val milkTrendPct: Int?,     // latest active day vs prior active days baseline
    val nursingTrendPct: Int?,
    val feedsTrendPct: Int?,
    val sleepTrendPct: Int?,
    val diapersTrendPct: Int?,
    val longestSleepStretchMinutes: Int,
    val insights: List<DiaryInsight>
)

enum class DiaryChartMetric {
    MILK_ML,
    NURSING_MIN,
    FEEDS_COUNT,
    SLEEP_HOURS,
    DIAPERS
}

/**
 * Pure, 100% offline baby feeding, sleep & diaper analytics engine.
 * Computes day-by-day aggregations, multi-day averages, percentage trend shifts
 * (detecting sudden increases/decreases in intake!), nursing balance & hydration checks.
 */
object FeedingAnalyticsEngine {

    fun compute(
        feedings: List<FeedingEntryEntity>,
        careLogs: List<CareLogEntity>,
        rangeDays: Int = 7,
        recommendedIntervalMinutes: Int = 180,
        today: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): PeriodAnalytics {
        val feedsByDay = feedings.groupBy {
            Instant.ofEpochMilli(it.timestampMillis).atZone(zoneId).toLocalDate()
        }
        val careByDay = careLogs.groupBy {
            Instant.ofEpochMilli(it.startTimeMillis).atZone(zoneId).toLocalDate()
        }

        fun buildDay(date: LocalDate): DailyCareSummary {
            val dayFeeds = feedsByDay[date].orEmpty().sortedByDescending { it.timestampMillis }
            val dayCare = careByDay[date].orEmpty().sortedByDescending { it.startTimeMillis }

            val milkMl = dayFeeds
                .filter { it.type == "BOTTLE_FORMULA" || it.type == "BOTTLE_BREASTMILK" }
                .sumOf { it.amountMl }
            val waterMl = dayFeeds
                .filter { it.type == "WATER_TEA" }
                .sumOf { it.amountMl }
            val leftSec = dayFeeds.filter { it.type == "BREAST_LEFT" }.sumOf { it.durationSeconds }
            val rightSec = dayFeeds.filter { it.type == "BREAST_RIGHT" }.sumOf { it.durationSeconds }
            val bothSec = dayFeeds.filter { it.type == "BREAST_BOTH" }.sumOf { it.durationSeconds }
            val nurseSec = leftSec + rightSec + bothSec

            val nurseCount = dayFeeds.count { it.type.startsWith("BREAST") }
            val bottleCount = dayFeeds.count { it.type == "BOTTLE_FORMULA" || it.type == "BOTTLE_BREASTMILK" }
            val solidsCount = dayFeeds.count { it.type == "SOLID_FOOD" }
            val mealEntriesAsc = dayFeeds
                .filter { it.type != "WATER_TEA" }
                .sortedBy { it.timestampMillis }

            val gaps = mutableListOf<Int>()
            for (i in 1 until mealEntriesAsc.size) {
                val diffMin = ((mealEntriesAsc[i].timestampMillis - mealEntriesAsc[i - 1].timestampMillis) / 60_000L).toInt()
                if (diffMin in 15..720) {
                    gaps.add(diffMin)
                }
            }
            val avgGap = if (gaps.isNotEmpty()) gaps.average().roundToInt() else null

            val sleepLogs = dayCare.filter { it.kind == "SLEEP" }
            val sleepDurations = sleepLogs.mapNotNull { cl ->
                val end = cl.endTimeMillis ?: return@mapNotNull null
                ((end - cl.startTimeMillis) / 60_000L).toInt().coerceAtLeast(1)
            }
            val totalSleep = sleepDurations.sum()
            val longestSleep = sleepDurations.maxOrNull() ?: 0

            val wet = dayCare.count { it.kind == "DIAPER_WET" }
            val dirty = dayCare.count { it.kind == "DIAPER_DIRTY" }
            val both = dayCare.count { it.kind == "DIAPER_BOTH" }

            return DailyCareSummary(
                date = date,
                milkBottleMl = milkMl,
                waterTeaMl = waterMl,
                nursingLeftSeconds = leftSec,
                nursingRightSeconds = rightSec,
                nursingTotalSeconds = nurseSec,
                nursingCount = nurseCount,
                bottleCount = bottleCount,
                solidsCount = solidsCount,
                totalFeeds = mealEntriesAsc.size,
                avgFeedGapMinutes = avgGap,
                sleepMinutes = totalSleep,
                longestSleepMinutes = longestSleep,
                napCount = sleepLogs.size,
                diaperWetCount = wet,
                diaperDirtyCount = dirty,
                diaperBothCount = both,
                feedEntries = dayFeeds,
                careEntries = dayCare
            )
        }

        val clampedRange = rangeDays.coerceIn(7, 30)
        val windowDates = (clampedRange - 1 downTo 0).map { today.minusDays(it.toLong()) }
        val dailySummariesAsc = windowDates.map { buildDay(it) }

        val allLoggedDates = (feedsByDay.keys + careByDay.keys).sortedDescending()
        val allLoggedDaysDesc = allLoggedDates.map { buildDay(it) }

        val activeDays = dailySummariesAsc.filter { it.hasAnyData }
        val activeFeedDays = dailySummariesAsc.filter { it.hasFeedingData }
        val bottleDays = dailySummariesAsc.filter { it.milkBottleMl > 0 }
        val nursingDays = dailySummariesAsc.filter { it.nursingTotalSeconds > 0 }
        val sleepDays = dailySummariesAsc.filter { it.sleepMinutes > 0 }
        val diaperDays = dailySummariesAsc.filter { it.totalDiapers > 0 }

        val avgMilk = if (bottleDays.isNotEmpty()) bottleDays.map { it.milkBottleMl }.average() else 0.0
        val avgNurseMin = if (nursingDays.isNotEmpty()) nursingDays.map { it.nursingMinutesFloat.toDouble() }.average() else 0.0
        val avgFeeds = if (activeFeedDays.isNotEmpty()) activeFeedDays.map { it.totalFeeds }.average() else 0.0
        val avgSleep = if (sleepDays.isNotEmpty()) sleepDays.map { it.sleepMinutes }.average() else 0.0
        val avgDiapers = if (diaperDays.isNotEmpty()) diaperDays.map { it.totalDiapers }.average() else 0.0
        val avgWetDiapers = if (diaperDays.isNotEmpty()) diaperDays.map { it.wetDiapersTotal }.average() else 0.0

        val allGaps = activeFeedDays.mapNotNull { it.avgFeedGapMinutes }
        val avgGapOverall = if (allGaps.isNotEmpty()) allGaps.average().roundToInt() else null

        val sumLeft = dailySummariesAsc.sumOf { it.nursingLeftSeconds }
        val sumRight = dailySummariesAsc.sumOf { it.nursingRightSeconds }
        val hasSplit = (sumLeft + sumRight) > 0
        val leftShare = if (hasSplit) sumLeft.toFloat() / (sumLeft + sumRight).toFloat() else 0.5f

        val longestStretch = dailySummariesAsc.maxOfOrNull { it.longestSleepMinutes } ?: 0

        // Compute percentage trend of the most recent logged day vs. earlier logged days in the window
        fun trendPct(daysWithMetric: List<DailyCareSummary>, selector: (DailyCareSummary) -> Double): Int? {
            if (daysWithMetric.size < 2) return null
            val latest = selector(daysWithMetric.last())
            val baseline = daysWithMetric.dropLast(1).map(selector).average()
            if (baseline <= 0.001) return null
            return (((latest - baseline) / baseline) * 100.0).roundToInt()
        }

        val milkTrend = trendPct(bottleDays) { it.milkBottleMl.toDouble() }
        val nurseTrend = trendPct(nursingDays) { it.nursingMinutesFloat.toDouble() }
        val feedsTrend = trendPct(activeFeedDays) { it.totalFeeds.toDouble() }
        val sleepTrend = trendPct(sleepDays) { it.sleepMinutes.toDouble() }
        val diapersTrend = trendPct(diaperDays) { it.totalDiapers.toDouble() }

        val insights = buildInsights(
            activeDays = activeDays,
            avgMilk = avgMilk,
            avgNurseMin = avgNurseMin,
            avgFeeds = avgFeeds,
            avgGapMinutes = avgGapOverall,
            recommendedIntervalMinutes = recommendedIntervalMinutes,
            avgSleepMinutes = avgSleep,
            longestSleepStretch = longestStretch,
            avgWetDiapers = avgWetDiapers,
            diaperDaysCount = diaperDays.size,
            hasNursingSplit = hasSplit,
            leftBreastShare = leftShare,
            milkTrendPct = milkTrend,
            nursingTrendPct = nurseTrend,
            feedsTrendPct = feedsTrend
        )

        return PeriodAnalytics(
            rangeDays = clampedRange,
            dailySummariesAsc = dailySummariesAsc,
            allLoggedDaysDesc = allLoggedDaysDesc,
            activeDaysCount = activeDays.size,
            avgMilkBottleMlPerDay = avgMilk,
            avgNursingMinutesPerDay = avgNurseMin,
            avgFeedsPerDay = avgFeeds,
            avgFeedGapMinutes = avgGapOverall,
            avgSleepMinutesPerDay = avgSleep,
            avgDiapersPerDay = avgDiapers,
            avgWetDiapersPerDay = avgWetDiapers,
            leftBreastShare = leftShare,
            hasNursingSplit = hasSplit,
            milkTrendPct = milkTrend,
            nursingTrendPct = nurseTrend,
            feedsTrendPct = feedsTrend,
            sleepTrendPct = sleepTrend,
            diapersTrendPct = diapersTrend,
            longestSleepStretchMinutes = longestStretch,
            insights = insights
        )
    }

    fun metricValueForDay(day: DailyCareSummary, metric: DiaryChartMetric): Float = when (metric) {
        DiaryChartMetric.MILK_ML -> day.milkBottleMl.toFloat()
        DiaryChartMetric.NURSING_MIN -> day.nursingMinutesFloat
        DiaryChartMetric.FEEDS_COUNT -> day.totalFeeds.toFloat()
        DiaryChartMetric.SLEEP_HOURS -> day.sleepHoursFloat
        DiaryChartMetric.DIAPERS -> day.totalDiapers.toFloat()
    }

    fun metricAverage(analytics: PeriodAnalytics, metric: DiaryChartMetric): Float = when (metric) {
        DiaryChartMetric.MILK_ML -> analytics.avgMilkBottleMlPerDay.toFloat()
        DiaryChartMetric.NURSING_MIN -> analytics.avgNursingMinutesPerDay.toFloat()
        DiaryChartMetric.FEEDS_COUNT -> analytics.avgFeedsPerDay.toFloat()
        DiaryChartMetric.SLEEP_HOURS -> (analytics.avgSleepMinutesPerDay / 60.0).toFloat()
        DiaryChartMetric.DIAPERS -> analytics.avgDiapersPerDay.toFloat()
    }

    fun deltaPctAgainstAverage(dayValue: Float, average: Float): Int? {
        if (average <= 0.01f || dayValue <= 0f) return null
        return (((dayValue - average) / average) * 100f).roundToInt()
    }

    private fun buildInsights(
        activeDays: List<DailyCareSummary>,
        avgMilk: Double,
        avgNurseMin: Double,
        avgFeeds: Double,
        avgGapMinutes: Int?,
        recommendedIntervalMinutes: Int,
        avgSleepMinutes: Double,
        longestSleepStretch: Int,
        avgWetDiapers: Double,
        diaperDaysCount: Int,
        hasNursingSplit: Boolean,
        leftBreastShare: Float,
        milkTrendPct: Int?,
        nursingTrendPct: Int?,
        feedsTrendPct: Int?
    ): List<DiaryInsight> {
        val list = mutableListOf<DiaryInsight>()

        if (activeDays.size < 2) {
            list += DiaryInsight(
                id = "starter_trend",
                badge = BiText("Tagebuch aktiv", "Diary Active"),
                title = BiText(
                    "Automatische Trend-Erkennung startet ab Tag 2",
                    "Automatic Trend Detection Starts on Day 2"
                ),
                body = BiText(
                    "Sobald du 2 oder mehr Tage erfasst hast, erkennt AllinOneBaby automatisch, ob dein Baby plötzlich mehr oder weniger trinkt, wie lange die Abstände sind und wie sich der Schlaf entwickelt.",
                    "Once 2 or more days are logged, AllinOneBaby automatically highlights feeding spikes or drops, meal spacing, wet-diaper hydration, and sleep patterns."
                ),
                accent = "SAGE"
            )
        } else {
            // 1. Primary Intake Shift Detection (Milk ml preferred, else Nursing min, else Meal count)
            val primaryTrend = milkTrendPct ?: nursingTrendPct ?: feedsTrendPct
            val metricDe = when {
                milkTrendPct != null -> "Fläschchen-Menge"
                nursingTrendPct != null -> "Stillzeit"
                else -> "Mahlzeiten-Anzahl"
            }
            val metricEn = when {
                milkTrendPct != null -> "bottle volume"
                nursingTrendPct != null -> "nursing time"
                else -> "meal count"
            }

            if (primaryTrend != null) {
                when {
                    primaryTrend >= 15 -> list += DiaryInsight(
                        id = "intake_spike",
                        badge = BiText("+$primaryTrend % über Ø", "+$primaryTrend% vs Avg"),
                        title = BiText("Spürbar mehr Hunger als sonst", "Noticeably Higher Intake"),
                        body = BiText(
                            "Deine letzte erfasste $metricDe lag $primaryTrend % über deinem bisherigen Schnitt. Das ist ganz typisch bei einem Wachstumsschub oder Cluster-Feeding!",
                            "Your latest logged $metricEn was $primaryTrend% above your recent average — very common during a growth spurt or cluster-feeding phase!"
                        ),
                        accent = "PEACH"
                    )
                    primaryTrend <= -20 -> list += DiaryInsight(
                        id = "intake_drop",
                        badge = BiText("$primaryTrend % unter Ø", "$primaryTrend% vs Avg"),
                        title = BiText("Weniger getrunken als im Schnitt", "Lower Intake Than Usual"),
                        body = BiText(
                            "Die letzte erfasste $metricDe lag ${abs(primaryTrend)} % unter deinem Durchschnitt. Einzelne ruhigere Tage sind normal — behalte nasse Windeln & Wohlbefinden im Blick.",
                            "Your latest logged $metricEn was ${abs(primaryTrend)}% below your recent average. Quieter days happen — keep an eye on wet diapers and alertness."
                        ),
                        accent = "CORAL"
                    )
                    else -> list += DiaryInsight(
                        id = "intake_steady",
                        badge = BiText("Stabil im Schnitt", "Steady Rhythm"),
                        title = BiText("Konstanter, ruhiger Fütterungs-Rhythmus", "Consistent Feeding Pattern"),
                        body = BiText(
                            "Deine $metricDe bewegt sich sehr stabil im Tagesdurchschnitt (Abweichung ${if (primaryTrend >= 0) "+$primaryTrend" else "$primaryTrend"} %). Durchschnittlich ${"%.1f".format(avgFeeds)} Mahlzeiten/Tag.",
                            "Your $metricEn stays closely aligned with your daily average (${if (primaryTrend >= 0) "+$primaryTrend" else "$primaryTrend"}% variance) at ${"%.1f".format(avgFeeds)} feeds/day."
                        ),
                        accent = "SAGE"
                    )
                }
            }
        }

        // 2. Average Feeding Spacing vs Age Guideline
        if (avgGapMinutes != null) {
            val h = avgGapMinutes / 60
            val m = avgGapMinutes % 60
            val gapStrDe = if (h > 0) "$h Std. $m Min." else "$m Min."
            val gapStrEn = if (h > 0) "${h}h ${m}m" else "${m}m"
            val recH = recommendedIntervalMinutes / 60.0
            val recStr = if (recH % 1.0 == 0.0) "${recH.toInt()}" else "%.1f".format(recH)
            list += DiaryInsight(
                id = "feed_spacing",
                badge = BiText("Ø Abstand · $gapStrDe", "Avg Gap · $gapStrEn"),
                title = BiText("Euer persönlicher Mahlzeiten-Takt", "Your Baby's Natural Feeding Rhythm"),
                body = BiText(
                    "Zwischen zwei Mahlzeiten lagen im Schnitt $gapStrDe (Alters-Richtwert: ca. alle $recStr Std.). Perfekt als Basis für deinen Fütterungs-Alarm!",
                    "Average gap between feeds is $gapStrEn (age guideline: about every ${recStr}h) — ideal to tune your offline feeding alarm."
                ),
                accent = "OAT"
            )
        }

        // 3. Wet Diaper Hydration Check
        if (diaperDaysCount > 0) {
            val wetFormatted = "%.1f".format(avgWetDiapers)
            val isGreat = avgWetDiapers >= 5.0
            list += DiaryInsight(
                id = "hydration_diapers",
                badge = BiText("Ø $wetFormatted nasse Windeln", "Avg $wetFormatted Wet Diapers"),
                title = if (isGreat) {
                    BiText("Gute Flüssigkeitsversorgung", "Strong Hydration Signal")
                } else {
                    BiText("Windel-Check im Blick behalten", "Keep Tracking Wet Diapers")
                },
                body = if (isGreat) {
                    BiText(
                        "Mit durchschnittlich $wetFormatted nassen Windeln pro Tag liegt ihr im gesunden Richtbereich (ab 5–6 nassen Windeln/Tag gilt ein Baby als gut versorgt).",
                        "Averaging $wetFormatted wet diapers/day sits right in the healthy hydration range (5–6+ wet diapers/day is a classic sign of good intake)."
                    )
                } else {
                    BiText(
                        "Aktuell sind Ø $wetFormatted nasse Windeln/Tag erfasst. Falls der Tag noch läuft oder nicht jede Windel geloggt wurde, alles gut — bei dauerhaft unter 4–5 nassen Windeln/Tag kurz ärztlich abklären.",
                        "Currently averaging $wetFormatted wet diapers/day. If today is still in progress or some changes weren't logged, no worries — if full days consistently stay under 4–5 wet diapers, check with your pediatrician."
                    )
                },
                accent = if (isGreat) "SAGE" else "OAT"
            )
        }

        // 4. Nursing Left / Right Symmetry
        if (hasNursingSplit) {
            val leftPct = (leftBreastShare * 100f).roundToInt()
            val rightPct = 100 - leftPct
            val balanced = leftPct in 38..62
            list += DiaryInsight(
                id = "nursing_balance",
                badge = BiText("L $leftPct% · R $rightPct%", "L $leftPct% · R $rightPct%"),
                title = if (balanced) {
                    BiText("Schöne Seiten-Balance beim Stillen", "Balanced Left/Right Nursing")
                } else {
                    BiText(
                        if (leftPct > 62) "Links häufiger gestillt" else "Rechts häufiger gestillt",
                        if (leftPct > 62) "Left Side Used More" else "Right Side Used More"
                    )
                },
                body = if (balanced) {
                    BiText(
                        "Links ($leftPct %) und Rechts ($rightPct %) sind hervorragend ausgeglichen — das hält die Milchbildung auf beiden Seiten gleichmäßig.",
                        "Left ($leftPct%) and Right ($rightPct%) are well balanced, helping maintain even milk supply on both sides."
                    )
                } else {
                    val suggestDe = if (leftPct > 62) "rechts" else "links"
                    val suggestEn = if (leftPct > 62) "right" else "left"
                    BiText(
                        "Zuletzt lag der Fokus stärker auf einer Seite ($leftPct % L / $rightPct % R). Tipp: Starte die nächsten Mahlzeiten öfter $suggestDe.",
                        "Recent sessions leaned toward one side ($leftPct% L / $rightPct% R). Tip: try starting the next few feeds on the $suggestEn side."
                    )
                },
                accent = "PEACH"
            )
        }

        // 5. Sleep Stretch Highlight
        if (avgSleepMinutes > 0.0) {
            val avgH = (avgSleepMinutes / 60.0)
            val longH = longestSleepStretch / 60
            val longM = longestSleepStretch % 60
            val longStrDe = if (longH > 0) "$longH Std. $longM Min." else "$longM Min."
            val longStrEn = if (longH > 0) "${longH}h ${longM}m" else "${longM}m"
            list += DiaryInsight(
                id = "sleep_highlight",
                badge = BiText("Ø ${"%.1f".format(avgH)} Std./Tag", "Avg ${"%.1f".format(avgH)}h/day"),
                title = BiText("Schlaf-Überblick & längste Phase", "Sleep Summary & Longest Stretch"),
                body = BiText(
                    "Im Schnitt ${"%.1f".format(avgH)} Std. erfasster Schlaf pro Tag. Die längste Schlafphase am Stück betrug $longStrDe",
                    "Averaging ${"%.1f".format(avgH)}h of logged sleep per day, with a longest uninterrupted stretch of $longStrEn."
                ),
                accent = "LAVENDER"
            )
        }

        return list.take(5)
    }
}

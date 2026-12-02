/*
 * LumaNest — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest.domain

import io.github.officialmelock.lumanest.core.AppLanguage
import io.github.officialmelock.lumanest.core.BiText
import io.github.officialmelock.lumanest.core.DateTimeUtils
import io.github.officialmelock.lumanest.data.knowledge.MedicalScheduleCatalog
import io.github.officialmelock.lumanest.data.knowledge.MedicalScheduleItem
import io.github.officialmelock.lumanest.data.local.CheckupRecordEntity
import io.github.officialmelock.lumanest.data.local.ChildEntity
import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class ComputedWindowStatus {
    DONE,
    DUE_NOW,
    OVERDUE,
    UPCOMING_SOON,
    FUTURE,
    SKIPPED
}

data class ComputedScheduleItem(
    val item: MedicalScheduleItem,
    val record: CheckupRecordEntity?,
    val recommendedStartEpochDay: Long,
    val recommendedEndEpochDay: Long,
    val toleranceEndEpochDay: Long,
    val status: ComputedWindowStatus,
    val daysUntilStart: Long
)

data class SmartBabyRecommendation(
    val id: String,
    val badge: BiText,
    val title: BiText,
    val body: BiText,
    val accent: String // SAGE, PEACH, LAVENDER, OAT
)

object BabyRecommendationEngine {

    fun evaluateSchedule(
        child: ChildEntity,
        records: List<CheckupRecordEntity>,
        today: LocalDate = LocalDate.now()
    ): List<ComputedScheduleItem> {
        val byCode = records.associateBy { it.scheduleCode }
        val birth = LocalDate.ofEpochDay(child.birthDateEpochDay)

        return MedicalScheduleCatalog.allItems.map { item ->
            val rec = byCode[item.code]
            val startDate = birth.plusDays(item.startDays)
            val endDate = birth.plusDays(item.endDays)
            val tolEndDate = birth.plusDays(item.toleranceEndDays)
            val daysUntilStart = ChronoUnit.DAYS.between(today, startDate)

            val status = when {
                rec?.status == "DONE" -> ComputedWindowStatus.DONE
                rec?.status == "SKIPPED" -> ComputedWindowStatus.SKIPPED
                today.isAfter(tolEndDate) -> ComputedWindowStatus.OVERDUE
                !today.isBefore(startDate) && !today.isAfter(tolEndDate) -> ComputedWindowStatus.DUE_NOW
                daysUntilStart in 1..30 -> ComputedWindowStatus.UPCOMING_SOON
                else -> ComputedWindowStatus.FUTURE
            }

            ComputedScheduleItem(
                item = item,
                record = rec,
                recommendedStartEpochDay = startDate.toEpochDay(),
                recommendedEndEpochDay = endDate.toEpochDay(),
                toleranceEndEpochDay = tolEndDate.toEpochDay(),
                status = status,
                daysUntilStart = daysUntilStart
            )
        }
    }

    fun buildSmartRecommendations(
        child: ChildEntity,
        evaluatedSchedule: List<ComputedScheduleItem>,
        lang: AppLanguage,
        today: LocalDate = LocalDate.now()
    ): List<SmartBabyRecommendation> {
        val result = mutableListOf<SmartBabyRecommendation>()
        val ageDays = DateTimeUtils.ageDays(child.birthDateEpochDay, today)
        val ageMonths = ageDays / 30.4375

        // 1. Highlight next due or soon-upcoming U-Checkup
        val nextU = evaluatedSchedule
            .filter { it.item.category.name == "U_CHECKUP" && it.status != ComputedWindowStatus.DONE && it.status != ComputedWindowStatus.SKIPPED }
            .firstOrNull { it.status == ComputedWindowStatus.DUE_NOW || it.status == ComputedWindowStatus.OVERDUE || it.status == ComputedWindowStatus.UPCOMING_SOON }
            ?: evaluatedSchedule.firstOrNull { it.item.category.name == "U_CHECKUP" && it.status == ComputedWindowStatus.FUTURE }

        if (nextU != null) {
            val windowDe = "${DateTimeUtils.formatDate(nextU.recommendedStartEpochDay, AppLanguage.DE)} – ${DateTimeUtils.formatDate(nextU.recommendedEndEpochDay, AppLanguage.DE)}"
            val windowEn = "${DateTimeUtils.formatDate(nextU.recommendedStartEpochDay, AppLanguage.EN)} – ${DateTimeUtils.formatDate(nextU.recommendedEndEpochDay, AppLanguage.EN)}"
            val badge = when (nextU.status) {
                ComputedWindowStatus.DUE_NOW -> BiText("Jetzt optimal", "Optimal now")
                ComputedWindowStatus.OVERDUE -> BiText("Zeitfenster prüfen", "Check window")
                ComputedWindowStatus.UPCOMING_SOON -> BiText("In ${nextU.daysUntilStart} Tagen", "In ${nextU.daysUntilStart} days")
                else -> BiText("Nächste U-Untersuchung", "Next U-Checkup")
            }
            result += SmartBabyRecommendation(
                id = "next_u_${nextU.item.code}",
                badge = badge,
                title = nextU.item.title,
                body = BiText(
                    "Empfohlener Zeitraum für ${child.name}: $windowDe. ${nextU.item.summary.de}",
                    "Recommended window for ${child.name}: $windowEn. ${nextU.item.summary.en}"
                ),
                accent = if (nextU.status == ComputedWindowStatus.DUE_NOW || nextU.status == ComputedWindowStatus.OVERDUE) "PEACH" else "SAGE"
            )
        }

        // 2. Highlight next due or soon-upcoming Vaccination
        val nextVac = evaluatedSchedule
            .filter { it.item.category.name == "VACCINATION" && it.status != ComputedWindowStatus.DONE && it.status != ComputedWindowStatus.SKIPPED }
            .firstOrNull { it.status == ComputedWindowStatus.DUE_NOW || it.status == ComputedWindowStatus.UPCOMING_SOON }

        if (nextVac != null) {
            val windowDe = "${DateTimeUtils.formatDate(nextVac.recommendedStartEpochDay, AppLanguage.DE)} – ${DateTimeUtils.formatDate(nextVac.recommendedEndEpochDay, AppLanguage.DE)}"
            val windowEn = "${DateTimeUtils.formatDate(nextVac.recommendedStartEpochDay, AppLanguage.EN)} – ${DateTimeUtils.formatDate(nextVac.recommendedEndEpochDay, AppLanguage.EN)}"
            result += SmartBabyRecommendation(
                id = "next_vac_${nextVac.item.code}",
                badge = BiText("STIKO-Impfempfehlung", "STIKO Vaccine Window"),
                title = nextVac.item.title,
                body = BiText(
                    "Ideales Zeitfenster: $windowDe. Am besten rechtzeitig beim Kinderarzt nachfragen.",
                    "Ideal window: $windowEn. Great time to schedule with your pediatrician."
                ),
                accent = "LAVENDER"
            )
        }

        // 3. Age-based Optimal Wake Window & Nap Guide
        val wakeInfo = wakeWindowRecommendation(ageMonths)
        result += SmartBabyRecommendation(
            id = "wake_window",
            badge = BiText("Schlaf- & Wachfenster", "Sleep & Wake Window"),
            title = wakeInfo.first,
            body = wakeInfo.second,
            accent = "LAVENDER"
        )

        // 4. Age-tailored Development & Care Nudge
        val careNudge = when {
            ageDays < 42 -> SmartBabyRecommendation(
                id = "care_newborn",
                badge = BiText("Neugeborenen-Fokus", "Newborn Focus"),
                title = BiText("Vitamin D, Hautschutz & Bauchlage", "Vitamin D, Skin Care & Tummy Time"),
                body = BiText(
                    "Täglich Vitamin D nicht vergessen, beim Baden Shampoo restlos ausspülen und 2–3× täglich kurz im wachen Zustand auf dem Bauch kuscheln.",
                    "Remember daily Vitamin D, rinse bath cleansers thoroughly to protect skin, and try brief awake tummy time 2–3× daily."
                ),
                accent = "OAT"
            )
            ageMonths < 4.5 -> SmartBabyRecommendation(
                id = "care_3m",
                badge = BiText("Entwicklung · 2–4 Monate", "Milestone · 2–4 Months"),
                title = BiText("Kontrastsehen & Greifen fördern", "Visual Tracking & Early Grasping"),
                body = BiText(
                    "Probiere unsere Hochkontrast-Karten in den Baby-Tools! Kurze, wache Spielphasen auf einer festen Decke stärken Nacken und Rücken.",
                    "Try our High-Contrast Cards in Baby Tools! Short awake floor sessions build neck and core strength."
                ),
                accent = "SAGE"
            )
            ageMonths < 7.5 -> SmartBabyRecommendation(
                id = "care_solids",
                badge = BiText("Beikost-Fenster · 5–7 Mon.", "Solids Window · 5–7 Mo"),
                title = BiText("Reifezeichen für Beikost beobachten", "Watch for Solid-Food Readiness"),
                body = BiText(
                    "Zwischen dem 5. und 7. Monat starten viele Babys mit mildem Gemüsebrei oder Fingerfood (sobald sie gestützt sitzen & Interesse zeigen). Kein Honig im 1. Jahr!",
                    "Between months 5 and 7 many babies begin gentle vegetable purees or finger foods (once sitting with support & curious). Never honey under age 1!"
                ),
                accent = "PEACH"
            )
            ageMonths < 13.0 -> SmartBabyRecommendation(
                id = "care_teeth_crawl",
                badge = BiText("Entwicklung · 7–12 Mon.", "Milestone · 7–12 Mo"),
                title = BiText("Erste Zähnchen & sichere Entdeckungstour", "First Teeth & Safe Exploring"),
                body = BiText(
                    "Ab dem ersten durchgebrochenen Zahn 2× täglich sanft mit reiskorngroßer Baby-Zahnpasta putzen — trage Zähnchen in unserer Zahnungs-Karte ein!",
                    "As soon as the first tooth appears, brush gently twice daily with a rice-grain amount of fluoride baby toothpaste — log each tooth in our Teething Map!"
                ),
                accent = "OAT"
            )
            else -> SmartBabyRecommendation(
                id = "care_toddler",
                badge = BiText("Kleinkind-Routine", "Toddler Routine"),
                title = BiText("Abendritual & Sprachschatz stärken", "Bedtime Ritual & Language"),
                body = BiText(
                    "Feste Abendrituale mit einer ruhigen Gute-Nacht-Geschichte aus unseren Offline-Hörbüchern helfen beim Abschalten und fördern den Wortschatz.",
                    "Consistent evening rituals with a calm story from our Offline Audiobooks help winding down and nurture early vocabulary."
                ),
                accent = "SAGE"
            )
        }
        result += careNudge

        return result
    }

    private fun wakeWindowRecommendation(ageMonths: Double): Pair<BiText, BiText> = when {
        ageMonths < 1.5 -> Pair(
            BiText("Optimales Wachfenster: 45 – 60 Min.", "Optimal Wake Window: 45 – 60 min"),
            BiText(
                "Neugeborene werden sehr schnell müde. Nach ca. 45–60 Minuten Wachzeit hilft ein ruhiger Raum plus sanftes Rauschen beim Einschlafen.",
                "Newborns tire very quickly. After 45–60 minutes awake, a dim room and soft soothing sound help prevent overtiredness."
            )
        )
        ageMonths < 3.5 -> Pair(
            BiText("Optimales Wachfenster: 60 – 95 Min.", "Optimal Wake Window: 60 – 95 min"),
            BiText(
                "Ca. 4–5 Tagesschläfchen sind jetzt ideal. Achte auf frühe Müdigkeitszeichen wie Augenreiben oder starren Blick.",
                "Around 4–5 daytime naps are typical now. Watch for early sleepy cues like gazing away or rubbing eyes."
            )
        )
        ageMonths < 6.0 -> Pair(
            BiText("Optimales Wachfenster: 1,5 – 2,25 Std.", "Optimal Wake Window: 1.5 – 2.25 hrs"),
            BiText(
                "3–4 Schläfchen über den Tag verteilt. Ein kurzes Einschlafritual (z. B. Spieluhr + gedimmtes Rotlicht) signalisiert Ruhezeit.",
                "3–4 naps spread through the day. A brief wind-down ritual (music box + warm dim light) signals sleep time."
            )
        )
        ageMonths < 9.5 -> Pair(
            BiText("Optimales Wachfenster: 2 – 3 Std.", "Optimal Wake Window: 2 – 3 hrs"),
            BiText(
                "Meist 2–3 Schläfchen pro Tag. Das letzte Schläfchen endet idealerweise ca. 2,5–3 Stunden vor der Nachtruhe.",
                "Usually 2–3 naps per day. Aim for the final nap to end roughly 2.5–3 hours before bedtime."
            )
        )
        ageMonths < 15.0 -> Pair(
            BiText("Optimales Wachfenster: 3 – 4 Std.", "Optimal Wake Window: 3 – 4 hrs"),
            BiText(
                "2 stabile Tagesschläfchen (morgens & früher Nachmittag) sorgen für entspannte Abende.",
                "2 steady daytime naps (morning & early afternoon) support calmer bedtimes."
            )
        )
        else -> Pair(
            BiText("Optimales Wachfenster: 4,5 – 6 Std.", "Optimal Wake Window: 4.5 – 6 hrs"),
            BiText(
                "1 erholsamer Mittagsschlaf (1,5–2,5 Std.) passt für die meisten Kleinkinder perfekt in den Tagesrhythmus.",
                "1 restorative midday nap (1.5–2.5 hrs) fits most toddlers smoothly."
            )
        )
    }
}

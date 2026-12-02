/*
 * LumaNest — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest.data.knowledge

import io.github.officialmelock.lumanest.core.BiText

data class TogRecommendation(
    val rangeLabel: String,
    val togBadge: String,
    val moodLabel: BiText,
    val clothingLayers: List<BiText>,
    val extraNote: BiText
)

data class EmergencyContactItem(
    val title: BiText,
    val number: String,
    val description: BiText,
    val isUrgent: Boolean
)

object TogGuideCatalog {

    fun recommendationForCelsius(tempC: Int): TogRecommendation = when {
        tempC <= 15 -> TogRecommendation(
            rangeLabel = "≤ 15 °C",
            togBadge = "3.5 TOG",
            moodLabel = BiText("Sehr kühl", "Very cool"),
            clothingLayers = listOf(
                BiText("Langarm-Body (Wolle/Seide oder Baumwolle)", "Long-sleeve bodysuit (wool/silk or cotton)"),
                BiText("Warmer Schlafanzug mit Füßchen", "Warm footed sleeper / pajamas"),
                BiText("Winter-Schlafsack (3.0 – 3.5 TOG)", "Winter sleep sack (3.0 – 3.5 TOG)")
            ),
            extraNote = BiText(
                "Im Schlafzimmer kein Mützchen nötig (Wärmeregulierung über den Kopf!). Nackentest machen.",
                "No indoor hat needed during sleep (babies regulate heat via their head). Check neck warmth."
            )
        )
        tempC in 16..18 -> TogRecommendation(
            rangeLabel = "16 – 18 °C",
            togBadge = "2.5 TOG",
            moodLabel = BiText("Ideale Schlaftemperatur", "Ideal sleep temperature"),
            clothingLayers = listOf(
                BiText("Langarm-Body", "Long-sleeve bodysuit"),
                BiText("Baumwoll-Schlafanzug", "Cotton footed pajamas"),
                BiText("Ganzjahres-Schlafsack (2.5 TOG)", "All-season sleep sack (2.5 TOG)")
            ),
            extraNote = BiText(
                "Perfekter Wohlfühlbereich für sicheren Babyschlaf! Achte auf trockenen, angenehm warmen Nacken.",
                "Optimal range for safe baby sleep! Ensure the back of the neck feels comfortably warm and dry."
            )
        )
        tempC in 19..20 -> TogRecommendation(
            rangeLabel = "19 – 20 °C",
            togBadge = "2.0 – 2.5 TOG",
            moodLabel = BiText("Angenehm mild", "Comfortably mild"),
            clothingLayers = listOf(
                BiText("Kurzarm- oder Langarm-Body", "Short- or long-sleeve bodysuit"),
                BiText("Leichter Schlafanzug", "Light cotton pajamas"),
                BiText("Schlafsack (2.0 – 2.5 TOG)", "Sleep sack (2.0 – 2.5 TOG)")
            ),
            extraNote = BiText(
                "Wenn dein Baby leicht schwitzt, lieber Kurzarm-Body oder 1.5–2.0 TOG wählen.",
                "If your baby tends to run warm, choose a short-sleeve bodysuit or 1.5–2.0 TOG."
            )
        )
        tempC in 21..22 -> TogRecommendation(
            rangeLabel = "21 – 22 °C",
            togBadge = "1.0 TOG",
            moodLabel = BiText("Warmes Zimmer", "Warm room"),
            clothingLayers = listOf(
                BiText("Kurzarm-Body oder dünner Langarm-Body", "Short-sleeve or thin long-sleeve bodysuit"),
                BiText("Leichter Schlafsack (1.0 TOG)", "Light sleep sack (1.0 TOG)")
            ),
            extraNote = BiText(
                "Keine zusätzliche Decke — ein 1.0 TOG Sommerschlafsack genügt vollkommen.",
                "No extra blankets—a breathable 1.0 TOG sleep sack is plenty."
            )
        )
        tempC in 23..24 -> TogRecommendation(
            rangeLabel = "23 – 24 °C",
            togBadge = "0.5 – 1.0 TOG",
            moodLabel = BiText("Sommerlich warm", "Summer warm"),
            clothingLayers = listOf(
                BiText("Kurzarm-Body (dünne Baumwolle / Musselin)", "Thin cotton or muslin short-sleeve bodysuit"),
                BiText("Ultraleichter Sommerschlafsack (0.5 TOG)", "Ultralight summer sleep sack (0.5 TOG)")
            ),
            extraNote = BiText(
                "Vor dem Schlafengehen kurz stoßlüften (ohne Zugluft am Bettchen).",
                "Air out the room before bedtime while keeping baby away from direct drafts."
            )
        )
        else -> TogRecommendation(
            rangeLabel = "≥ 25 °C",
            togBadge = "0.2 – 0.5 TOG",
            moodLabel = BiText("Sehr warm / Hitzetag", "Very warm / Hot night"),
            clothingLayers = listOf(
                BiText("Nur Windel oder luftiger Ärmellos-/Kurzarm-Body", "Diaper only or airy sleeveless/short-sleeve bodysuit"),
                BiText("Optional hauchdünner Musselin-Schlafsack (0.2–0.5 TOG)", "Optional ultra-sheer muslin sack (0.2–0.5 TOG)")
            ),
            extraNote = BiText(
                "Auf ausreichende Flüssigkeit (häufigeres Stillen/Fläschchen) und Schatten achten!",
                "Offer extra fluids (more frequent nursing/bottles) and watch closely for overheating!"
            )
        )
    }

    val emergencyContacts: List<EmergencyContactItem> = listOf(
        EmergencyContactItem(
            title = BiText("Notruf · Rettungsdienst & Feuerwehr", "Emergency · Ambulance & Rescue"),
            number = "112",
            description = BiText(
                "Bei Atemnot, Bewusstlosigkeit, Fieberkrampf, schweren Stürzen oder allergischem Schock.",
                "For breathing trouble, unresponsiveness, febrile seizures, severe falls, or allergic reactions."
            ),
            isUrgent = true
        ),
        EmergencyContactItem(
            title = BiText("Ärztlicher Bereitschaftsdienst (DE)", "Medical On-Call Service (Germany)"),
            number = "116117",
            description = BiText(
                "Abends, nachts und am Wochenende für dringende, aber nicht lebensbedrohliche Beschwerden.",
                "Evenings, nights, and weekends for urgent but non-life-threatening pediatric guidance."
            ),
            isUrgent = false
        ),
        EmergencyContactItem(
            title = BiText("Giftnotruf Berlin (24/7 bundesweit)", "Poison Control Berlin (24/7 Germany)"),
            number = "+493019240",
            description = BiText(
                "Bei Verdacht auf Verschlucken von Reinigern, Medikamenten, Pflanzen oder Batterien. Verpackung bereithalten!",
                "If baby may have swallowed cleaners, medicines, plants, or batteries. Keep packaging ready!"
            ),
            isUrgent = true
        ),
        EmergencyContactItem(
            title = BiText("Giftnotruf München (24/7)", "Poison Control Munich (24/7)"),
            number = "+498919240",
            description = BiText(
                "Toxikologische Notfallberatung rund um die Uhr — niemals selbst Erbrechen auslösen!",
                "24/7 toxicology emergency hotline—never induce vomiting unless instructed!"
            ),
            isUrgent = true
        )
    )

    val redFlagSymptoms: List<BiText> = listOf(
        BiText(
            "Baby unter 3 Monaten mit Temperatur ≥ 38,0 °C (sofort ärztlich abklären!)",
            "Baby under 3 months with temperature ≥ 38.0 °C / 100.4 °F (seek medical care right away!)"
        ),
        BiText(
            "Auffällige Atmung: sehr schnell, angestrengt, Einziehungen am Brustkorb oder bläuliche Lippen",
            "Labored or rapid breathing, chest retractions, grunting, or bluish lips/skin"
        ),
        BiText(
            "Trinkverweigerung oder deutlich weniger nasse Windeln (< 3–4 nasse Windeln in 24 Std.)",
            "Refusing fluids or noticeably fewer wet diapers (< 3–4 wet diapers in 24 hours)"
        ),
        BiText(
            "Apathie, ungewohnte Teilnahmslosigkeit, schrilles unstillbares Schreien oder steifer Nacken",
            "Lethargy, unusual unresponsiveness, high-pitched inconsolable crying, or stiff neck"
        ),
        BiText(
            "Nicht wegdrückbarer Hautausschlag (Glas-Test: Punkte verblassen beim Andrücken nicht)",
            "Non-blanching skin rash (glass test: spots do not fade when pressed)"
        )
    )
}

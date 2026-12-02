/*
 * AllinOneBaby — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest.data.knowledge

import io.github.officialmelock.lumanest.core.BiText

data class AgeFeedingGuideline(
    val id: String,
    val minMonths: Double,
    val maxMonths: Double,
    val stageTitle: BiText,
    val recommendedIntervalMinutes: Int,
    val rhythmLabel: BiText,
    val perFeedAmount: BiText,
    val dailyTotal: BiText,
    val whatToFeed: BiText,
    val practicalTip: BiText
)

/**
 * Evidence-based offline infant & toddler nutrition guide (aligned with DGE / Netzwerk Gesund ins Leben & WHO/AAP).
 * Automatically matched to the active child's exact age in months.
 */
object FeedingGuideCatalog {

    val guidelines: List<AgeFeedingGuideline> = listOf(
        AgeFeedingGuideline(
            id = "stage_0_1",
            minMonths = 0.0,
            maxMonths = 1.0,
            stageTitle = BiText("Neugeborenes (0 – 1 Monat)", "Newborn (0 – 1 Month)"),
            recommendedIntervalMinutes = 150, // 2.5h
            rhythmLabel = BiText("Alle 2 – 3 Std. (8 – 12× / Tag)", "Every 2 – 3 hrs (8 – 12× / day)"),
            perFeedAmount = BiText("45 – 90 ml pro Fläschchen (oder Stillen nach Bedarf)", "45 – 90 ml per bottle (or nurse on demand)"),
            dailyTotal = BiText("ca. 450 – 650 ml / Tag (ab 2. Woche)", "approx. 450 – 650 ml / day (week 2+)"),
            whatToFeed = BiText(
                "Ausschließlich Muttermilch oder Pre-Anfangsnahrung (ohne Stärke). Kein zusätzliches Wasser oder Tee nötig.",
                "Exclusively breastmilk or Stage-Pre infant formula. No extra water or tea needed."
            ),
            practicalTip = BiText(
                "Ein Neugeborenen-Magen ist erst so groß wie eine Kirsche bis Walnuss — kleine, häufige Mahlzeiten sind völlig normal. Nach Bedarf füttern!",
                "A newborn's tummy is cherry-to-walnut sized — small, frequent feeds are completely normal. Follow early hunger cues!"
            )
        ),
        AgeFeedingGuideline(
            id = "stage_1_2",
            minMonths = 1.0,
            maxMonths = 2.0,
            stageTitle = BiText("1 – 2 Monate", "1 – 2 Months"),
            recommendedIntervalMinutes = 180, // 3h
            rhythmLabel = BiText("Alle 2,5 – 3,5 Std. (7 – 9× / Tag)", "Every 2.5 – 3.5 hrs (7 – 9× / day)"),
            perFeedAmount = BiText("90 – 120 ml pro Fläschchen", "90 – 120 ml per bottle"),
            dailyTotal = BiText("ca. 650 – 800 ml / Tag (~1/6 des Körpergewichts)", "approx. 650 – 800 ml / day (~150 ml/kg)"),
            whatToFeed = BiText(
                "Muttermilch oder Pre-Nahrung nach Bedarf. Täglich an die Vitamin-D-Gabe denken.",
                "Breastmilk or Pre infant formula on demand. Remember daily Vitamin D drops."
            ),
            practicalTip = BiText(
                "Abendliches Cluster-Feeding (häufigeres Trinken zwischen 17 und 21 Uhr) hilft Babys, Milchproduktion anzuregen und für die Nacht aufzutanken.",
                "Evening cluster feeding (5–9 PM) is normal and helps boost milk supply and tank up calories before nighttime sleep."
            )
        ),
        AgeFeedingGuideline(
            id = "stage_2_4",
            minMonths = 2.0,
            maxMonths = 4.0,
            stageTitle = BiText("2 – 4 Monate", "2 – 4 Months"),
            recommendedIntervalMinutes = 210, // 3.5h
            rhythmLabel = BiText("Alle 3 – 4 Std. (6 – 8× / Tag)", "Every 3 – 4 hrs (6 – 8× / day)"),
            perFeedAmount = BiText("120 – 165 ml pro Mahlzeit", "120 – 165 ml per feed"),
            dailyTotal = BiText("ca. 750 – 950 ml / Tag", "approx. 750 – 950 ml / day"),
            whatToFeed = BiText(
                "Weiterhin reine Muttermilch oder Pre-Nahrung — noch keine Beikost (frühestens ab vollendetem 4. Monat bei Reifezeichen).",
                "Continue exclusive breastmilk or infant formula — wait for solid-food readiness signs (usually around 5–6 months)."
            ),
            practicalTip = BiText(
                "Trinkpausen für ein kleines Bäuerchen reduzieren Bauchweh und Spucken. Bei Fläschchen auf langsamen Saugerfluss (Größe 0/1) achten.",
                "Gentle mid-feed burp breaks ease trapped air and spit-up. Use a slow-flow nipple for paced bottle feeding."
            )
        ),
        AgeFeedingGuideline(
            id = "stage_4_6",
            minMonths = 4.0,
            maxMonths = 6.0,
            stageTitle = BiText("4 – 6 Monate (Beikost-Start)", "4 – 6 Months (Solids Readiness)"),
            recommendedIntervalMinutes = 210, // 3.5h
            rhythmLabel = BiText("Alle 3,5 – 4 Std. (5 – 6× / Tag)", "Every 3.5 – 4 hrs (5 – 6× / day)"),
            perFeedAmount = BiText("150 – 200 ml Milch + ggf. erste Löffelchen Gemüsebrei", "150 – 200 ml milk + optional first spoons of puree"),
            dailyTotal = BiText("ca. 800 – 1000 ml Milch (Beikost ersetzt erst ab ~150 g)", "approx. 800 – 1000 ml milk (solids are taste practice first)"),
            whatToFeed = BiText(
                "Start erst bei allen 3 Reifezeichen (gestützt stabil sitzen, Zungenstoßreflex weg, greift aktiv nach Essen): Mittags mit feinem Gemüse (z. B. Pastinake/Kürbis/Karotte) + 1 TL Rapsöl.",
                "Start only when all readiness signs appear (steady head/supported sitting, tongue-thrust gone, eager reaching): mild veggie puree + 1 tsp rapeseed oil."
            ),
            practicalTip = BiText(
                "Kein Druck! Anfangs sind 2–5 Löffel ein riesiger Erfolg — danach immer noch satt stillen oder Pre-Fläschchen anbieten.",
                "Zero pressure! Just 2–5 tiny spoons is a big win at first — always offer milk afterward until baby is full."
            )
        ),
        AgeFeedingGuideline(
            id = "stage_6_8",
            minMonths = 6.0,
            maxMonths = 8.0,
            stageTitle = BiText("6 – 8 Monate (Mittags- & Abendbrei)", "6 – 8 Months (Lunch & Evening Puree)"),
            recommendedIntervalMinutes = 240, // 4h
            rhythmLabel = BiText("5 Mahlzeiten: Morgens, Vormittags, Mittags, Nachmittags, Abends", "4 – 5 structured meals + milk feeds"),
            perFeedAmount = BiText("Mittagsbrei 150 – 190 g · Milchmahlzeiten 170 – 210 ml", "Lunch puree 150 – 190 g · Milk feeds 170 – 210 ml"),
            dailyTotal = BiText("2 Breimahlzeiten + 3–4× Stillen/Pre + erste Schlucke Wasser", "2 solid meals + 3–4 milk feeds + small sips of water"),
            whatToFeed = BiText(
                "1) Mittags: Gemüse-Kartoffel-Fleisch- oder Hafer-Brei (wichtig für Eisen!) + 1 EL Rapsöl + Vitamin-C-Obstsaft. 2) Abends: Milch-Getreide-Brei ohne Zuckerzusatz.",
                "1) Lunch: iron-rich veggie-potato-meat or oat/lentil puree + healthy oil + Vitamin C fruit. 2) Evening: unsweetened milk-cereal puree."
            ),
            practicalTip = BiText(
                "Ab der 1.–2. vollen Breimahlzeit regelmäßig stilles Wasser aus einem offenen Becher anbieten (ca. 100–200 ml über den Tag verteilt).",
                "Once eating 1–2 full solid meals, offer plain water in an open cup alongside meals (~100–200 ml across the day)."
            )
        ),
        AgeFeedingGuideline(
            id = "stage_8_10",
            minMonths = 8.0,
            maxMonths = 10.0,
            stageTitle = BiText("8 – 10 Monate (3 Breie & Fingerfood)", "8 – 10 Months (3 Solids & Finger Food)"),
            recommendedIntervalMinutes = 240,
            rhythmLabel = BiText("5 Mahlzeiten im 3 – 4 Std.-Rhythmus", "5 meals every 3 – 4 hours"),
            perFeedAmount = BiText("180 – 220 g pro Brei/Mahlzeit · 2–3× Milch", "180 – 220 g per meal · 2–3 milk feeds"),
            dailyTotal = BiText("ca. 400 – 500 ml Milch/Tag + 200 ml Wasser", "approx. 400 – 500 ml milk/day + 200 ml water"),
            whatToFeed = BiText(
                "Mittagsbrei, Abendbrei, Nachmittags milchfreier Getreide-Obst-Brei + weiches Fingerfood (gedünstete Gemüsesticks, reife Banane, Avocado, weiches Brot ohne Kruste).",
                "Lunch, evening cereal, afternoon fruit-grain meal + soft finger foods (steamed veggie sticks, banana, avocado, soft bread strips)."
            ),
            practicalTip = BiText(
                "Brei darf jetzt gröber zerdrückt statt komplett fein püriert sein — das trainiert Kaumuskulatur und Sprachentwicklung. Weintrauben & Kirschtomaten immer längs vierteln!",
                "Shift from smooth purees to soft mashed textures to build chewing & speech muscles. Always quarter grapes & cherry tomatoes lengthwise!"
            )
        ),
        AgeFeedingGuideline(
            id = "stage_10_12",
            minMonths = 10.0,
            maxMonths = 12.0,
            stageTitle = BiText("10 – 12 Monate (Übergang Familienkost)", "10 – 12 Months (Family Table Transition)"),
            recommendedIntervalMinutes = 240,
            rhythmLabel = BiText("3 Hauptmahlzeiten + 2 kleine Zwischenmahlzeiten", "3 main meals + 2 healthy snacks"),
            perFeedAmount = BiText("Kindgerechte Portion (~200 g) + morgens/abends Milch", "Baby-sized family plate (~200 g) + morning/evening milk"),
            dailyTotal = BiText("ca. 400 ml Milch + 250 – 350 ml Wasser", "approx. 400 ml milk + 250 – 350 ml water"),
            whatToFeed = BiText(
                "Weiche, ungesalzene Familienkost (Nudeln, Gemüse, Kartoffeln, Fisch ohne Gräten, weiches Brot mit Frischkäse). Weiterhin KEIN Honig, KEIN Salz, KEINE ganzen Nüsse!",
                "Soft, unsalted family foods (pasta, steamed veggies, boneless fish, toast strips). Still strictly NO honey, NO added salt, NO whole nuts!"
            ),
            practicalTip = BiText(
                "Kocht für alle salzarm und würzt erst auf dem Erwachsenenteller nach — gemeinsames Essen am Tisch ist der beste Lernmoment.",
                "Cook family meals low-salt and season adult plates at the table — eating together builds joyful lifelong eating habits."
            )
        ),
        AgeFeedingGuideline(
            id = "stage_12_plus",
            minMonths = 12.0,
            maxMonths = 72.0,
            stageTitle = BiText("Kleinkind (ab 12 Monaten)", "Toddler (12+ Months)"),
            recommendedIntervalMinutes = 240,
            rhythmLabel = BiText("3 Hauptmahlzeiten + 2 Snacks (alle 3 – 4 Std.)", "3 main meals + 2 snacks (every 3 – 4 hrs)"),
            perFeedAmount = BiText("Abwechslungsreiche bunte Kleinkind-Portion", "Balanced colorful toddler plate"),
            dailyTotal = BiText("ca. 300 – 350 ml Milch/Milchprodukte + 500 – 700 ml Wasser", "approx. 300 – 350 ml milk/dairy + 500 – 700 ml water"),
            whatToFeed = BiText(
                "Ausgewogene Familienkost (Vollkorn, buntes Gemüse, Obst, Hülsenfrüchte, Fisch/Fleisch/Ei, hochwertige Pflanzenöle). Normale Vollmilch (3,5 %) ist jetzt geeignet — spezielle 'Kindermilch' ist unnötig.",
                "Varied family diet (whole grains, veggies, fruit, legumes, egg/fish, healthy oils). Regular whole milk is fine now — marketed 'toddler milks' aren't needed."
            ),
            practicalTip = BiText(
                "Achtung Verschluckungsgefahr bis 4 Jahre: Keine ganzen Nüsse, rohe Karottenstücke, ganze Weintrauben oder Popcorn! Nüsse lieber fein gemahlen (z. B. Mandelmus).",
                "Choking safety under age 4: Avoid whole nuts, raw carrot chunks, whole grapes & popcorn! Serve nuts smoothly ground (e.g. thin nut butter)."
            )
        )
    )

    fun forAgeMonths(ageMonths: Double): AgeFeedingGuideline {
        return guidelines.firstOrNull { ageMonths >= it.minMonths && ageMonths < it.maxMonths }
            ?: guidelines.last()
    }
}

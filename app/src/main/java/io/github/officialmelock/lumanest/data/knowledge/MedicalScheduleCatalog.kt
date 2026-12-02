/*
 * LumaNest — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest.data.knowledge

import io.github.officialmelock.lumanest.core.BiText

enum class ScheduleCategory {
    U_CHECKUP,
    VACCINATION
}

/**
 * Official German Yellow Checkup Booklet (Gelbes U-Heft, G-BA Kinder-Richtlinie)
 * and STIKO standard pediatric vaccination schedule.
 */
data class MedicalScheduleItem(
    val code: String,
    val category: ScheduleCategory,
    val title: BiText,
    val ageLabel: BiText,
    val startDays: Long,
    val endDays: Long,
    val toleranceEndDays: Long,
    val summary: BiText,
    val details: BiText
)

object MedicalScheduleCatalog {

    val uCheckups: List<MedicalScheduleItem> = listOf(
        MedicalScheduleItem(
            code = "U1",
            category = ScheduleCategory.U_CHECKUP,
            title = BiText("U1 · Erstuntersuchung", "U1 · Newborn Exam"),
            ageLabel = BiText("Direkt nach der Geburt", "Immediately after birth"),
            startDays = 0,
            endDays = 1,
            toleranceEndDays = 2,
            summary = BiText(
                "APGAR-Score, Atmung, Herzschlag, Gewicht, Größe & Vitamin K (1. Gabe).",
                "APGAR score, breathing, heartbeat, birth measurements & Vitamin K (1st dose)."
            ),
            details = BiText(
                "Unmittelbar nach der Geburt prüft die Hebamme oder Ärztin Atmung, Hautfarbe, Reflexe und Vitalwerte. Außerdem erfolgt die erste Vitamin-K-Gabe zur Vorbeugung von Blutungen.",
                "Right after delivery, midwives or doctors check breathing, skin color, reflexes, and vital signs, and administer the first dose of Vitamin K."
            )
        ),
        MedicalScheduleItem(
            code = "U2",
            category = ScheduleCategory.U_CHECKUP,
            title = BiText("U2 · Neugeborenen-Basisuntersuchung", "U2 · Newborn Basic Checkup"),
            ageLabel = BiText("3. – 10. Lebenstag", "Day 3 – 10"),
            startDays = 3,
            endDays = 10,
            toleranceEndDays = 14,
            summary = BiText(
                "Organe, Stoffwechsel-Screening, Hörtest, Pulsoxymetrie & Vitamin K (2. Gabe).",
                "Organs, metabolic screening, hearing screen, pulse oximetry & Vitamin K (2nd dose)."
            ),
            details = BiText(
                "Erste gründliche kinderärztliche Untersuchung: Abhören von Herz & Lunge, Überprüfung von Reflexen, Neugeborenen-Hörscreening, erweitertem Stoffwechselscreening und Beratung zu Vitamin D sowie sicherem Schlaf.",
                "First comprehensive pediatric exam: heart & lung auscultation, newborn reflexes, hearing test, metabolic heel-prick screening, plus Vitamin D and safe-sleep counseling."
            )
        ),
        MedicalScheduleItem(
            code = "U3",
            category = ScheduleCategory.U_CHECKUP,
            title = BiText("U3 · Hüfte & frühe Entwicklung", "U3 · Hip Ultrasound & Early Growth"),
            ageLabel = BiText("4. – 5. Lebenswoche", "Week 4 – 5"),
            startDays = 28,
            endDays = 35,
            toleranceEndDays = 56,
            summary = BiText(
                "Hüftultraschall, Gewichtszunahme, Trinkverhalten, Vitamin K (3. Gabe) & Impfberatung.",
                "Hip ultrasound, weight gain, feeding behavior, Vitamin K (3rd dose) & vaccine consultation."
            ),
            details = BiText(
                "Besonders wichtig ist der schmerzfreie Ultraschall der Hüftgelenke (Hüftdysplasie-Früherkennung). Zudem wird geprüft, ob dein Baby gut trinkt, an Gewicht zulegt und den Kopf in Bauchlage kurz halten kann.",
                "Key highlight: painless hip ultrasound to screen for hip dysplasia. The pediatrician also checks weight gain, feeding, eye tracking, and discusses upcoming STIKO vaccinations."
            )
        ),
        MedicalScheduleItem(
            code = "U4",
            category = ScheduleCategory.U_CHECKUP,
            title = BiText("U4 · Motorik & Sinneswahrnehmung", "U4 · Motor Skills & Senses"),
            ageLabel = BiText("3. – 4. Lebensmonat", "Month 3 – 4"),
            startDays = 90,
            endDays = 122,
            toleranceEndDays = 140,
            summary = BiText(
                "Kopfkontrolle, soziales Lächeln, Greifen, Seh- & Hörprüfung sowie Impfcheck.",
                "Head control, social smile, grasping, vision & hearing checks, vaccination review."
            ),
            details = BiText(
                "Geprüft werden Beweglichkeit, Kopfkontrolle in Bauchlage, Blickkontakt, Reaktionen auf Geräusche und Fontanellengröße. Oft werden rund um diesen Zeitraum auch die ersten Basisimpfungen besprochen oder durchgeführt.",
                "Checks head stability during tummy time, eye contact, social smiling, early grasping, fontanelle size, and vaccination progress."
            )
        ),
        MedicalScheduleItem(
            code = "U5",
            category = ScheduleCategory.U_CHECKUP,
            title = BiText("U5 · Beweglichkeit & Beikost", "U5 · Mobility & First Solids"),
            ageLabel = BiText("6. – 7. Lebensmonat", "Month 6 – 7"),
            startDays = 180,
            endDays = 215,
            toleranceEndDays = 245,
            summary = BiText(
                "Drehen, gezieltes Greifen, Sehprüfung, Zahndurchbruch & Beikost-Beratung.",
                "Rolling over, targeted grasping, vision screening, teething & solid-food guidance."
            ),
            details = BiText(
                "Der Arzt beobachtet, wie sich dein Baby vom Rücken auf den Bauch dreht, Gegenstände von einer Hand in die andere wechselt und Laute bildet. Ideal für Fragen rund um Beikost, Allergien und Zahnpflege.",
                "Assesses rolling over, hand-to-hand object transfer, babbling, eye alignment, and answers questions about introducing solid foods and dental care."
            )
        ),
        MedicalScheduleItem(
            code = "U6",
            category = ScheduleCategory.U_CHECKUP,
            title = BiText("U6 · Ein-Jahres-Checkup", "U6 · First-Year Checkup"),
            ageLabel = BiText("10. – 12. Lebensmonat", "Month 10 – 12"),
            startDays = 300,
            endDays = 365,
            toleranceEndDays = 425,
            summary = BiText(
                "Krabbeln, Hochziehen, Pinzettengriff, erste Silben & wichtige Impfungen.",
                "Crawling, pulling to stand, pincer grasp, first syllables & key vaccinations."
            ),
            details = BiText(
                "Großer Meilenstein-Check vor dem ersten Geburtstag: Krabbeln, freies Sitzen, Hochziehen an Möbeln, Feinmotorik (Pinzettengriff), Sprachverständnis sowie Beratung zur Familienkost und Unfallverhütung.",
                "Major milestone check before age one: sitting independently, crawling/pulling up, pincer grasp, speech comprehension, family foods, and baby-proofing."
            )
        ),
        MedicalScheduleItem(
            code = "U7",
            category = ScheduleCategory.U_CHECKUP,
            title = BiText("U7 · Zwei-Jahres-Untersuchung", "U7 · Two-Year Checkup"),
            ageLabel = BiText("21. – 24. Lebensmonat", "Month 21 – 24"),
            startDays = 635,
            endDays = 730,
            toleranceEndDays = 820,
            summary = BiText(
                "Sicheres Laufen, Wortschatz (Zweiwortsätze), Sprachverständnis & Impfstatus.",
                "Confident walking, vocabulary (2-word phrases), comprehension & vaccine status."
            ),
            details = BiText(
                "Untersuchung von Gangbild, Feinmotorik (Turm bauen, Bilderbuch blättern), Sprachentwicklung, Hör- und Sehvermögen sowie Kontrolle, ob alle Grundimmunisierungen abgeschlossen sind.",
                "Evaluates gait, fine motor skills (stacking blocks, turning pages), early two-word sentences, hearing/vision, and confirms primary immunizations are complete."
            )
        ),
        MedicalScheduleItem(
            code = "U7a",
            category = ScheduleCategory.U_CHECKUP,
            title = BiText("U7a · Drei-Jahres-Checkup", "U7a · Three-Year Checkup"),
            ageLabel = BiText("34. – 36. Lebensmonat", "Month 34 – 36"),
            startDays = 1030,
            endDays = 1095,
            toleranceEndDays = 1155,
            summary = BiText(
                "Sehschärfe & räumliches Sehen, Sprachentwicklung, Sozialverhalten & Zähne.",
                "Visual acuity & stereo vision, speech fluency, social behavior & dental health."
            ),
            details = BiText(
                "Schließt die Lücke vor dem Kindergarten: Schwerpunkt auf frühzeitiger Erkennung von Sehstörungen (Amblyopie), Sprachentwicklung, allergischen Erkrankungen und Sozialverhalten.",
                "Bridges the gap before preschool: focuses on detecting amblyopia/vision issues early, speech development, allergies, and social interaction."
            )
        ),
        MedicalScheduleItem(
            code = "U8",
            category = ScheduleCategory.U_CHECKUP,
            title = BiText("U8 · Vier-Jahres-Checkup", "U8 · Four-Year Checkup"),
            ageLabel = BiText("46. – 48. Lebensmonat", "Month 46 – 48"),
            startDays = 1395,
            endDays = 1460,
            toleranceEndDays = 1525,
            summary = BiText(
                "Koordination, Hör- & Sehtest, Urinprobe, Blutdruck & Sprache.",
                "Coordination, hearing & vision tests, urine test, blood pressure & speech."
            ),
            details = BiText(
                "Umfassende Prüfung von Körperbeherrschung (Einbeinstand, Hüpfen), Aussprache, Hörtest mit Kopfhörern, Sehtest, Urinuntersuchung und Selbstständigkeit.",
                "Comprehensive assessment of balance (hopping/one-foot stand), speech clarity, headphone hearing test, eye chart, urinalysis, and growing independence."
            )
        ),
        MedicalScheduleItem(
            code = "U9",
            category = ScheduleCategory.U_CHECKUP,
            title = BiText("U9 · Vorschul-Untersuchung", "U9 · Preschool Readiness Exam"),
            ageLabel = BiText("60. – 64. Lebensmonat", "Month 60 – 64"),
            startDays = 1825,
            endDays = 1945,
            toleranceEndDays = 2010,
            summary = BiText(
                "Umfangreichster Check vor der Einschulung: Motorik, Sprache, Sehen & Hören.",
                "Most thorough pre-school checkup: motor skills, speech, vision & hearing."
            ),
            details = BiText(
                "Detaillierter Check auf Schulreife: Grob- und Feinmotorik (Stifthaltung, Schneiden), Sprachverständnis, Mengenverständnis, Seh- & Hörtest sowie Impfauffrischung-Beratung.",
                "Detailed pre-school check: fine & gross motor skills (pencil grip, scissors), language comprehension, counting basics, vision/hearing screens, and booster review."
            )
        )
    )

    val stikoVaccinations: List<MedicalScheduleItem> = listOf(
        MedicalScheduleItem(
            code = "VAC_ROTA_1",
            category = ScheduleCategory.VACCINATION,
            title = BiText("Rotaviren (1. Schluckimpfung)", "Rotavirus (1st Oral Dose)"),
            ageLabel = BiText("Ab 6. Lebenswoche", "From Week 6"),
            startDays = 42,
            endDays = 65,
            toleranceEndDays = 84,
            summary = BiText(
                "Schutz vor schweren Magen-Darm-Infektionen (sanfte Schluckimpfung).",
                "Protects against severe stomach/intestinal gastroenteritis (gentle oral drops)."
            ),
            details = BiText(
                "Die erste Dosis sollte möglichst ab der 6. bis spätestens zur 12. Lebenswoche gegeben werden. Je nach Impfstoff folgen insgesamt 2 oder 3 Dosen im Abstand von mindestens 4 Wochen.",
                "First oral dose should be given between week 6 and no later than week 12. Depending on vaccine brand, 2 or 3 total doses follow at least 4 weeks apart."
            )
        ),
        MedicalScheduleItem(
            code = "VAC_6IN1_1",
            category = ScheduleCategory.VACCINATION,
            title = BiText("6-fach-Impfung (1. Dosis)", "6-in-1 Vaccine (1st Dose)"),
            ageLabel = BiText("2. Lebensmonat", "Month 2"),
            startDays = 56,
            endDays = 75,
            toleranceEndDays = 95,
            summary = BiText(
                "Tetanus, Diphtherie, Keuchhusten, Hib, Polio & Hepatitis B (2+1 Schema).",
                "Tetanus, Diphtheria, Pertussis, Hib, Polio & Hepatitis B (2+1 schedule)."
            ),
            details = BiText(
                "Start der Grundimmunisierung nach aktuellem STIKO 2+1-Schema (2., 4. und 11. Lebensmonat). Bei Frühgeborenen (< 37. SSW) wird in der Regel das 3+1-Schema empfohlen.",
                "Start of primary immunization under STIKO 2+1 schedule (months 2, 4, and 11). Preterm babies (<37 weeks) typically receive a 3+1 schedule."
            )
        ),
        MedicalScheduleItem(
            code = "VAC_PNEUMO_1",
            category = ScheduleCategory.VACCINATION,
            title = BiText("Pneumokokken (1. Dosis)", "Pneumococcal (1st Dose)"),
            ageLabel = BiText("2. Lebensmonat", "Month 2"),
            startDays = 56,
            endDays = 75,
            toleranceEndDays = 95,
            summary = BiText(
                "Schutz vor Lungen-, Mittelohr- & Hirnhautentzündung.",
                "Protects against pneumonia, ear infections & bacterial meningitis."
            ),
            details = BiText(
                "Wird meist zeitgleich mit der ersten 6-fach-Impfung gegeben. Folgeimpfungen im 4. und 11. Monat.",
                "Usually given alongside the first 6-in-1 shot, followed by doses at month 4 and month 11."
            )
        ),
        MedicalScheduleItem(
            code = "VAC_MENB_1",
            category = ScheduleCategory.VACCINATION,
            title = BiText("Meningokokken B (1. Dosis)", "Meningococcal B (1st Dose)"),
            ageLabel = BiText("2. Lebensmonat", "Month 2"),
            startDays = 56,
            endDays = 80,
            toleranceEndDays = 120,
            summary = BiText(
                "STIKO-Standardimpfung gegen invasive Meningokokken-B-Infektionen.",
                "STIKO standard vaccine protecting against invasive Meningococcal B disease."
            ),
            details = BiText(
                "Seit 2024 offizielle STIKO-Standardimpfung im 2+1-Schema (2., 4. und 12. Monat). Kinderärzte besprechen oft prophylaktisches Paracetamol gegen mögliches Impffieber.",
                "Standard STIKO recommendation (months 2, 4, and 12). Pediatricians often discuss fever management guidance after MenB."
            )
        ),
        MedicalScheduleItem(
            code = "VAC_ROTA_2",
            category = ScheduleCategory.VACCINATION,
            title = BiText("Rotaviren (2. Schluckimpfung)", "Rotavirus (2nd Oral Dose)"),
            ageLabel = BiText("3. – 4. Lebensmonat", "Month 3 – 4"),
            startDays = 84,
            endDays = 125,
            toleranceEndDays = 165,
            summary = BiText(
                "Zweite Dosis der Rotavirus-Schluckimpfung (Mindestabstand 4 Wochen).",
                "Second oral rotavirus dose (minimum 4 weeks after 1st dose)."
            ),
            details = BiText(
                "Je nach Präparat ist die Serie mit 2 Dosen (bis Woche 24) oder 3 Dosen (bis Woche 32) abgeschlossen.",
                "Depending on the vaccine product, the series completes in 2 doses (by week 24) or 3 doses (by week 32)."
            )
        ),
        MedicalScheduleItem(
            code = "VAC_6IN1_2",
            category = ScheduleCategory.VACCINATION,
            title = BiText("6-fach-Impfung (2. Dosis)", "6-in-1 Vaccine (2nd Dose)"),
            ageLabel = BiText("4. Lebensmonat", "Month 4"),
            startDays = 115,
            endDays = 140,
            toleranceEndDays = 170,
            summary = BiText(
                "Zweite Dosis der 6-fach-Grundimmunisierung (Abstand mind. 8 Wochen).",
                "Second 6-in-1 dose (at least 8 weeks after 1st dose)."
            ),
            details = BiText(
                "Verstärkt den frühen Immunschutz gegen Keuchhusten, Tetanus, Polio, Diphtherie, Hib und Hepatitis B.",
                "Strengthens early immune protection against pertussis, tetanus, polio, diphtheria, Hib, and hepatitis B."
            )
        ),
        MedicalScheduleItem(
            code = "VAC_PNEUMO_2",
            category = ScheduleCategory.VACCINATION,
            title = BiText("Pneumokokken (2. Dosis)", "Pneumococcal (2nd Dose)"),
            ageLabel = BiText("4. Lebensmonat", "Month 4"),
            startDays = 115,
            endDays = 140,
            toleranceEndDays = 170,
            summary = BiText(
                "Zweite Dosis der Pneumokokken-Impfung.",
                "Second dose of pneumococcal immunization."
            ),
            details = BiText(
                "Erfolgt in der Regel beim selben Termin wie die zweite 6-fach-Impfung.",
                "Usually administered during the same visit as the second 6-in-1 dose."
            )
        ),
        MedicalScheduleItem(
            code = "VAC_MENB_2",
            category = ScheduleCategory.VACCINATION,
            title = BiText("Meningokokken B (2. Dosis)", "Meningococcal B (2nd Dose)"),
            ageLabel = BiText("4. Lebensmonat", "Month 4"),
            startDays = 115,
            endDays = 145,
            toleranceEndDays = 185,
            summary = BiText(
                "Zweite Dosis gegen Meningokokken B.",
                "Second Meningococcal B dose."
            ),
            details = BiText(
                "Mindestabstand 2 Monate zur ersten MenB-Dosis; Abschlussimpfung folgt mit 12 Monaten.",
                "Minimum 2-month interval after 1st MenB dose; booster follows at 12 months."
            )
        ),
        MedicalScheduleItem(
            code = "VAC_6IN1_3",
            category = ScheduleCategory.VACCINATION,
            title = BiText("6-fach-Impfung (3. Dosis · Abschluss)", "6-in-1 Vaccine (3rd · Final Primary)"),
            ageLabel = BiText("11. Lebensmonat", "Month 11"),
            startDays = 325,
            endDays = 365,
            toleranceEndDays = 430,
            summary = BiText(
                "Abschluss der 6-fach-Grundimmunisierung (mind. 6 Monate nach 2. Dosis).",
                "Completes 6-in-1 primary series (at least 6 months after 2nd dose)."
            ),
            details = BiText(
                "Sorgt für langanhaltenden Basisschutz bis zur Auffrischung im Vorschulalter.",
                "Establishes durable protection until preschool booster age."
            )
        ),
        MedicalScheduleItem(
            code = "VAC_PNEUMO_3",
            category = ScheduleCategory.VACCINATION,
            title = BiText("Pneumokokken (3. Dosis · Abschluss)", "Pneumococcal (3rd · Final)"),
            ageLabel = BiText("11. Lebensmonat", "Month 11"),
            startDays = 325,
            endDays = 365,
            toleranceEndDays = 430,
            summary = BiText(
                "Abschlussimpfung gegen Pneumokokken.",
                "Final primary pneumococcal booster."
            ),
            details = BiText(
                "Schließt die Pneumokokken-Grundimmunisierung ab (mind. 6 Monate Abstand zur 2. Dosis).",
                "Completes the primary pneumococcal series (at least 6 months after 2nd dose)."
            )
        ),
        MedicalScheduleItem(
            code = "VAC_MMR_1",
            category = ScheduleCategory.VACCINATION,
            title = BiText("MMR + Windpocken (1. Dosis)", "MMR + Varicella (1st Dose)"),
            ageLabel = BiText("11. Lebensmonat", "Month 11"),
            startDays = 330,
            endDays = 375,
            toleranceEndDays = 440,
            summary = BiText(
                "Masern, Mumps, Röteln & Varizellen (Windpocken) — wichtig vor Kita-Start.",
                "Measles, Mumps, Rubella & Chickenpox — essential before daycare."
            ),
            details = BiText(
                "Erste Impfung gegen Masern, Mumps, Röteln und Windpocken. In Deutschland besteht für Masern eine gesetzliche Nachweispflicht vor Kita- und Schulbesuch.",
                "First dose for Measles, Mumps, Rubella, and Varicella. Proof of measles immunity is mandatory for daycare/school in Germany."
            )
        ),
        MedicalScheduleItem(
            code = "VAC_MENB_3",
            category = ScheduleCategory.VACCINATION,
            title = BiText("Meningokokken B (3. Dosis) & MenC", "Meningococcal B (3rd) & MenC"),
            ageLabel = BiText("12. Lebensmonat", "Month 12"),
            startDays = 360,
            endDays = 415,
            toleranceEndDays = 500,
            summary = BiText(
                "Abschluss MenB sowie einmalige Impfung gegen Meningokokken C.",
                "Final MenB booster plus single-dose Meningococcal C vaccine."
            ),
            details = BiText(
                "Ab dem 1. Geburtstag empfiehlt die STIKO den Abschluss von MenB (im 12. Monat) sowie die einmalige Impfung gegen Meningokokken C.",
                "Around the first birthday, STIKO recommends completing MenB plus a single Meningococcal C immunization."
            )
        ),
        MedicalScheduleItem(
            code = "VAC_MMR_2",
            category = ScheduleCategory.VACCINATION,
            title = BiText("MMR + Windpocken (2. Dosis)", "MMR + Varicella (2nd Dose)"),
            ageLabel = BiText("15. Lebensmonat", "Month 15"),
            startDays = 450,
            endDays = 515,
            toleranceEndDays = 620,
            summary = BiText(
                "Zweite und abschließende Dosis für dauerhaften Masern- & Windpockenschutz.",
                "Second and final dose for lifelong measles & varicella immunity."
            ),
            details = BiText(
                "Schließt den Masern-, Mumps-, Röteln- und Windpockenschutz ab (Mindestabstand 4 Wochen zur 1. Dosis).",
                "Completes full immunity against Measles, Mumps, Rubella, and Varicella (minimum 4 weeks after 1st dose)."
            )
        )
    )

    val allItems: List<MedicalScheduleItem> = uCheckups + stikoVaccinations
}

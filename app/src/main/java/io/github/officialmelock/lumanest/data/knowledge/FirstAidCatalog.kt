/*
 * AllinOneBaby — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest.data.knowledge

import androidx.annotation.DrawableRes
import io.github.officialmelock.lumanest.R
import io.github.officialmelock.lumanest.core.BiText

enum class FirstAidUrgency(val label: BiText) {
    CRITICAL(BiText("SOFORT 112 / Lebensrettend", "CALL 112 / Life-Saving")),
    URGENT(BiText("Schnell handeln · Arzt/112", "Act Fast · Doctor / 112")),
    WATCHFUL(BiText("Erste Hilfe & Beobachten", "First Aid & Monitor"))
}

data class FirstAidGuideItem(
    val id: String,
    val urgency: FirstAidUrgency,
    @DrawableRes val illustrationRes: Int,
    val ageHint: BiText,
    val title: BiText,
    val shortSummary: BiText,
    val steps: List<BiText>,
    val neverDo: BiText,
    val callEmergencyWhen: BiText,
    val hasCprMetronome: Boolean = false
)

/**
 * Complete 100% offline Pediatric First-Aid Catalog (12 emergencies) with dedicated
 * high-clarity medical illustrations, aligned with European Resuscitation Council (ERC)
 * & DRK pediatric first-aid guidelines.
 */
object FirstAidCatalog {

    val items: List<FirstAidGuideItem> = listOf(
        FirstAidGuideItem(
            id = "fa_choking_infant",
            urgency = FirstAidUrgency.CRITICAL,
            illustrationRes = R.drawable.first_aid_01_choking_infant,
            ageHint = BiText("Baby < 1 Jahr", "Infant < 1 Year"),
            title = BiText("Verschlucken / Ersticken (Baby)", "Choking Rescue (Baby < 1 Yr)"),
            shortSummary = BiText(
                "5 Rückenschläge in Kopftieflage, danach 5 Brustkorb-Kompressionen im Wechsel.",
                "Alternate 5 gentle-firm back blows (head lower than chest) with 5 two-finger chest thrusts."
            ),
            steps = listOf(
                BiText("1. Kräftiges Husten? Kind weiter husten lassen & nicht klopfen. Kein Ton, kein Husten oder blaue Lippen -> SOFORT 112 rufen lassen!", "1. Loud coughing? Let baby keep coughing. Silent, unable to breathe, or turning blue -> Have someone call 112/911 IMMEDIATELY!"),
                BiText("2. Lege das Baby bäuchlings auf deinen Unterarm (auf deinem Oberschenkel abstützen), Kopf tiefer als der Brustkorb. Stütze das Kinn mit Daumen & Fingern (nicht auf weichen Hals drücken!).", "2. Lay baby face-down along your forearm rested on your thigh, head lower than chest. Firmly support the jaw (never press the soft throat!)."),
                BiText("3. Gib bis zu 5 feste, kontrollierte Schläge mit dem Handballen zwischen die Schulterblätter. Nach jedem Schlag prüfen, ob der Fremdkörper gelöst ist.", "3. Deliver up to 5 controlled back blows with the heel of your hand between the shoulder blades. Check after each blow."),
                BiText("4. Noch blockiert? Drehe das Baby sicher (Kopf gestützt) in Rückenlage auf deinen anderen Arm (Kopf weiterhin tiefer). Drücke mit 2 Fingern 5× kräftig auf die untere Hälfte des Brustbeins.", "4. Still blocked? Sandwich & flip baby face-up on your other forearm (head lower). Give 5 firm two-finger chest thrusts on the lower center breastbone."),
                BiText("5. Wechsle 5 Rückenschläge und 5 Brustkorb-Druckstöße ab, bis der Gegenstand herauskommt. Wird das Baby bewusstlos -> sofort Baby-Wiederbelebung starten!", "5. Keep alternating 5 back blows and 5 chest thrusts until clear. If baby becomes unresponsive -> start Infant CPR immediately!")
            ),
            neverDo = BiText(
                "NIEMALS den Heimlich-Griff (Bauchdruck) bei Babys unter 1 Jahr! Niemals blind tief in den Rachen greifen (schiebt Gegenstand tiefer) und Baby nicht an den Füßen schütteln!",
                "NEVER perform abdominal thrusts (Heimlich) on infants under 1 year! Never blind-sweep the throat (pushes object deeper) and never shake baby upside down!"
            ),
            callEmergencyWhen = BiText(
                "SOFORT 112 bei Atemnot, stillem Würgen oder Blauverfärbung — auch nach erfolgreicher Rettung ärztlich untersuchen lassen!",
                "Call emergency services immediately for silent choking or blue lips — always get medical evaluation afterward too."
            )
        ),
        FirstAidGuideItem(
            id = "fa_choking_toddler",
            urgency = FirstAidUrgency.CRITICAL,
            illustrationRes = R.drawable.first_aid_02_choking_toddler,
            ageHint = BiText("Kleinkind > 1 Jahr", "Toddler > 1 Year"),
            title = BiText("Verschlucken / Ersticken (Kleinkind)", "Choking Rescue (Child > 1 Yr)"),
            shortSummary = BiText(
                "Husten ermutigen -> 5 Rückenschläge vorgebeugt -> 5 Oberbauchkompressionen (Heimlich).",
                "Encourage coughing -> 5 leaning-forward back blows -> 5 upward abdominal thrusts (Heimlich)."
            ),
            steps = listOf(
                BiText("1. Kann das Kind noch laut husten oder sprechen? Zum kräftigen Weiterhusten ermutigen, nicht klopfen.", "1. If child can cough loudly or speak, encourage forceful coughing and stay close."),
                BiText("2. Husten wird tonlos / Kind bekommt keine Luft: 112 rufen lassen! Beuge das Kind weit nach vorn und gib 5 kräftige Schläge mit der flachen Hand zwischen die Schulterblätter.", "2. Silent cough / cannot breathe: Call 112/911! Lean the child well forward and give 5 firm back blows between the shoulder blades."),
                BiText("3. Weiterhin blockiert? Knie dich hinter das Kind, lege beide Arme um den Oberbauch, mache eine Faust genau zwischen Bauchnabel und Brustbein-Spitze.", "3. Still blocked? Kneel behind the child, wrap arms around waist, place your fist right above the belly button below the ribs."),
                BiText("4. Umfasse die Faust mit der anderen Hand und ziehe bis zu 5× ruckartig nach innen und schräg oben.", "4. Grasp your fist with your other hand and pull sharply inward and upward up to 5 times."),
                BiText("5. Wiederhole 5 Rückenschläge und 5 Oberbauchstöße im Wechsel. Bei Bewusstlosigkeit: flach hinlegen & sofort CPR beginnen!", "5. Alternate 5 back blows and 5 abdominal thrusts. If child collapses -> lay flat and start CPR immediately!")
            ),
            neverDo = BiText(
                "Nicht blind im Mund herumstochern! Nach erfolgreichen Oberbauchstößen muss ein Arzt immer innere Verletzungen ausschließen.",
                "Never blind-sweep the mouth! After any abdominal thrusts, always have a doctor examine the child for internal bruising."
            ),
            callEmergencyWhen = BiText(
                "Sofort 112 bei fehlender Atmung, tonlosem Husten oder Bewusstlosigkeit.",
                "Immediately call emergency services for absent breathing, silent choking, or loss of consciousness."
            )
        ),
        FirstAidGuideItem(
            id = "fa_infant_cpr",
            urgency = FirstAidUrgency.CRITICAL,
            illustrationRes = R.drawable.first_aid_03_infant_cpr,
            ageHint = BiText("Alle Alter · Live-Taktgeber", "All Ages · Live Metronome"),
            title = BiText("Atemstillstand & Wiederbelebung (CPR)", "No Breathing & Baby CPR"),
            shortSummary = BiText(
                "5 Initialbeatmungen -> dann 15× Drücken (100–120/Min.) : 2× Beatmen im Wechsel!",
                "5 initial gentle rescue breaths -> then alternate 15 compressions (100–120/min) : 2 breaths!"
            ),
            steps = listOf(
                BiText("1. Bewusstsein prüfen: Sanft ansprechen & Fußsohle kitzeln (NICHT schütteln!). Hilferuf absetzen.", "1. Check response: Call name & tap foot sole gently (NEVER shake!). Shout for help."),
                BiText("2. Atmung prüfen (max. 10 Sek.): Kopf beim Baby < 1 J. in NEUTRALPOSITION (nicht überstrecken!), bei Kleinkindern leicht überstrecken. Sehen/Hören/Fühlen.", "2. Check breathing (max 10 sec): Keep infant head in NEUTRAL position (slight tilt for toddlers). Look, listen, feel."),
                BiText("3. Keine normale Atmung: 112 per Lautsprecher rufen! Sofort 5 vorsichtige Initialbeatmungen (bei Babys umschließt dein Mund gleichzeitig Mund UND Nase — nur eine kleine Wangenfüllung Luft, bis sich der Brustkorb hebt!).", "3. Not breathing normally: Call 112/911 on speaker! Immediately give 5 gentle rescue breaths (cover infant's mouth AND nose — just gentle puffs until chest visibly rises!)."),
                BiText("4. Herzdruckmassage starten: Baby liegt flach auf fester Unterlage. Drücke mit 2 Fingern (Kleinkind: 1 Handballen) mittig auf die untere Brustbeinhälfte ca. 1/3 Brusttiefe (~4 cm), Takt 100–120/Min.", "4. Start chest compressions: On a firm flat surface, press lower center sternum with 2 fingers (toddler: heel of 1 hand) ~1/3 chest depth (~4 cm) at 100–120/min."),
                BiText("5. Rhythmus: 15× Drücken : 2× Beatmen (oder 30:2 falls gewohnter) OHNE Unterbrechung fortsetzen, bis das Kind deutlich Lebenszeichen zeigt oder der Rettungsdienst übernimmt.", "5. Continue 15 compressions : 2 breaths (or 30:2) continuously until baby moves/breathes normally or paramedics take over.")
            ),
            neverDo = BiText(
                "Babykopf beim Beatmen NICHT stark nach hinten überstrecken (knickt Atemwege ab!) und niemals mit voller Erwachsenen-Lungenkraft hineinblasen.",
                "Do NOT hyper-extend a baby's neck (kinks tiny airways) and never blow full adult lung volume — gentle puffs only!"
            ),
            callEmergencyWhen = BiText(
                "SOFORT 112 (über Freisprechfunktion, während du bereits mit den 5 Beatmungen beginnst!).",
                "Call 112/911 immediately on speakerphone while starting rescue breaths!"
            ),
            hasCprMetronome = true
        ),
        FirstAidGuideItem(
            id = "fa_recovery_pos",
            urgency = FirstAidUrgency.URGENT,
            illustrationRes = R.drawable.first_aid_04_recovery_pos,
            ageHint = BiText("Bewusstlos, atmet normal", "Unconscious, Breathing"),
            title = BiText("Bewusstlosigkeit (Stabile Seitenlage)", "Unconscious & Breathing (Recovery Position)"),
            shortSummary = BiText(
                "Atemwege frei halten, stabil seitlich lagern, warm halten und Atmung jede Minute kontrollieren.",
                "Keep airway open in safe side-lying position, keep warm, and monitor breathing continuously."
            ),
            steps = listOf(
                BiText("1. Bewusstsein prüfen & eindeutig normale, regelmäßige Atmung feststellen (10 Sek. beobachten).", "1. Confirm child is unresponsive yet breathing steadily and normally (check for 10 sec)."),
                BiText("2. Sofort Notruf 112 wählen!", "2. Call 112/911 immediately!"),
                BiText("3. Baby (< 1 J.): Sicher seitlich-bauchlagern (z. B. zusammengerollte Decke im Rücken als Stütze), Kopf leicht nach unten geneigt, damit Erbrochenes abfließen kann.", "3. Infant (< 1 yr): Place gently on side/semi-prone supported by a rolled blanket behind the back, mouth angled slightly down so fluid drains."),
                BiText("4. Kleinkind (> 1 J.): Stabile Seitenlage — oberes Bein angewinkelt nach vorn, Kopf ruht leicht überstreckt auf der Hand, Mund offen nach unten.", "4. Toddler (> 1 yr): Classic recovery position — upper knee bent forward for stability, cheek resting on hand, chin gently lifted, mouth angled down."),
                BiText("5. Kind mit Decke vor Auskühlung schützen und Atmung fortlaufend kontrollieren. Setzt die Atmung aus -> sofort auf den Rücken drehen & CPR starten!", "5. Cover warmly and watch breathing non-stop. If breathing stops -> roll flat onto back and start CPR!")
            ),
            neverDo = BiText(
                "Niemals einem bewusstlosen oder benommenen Kind etwas zu trinken geben!",
                "Never give fluids or food to an unconscious or drowsy child!"
            ),
            callEmergencyWhen = BiText(
                "Immer SOFORT 112 bei jeder Bewusstlosigkeit — auch wenn das Kind kurz danach wieder erwacht.",
                "Always call 112/911 immediately for any unconsciousness, even if the child wakes up briefly."
            )
        ),
        FirstAidGuideItem(
            id = "fa_febrile_seizure",
            urgency = FirstAidUrgency.URGENT,
            illustrationRes = R.drawable.first_aid_05_febrile_seizure,
            ageHint = BiText("Meist 6 Mon. – 5 Jahre", "Usually 6 Mo – 5 Yrs"),
            title = BiText("Fieberkrampf", "Febrile Seizure"),
            shortSummary = BiText(
                "Sieht erschreckend aus, ist aber meist nach 1–3 Min. vorbei: weich lagern, Uhrzeit stoppen, nicht festhalten.",
                "Looks frightening but usually ends within 1–3 min: place safely on side, time it, never restrain."
            ),
            steps = listOf(
                BiText("1. Tief durchatmen & Ruhe bewahren. SOFORT auf die Uhr schauen, um die genaue Dauer zu messen.", "1. Stay calm and IMMEDIATELY check the clock to time how long the seizure lasts."),
                BiText("2. Kind vorsichtig auf eine weiche Unterlage (z. B. Bodenmatte/Bett) auf die Seite legen, damit Speichel abfließen kann.", "2. Gently place the child on their side on a soft safe surface so saliva can drain."),
                BiText("3. Harte Gegenstände oder Spielzeug aus der Umgebung wegräumen und enge Kleidung am Hals lockern.", "3. Clear away nearby hard toys or furniture and loosen tight neck clothing."),
                BiText("4. Nach dem Krampf ist das Kind oft sehr müde/schlapp: ruhig weiter beobachten, Temperatur messen und kinderärztlich abklären lassen.", "4. Afterward the child will likely be deeply sleepy: monitor breathing closely, check temperature, and have a doctor examine them."),
                BiText("5. Bei bereits bekannten Fieberkrämpfen ggf. ärztlich verordnetes Notfall-Zäpfchen/-Medikament exakt nach Plan geben.", "5. If your pediatrician previously prescribed rescue medication, follow their exact timing instructions.")
            ),
            neverDo = BiText(
                "NIEMALS das krampfende Kind schütteln oder gewaltsam festhalten! NIEMALS etwas zwischen die Zähne stecken! Keine kalten Wadenwickel oder Getränke während des Krampfes!",
                "NEVER shake or restrain the child! NEVER put fingers or objects in the mouth! Never give drinks or cold baths during a seizure!"
            ),
            callEmergencyWhen = BiText(
                "SOFORT 112 beim allerersten Fieberkrampf, wenn der Krampf länger als 5 Minuten dauert, Atemnot/Blauverfärbung auftritt oder das Kind danach nicht wieder ansprechbar wird.",
                "Call 112/911 immediately if it's the first seizure, lasts over 5 minutes, breathing looks labored/blue, or child stays unresponsive."
            )
        ),
        FirstAidGuideItem(
            id = "fa_croup",
            urgency = FirstAidUrgency.URGENT,
            illustrationRes = R.drawable.first_aid_06_croup,
            ageHint = BiText("Meist 6 Mon. – 3 Jahre", "Usually 6 Mo – 3 Yrs"),
            title = BiText("Pseudokrupp / Atemnot (Bellender Husten)", "Croup / Barking Cough & Breathing Distress"),
            shortSummary = BiText(
                "Ruhe ausstrahlen, Kind aufrecht halten, kalte frische Nachtluft atmen lassen!",
                "Keep child calm and upright, let them breathe cool fresh night air!"
            ),
            steps = listOf(
                BiText("1. Ruhe bewahren & Kind liebevoll beruhigen! Angst und Weinen verstärken die Schwellung im Kehlkopf.", "1. Stay super calm & comfort your child! Crying and panic worsen airway swelling."),
                BiText("2. Kind aufrecht auf den Arm nehmen (nicht flach hinlegen).", "2. Hold your child upright against your chest (don't lay them flat)."),
                BiText("3. Warm einpacken und ans weit geöffnete Fenster, auf den Balkon oder kurz vor den geöffneten Kühlschrank gehen — kühle, feuchte Luft lässt die Schleimhäute abschwellen!", "3. Bundle warmly and sit by an open night window or cool outdoor air — cool moist air shrinks airway swelling fast!"),
                BiText("4. Nach Beruhigung kleine Schlucke kühles Wasser anbieten. Falls vom Kinderarzt ein Kortison-Notfallzäpfchen/-saft vorliegt, nach Anweisung geben.", "4. Offer tiny sips of cool water once calm. If your doctor prescribed a steroid rescue dose, give as directed.")
            ),
            neverDo = BiText(
                "KEINE ätherischen Öle (Kampfer, Menthol, Eukalyptus, Pfefferminze) bei Babys/Kleinkindern — können lebensgefährlichen Kehlkopfkrampf auslösen!",
                "NEVER use essential oils (menthol, eucalyptus, camphor, peppermint) near babies/toddlers — they can trigger severe airway spasms!"
            ),
            callEmergencyWhen = BiText(
                "SOFORT 112 bei starkem pfeifendem Einatmen in Ruhe, Einziehungen zwischen Rippen/am Hals, extremem Speichelfluss, hohem Fieber mit Schluckstörung oder blassen/blauen Lippen!",
                "Call 112/911 immediately for stridor at rest, skin sucking in at ribs/neck, severe drooling, or pale/blue lips!"
            )
        ),
        FirstAidGuideItem(
            id = "fa_poisoning",
            urgency = FirstAidUrgency.CRITICAL,
            illustrationRes = R.drawable.first_aid_07_poisoning,
            ageHint = BiText("Alle Alter · Giftnotruf", "All Ages · Poison Control"),
            title = BiText("Vergiftung, Chemie & Knopfzellen-Batterien", "Poisoning, Household Chemicals & Button Batteries"),
            shortSummary = BiText(
                "KEIN Erbrechen auslösen! KEINE Milch! Mund ausspülen, Verpackung sichern, Giftnotruf / 112!",
                "DO NOT induce vomiting! NO milk! Rinse mouth, keep packaging, call Poison Control / 112!"
            ),
            steps = listOf(
                BiText("1. Reste vorsichtig aus dem Mund wischen & Mund mit Wasser ausspülen. Bei Haut-/Augenkontakt sofort 10–15 Min. mit klarem Wasser spülen.", "1. Gently wipe residue from the mouth and rinse with water. For skin/eye splashes, flush with plain water for 10–15 min."),
                BiText("2. Bei wachem, normal schluckendem Kind: 1–2 kleine Schlucke stilles Wasser geben (Verdünnung). Bei Spülmittel/Waschmittel (Schaum!): Entschäumer (Simeticon/Sab Simplex) falls vorhanden.", "2. If alert and swallowing normally: give 1–2 small sips of plain water. For foaming detergents, give simethicone if on hand."),
                BiText("3. Originalverpackung, Pflanzenreste oder Tablettenblister bereitlegen (WAS, WIE VIEL, WANN, KINDESGEWICHT).", "3. Grab the exact container, plant leaf, or pill pack (WHAT, HOW MUCH, WHEN, CHILD'S WEIGHT)."),
                BiText("4. Sofort Giftnotruf anrufen (Berlin: +49 30 19240) — bei Symptomen oder KNOPFZELLEN-BATTERIE sofort 112 & Klinik!", "4. Call Poison Control immediately — for any symptoms OR ANY SWALLOWED BUTTON BATTERY, call 112/911 & rush to ER!")
            ),
            neverDo = BiText(
                "NIEMALS Erbrechen auslösen (Verätzungs- & Erstickungsgefahr!). NIEMALS Milch oder Salzwasser geben (Milch beschleunigt Aufnahme fettlöslicher Gifte!). Bei Knopfzellen-Verdacht keine Zeit verlieren (verätzt Speiseröhre in < 2 Std.!).",
                "NEVER induce vomiting! NEVER give milk or salt water (milk speeds fat-soluble toxin absorption!). Never 'wait and see' with button batteries (burn esophagus in under 2 hours!)."
            ),
            callEmergencyWhen = BiText(
                "SOFORT 112 bei Bewusstseinstrübung, Atemnot, Krämpfen, Verätzungen, verschluckter Knopfzelle oder mehreren Magneten!",
                "Call 112/911 immediately for drowsiness, breathing trouble, burns, swallowed button battery, or multiple magnets!"
            )
        ),
        FirstAidGuideItem(
            id = "fa_burns",
            urgency = FirstAidUrgency.URGENT,
            illustrationRes = R.drawable.first_aid_08_burns,
            ageHint = BiText("Alle Alter · Handwarm kühlen", "All Ages · Cool Lukewarm"),
            title = BiText("Verbrennungen & Verbrühungen", "Burns & Scalds"),
            shortSummary = BiText(
                "Nasse heiße Kleidung rasch abnehmen (nicht wenn festgeklebt), 10–15 Min. handwarm (~20 °C) kühlen!",
                "Quickly remove hot wet clothes (unless stuck), cool 10–15 min under lukewarm (~20 °C) running water!"
            ),
            steps = listOf(
                BiText("1. Heiß getränkte Kleidung sofort ausziehen (speichert Hitze!). Festgeklebte Stoffe unbedingt auf der Haut lassen!", "1. Immediately remove clothing soaked with hot liquid (traps heat!). Leave fabric alone if stuck to skin!"),
                BiText("2. Kleine Verbrennungen (z. B. Finger, Arm) sofort 10–15 Min. unter sanft fließendem, HANDWARMEM Wasser (~20 °C) kühlen.", "2. Cool small burns (hand, forearm) for 10–15 min under gentle, cool-lukewarm (~20 °C) running tap water."),
                BiText("3. Wunde anschließend locker und keimfrei abdecken (sterile Kompresse oder sauberes Metalline-Tuch / Frischhaltefolie locker aufgelegt).", "3. Loosely cover with a clean sterile non-stick dressing or clean plastic wrap laid gently on top."),
                BiText("4. Restlichen Körper des Babys warm halten — Babys kühlen extrem schnell aus!", "4. Keep the rest of the baby warmly covered — infants lose body heat rapidly!")
            ),
            neverDo = BiText(
                "KEIN Eiswasser oder Kühlakkus (verstärkt Gewebeschaden & Unterkühlung!). KEINE Hausmittel (kein Mehl, Öl, Butter, Zahnpasta oder Salben!). Brandblasen NICHT aufstechen! Großflächige Verbrennungen am Rumpf NICHT lange kühlen (Unterkühlungsgefahr -> 112!).",
                "NEVER use ice or ice packs! NEVER apply butter, oil, flour, toothpaste, or ointments! Never pop blisters! Do not over-cool large torso burns in infants (hypothermia risk -> 112!)."
            ),
            callEmergencyWhen = BiText(
                "SOFORT 112 bei Verbrennungen im Gesicht, an Händen/Füßen/Genitalien, über Gelenken, bei jeder Verbrühung größer als die Handfläche des Kindes oder bei Babys unter 1 Jahr!",
                "Call 112/911 for burns on face, hands, feet, genitals, joints, larger than the child's palm, or any significant burn in infants < 1 year!"
            )
        ),
        FirstAidGuideItem(
            id = "fa_head_injury",
            urgency = FirstAidUrgency.WATCHFUL,
            illustrationRes = R.drawable.first_aid_09_head_injury,
            ageHint = BiText("Sturz · 24–48 Std. beobachten", "Fall · Monitor 24–48 hrs"),
            title = BiText("Sturz auf den Kopf / Gehirnerschütterung", "Head Bump / Fall & Concussion Check"),
            shortSummary = BiText(
                "Beule sanft kühlen, Bewusstsein & Pupillen prüfen — bei Warnzeichen sofort 112 oder Klinik!",
                "Gently cool bump, check alertness & pupils — any red flag means immediate ER / 112!"
            ),
            steps = listOf(
                BiText("1. Kind beruhigen & direkt beobachten: Hat es sofort geweint (meist gutes Zeichen) oder war es kurz weggetreten?", "1. Comfort child and observe immediately: Did they cry right away (usually reassuring) or pass out even briefly?"),
                BiText("2. Beule vorsichtig mit einem in Stoff eingewickelten kühlen Waschlappen/Coolpack kühlen.", "2. Apply a soft cloth-wrapped cool compress gently to any swelling/bump."),
                BiText("3. Prüfe Warnzeichen: Erbrechen, starke Schläfrigkeit / nicht weckbar, ungleiche Pupillen, Wesensveränderung, schrilles untröstliches Schreien, Blut/klare Flüssigkeit aus Ohr oder Nase, weiche Vorwölbung der Fontanelle.", "3. Check red flags: Vomiting, unusual drowsiness / hard to wake, unequal pupils, behavior change, inconsolable high-pitched crying, fluid/blood from ear/nose, bulging soft spot."),
                BiText("4. 24–48 Stunden engmaschig beobachten (in der ersten Nacht alle 2–3 Stunden kurz prüfen, ob sich das Kind normal bewegt/reagiert).", "4. Monitor closely for 24–48 hours (check briefly every 2–3 hrs on the first night for normal breathing & responsiveness).")
            ),
            neverDo = BiText(
                "Bei Verdacht auf Nacken-/Wirbelsäulenverletzung nach schwerem Sturz Kind nicht unnötig bewegen — Kopf stabilisieren und 112 rufen!",
                "After a high fall with suspected neck injury, avoid moving the child — keep head steady and call 112/911!"
            ),
            callEmergencyWhen = BiText(
                "SOFORT 112 oder Notaufnahme bei Sturz vom Wickeltisch / > 90 cm (bei Babys < 1 J. immer ärztlich abklären!), Bewusstlosigkeit, Erbrechen, Schläfrigkeit, ungleichen Pupillen oder klaffender Wunde!",
                "Immediate 112/ER for falls from a changing table / > 90 cm (always get infants < 1 yr checked!), any blackout, vomiting, drowsiness, or unequal pupils!"
            )
        ),
        FirstAidGuideItem(
            id = "fa_bleeding",
            urgency = FirstAidUrgency.URGENT,
            illustrationRes = R.drawable.first_aid_10_bleeding,
            ageHint = BiText("Alle Alter · Druckverband", "All Ages · Direct Pressure"),
            title = BiText("Starke Blutung & Schnittwunden", "Severe Bleeding & Deep Cuts"),
            shortSummary = BiText(
                "Verletzte Stelle hochlagern, sterile Kompresse fest aufdrücken, Druckverband anlegen.",
                "Elevate limb, apply steady direct pressure with sterile gauze, wrap snug pressure bandage."
            ),
            steps = listOf(
                BiText("1. Kind hinsetzen oder hinlegen und beruhigen (Panik treibt den Blutdruck hoch). Betroffenen Arm/Bein wenn möglich über Herzhöhe lagern.", "1. Sit or lay the child down calmly. Elevate the injured arm or leg above heart level if possible."),
                BiText("2. Sterile Kompresse (oder sehr sauberes Stofftuch) direkt auf die Wunde legen und kontinuierlich fest drücken (mind. 5–10 Min.).", "2. Place a sterile gauze pad (or clean cloth) directly over the wound and press firmly and steadily (5–10 min)."),
                BiText("3. Wenn es durchblutet: Erste Auflage NICHT abreißen! Einfach eine zweite Kompresse darüberlegen und weiterdrücken.", "3. If blood soaks through: Do NOT pull off the first pad! Stack another pad on top and maintain pressure."),
                BiText("4. Mit Mullbinde (plus ungeöffnetem Verbandpäckchen als Druckpolster) straff, aber nicht blutabschnürend umwickeln. Kind warm zudecken.", "4. Wrap firmly with a bandage (not cutting off circulation to fingers/toes). Keep the child warm to prevent shock.")
            ),
            neverDo = BiText(
                "Steckt ein Fremdkörper (z. B. Glassplitter) tief in der Wunde: NICHT herausziehen — vorsichtig drumherum polstern und 112 rufen!",
                "If an object (like glass) is deeply embedded: DO NOT pull it out — pad gently around it and call 112/911!"
            ),
            callEmergencyWhen = BiText(
                "SOFORT 112 bei pulsierender/spritzender Blutung, nicht stoppender Blutung nach 10 Min. Druck, Blässe/Kaltschweißigkeit oder tiefen Gesichts-/Halswunden.",
                "Call 112/911 immediately for spurting blood, bleeding not stopping after 10 min pressure, pale/clammy skin, or deep face/neck cuts."
            )
        ),
        FirstAidGuideItem(
            id = "fa_allergy_sting",
            urgency = FirstAidUrgency.CRITICAL,
            illustrationRes = R.drawable.first_aid_11_allergy_sting,
            ageHint = BiText("Schock / Stich im Mund", "Anaphylaxis / Mouth Sting"),
            title = BiText("Allergischer Schock & Insektenstich im Mund", "Allergic Reaction / Insect Sting in Mouth"),
            shortSummary = BiText(
                "Sofort 112! Aufrecht lagern, Hals außen kühlen, bei Kleinkindern Eis lutschen lassen, Notfall-Pen!",
                "Call 112 immediately! Keep upright, cool outside of neck, let toddlers suck ice, use EpiPen if prescribed!"
            ),
            steps = listOf(
                BiText("1. Bei Schwellung von Lippen/Zunge/Augen, Atemnot, pfeifender Atmung, starkem Hautausschlag oder Stich in Mund/Rachen: SOFORT 112 rufen!", "1. Lip/tongue swelling, wheezing, breathing trouble, widespread hives, or sting inside mouth/throat: CALL 112/911 IMMEDIATELY!"),
                BiText("2. Kind aufrecht hinsetzen (bei Kreislaufschwäche/Blässe ohne Atemnot: flach legen & Beine leicht hochlagern).", "2. Sit child upright for breathing comfort (if faint/pale without breathing trouble: lay flat & elevate legs)."),
                BiText("3. Bei Stich im Mund/Hals: Sofort von außen mit feuchtkaltem Tuch/eingewickeltem Coolpack am Hals kühlen. Größere Kleinkinder (wach!) an Wassereis oder Eiswürfel lutschen lassen.", "3. For mouth/throat sting: Apply a cloth-wrapped cold pack to the outside of the neck. Awake toddlers can suck a cool popsicle/ice chip."),
                BiText("4. Falls ein ärztlicher Adrenalin-Autoinjektor (Notfall-Pen) vorhanden ist: sofort seitlich in den äußeren Oberschenkel auslösen (geht auch durch dünne Hose)!", "4. If a prescribed epinephrine auto-injector is available: inject promptly into the outer mid-thigh!")
            ),
            neverDo = BiText(
                "Bei Stich im Mund NIEMALS abwarten, ob es anschwillt! Babys unter 2 J. keinen losen Eiswürfel in den Mund geben (Verschluckungsgefahr -> nur von außen kühlen!).",
                "NEVER 'wait and see' with a sting inside the mouth! Never give loose ice cubes to infants/young toddlers (choking risk — cool outside of neck!)."
            ),
            callEmergencyWhen = BiText(
                "IMMER SOFORT 112 bei Insektenstich in Mund/Rachen oder allergischer Reaktion mit Atemnot, Schwellung, Erbrechen oder Kreislaufabfall!",
                "ALWAYS call 112/911 immediately for any mouth/throat sting or anaphylaxis signs!"
            )
        ),
        FirstAidGuideItem(
            id = "fa_heat_water",
            urgency = FirstAidUrgency.URGENT,
            illustrationRes = R.drawable.first_aid_12_heat_water,
            ageHint = BiText("Sommer & Wasser-Notfall", "Summer & Water Safety"),
            title = BiText("Hitzschlag, Sonnenstich & Wasser-Notfall", "Heatstroke, Sunstroke & Water Rescue"),
            shortSummary = BiText(
                "Hitzschlag: Schatten, Kleidung lockern, feucht kühlen! Wasser-Notfall: immer Kliniküberwachung!",
                "Heatstroke: Shade, loosen clothes, cool damp cloths! Near-drowning: ALWAYS hospital observation!"
            ),
            steps = listOf(
                BiText("1. HITZSCHLAG / SONNENSTICH (heißer roter Kopf, Schlappheit, Erbrechen, hohes Fieber): Kind sofort in den kühlen Schatten/Innenraum bringen!", "1. HEATSTROKE / SUNSTROKE (hot flushed head, lethargy, vomiting, high temp): Move child immediately into cool shade or air-conditioned room!"),
                BiText("2. Kleidung bis auf Windel/dünnen Body lockern. Kopf leicht erhöht lagern und Stirn, Nacken, Arme & Beine mit feuchten, KÜHLEN (nicht eiskalten!) Tüchern sanft abtupfen.", "2. Strip down to diaper/light layer. Elevate head slightly and gently dab forehead, neck, arms & legs with cool damp cloths (not ice water!)."),
                BiText("3. Ist das Kind völlig wach: kleine Schlucke kühles Wasser / Elektrolytlösung oder Muttermilch anbieten.", "3. If completely alert: offer small sips of cool water, oral electrolytes, or breastmilk."),
                BiText("4. WASSER-NOTFALL (Beinahe-Ertrinken): Kind sofort aus dem Wasser holen, Atmung prüfen — bei fehlender Atmung sofort 5 Initialbeatmungen & CPR! Auch wenn das Kind wieder hustet & fit wirkt: IMMER per 112 ins Krankenhaus (Lungenödem / 'sekundäres Ertrinken' kann noch Stunden später auftreten!).", "4. WATER RESCUE (Near-Drowning): Lift out immediately, check breathing — if absent, start 5 rescue breaths & CPR! Even if child coughs and seems fine: ALWAYS go to ER via 112 (delayed lung fluid can develop hours later!).")
            ),
            neverDo = BiText(
                "Kind NIEMALS auch nur 2 Minuten im geparkten Auto lassen! Und bei Babys/Kleinkindern am Wasser (Planschbecken, Badewanne, Teich) gilt immer Armlängen-Abstand — Ertrinken passiert völlig lautlos!",
                "NEVER leave a child in a parked car even for 2 minutes! Around any water (tub, kiddie pool, pond), stay within arm's reach — drowning happens silently!"
            ),
            callEmergencyWhen = BiText(
                "SOFORT 112 bei Bewusstseinstrübung, Temperatur > 40 °C, Krämpfen, Erbrechen nach Hitze ODER nach jedem Untertauchen mit Wasser-Verschlucken!",
                "Call 112/911 immediately for confusion, temp > 40 °C, vomiting from heat, OR any submersion where water was inhaled!"
            )
        )
    )
}

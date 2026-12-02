/*
 * AllinOneBaby — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest.data.knowledge

import io.github.officialmelock.lumanest.core.BiText

enum class TipCategory(val label: BiText) {
    BATH_CARE(BiText("Baden & Haut", "Bath & Skin")),
    SLEEP(BiText("Schlaf", "Sleep")),
    FEEDING(BiText("Ernährung", "Feeding")),
    HEALTH(BiText("Gesundheit", "Health")),
    SOOTHING(BiText("Beruhigen", "Soothing")),
    DEVELOPMENT(BiText("Entwicklung", "Milestones"))
}

data class BabyTip(
    val id: String,
    val category: TipCategory,
    val title: BiText,
    val shortHighlight: BiText,
    val body: BiText,
    val keyTakeaway: BiText,
    val minMonths: Int = 0,
    val maxMonths: Int = 60
)

object TipsCatalog {
    val tips: List<BabyTip> = listOf(
        BabyTip(
            id = "bath_rinse_shampoo",
            category = TipCategory.BATH_CARE,
            title = BiText(
                "Shampoo & Waschlotion immer restlos abspülen",
                "Always Rinse Shampoo & Wash Thoroughly"
            ),
            shortHighlight = BiText(
                "Rückstände trocknen empfindliche Babyhaut stark aus.",
                "Leftover residue quickly dries out delicate baby skin."
            ),
            body = BiText(
                "Achte beim Baden besonders darauf, dass wirklich alle Reste von Baby-Shampoo, Schaumbad oder Waschlotion mit klarem, warmem Wasser gründlich abgewaschen werden — vor allem hinter den Ohren, in den Halsfalten, Achseln und im Windelbereich. Schon kleinste Rückstände greifen den noch sehr dünnen Säureschutzmantel an, trocknen die Haut stark aus und können Juckreiz oder Rötungen auslösen. Oft reicht klares Wasser (oder ein paar Tropfen Muttermilch/Mandelöl) völlig aus.",
                "When bathing your baby, make sure every trace of baby shampoo, bubble bath, or cleanser is rinsed away completely with clean warm water—especially behind the ears, neck creases, armpits, and diaper folds. Even tiny traces disrupt a baby's delicate skin barrier, severely drying out the skin and causing redness. Most of the time, plain warm water is all a baby needs."
            ),
            keyTakeaway = BiText(
                "Am Ende des Bades noch einmal mit frischem, klarem Wasser sanft über Kopf & Hautfalten spülen.",
                "Finish every bath with a gentle clear-water rinse over hair and skin folds."
            )
        ),
        BabyTip(
            id = "bath_temp_duration",
            category = TipCategory.BATH_CARE,
            title = BiText(
                "Optimale Badetemperatur & Badedauer",
                "Ideal Bath Temperature & Duration"
            ),
            shortHighlight = BiText(
                "36–37 °C warm, 5–10 Minuten, 1–2× pro Woche.",
                "36–37 °C warm, 5–10 minutes, 1–2× per week."
            ),
            body = BiText(
                "Körpertemperatur (36–37 °C) ist für Babys perfekt — prüfe das Wasser immer mit einem Badethermometer oder der Innenseite deines Handgelenks/Ellenbogens. Zu warmes Wasser oder langes Baden entzieht der Haut Lipide. 5–10 Minuten reichen völlig aus. Danach nicht rubbeln, sondern sanft in einem vorgewärmten Kapuzenhandtuch trocken tupfen und besonders Hals-, Speck- und Leistenfalten gut trocknen.",
                "Body temperature (36–37 °C / 97–99 °F) is ideal—always double-check with a thermometer or your inner wrist. Water that is too hot or long soaks strip natural skin oils. Keep baths to 5–10 minutes, then pat (never rub) dry with a warm hooded towel, drying every skin crease."
            ),
            keyTakeaway = BiText(
                "Nach dem Baden nur sanft abtupfen — niemals reiben — und das Badezimmer auf ~22–24 °C heizen.",
                "Pat skin dry gently instead of rubbing, and keep the room cozy at 22–24 °C."
            )
        ),
        BabyTip(
            id = "bath_diaper_air",
            category = TipCategory.BATH_CARE,
            title = BiText(
                "Wunder Po: Luft ist das beste Heilmittel",
                "Diaper Rash: Fresh Air Works Wonders"
            ),
            shortHighlight = BiText(
                "Täglich 10–15 Minuten ohne Windel strampeln lassen.",
                "Let baby kick diaper-free for 10–15 minutes daily."
            ),
            body = BiText(
                "Feuchtigkeit und Reibung in der Windel reizen die Haut schnell. Lass dein Baby auf einer waschbaren Unterlage regelmäßig nackt strampeln. Bei Rötungen lieber mit warmem Wasser und weichen Baumwoll-Waschlappen reinigen statt parfümierten Feuchttüchern, gut trocknen lassen und erst dann dünn Zink- oder Heilwolle/Wundschutz auftragen.",
                "Moisture and friction irritate sensitive diaper-area skin. Give your baby regular diaper-free time on a washable mat. If redness appears, cleanse with warm water and soft cotton cloths instead of scented wipes, air-dry completely, then apply a thin barrier ointment."
            ),
            keyTakeaway = BiText(
                "Erst vollständig trocknen lassen, dann dünn cremen — sonst wird Feuchtigkeit eingeschlossen.",
                "Ensure skin is completely dry before applying barrier cream so moisture isn't trapped."
            )
        ),
        BabyTip(
            id = "bath_nails",
            category = TipCategory.BATH_CARE,
            title = BiText(
                "Fingernägel stressfrei im Schlaf kürzen",
                "Trim Tiny Nails Stress-Free During Sleep"
            ),
            shortHighlight = BiText(
                "Im Tiefschlaf zappeln kleine Händchen nicht.",
                "Little hands stay still during deep sleep."
            ),
            body = BiText(
                "In den ersten 4–6 Wochen sind Babynägel noch hauchdünn und oft mit der Haut verwachsen — hier reicht behutsames Feilen mit einer feinen Glas- oder Papierfeile. Später gelingt das Schneiden mit einer abgerundeten Babynagelschere am entspanntesten, wenn das Baby nach etwa 20 Minuten Schlaf in der Tiefschlafphase ist.",
                "During the first 4–6 weeks, newborn nails are paper-thin—use a gentle fine file instead of clippers. Later, use rounded baby nail scissors about 20 minutes after baby falls asleep when hands are relaxed."
            ),
            keyTakeaway = BiText(
                "Fußnägel gerade schneiden, damit nichts einwächst; Fingernägel sanft abrunden.",
                "Cut toenails straight across to prevent ingrown nails; softly round fingernails."
            )
        ),
        BabyTip(
            id = "sleep_safe_basics",
            category = TipCategory.SLEEP,
            title = BiText(
                "Sicherer Babyschlaf: Die goldenen Regeln",
                "Safe Baby Sleep: The Golden Rules"
            ),
            shortHighlight = BiText(
                "Rückenlage, Schlafsack statt Decke, 16–18 °C.",
                "Back to sleep, sleep sack instead of blankets, 16–18 °C."
            ),
            body = BiText(
                "Lege dein Baby zum Schlafen immer auf den Rücken auf eine feste, atmungsaktive Matratze im passenden Schlafsack (keine losen Decken, Kissen, Nestchen oder Kuscheltiere im ersten Jahr). Die ideale Schlaftemperatur liegt bei 16–18 °C. Im ersten Lebensjahr schläft das Baby am sichersten im eigenen Bettchen/Beistellbett im Elternschlafzimmer in rauchfreier Umgebung.",
                "Always place your baby on their back on a firm, flat mattress in a properly fitted sleep sack—no loose blankets, pillows, crib bumpers, or plush toys in the first year. Keep the bedroom cool (16–18 °C / 61–65 °F) and smoke-free, sharing your room (not sleep surface) during year one."
            ),
            keyTakeaway = BiText(
                "Freies Bettchen + passender TOG-Schlafsack + Rückenlage bieten den höchsten Schutz.",
                "Clear crib + right TOG sleep sack + back sleeping give the safest sleep environment."
            ),
            maxMonths = 18
        ),
        BabyTip(
            id = "sleep_neck_test",
            category = TipCategory.SLEEP,
            title = BiText(
                "Der Nackentest: Ist meinem Baby warm oder kalt?",
                "The Neck Test: Checking Baby's Temperature"
            ),
            shortHighlight = BiText(
                "Kalte Händchen sind normal — immer im Nacken fühlen!",
                "Cool hands are normal—always check the back of the neck!"
            ),
            body = BiText(
                "Babys haben noch eine unreife Durchblutung in Händen und Füßen; kühle Finger bedeuten fast nie, dass das Baby friert. Schiebe stattdessen zwei Finger sanft in den Nacken (zwischen den Schulterblättern): Ist die Haut dort angenehm warm und trocken, stimmt die Kleidung. Ist der Nacken feucht oder schwitzig, ist es zu warm — dann sofort eine Schicht ausziehen.",
                "Babies naturally have cooler hands and feet due to developing circulation. Instead, place two fingers on the back of their neck or upper chest: warm and dry means just right; damp or sweaty means too warm—remove one layer immediately."
            ),
            keyTakeaway = BiText(
                "Überwärmung ist riskanter als leichte Kühle: Nacken warm & trocken = perfekt angezogen.",
                "Overheating is riskier than slight coolness: warm & dry neck = dressed just right."
            )
        ),
        BabyTip(
            id = "sleep_red_light",
            category = TipCategory.SLEEP,
            title = BiText(
                "Nachts Rot- oder Bernsteinlicht statt weißem Licht",
                "Use Red or Amber Light at Night"
            ),
            shortHighlight = BiText(
                "Schont das Schlafhormon Melatonin bei dir & deinem Baby.",
                "Protects sleep hormone melatonin for both you and baby."
            ),
            body = BiText(
                "Bläuliches oder helles weißes Deckenlicht beim nächtlichen Stillen oder Wickeln signalisiert dem Gehirn sofort 'Tag' und macht Babys hellwach. Warmes Rot- oder tiefes Bernsteinlicht (wie in unserer eingebauten Still-Lampe!) gibt genug Sicht für Windel & Fläschchen, ohne die innere Uhr zu stören.",
                "Bright white or blue-tinted lights during 3 AM feeds signal daytime to the brain and wake everyone up. Dim red or deep amber glow (built right into AllinOneBaby's Nightlight tool!) gives plenty of visibility without suppressing melatonin."
            ),
            keyTakeaway = BiText(
                "Nutze unsere integrierte Still-Lampe auf niedrigster Bernstein-/Rot-Stufe fürs nächtliche Wickeln.",
                "Use our built-in Nursing Lamp on low red/amber mode for midnight feeds & changes."
            )
        ),
        BabyTip(
            id = "sleep_white_noise_safety",
            category = TipCategory.SLEEP,
            title = BiText(
                "Rauschen & Spieluhr: Richtige Lautstärke & Abstand",
                "White Noise Safety: Volume & Distance"
            ),
            shortHighlight = BiText(
                "Mindestens 1,5–2 m Abstand & sanfte Zimmerlautstärke (~50 dB).",
                "Keep 1.5–2 m away at gentle shower-like volume (~50 dB)."
            ),
            body = BiText(
                "Im Mutterleib war es dauerhaft etwa so laut wie ein gedämpfter Staubsauger — deshalb beruhigen Rauschen, Regen und Herzschlag so zuverlässig. Achte aber darauf, das Handy niemals direkt ans Köpfchen zu legen: Platziere es ca. 2 Meter entfernt, regle die Lautstärke auf sanfte Zimmerlautstärke (wie eine leise Dusche) und nutze unseren sanften Fade-Out-Sleep-Timer.",
                "The womb is surprisingly loud, which is why white/pink noise and heartbeats soothe babies so effectively. Always place the device about 2 meters away from the crib at soft conversational/shower volume (~50 dB max) and use our gentle fade-out sleep timer."
            ),
            keyTakeaway = BiText(
                "Nie direkt ins Bettchen legen — 2 Meter Abstand + Fade-Out-Timer schonen empfindliche Ohren.",
                "Never place inside the crib—2 m distance plus fade-out timer keeps tiny ears safe."
            )
        ),
        BabyTip(
            id = "health_fever_rules",
            category = TipCategory.HEALTH,
            title = BiText(
                "Fieber beim Baby: Wann sofort zum Arzt?",
                "Baby Fever: When to Call a Doctor Immediately"
            ),
            shortHighlight = BiText(
                "Unter 3 Monaten gilt: Ab 38,0 °C immer sofort ärztlich abklären!",
                "Under 3 months old: 38.0 °C (100.4 °F) or higher needs prompt medical check!"
            ),
            body = BiText(
                "Bei Babys unter 3 Monaten sollte jede Temperatur ab 38,0 °C (rektal gemessen — genaueste Methode!) umgehend kinderärztlich untersucht werden. Bei älteren Babys zählt neben der Temperatur vor allem das Befinden: Trinkt es ausreichend? Hat es nasse Windeln? Reagiert es auf Ansprache? Notiere in AllinOneBaby jede Temperatur und jedes Medikament mit exakter Uhrzeit und Dosis — das hilft der Ärztin enorm!",
                "For infants under 3 months, any rectal temperature of 38.0 °C (100.4 °F) or above warrants immediate medical evaluation. For older babies, observe overall behavior alongside temperature: hydration, wet diapers, alertness, and breathing. Log every temperature and medication timestamp in AllinOneBaby to share accurately with your pediatrician."
            ),
            keyTakeaway = BiText(
                "Wadenwickel nur anwenden, wenn Füße & Unterschenkel wirklich warm sind — niemals bei kalten Beinen!",
                "Cool compresses only if legs/feet feel warm—never use cold wraps on chilly limbs!"
            )
        ),
        BabyTip(
            id = "health_med_tracking",
            category = TipCategory.HEALTH,
            title = BiText(
                "Medikamente exakt mit Uhrzeit & Wirkstoff festhalten",
                "Track Medication Exact Time & Active Ingredient"
            ),
            shortHighlight = BiText(
                "Schützt nachts bei Schlafmangel vor versehentlicher Doppelgabe.",
                "Prevents accidental double dosing during exhausting nights."
            ),
            body = BiText(
                "Wenn Eltern sich nachts bei einem kranken Kind abwechseln, verliert man leicht den Überblick, wann genau Paracetamol oder Ibuprofen zuletzt gegeben wurde. Trage jede Gabe direkt mit Uhrzeit, Wirkstoff und Milliliter/Milligramm in AllinOneBaby ein und achte auf die gewichtsbezogene Dosierung deines Kinderarztes.",
                "When exhausted parents take shifts caring for a sick child, it is easy to forget exactly when fever medicine was last given. Log each dose immediately with timestamp, active ingredient, and exact amount, always following your pediatrician's weight-based instructions."
            ),
            keyTakeaway = BiText(
                "Nutze vor dem Arztbesuch unseren 1-Klick PDF-Arztbericht mit kompletter Fieber- & Medi-Timeline.",
                "Use our 1-tap Pediatrician PDF Report before visits to show the complete fever & med timeline."
            )
        ),
        BabyTip(
            id = "health_vit_d",
            category = TipCategory.HEALTH,
            title = BiText(
                "Vitamin D & Sonnenschutz im ersten Lebensjahr",
                "Vitamin D & Sun Safety in Year One"
            ),
            shortHighlight = BiText(
                "Keine direkte Sonne im 1. Jahr — stattdessen Schatten & UV-Kleidung.",
                "Avoid direct sunlight in year 1—prioritize shade & UV clothing."
            ),
            body = BiText(
                "Babyhaut besitzt noch fast keinen Eigenschutz gegen UV-Strahlen. Im ersten Lebensjahr gehören Babys in den Schatten, geschützt durch luftige langärmelige Baumwoll-/UV-Kleidung und ein Sonnenhütchen mit Nackenschutz. Deshalb wird in Deutschland unabhängig vom Wetter meist ab der 2. Lebenswoche täglich Vitamin D (oft mit Fluorid) empfohlen — sprich die Dosierung bei der U2/U3 ab.",
                "Infant skin has minimal natural UV defense. Keep babies under 12 months out of direct sun using shade, breathable long sleeves, and wide-brim sun hats. Discuss daily Vitamin D supplementation with your pediatrician."
            ),
            keyTakeaway = BiText(
                "Niemals ein Mulltuch komplett über den Kinderwagen hängen — darunter entsteht gefährlicher Hitzestau!",
                "Never drape a muslin blanket fully over a stroller—it traps dangerous heat inside!"
            )
        ),
        BabyTip(
            id = "health_teething",
            category = TipCategory.HEALTH,
            title = BiText(
                "Zahnen sanft lindern — was wirklich hilft",
                "Soothing Teething Pain Safely"
            ),
            shortHighlight = BiText(
                "Gekühlter Beißring (Kühlschrank, nicht Gefrierfach!) & viel Nähe.",
                "Chilled teether (fridge, never freezer!) & extra cuddles."
            ),
            body = BiText(
                "Wenn das Zahnfleisch spannt, hilft sanfter Gegendruck: ein im Kühlschrank (nicht im Eisfach, sonst drohen Kälteschäden!) gekühlter Beißring, ein kalter feuchter Waschlappen zum Kauen oder behutsame Zahnfleischmassage mit sauberem Finger. Häufiges Sabbern kann das Kinn reizen — regelmäßig trocken tupfen und leicht schützen.",
                "Gentle counter-pressure brings real relief: offer a teething ring chilled in the refrigerator (never frozen solid, which can bruise gums), a cool damp washcloth to chew, or a clean finger massage. Pat drool off the chin frequently to prevent irritation."
            ),
            keyTakeaway = BiText(
                "Ab dem allerersten Zähnchen startet das sanfte tägliche Putzen mit weicher Baby-Zahnbürste.",
                "Start gentle twice-daily brushing as soon as the very first tiny tooth appears."
            ),
            minMonths = 3,
            maxMonths = 30
        ),
        BabyTip(
            id = "soothing_airplane",
            category = TipCategory.SOOTHING,
            title = BiText(
                "Fliegergriff & Bauchmassage bei Bauchweh",
                "Colic Hold & Clockwise Tummy Massage"
            ),
            shortHighlight = BiText(
                "Sanfter Druck auf den Bauch löst festsitzende Luft.",
                "Gentle warm pressure on the belly helps release trapped gas."
            ),
            body = BiText(
                "Bei Blähungen wirkt der Fliegergriff oft sofort: Dein Baby liegt bäuchlings auf deinem Unterarm, der Kopf ruht sicher in deiner Armbeuge oder Hand, während deine andere Hand sanft den Rücken streichelt. Zusätzlich helfen 'Fahrradfahren' mit den Beinchen im Liegen und eine warme Bauchmassage immer im Uhrzeigersinn (in Richtung des Dickdarms).",
                "For gassy tummies, the football/colic hold often calms quickly: rest baby tummy-down along your forearm with head supported securely near your elbow while gently patting their back. Bicycle-leg kicks and warm clockwise belly strokes also help move trapped gas."
            ),
            keyTakeaway = BiText(
                "Bauchmassage immer im Uhrzeigersinn rund um den Bauchnabel streichen.",
                "Always massage gently in a clockwise circle around the belly button."
            ),
            maxMonths = 9
        ),
        BabyTip(
            id = "soothing_5s",
            category = TipCategory.SOOTHING,
            title = BiText(
                "Die 5-S-Methode bei unruhigen Abenden",
                "The 5 S's for Fussy Witching Hours"
            ),
            shortHighlight = BiText(
                "Geborgenheit, sanftes Wiegen, 'Schhh'-Laut & Saugen.",
                "Snug comfort, gentle swaying, rhythmic shushing & sucking."
            ),
            body = BiText(
                "Am späten Nachmittag verarbeiten Babys die Eindrücke des Tages ('Schreistunde'). Ruhige Reizabschirmung wirkt Wunder: gedimmtes Licht, enges Tragen im Tragetuch oder auf dem Arm (Seitenlage im Arm), sanftes rhythmisches Wiegen und unser gleichmäßiges 'Schhh'-Geräusch oder Herzschlag-Loop aus den Baby-Tools.",
                "Late afternoon fussiness ('witching hour') happens as babies process the day's stimulation. Reduce bright visuals, hold baby close (or in an ergonomic carrier), sway rhythmically, and pair with our rhythmic 'Shhh' or Womb Heartbeat sound loop."
            ),
            keyTakeaway = BiText(
                "Reize reduzieren (leise, abgedunkelt, Körperkontakt) hilft schneller als immer neues Spielzeug.",
                "Lowering stimulation (dim, quiet, skin-to-skin) calms faster than switching toys."
            ),
            maxMonths = 8
        ),
        BabyTip(
            id = "feeding_burp_paced",
            category = TipCategory.FEEDING,
            title = BiText(
                "Entspanntes Fläschchen geben (Paced Bottle Feeding)",
                "Paced Bottle Feeding for Happier Tummies"
            ),
            shortHighlight = BiText(
                "Flasche fast waagerecht halten — Baby bestimmt das Tempo.",
                "Hold bottle nearly horizontal so baby sets the pace."
            ),
            body = BiText(
                "Halte dein Baby leicht aufrecht und die Flasche eher waagerecht, sodass der Sauger gerade mit Milch gefüllt ist. So schluckt dein Baby weniger Luft, verschluckt sich seltener und spürt sein natürliches Sättigungsgefühl rechtzeitig. Zwischendurch kurze Bäuerchen-Pausen einlegen.",
                "Hold baby slightly upright and tilt the bottle just enough to keep the nipple filled with milk. This reduces gulping air, prevents reflux/spit-up, and lets baby notice natural fullness cues."
            ),
            keyTakeaway = BiText(
                "Fläschchen immer frisch zubereiten und Temperatur kurz am Handgelenk prüfen (~37 °C).",
                "Prepare formula fresh and test temperature on your inner wrist (~37 °C / body warm)."
            ),
            maxMonths = 14
        ),
        BabyTip(
            id = "feeding_solids_readiness",
            category = TipCategory.FEEDING,
            title = BiText(
                "Beikost-Start: Die 3 sicheren Reifezeichen",
                "Starting Solids: The 3 Readiness Signs"
            ),
            shortHighlight = BiText(
                "Frühestens ab 5. Monat — und kein Honig oder Salz im 1. Jahr!",
                "Around 5–7 months—and never honey or added salt in year 1!"
            ),
            body = BiText(
                "Dein Baby ist bereit für erste Beikost, wenn alle drei Zeichen zusammenkommen: 1) Es kann den Kopf stabil halten und mit leichter Unterstützung aufrecht sitzen. 2) Der Zungenstoßreflex ist verschwunden (Essen wird nicht sofort wieder herausgeschoben). 3) Es greift gezielt nach Essen und führt es interessiert zum Mund. Wichtig: Kein Honig (Botulismus-Risiko!), keine ganzen Nüsse/Trauben (Verschluckungsgefahr) und kein zugesetztes Salz im 1. Jahr.",
                "Your baby is ready when all 3 signs appear together: 1) Steady head control and sitting with minimal support. 2) Tongue-thrust reflex has faded. 3) Reaches eagerly for food and brings it to mouth. Safety rule: NO honey before 12 months (botulism risk), no added salt, and always quarter grapes/cherry tomatoes."
            ),
            keyTakeaway = BiText(
                "Neue Lebensmittel einzeln testen und Reaktionen direkt im Ernährungstagebuch markieren.",
                "Introduce new allergens one at a time and note reactions right in your Feeding Diary."
            ),
            minMonths = 4,
            maxMonths = 18
        ),
        BabyTip(
            id = "dev_tummy_time",
            category = TipCategory.DEVELOPMENT,
            title = BiText(
                "Bauchlage spielerisch üben (Tummy Time)",
                "Making Tummy Time Fun from Week One"
            ),
            shortHighlight = BiText(
                "Lieber 5× täglich 2 Minuten als einmal zu lang mit Tränen.",
                "5 short 2-minute sessions beat one long fussy session."
            ),
            body = BiText(
                "Wache Bauchlage stärkt Nacken, Schultern und Rücken fürs spätere Drehen und Krabbeln. Starte schon früh auf deiner Brust (Haut-an-Haut), nach jedem Wickeln für 1–2 Minuten oder mit einer kleinen gerollten Mullwindel unter der Brust. Stell unsere Schwarz-Weiß-Kontrastkarten vor dein Baby — das weckt sofort Neugier!",
                "Awake tummy time builds neck, shoulder, and core muscles for rolling and crawling. Start chest-to-chest, do 1–2 minutes right after diaper changes, or place a small rolled towel under baby's chest. Prop up our High-Contrast Cards to keep them engaged!"
            ),
            keyTakeaway = BiText(
                "Bauchlage immer nur im wachen, beobachteten Zustand — zum Schlafen stets auf den Rücken!",
                "Tummy time is strictly for awake supervised play—always back to sleep!"
            ),
            maxMonths = 8
        ),
        BabyTip(
            id = "dev_talk_read",
            category = TipCategory.DEVELOPMENT,
            title = BiText(
                "Sprachentwicklung: Alltag liebevoll begleiten",
                "Language Boost: Narrate Everyday Moments"
            ),
            shortHighlight = BiText(
                "Deine Stimme ist das wertvollste 'Spielzeug' ab Tag 1.",
                "Your calm voice is baby's favorite learning tool from Day 1."
            ),
            body = BiText(
                "Erzähle beim Anziehen, Wickeln oder Spazierengehen ganz entspannt, was du gerade tust ('Jetzt ziehen wir die grüne Socke an'). Antworte auf jedes Gurren und Brabbeln mit einer kurzen Pause — so lernt dein Baby schon früh das Prinzip von Dialogen. Kurze Abendgeschichten ab ~6 Monaten machen Sprache zum kuscheligen Ritual.",
                "Calmly narrate everyday moments while dressing, diapering, or walking. Pause and respond whenever your baby coos or babbles—this teaches back-and-forth conversation early. Short cozy bedtime stories turn language into a nightly cuddle."
            ),
            keyTakeaway = BiText(
                "Tipp: Nimm im Hörbuch-Studio deine eigene Stimme für die Lieblings-Einschlafgeschichte auf!",
                "Tip: Record your own voice reading a bedtime story in our Audiobook Studio!"
            )
        )
    )
}

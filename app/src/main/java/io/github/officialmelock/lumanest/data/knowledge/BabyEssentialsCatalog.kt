/*
 * AllinOneBaby — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest.data.knowledge

import io.github.officialmelock.lumanest.core.BiText

enum class EssentialTier(val label: BiText) {
    MUST_HAVE(BiText("Wirklich wichtig (Must-Have)", "Truly Essential (Must-Have)")),
    PROVEN_OPTIONAL(BiText("Über Jahre bewährt (Optional)", "Years-Proven Favorites (Optional)"))
}

data class BabyEssentialItem(
    val id: String,
    val tier: EssentialTier,
    val ageTag: BiText,
    val title: BiText,
    val whyImportant: BiText,
    val buyingTip: BiText
)

data class NutritionTopic(
    val id: String,
    val badge: BiText,
    val accent: String,
    val title: BiText,
    val verdict: BiText,
    val explanation: BiText
)

enum class ClothingSeason(val label: BiText, val tempHint: BiText, val togHint: BiText, val accent: String) {
    SPRING(BiText("Frühling", "Spring"), BiText("10 – 18 °C · Wechselhaft", "10 – 18 °C · Changeable"), BiText("Schlafsack 1,0 – 2,5 TOG", "Sleep sack 1.0 – 2.5 TOG"), "SAGE"),
    SUMMER(BiText("Sommer", "Summer"), BiText("20 – 32 °C · Warm & Sonne", "20 – 32 °C · Warm & Sunny"), BiText("Schlafsack 0,5 TOG / Body", "Sleep sack 0.5 TOG / Onesie"), "PEACH"),
    AUTUMN(BiText("Herbst", "Autumn"), BiText("6 – 14 °C · Wind & Regen", "6 – 14 °C · Wind & Rain"), BiText("Schlafsack 2,5 TOG", "Sleep sack 2.5 TOG"), "OAT"),
    WINTER(BiText("Winter", "Winter"), BiText("-5 – 6 °C · Kalt & Frost", "-5 – 6 °C · Cold & Frost"), BiText("Schlafsack 2,5 – 3,5 TOG", "Sleep sack 2.5 – 3.5 TOG"), "LAVENDER")
}

data class SeasonClothingLayer(
    val zone: BiText,      // e.g. Kopf, Oberkörper, Beine, Füße, Unterwegs
    val items: BiText,
    val note: BiText
)

/**
 * Curated offline parent buyer's guide:
 * 1) Truly essential baby gear vs. years-proven optional helpers (checkable checklist)
 * 2) Evidence-based baby formula & nutrition science (incl. Palm Oil / 3-MCPD explained accurately!)
 * 3) Head-to-toe seasonal clothing guide (Spring, Summer, Autumn, Winter + car-seat safety)
 */
object BabyEssentialsCatalog {

    val gearItems: List<BabyEssentialItem> = listOf(
        // --- TIER 1: TRULY ESSENTIAL MUST-HAVES ---
        BabyEssentialItem(
            id = "ess_carseat",
            tier = EssentialTier.MUST_HAVE,
            ageTag = BiText("Ab Geburt", "From Birth"),
            title = BiText("Babyschale / Reboarder (i-Size ECE R129)", "Infant Car Seat / Rear-Facing (i-Size R129)"),
            whyImportant = BiText(
                "Das absolut wichtigste Sicherheitsprodukt überhaupt — Pflicht für die Heimfahrt aus dem Krankenhaus.",
                "The single most critical safety purchase — required for the very first ride home."
            ),
            buyingTip = BiText(
                "Auf aktuelle ADAC-/Stiftung-Warentest-Note achten, idealerweise rückwärtsgerichtet bis mind. 15 Monate (besser 4 Jahre). Nie gebraucht von Unbekannten kaufen (unsichtbare Unfall-Haarrisse!).",
                "Check independent crash-test ratings (ADAC/Plus Test). Keep rear-facing as long as possible. Never buy used from strangers due to invisible crash damage."
            )
        ),
        BabyEssentialItem(
            id = "ess_sleep",
            tier = EssentialTier.MUST_HAVE,
            ageTag = BiText("Ab Geburt", "From Birth"),
            title = BiText("Sicherer Schlafplatz + 2× Babyschlafsack", "Safe Crib / Bassinet + 2× Sleep Sacks"),
            whyImportant = BiText(
                "Feste, atmungsaktive Matratze und passender Schlafsack (statt loser Decken/Kissen) sind der wichtigste Schutz für sicheren Babyschlaf.",
                "A firm, breathable mattress and properly sized sleep sack (no loose blankets or pillows) are the cornerstone of safe infant sleep."
            ),
            buyingTip = BiText(
                "Halsausschnitt darf nicht größer sein als der Kopfumfang. Immer einen Ersatz-Schlafsack parat haben, falls nachts eine Windel ausläuft.",
                "Neck opening must be snug so baby can't slip inside. Always keep a spare sleep sack for midnight diaper leaks."
            )
        ),
        BabyEssentialItem(
            id = "ess_stroller_carrier",
            tier = EssentialTier.MUST_HAVE,
            ageTag = BiText("Ab Geburt", "From Birth"),
            title = BiText("Kinderwagen (flache Wanne) & ergonomische Trage", "Stroller (Lie-Flat Bassinet) & Ergonomic Carrier"),
            whyImportant = BiText(
                "Neugeborene müssen flach liegen können (Autoschale nicht länger als 30–60 Min. am Stück). Eine gute Trage beruhigt sofort und lässt beide Hände frei.",
                "Newborns need a flat lie-back surface (limit car-seat time). An ergonomic carrier soothes instantly while keeping hands free."
            ),
            buyingTip = BiText(
                "Bei Tragen auf die Anhock-Spreiz-Haltung (M-Position: Knie höher als Po) und schadstofffreie Baumwolle achten; Kind immer bauchwärts tragen.",
                "Ensure hip-healthy M-position (knees higher than bottom), breathable cotton, and inward-facing carry."
            )
        ),
        BabyEssentialItem(
            id = "ess_changing_health",
            tier = EssentialTier.MUST_HAVE,
            ageTag = BiText("Ab Geburt", "From Birth"),
            title = BiText("Wickelplatz, digitales Thermometer & Nagelpflege", "Changing Mat, Digital Thermometer & Nail Care"),
            whyImportant = BiText(
                "Du wickelst 6–10× täglich — ein rückenschonender, sicherer Platz, weiche Baumwoll-Waschlappen und ein genaues digitales Fieberthermometer (mit flexibler Spitze) sind unverzichtbar.",
                "You'll change 6–10 diapers daily — a safe waist-high spot, soft washcloths, and an accurate flexible-tip digital thermometer are indispensable."
            ),
            buyingTip = BiText(
                "Baby-Nagelschere mit abgerundeter Spitze oder sanfte Glasfeile + physiologische Kochsalzlösung (0,9 %) für verstopfte Babynasen gehören direkt in die Erstausstattung.",
                "Include rounded-tip baby nail scissors or glass file plus sterile 0.9% saline drops for newborn stuffy noses."
            )
        ),
        BabyEssentialItem(
            id = "ess_bath",
            tier = EssentialTier.MUST_HAVE,
            ageTag = BiText("Ab Geburt", "From Birth"),
            title = BiText("Babywanne, Badethermometer & Kapuzenhandtuch", "Baby Tub, Bath Thermometer & Hooded Towel"),
            whyImportant = BiText(
                "Sichere Badetemperatur (exakt 37 °C) und warmes sofortiges Einwickeln verhindern Auskühlung. Klares Wasser reicht in den ersten Monaten völlig aus!",
                "Accurate 37 °C bath water and instant warm wrapping prevent heat loss. Plain warm water is all newborns need!"
            ),
            buyingTip = BiText(
                "Rutschfeste Wanne (oder Wascheimer) + 2 große weiche Bio-Baumwoll-Kapuzenhandtücher reichen völlig — auf parfümierte Badezusätze verzichten.",
                "Non-slip tub + 2 large soft organic cotton hooded towels are plenty — skip perfumed bubble baths."
            )
        ),
        BabyEssentialItem(
            id = "ess_feeding_kit",
            tier = EssentialTier.MUST_HAVE,
            ageTag = BiText("Ab Geburt", "From Birth"),
            title = BiText("Spucktücher (8–10×) & ggf. 2–4 Glas-/PP-Fläschchen", "Burp Cloths (8–10×) & Optional 2–4 Bottles"),
            whyImportant = BiText(
                "Musselin-Spucktücher sind der Alleskönner (Spucken, Wickelunterlage, leichter Schattenspender mit Luftzirkulation). Bei Fläschchen auf BPA-frei achten.",
                "Muslin burp cloths do everything (spit-up, changing liner, gentle cuddle cloth). For bottles, choose BPA-free glass or PP."
            ),
            buyingTip = BiText(
                "Nicht sofort 12 Flaschen derselben Marke kaufen — manche Babys bevorzugen bestimmte Saugerformen. Erst 2–3 testen!",
                "Don't stockpile 12 bottles of one brand before birth — test 2–3 first to see which nipple flow your baby likes."
            )
        ),

        // --- TIER 2: YEARS-PROVEN OPTIONAL HELPERS ---
        BabyEssentialItem(
            id = "opt_nursing_pillow",
            tier = EssentialTier.PROVEN_OPTIONAL,
            ageTag = BiText("Schwangerschaft – 12M", "Pregnancy – 12M"),
            title = BiText("Ergonomisches Stillkissen (feine Perlen / Dinkel)", "Ergonomic Nursing Pillow"),
            whyImportant = BiText(
                "Entlastet Nacken, Schultern und Arme beim Stillen oder Fläschchengeben massiv — seit Generationen eines der meistgenutzten Hilfsmittel.",
                "Saves your neck, shoulders, and arms during hours of feeding — consistently rated a top parent favorite for decades."
            ),
            buyingTip = BiText(
                "Abnehmbarer, bei 60 °C waschbarer Bio-Baumwollbezug und leise, schadstofffreie Füllung (z. B. feine EPS-Mikroperlen oder Dinkelspelz).",
                "Look for a removable 60 °C machine-washable cover and firm, quiet filling that doesn't flatten out."
            )
        ),
        BabyEssentialItem(
            id = "opt_playmat_gym",
            tier = EssentialTier.PROVEN_OPTIONAL,
            ageTag = BiText("Ab 2 – 12 Mon.", "2 – 12 Months"),
            title = BiText("Krabbeldecke & Holz-Spielbogen (Montessori-Stil)", "Play Mat & Wooden Montessori Play Gym"),
            whyImportant = BiText(
                "Fördert Bauchlage, Greifen und Hand-Auge-Koordination, ohne das Baby mit blinkendem Plastik-Lärm zu überreizen.",
                "Encourages tummy time, reaching, and hand-eye coordination without overstimulating flashing plastic noise."
            ),
            buyingTip = BiText(
                "Unbehandeltes oder speichelfest lackiertes Holz (EN-71-Norm) + abnehmbare Kontrast-/Greifanhänger. Weniger Spielzeug gleichzeitig = tieferes Spielen!",
                "Choose untreated or saliva-safe certified wood (EN-71) with 2–3 interchangeable hanging toys — less clutter fosters deeper focus!"
            )
        ),
        BabyEssentialItem(
            id = "opt_grow_highchair",
            tier = EssentialTier.PROVEN_OPTIONAL,
            ageTag = BiText("Ab 6 Mon. – 10 J.", "6 Mo – 10 Yrs"),
            title = BiText("Mitwachsender Holz-Hochstuhl (mit Fußbrett)", "Grow-With-Me Wooden Highchair (with Footrest)"),
            whyImportant = BiText(
                "Eine stabile Fußstütze gibt Halt beim Kauen und Schlucken (reduziert Verschluckungsrisiko!) und wächst über viele Jahre mit.",
                "A solid footrest stabilizes core posture for safer chewing and swallowing and adapts into a real chair for years."
            ),
            buyingTip = BiText(
                "Auf Kipp-Sicherheit, 5-Punkt-/Bügel-Sicherung und leicht abwischbare Flächen ohne tiefe Krümelritzen achten.",
                "Prioritize anti-tip stability, safety harness, and wipe-clean surfaces without deep crumb crevices."
            )
        ),
        BabyEssentialItem(
            id = "opt_baby_monitor",
            tier = EssentialTier.PROVEN_OPTIONAL,
            ageTag = BiText("0 – 3 Jahre", "0 – 3 Years"),
            title = BiText("Strahlungsarmes Babyphone (Eco-DECT / Offline-Funk)", "Low-EMF Offline Baby Monitor"),
            whyImportant = BiText(
                "Schenkt Eltern abends echte Entspannung im Wohnzimmer oder Garten — ganz ohne WLAN-Sicherheitsrisiko.",
                "Gives parents calm peace of mind in another room — without Wi-Fi hacking risks or cloud subscriptions."
            ),
            buyingTip = BiText(
                "Offline-DECT oder FHSS-Funk mit Eco-/VOX-Modus (sendet erst bei Geräuschen) und mindestens 1 Meter Abstand zum Babybett aufstellen.",
                "Pick local DECT/FHSS with Eco/VOX voice-activation mode and place the camera/mic at least 1 meter away from the crib."
            )
        ),
        BabyEssentialItem(
            id = "opt_heatlamp",
            tier = EssentialTier.PROVEN_OPTIONAL,
            ageTag = BiText("0 – 9 Mon. (Winter)", "0 – 9 Mo (Winter)"),
            title = BiText("Wickeltisch-Wärmelampe (mit Abschaltautomatik)", "Changing-Table Heater (Auto Shut-Off)"),
            whyImportant = BiText(
                "Besonders für Herbst-/Winterbabys: Macht das Ausziehen, Wickeln und Babymassage wunderbar behaglich statt tränenreich.",
                "Especially treasured for autumn/winter babies: turns diaper changes and baby massage into cozy tear-free moments."
            ),
            buyingTip = BiText(
                "Unbedingt Modell mit automatischer 10-Min.-Abschaltung, Splitterschutz und korrektem Sicherheitsabstand (mind. 1 m) wählen.",
                "Always choose auto shut-off (10 min), shatter guard, and mount strictly at the manufacturer's safe clearance."
            )
        ),
        BabyEssentialItem(
            id = "opt_cherry_pit_bibs",
            tier = EssentialTier.PROVEN_OPTIONAL,
            ageTag = BiText("0 – 24 Mon.", "0 – 24 Months"),
            title = BiText("Kirschkernkissen, Silikon-Lätzchen & offener Becher", "Warm Seed Pillow, Silicone Bibs & Open Cup"),
            whyImportant = BiText(
                "Kleines Kirschkern-/Traubenkernkissen beruhigt bei Dreimonatskoliken; abwaschbare Silikon-Lätzchen mit Auffangtasche sparen hunderte Waschgänge.",
                "Gentle warm cherry-pit pillow eases newborn gas; wipe-clean silicone pocket bibs save hundreds of laundry loads."
            ),
            buyingTip = BiText(
                "Für Wasser ab Beikoststart lieber direkt kleinen offenen Becher oder Strohhalmbecher wählen — gesünder für Zähne und Zungenmotorik als harte Schnabeltassen.",
                "For drinking water with solids, choose a tiny open cup or straw cup — much better for palate & dental development than hard spouts."
            )
        )
    )

    val nutritionTopics: List<NutritionTopic> = listOf(
        NutritionTopic(
            id = "nut_palmoil",
            badge = BiText("Häufige Frage · EFSA / BfR", "Key Fact · EFSA / Science"),
            accent = "PEACH",
            title = BiText("Warum Babynahrung ohne Palmöl? Ist Palmöl krebserregend?", "Why Palm-Oil-Free Formula? Is Palm Oil Carcinogenic?"),
            verdict = BiText("Kurzfassung: Palmöl selbst nicht, aber Raffinations-Schadstoffe (3-MCPD & Glycidylester)!", "Short answer: Not raw palm oil itself, but industrial refining contaminants (3-MCPD & glycidyl esters)!"),
            explanation = BiText(
                "Wissenschaftlich ehrlich erklärt: Unraffiniertes Palmöl ist nicht per se krebserregend. ABER: Bei der industriellen Hochtemperatur-Raffination von Palmöl entstehen besonders häufig sogenannte 3-MCPD-Fettsäureester und Glycidyl-Fettsäureester. Die Europäische Behörde für Lebensmittelsicherheit (EFSA) und das Bundesinstitut für Risikobewertung (BfR) stufen Glycidylester als potenziell erbgutschädigend und krebserregend ein und warnen bei 3-MCPD vor Nierenschäden. Zudem bildet Palmitinsäure aus Palmöl im Babydarm oft schwer lösliche 'Kalkseifen' mit Kalzium — das kann zu festerem Stuhl und geringerer Kalziumaufnahme führen. Deshalb greifen viele Eltern & Öko-Test-Sieger gezielt zu palmölfreier Bio-Pre-Nahrung (z. B. mit Bio-Raps-, Sonnenblumen- & Kokosöl oder Vollmilchfett).",
                "Honest science: Raw palm oil isn't directly carcinogenic itself. HOWEVER, during high-heat industrial refining of palm oil, contaminants called 3-MCPD fatty acid esters and glycidyl esters form far more readily than in other oils. European food safety authorities (EFSA) classify glycidyl esters as potentially genotoxic/carcinogenic and link excess 3-MCPD to kidney stress. Additionally, palm-derived palmitic acid can bind calcium in a baby's gut ('calcium soaps'), causing firmer stools and slightly lower calcium absorption. That's why pediatric nutritionists & independent lab tests favor palm-oil-free organic formula made with rapeseed, sunflower, coconut oil, or whole-milk fat."
            )
        ),
        NutritionTopic(
            id = "nut_pre_vs_follow",
            badge = BiText("Säuglingsmilch · Empfehlung", "Infant Formula · Best Choice"),
            accent = "SAGE",
            title = BiText("Welche Milch ist am besten? Pre vs. 1er, 2er & Folgemilch", "Which Formula Is Best? Pre vs. Stage 1, 2 & Follow-On"),
            verdict = BiText("Pre-Nahrung reicht für das gesamte 1. Lebensjahr völlig aus!", "Stage-Pre (lactose-only) formula is ideal for the entire first year!"),
            explanation = BiText(
                "Muttermilch ist von Natur aus perfekt angepasst. Wenn du zufütterst oder Fläschchen gibst, empfehlen Kinderärzte und das Netzwerk Gesund ins Leben durchgängig 'Pre-Nahrung' — von Geburt bis zum 1. Geburtstag! Warum? Pre enthält wie Muttermilch ausschließlich Milchzucker (Laktose) als Kohlenhydrat und KEINE zugesetzte Stärke oder Maltodextrin. Dadurch kannst du Pre genauso flexibel nach Bedarf füttern wie beim Stillen, ohne Risiko der Überfütterung. 1er-, 2er-, 3er- und sogenannte 'Kindermilch' enthalten oft Stärke, höhere Zuckeranteile oder Vanillearoma und sind ernährungsphysiologisch nicht nötig.",
                "Breastmilk is naturally tailored to your baby. When using formula, pediatric guidelines recommend sticking with 'Pre' / Stage-1 lactose-only infant formula for the entire first 12 months! Why? Like breastmilk, it uses lactose as the sole carbohydrate — zero added starch or maltodextrin — so you can feed responsively on demand without overfeeding risk. Stage 2/3 'follow-on' and marketed 'toddler milks' often add starch, extra sugars, or flavorings and are nutritionally unnecessary."
            )
        ),
        NutritionTopic(
            id = "nut_ingredients_check",
            badge = BiText("Zutaten-Check · Bio & DHA", "Label Check · Organic & DHA"),
            accent = "LAVENDER",
            title = BiText("Checkliste für Top-Babynahrung (Milch & Brei)", "Label Checklist for Clean Baby Formula & Purees"),
            verdict = BiText("Kurze Zutatenliste, EU-Bio/Demeter, DHA/ARA, null Zuckerzusatz.", "Short ingredient list, organic certification, DHA/ARA, zero added sugar."),
            explanation = BiText(
                "• Achte bei Milchpulver auf: Bio-Qualität (EU-Bio, Bioland oder Demeter = strengste Rückstandsgrenzen), DHA & ARA (wichtige Omega-3/6-Fettsäuren für Gehirn & Augen, gesetzlich vorgeschrieben), palmölfrei, KEIN Maltodextrin/Glukosesirup, KEINE Aromen.\n" +
                "• Achte bei Gläschen & Quetschies auf: Maximal 3–5 echte Zutaten, KEIN zugesetzter Zucker, KEIN Apfelsaftkonzentrat als Süßungsmittel, KEIN Salz, KEINE Gewürzmischungen. Quetschbeutel lieber meiden (hoher Fruchtzucker + schlecht für Zähne & Kauen — besser frisches Obst oder Löffelbrei!).\n" +
                "• Gesundes Öl im Brei: Immer 1 TL–1 EL raffiniertes oder kaltgepresstes Bio-Rapsöl pro Mittagsbrei (bestes Omega-3-Verhältnis für die Gehirnentwicklung).",
                "• In infant formula look for: Organic certification (stricter pesticide limits), DHA & ARA (essential Omega-3/6 for brain & vision), palm-oil-free oil blend, NO corn syrup solids/maltodextrin, NO artificial flavors.\n" +
                "• In jars & pouches look for: 3–5 recognizable whole ingredients, ZERO added sugar, NO concentrated apple/grape juice sweeteners, ZERO added salt. Avoid frequent squeezable pouches (high free sugars, skips chewing skill — spoon-fed puree or soft fruit is far healthier!).\n" +
                "• Healthy fat in purees: Add 1–2 tsp organic rapeseed (canola) or olive oil to veggie purees for brain-building fatty acids and fat-soluble vitamins."
            )
        ),
        NutritionTopic(
            id = "nut_taboo_foods",
            badge = BiText("Wichtige Sicherheit · < 12 Mon.", "Safety Rules · Under 12 Mo"),
            accent = "OAT",
            title = BiText("Tabu-Lebensmittel im 1. Lebensjahr (und warum!)", "Foods to Strictly Avoid Under 12 Months (and Why!)"),
            verdict = BiText("Kein Honig, kein Salz, kein rohes Tierisches, keine ganzen Nüsse!", "No honey, no salt, no raw animal products, no whole nuts!"),
            explanation = BiText(
                "• HONIG & Ahornsirup (< 12 Mon.): Kann Sporen von Clostridium botulinum enthalten -> lebensgefährlicher Säuglingsbotulismus!\n" +
                "• SALZ & Brühwürfel: Babynieren sind noch unreif — zusätzliches Salz belastet sie stark.\n" +
                "• ROHMILCH, rohes Fleisch/Fisch, rohes Ei: Infektionsrisiko (Listerien, Salmonellen, EHEC).\n" +
                "• GANZE NÜSSE, ganze Weintrauben, rohe harte Karotten, Popcorn (bis 4 J.): Höchste Verschluckungsgefahr! (Fein gemahlenes Nussmus dünn im Brei ist dagegen super gesund.)\n" +
                "• KUH-VOLLMILCH als Getränk (< 12 Mon.): Max. 200 ml im Abendbrei ab ~6 Mon., erst ab 1 Jahr als Trinkmilch (hoher Eiweißgehalt belastet sonst Nieren).",
                "• HONEY (< 12 months): May contain Clostridium botulinum spores causing dangerous infant botulism — even when baked!\n" +
                "• ADDED SALT & stock cubes: Immature infant kidneys cannot process excess sodium.\n" +
                "• RAW MILK, raw egg, raw fish/meat: Risk of severe bacterial infections.\n" +
                "• WHOLE NUTS, whole grapes, raw carrot coins, popcorn (under age 4): Top choking hazards! (Smooth thin nut butter stirred into oatmeal is safe & great.)\n" +
                "• COW'S MILK as main drink (< 12 months): Wait until age 1 (excess protein & low iron); small amounts in cooked cereal/yogurt after 6 months are fine."
            )
        )
    )

    val seasonalClothing: Map<ClothingSeason, List<SeasonClothingLayer>> = mapOf(
        ClothingSeason.SPRING to listOf(
            SeasonClothingLayer(
                zone = BiText("Kopf & Hals", "Head & Neck"),
                items = BiText("Dünne Baumwoll- oder Wolle-Seide-Mütze (schützt Ohren vor Frühlingswind), leichtes Dreieckstuch", "Thin cotton or wool-silk beanie (protects ears from breeze), soft cotton bandana bib"),
                note = BiText("Bei direkter Frühjahrssonne bereits UV-Hut nutzen — Babyhaut hat noch keinen Eigenschutz!", "Even mild spring sun burns newborn skin quickly — keep baby shaded or wear a brimmed sun hat.")
            ),
            SeasonClothingLayer(
                zone = BiText("Oberkörper (Zwiebellook)", "Upper Body (Layering)"),
                items = BiText("Langarm-Body (Baumwolle / Wolle-Seide) + dünner Pulli/Strickjäckchen + leichte Wind-/Walkjacke", "Long-sleeve onesie (cotton or wool-silk) + light cardigan + breathable wind/fleece layer"),
                note = BiText("Zwiebellook ist im Frühling Gold wert: Bei plötzlicher Sonne einfach eine Schicht ausziehen.", "Onion layering is key in spring — easily peel off one layer when sunshine warms up.")
            ),
            SeasonClothingLayer(
                zone = BiText("Beine & Füße", "Legs & Feet"),
                items = BiText("Bequeme Baumwollhose / Leggings, ggf. dünne Strumpfhose darunter + Söckchen / weiche Lederpuschen", "Soft cotton pants / leggings, optional thin tights on chilly mornings + socks / soft leather booties"),
                note = BiText("Drinnen am liebsten barfuß oder mit Rutschsocken — fördert gesunde Fußmuskulatur.", "Indoors, barefoot or soft grip socks let tiny foot muscles develop naturally.")
            ),
            SeasonClothingLayer(
                zone = BiText("Kinderwagen & Nacht", "Stroller & Night"),
                items = BiText("Leichte Baumwoll- oder Wolldecke im Wagen · Nachts: Langarmbody + Schlafanzug + 1,0–2,5 TOG Schlafsack", "Light breathable blanket in stroller · Night: long-sleeve onesie + sleeper + 1.0–2.5 TOG sleep sack"),
                note = BiText("Temperatur immer im Nacken prüfen (warm & trocken = perfekt; schwitzt = 1 Schicht weniger).", "Always check baby's temperature at the back of the neck (warm & dry = ideal; sweaty = remove 1 layer).")
            )
        ),
        ClothingSeason.SUMMER to listOf(
            SeasonClothingLayer(
                zone = BiText("Kopf & Sonnenschutz", "Head & Sun Safety"),
                items = BiText("Luftiger UV-50+ Sonnenhut mit breiter Krempe & Nackenschutz (mit Bindeband)", "Breathable UPF 50+ sun hat with wide brim & neck flap"),
                note = BiText("Babys unter 1 Jahr NIE in die pralle Sonne! Schatten + luftige UV-Kleidung schlägt jede Sonnencreme.", "Keep babies under 12 months strictly out of direct midday sun — shade & light fabric beat sunscreen!")
            ),
            SeasonClothingLayer(
                zone = BiText("Oberkörper", "Upper Body"),
                items = BiText("Kurzarm- oder ärmelloser Body aus dünner Bio-Baumwolle, Musselin oder kühlender Wolle-Seide", "Short-sleeve or sleeveless onesie in airy organic cotton, muslin, or cooling wool-silk"),
                note = BiText("Helle, locker sitzende langärmelige Musselin-Shirts schützen draußen wunderbar vor UV-Strahlen, ohne zu stauen.", "Loose pale muslin long-sleeves block UV outdoors while staying breezy and cool.")
            ),
            SeasonClothingLayer(
                zone = BiText("Beine & Füße", "Legs & Feet"),
                items = BiText("Luftige Musselin-Shorts / Pumphose · Barfuß (oder ganz dünne Baumwollsöckchen im Schatten)", "Airy muslin bloomers or loose light pants · Barefoot (wonderful sensory input!)"),
                note = BiText("Kalte Füßchen bedeuten im Sommer selten Frieren — entscheidend bleibt immer der Nacken-Test.", "Cool toes don't mean baby is cold — trust the warm-dry neck check.")
            ),
            SeasonClothingLayer(
                zone = BiText("Kinderwagen & Nacht", "Stroller & Night"),
                items = BiText("NIEMALS Tuch komplett über den Kinderwagen hängen (Hitzestau-Gefahr!) — lieber Sonnensegel/Schirm! Nachts: 0,5 TOG Schlafsack oder nur Kurzarm-Body.", "NEVER drape a blanket over the stroller canopy (dangerous heat trap!) — use a clip-on shade! Night: 0.5 TOG sack or onesie only."),
                note = BiText("Ab 26 °C im Zimmer reicht oft schon ein dünner Kurzarmbody oder Windel + ultraleichtes Musselin-Schlafsäckchen.", "Above 26 °C indoors, a lightweight short-sleeve onesie or diaper + 0.5 TOG muslin sack is plenty.")
            )
        ),
        ClothingSeason.AUTUMN to listOf(
            SeasonClothingLayer(
                zone = BiText("Kopf & Hals", "Head & Neck"),
                items = BiText("Weiche Baumwoll- oder Merinowoll-Mütze über den Ohren + weiches Halstuch (kein langer loser Schal!)", "Snug ear-covering cotton or merino beanie + soft neck gaiter (never long loose scarves!)"),
                note = BiText("Babys verlieren viel Körperwärme über den Kopf — bei kühlem Herbstwind immer Ohren schützen.", "Babies lose lots of heat through their heads — protect ears on breezy autumn walks.")
            ),
            SeasonClothingLayer(
                zone = BiText("Oberkörper (Zwiebellook)", "Upper Body (Layering)"),
                items = BiText("Wolle-Seide-Langarmbody + Baumwoll-Longsleeve/Pulli + Wollwalk-Jacke oder Softshell-/Walkoverall", "Wool-silk long-sleeve onesie + cozy pullover + boiled-wool (Wollwalk) suit or windproof fleece"),
                note = BiText("Wollwalk ist ein Traum für Herbst & Winter: windabweisend, atmungsaktiv, wasserabweisend & nicht dick auftragend.", "Boiled wool / thin merino fleece is magic: wind-resistant, breathable, and avoids sweaty overheating.")
            ),
            SeasonClothingLayer(
                zone = BiText("Beine & Füße", "Legs & Feet"),
                items = BiText("Strumpfhose + bequeme Hose (für Krabbelkinder draußen: Matschhose!) + dickere Wollsocken / Gefütterte Booties", "Tights + comfy pants (plus waterproof rain overalls for outdoor crawlers!) + warm wool socks / booties"),
                note = BiText("In der Trage rutschen Hosenbeine hoch — hier sind Stulpen (Babylegs) und warme Walkschühchen genial!", "Pant legs ride up in baby carriers — knit leg warmers + warm wool booties keep ankles toasty!")
            ),
            SeasonClothingLayer(
                zone = BiText("Kinderwagen & Nacht", "Stroller & Night"),
                items = BiText("Übergangs-Fußsack oder Wollfleece-Decke im Wagen · Nachts: Langarmbody + Schlafanzug + 2,5 TOG Schlafsack", "Mid-weight stroller footmuff · Night: long-sleeve onesie + footed sleeper + 2.5 TOG sleep sack"),
                note = BiText("Beim Betreten warmer Geschäfte oder Cafés sofort Mütze & Jacke öffnen, damit das Baby nicht schwitzt.", "Unzip jackets and slip off hats when entering warm shops so baby doesn't overheat and chill later.")
            )
        ),
        ClothingSeason.WINTER to listOf(
            SeasonClothingLayer(
                zone = BiText("Kopf & Hände", "Head & Hands"),
                items = BiText("Schlupfmütze (Balaclava) oder Bindemütze aus Merinowolle + Fäustlinge (oder Umschlagbündchen am Overall)", "Snug merino wool balaclava or tie-beanie covering ears + mittens (or fold-over suit cuffs)"),
                note = BiText("Bei Minusgraden empfindliche Babywangen 20 Min. vor dem Spaziergang mit wasserfreier Wind- & Wettercreme schützen!", "In freezing temperatures, apply a water-free wind & weather balm to cheeks 20 min before going outside.")
            ),
            SeasonClothingLayer(
                zone = BiText("Oberkörper (3-Schichten-Prinzip)", "Upper Body (3-Layer System)"),
                items = BiText("1) Wolle-Seide-Langarmbody · 2) Warmer Woll-/Baumwollpulli · 3) Gefütterter Wollwalk- oder Fleece-Overall", "1) Merino/wool-silk base onesie · 2) Warm knit mid-layer · 3) Boiled wool or cozy fleece bunting suit"),
                note = BiText("AUTOSITZ-WARNUNG: NIEMALS dicke wattierte Schneeanzüge oder Daunenjacken unter dem Autositz-Gurt! Die Polsterung drückt sich beim Unfall zusammen und der Gurt wird gefährlich locker -> dünner Wollwalk/Fleece + Decke ÜBER den geschlossenen Gurt!", "CAR-SEAT SAFETY: NEVER buckle bulky puffy snowsuits under car-seat harness straps! Compression creates dangerous slack in a crash — dress in thin warm fleece/wool and tuck a blanket OVER the buckled harness!")
            ),
            SeasonClothingLayer(
                zone = BiText("Beine & Füße", "Legs & Feet"),
                items = BiText("Wollstrumpfhose + warme Hose + dicke Merinosocken + Lammfell- oder Wollwalk-Schühchen (für Laufkinder: flexible Winterstiefel)", "Wool tights + warm pants + thick merino socks + sheepskin/boiled-wool booties (flexible winter boots for walkers)"),
                note = BiText("Schuhe/Socken dürfen an den Zehen nie eng sitzen — ein kleines Luftpolster isoliert die Wärme am besten.", "Never squeeze toes in tight socks or boots — a tiny pocket of air insulates warmth best.")
            ),
            SeasonClothingLayer(
                zone = BiText("Kinderwagen & Nacht", "Stroller & Night"),
                items = BiText("Lammfell- oder Daunen-Winterfußsack + isolierende Unterlage im Wagen · Nachts (16–18 °C): Langarmbody + Schlafanzug + 2,5–3,5 TOG Schlafsack", "Insulated sheepskin/winter stroller footmuff · Night (16–18 °C): long-sleeve onesie + warm sleeper + 2.5–3.5 TOG sleep sack"),
                note = BiText("Im Schlafzimmer reichen 16–18 °C völlig aus — keine Wärmflasche mit ins Babybett legen (Überhitzungs- & Verbrühungsgefahr)!", "Keep the nursery cool (16–18 °C) — never leave hot-water bottles inside baby's crib.")
            )
        )
    )
}

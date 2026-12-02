/*
 * AllinOneBaby — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest.audio

import io.github.officialmelock.lumanest.core.BiText

enum class HqSoundCategory(val label: BiText) {
    LULLABY(BiText("Wiegenlieder (HQ)", "Lullabies (HQ)")),
    SOOTHING(BiText("Einschlaf-Klänge (HQ)", "Sleep Sounds (HQ)"))
}

data class HqSoundTrack(
    val id: String,
    val assetPath: String,
    val category: HqSoundCategory,
    val title: BiText,
    val subtitle: BiText,
    val instrumentsOrMood: BiText,
    val durationSec: Int,
    val accent: String
)

object HqSoundCatalog {
    val tracks: List<HqSoundTrack> = listOf(
        // 5 Studio-Mastered Polyphonic Stereo Baby Lullabies
        HqSoundTrack(
            id = "lullaby_brahms",
            assetPath = "audio/sounds/lullaby_brahms.m4a",
            category = HqSoundCategory.LULLABY,
            title = BiText("Guten Abend, gut’ Nacht", "Brahms’ Lullaby"),
            subtitle = BiText("Felt-Piano, Konzertharfe & sanfte Streicher", "Warm felt piano, concert harp & soft strings"),
            instrumentsOrMood = BiText("Stereo HQ · Klassiker", "Stereo HQ · Classic"),
            durationSec = 138,
            accent = "LAVENDER"
        ),
        HqSoundTrack(
            id = "lullaby_schlaf_kindlein",
            assetPath = "audio/sounds/lullaby_schlaf_kindlein.m4a",
            category = HqSoundCategory.LULLABY,
            title = BiText("Schlaf, Kindlein, schlaf", "Sleep, Baby, Sleep"),
            subtitle = BiText("Zarte Konzertharfe & warmes Klavier", "Delicate concert harp & warm piano"),
            instrumentsOrMood = BiText("Stereo HQ · Beruhigend", "Stereo HQ · Soothing"),
            durationSec = 87,
            accent = "SAGE"
        ),
        HqSoundTrack(
            id = "lullaby_sternlein",
            assetPath = "audio/sounds/lullaby_sternlein.m4a",
            category = HqSoundCategory.LULLABY,
            title = BiText("Weißt du, wie viel Sternlein stehen", "Do You Know How Many Stars"),
            subtitle = BiText("Weiches Klavier, Harfe & funkelnde Celesta", "Soft piano, harp & shimmering celesta"),
            instrumentsOrMood = BiText("Stereo HQ · Abendruhe", "Stereo HQ · Evening Calm"),
            durationSec = 106,
            accent = "OAT"
        ),
        HqSoundTrack(
            id = "lullaby_twinkle",
            assetPath = "audio/sounds/lullaby_twinkle.m4a",
            category = HqSoundCategory.LULLABY,
            title = BiText("Funkel, funkel, kleiner Stern", "Twinkle, Twinkle, Little Star"),
            subtitle = BiText("Kristallklare Spieluhr-Celesta & Harfen-Arpeggio", "Crystalline celesta chime & harp arpeggios"),
            instrumentsOrMood = BiText("Stereo HQ · Spieluhr", "Stereo HQ · Music Box"),
            durationSec = 100,
            accent = "PEACH"
        ),
        HqSoundTrack(
            id = "lullaby_mondschein",
            assetPath = "audio/sounds/lullaby_mondschein.m4a",
            category = HqSoundCategory.LULLABY,
            title = BiText("Mondschein-Traum (56 BPM)", "Moonlight Dream (56 BPM)"),
            subtitle = BiText("Langsames Einschlaf-Klavier & samtige Traum-Streicher", "Ultra-slow sleep piano & velvet dream pad"),
            instrumentsOrMood = BiText("Stereo HQ · Tiefschlaf", "Stereo HQ · Deep Sleep"),
            durationSec = 107,
            accent = "LAVENDER"
        ),

        // 5 Studio-Mastered Stereo Organic Sleep Loops
        HqSoundTrack(
            id = "sound_rain",
            assetPath = "audio/sounds/sound_rain.m4a",
            category = HqSoundCategory.SOOTHING,
            title = BiText("Sanfter Abendregen am Fenster", "Gentle Window Rain"),
            subtitle = BiText("Ruhiger Stereo-Regen mit sanften Tropfen", "Cozy stereo rainfall with soft window droplets"),
            instrumentsOrMood = BiText("Nahtloser Loop · Natur", "Seamless Loop · Nature"),
            durationSec = 60,
            accent = "SAGE"
        ),
        HqSoundTrack(
            id = "sound_ocean",
            assetPath = "audio/sounds/sound_ocean.m4a",
            category = HqSoundCategory.SOOTHING,
            title = BiText("Ruhige Meeresbrandung", "Calm Night Ocean"),
            subtitle = BiText("Langsame, tiefe Wellen im 10-Sek.-Atemtakt", "Slow rolling waves in a 10-second calm breath"),
            instrumentsOrMood = BiText("Nahtloser Loop · Meer", "Seamless Loop · Ocean"),
            durationSec = 60,
            accent = "LAVENDER"
        ),
        HqSoundTrack(
            id = "sound_womb",
            assetPath = "audio/sounds/sound_womb.m4a",
            category = HqSoundCategory.SOOTHING,
            title = BiText("Mutterleib & Herzschlag (64 BPM)", "Womb & Heartbeat (64 BPM)"),
            subtitle = BiText("Tiefe, warme Geborgenheit für Neugeborene", "Deep muffled acoustic warmth for newborns"),
            instrumentsOrMood = BiText("Nahtloser Loop · 0–6 Mon.", "Seamless Loop · 0–6 Mo"),
            durationSec = 48,
            accent = "PEACH"
        ),
        HqSoundTrack(
            id = "sound_fireplace",
            assetPath = "audio/sounds/sound_fireplace.m4a",
            category = HqSoundCategory.SOOTHING,
            title = BiText("Warmes Kaminfeuer", "Cozy Crackling Fireplace"),
            subtitle = BiText("Sanftes Glut-Brummen & feines Holzknistern", "Warm low ember glow & gentle wood crackle"),
            instrumentsOrMood = BiText("Nahtloser Loop · Gemütlich", "Seamless Loop · Cozy"),
            durationSec = 60,
            accent = "OAT"
        ),
        HqSoundTrack(
            id = "sound_velvet_noise",
            assetPath = "audio/sounds/sound_velvet_noise.m4a",
            category = HqSoundCategory.SOOTHING,
            title = BiText("Samt-Rauschen & Föhn", "Velvet Sleep Noise"),
            subtitle = BiText("Ohrenschonend abgerundetes Tiefschlaf-Rauschen", "Baby-safe studio-EQ'd warm pink & brown noise"),
            instrumentsOrMood = BiText("Nahtloser Loop · Sofort-Ruhe", "Seamless Loop · Instant Calm"),
            durationSec = 45,
            accent = "SAGE"
        )
    )
}

/*
 * LumaNest — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest

import io.github.officialmelock.lumanest.audio.HqSoundCatalog
import io.github.officialmelock.lumanest.core.AppLanguage
import io.github.officialmelock.lumanest.core.BrandIdentity
import io.github.officialmelock.lumanest.core.SecurityUtils
import io.github.officialmelock.lumanest.data.knowledge.BabyEssentialsCatalog
import io.github.officialmelock.lumanest.data.knowledge.ClothingSeason
import io.github.officialmelock.lumanest.data.knowledge.EssentialTier
import io.github.officialmelock.lumanest.data.knowledge.FeedingGuideCatalog
import io.github.officialmelock.lumanest.data.knowledge.FirstAidCatalog
import io.github.officialmelock.lumanest.data.knowledge.TipsCatalog
import io.github.officialmelock.lumanest.data.knowledge.TogGuideCatalog
import io.github.officialmelock.lumanest.ui.components.ContrastCardsCatalog
import io.github.officialmelock.lumanest.data.local.ChildEntity
import io.github.officialmelock.lumanest.domain.BabyRecommendationEngine
import io.github.officialmelock.lumanest.domain.ComputedWindowStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ScheduleAndSecurityTest {

    @Test
    fun brandIdentity_isHardBakedOfficialMelock() {
        assertEquals("Official Melock", BrandIdentity.verifiedOwner())
        assertEquals("© Official Melock", BrandIdentity.COPYRIGHT_SHORT)
        assertTrue(BrandIdentity.GITHUB_URL.contains("officialmelock.github.io"))
        assertTrue(BrandIdentity.KOFI_URL.contains("ko-fi.com"))
    }

    @Test
    fun pinHashing_verifiesCorrectAndRejectsWrongPin() {
        val hash = SecurityUtils.hashPin("2580")
        assertTrue(SecurityUtils.verifyPin("2580", hash))
        assertFalse(SecurityUtils.verifyPin("0000", hash))
    }

    @Test
    fun scheduleEngine_marksU4DueForThreeAndHalfMonthBaby() {
        val today = LocalDate.of(2026, 12, 2)
        val birth = today.minusDays(105) // ~3.5 months old -> right inside U4 window (90..122 days)
        val child = ChildEntity(id = 1L, name = "Mia", birthDateEpochDay = birth.toEpochDay())

        val evaluated = BabyRecommendationEngine.evaluateSchedule(child, emptyList(), today)
        val u4 = evaluated.first { it.item.code == "U4" }
        assertEquals(ComputedWindowStatus.DUE_NOW, u4.status)

        val recs = BabyRecommendationEngine.buildSmartRecommendations(child, evaluated, AppLanguage.DE, today)
        assertTrue(recs.isNotEmpty())
        assertTrue(recs.any { it.id.contains("wake_window") })
    }

    @Test
    fun offlineKnowledgeCatalogs_containRichBilingualContent() {
        assertTrue(TipsCatalog.tips.any { it.id == "bath_rinse_shampoo" })
        assertEquals(10, HqSoundCatalog.tracks.size)
        assertEquals("2.5 TOG", TogGuideCatalog.recommendationForCelsius(17).togBadge)
        assertEquals("1.0 TOG", TogGuideCatalog.recommendationForCelsius(22).togBadge)
        assertEquals(28, ContrastCardsCatalog.cards.size)
        assertEquals(12, FirstAidCatalog.items.size)
        assertTrue(FirstAidCatalog.items.any { it.hasCprMetronome })
        assertEquals("stage_0_1", FeedingGuideCatalog.forAgeMonths(0.5).id)
        assertEquals("stage_6_8", FeedingGuideCatalog.forAgeMonths(7.0).id)
        assertTrue(BabyEssentialsCatalog.gearItems.any { it.tier == EssentialTier.MUST_HAVE })
        assertTrue(BabyEssentialsCatalog.gearItems.any { it.tier == EssentialTier.PROVEN_OPTIONAL })
        assertTrue(BabyEssentialsCatalog.nutritionTopics.any { it.id == "nut_palmoil" })
        assertEquals(4, ClothingSeason.entries.size)
    }
}

/*
 * AllinOneBaby — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Park
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.officialmelock.lumanest.core.LocalAppLanguage
import io.github.officialmelock.lumanest.core.tr
import io.github.officialmelock.lumanest.data.knowledge.BabyEssentialItem
import io.github.officialmelock.lumanest.data.knowledge.BabyEssentialsCatalog
import io.github.officialmelock.lumanest.data.knowledge.ClothingSeason
import io.github.officialmelock.lumanest.data.knowledge.EssentialTier
import io.github.officialmelock.lumanest.ui.components.IconCircle
import io.github.officialmelock.lumanest.ui.components.LuxuryCard
import io.github.officialmelock.lumanest.ui.components.PastelBadge
import io.github.officialmelock.lumanest.ui.components.SectionHeader
import io.github.officialmelock.lumanest.ui.theme.LocalPastelPalette

/**
 * Smart Parent Buyer's Guide (100% Offline, Bilingual DE & EN):
 * - Sub-section 0: Truly Essential Must-Haves vs. Years-Proven Optional Items (interactive checklist)
 * - Sub-section 1: Baby Formula & Food Quality Science (Palm Oil / 3-MCPD, Pre vs. Follow-on, Label Check)
 * - Sub-section 2: Head-to-Toe Seasonal Clothing Guide (Spring, Summer, Autumn, Winter + Car-Seat Safety)
 */
@Composable
fun BabyEssentialsAndClothingGuide(
    checkedEssentialIds: Set<String>,
    bottomPadding: Dp,
    onToggleEssential: (String) -> Unit,
    initialSection: Int = 0
) {
    val palette = LocalPastelPalette.current
    val lang = LocalAppLanguage.current
    var section by remember(initialSection) { mutableIntStateOf(initialSection) }
    var selectedSeason by remember { mutableStateOf(ClothingSeason.WINTER) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                Triple(0, tr("Erstausstattung", "Essentials"), Icons.Outlined.ShoppingBag),
                Triple(1, tr("Babynahrung & Palmöl", "Formula & Food"), Icons.Outlined.RestaurantMenu),
                Triple(2, tr("Kleidung & Saisons", "Seasonal Clothes"), Icons.Outlined.Checkroom)
            ).forEach { (idx, lbl, icon) ->
                FilterChip(
                    selected = section == idx,
                    onClick = { section = idx },
                    leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(lbl, style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = bottomPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (section) {
                0 -> {
                    val mustHaves = BabyEssentialsCatalog.gearItems.filter { it.tier == EssentialTier.MUST_HAVE }
                    val proven = BabyEssentialsCatalog.gearItems.filter { it.tier == EssentialTier.PROVEN_OPTIONAL }
                    val mustChecked = mustHaves.count { checkedEssentialIds.contains(it.id) }

                    item {
                        LuxuryCard(
                            containerColor = palette.sageSoft.copy(alpha = if (palette.isDark) 0.48f else 0.72f),
                            borderColor = palette.sage.copy(alpha = 0.35f)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = tr("Ehrliche Kauf-Checkliste", "Honest Buyer's Checklist"),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.inkPrimary
                                )
                                PastelBadge(
                                    text = "$mustChecked / ${mustHaves.size} ${tr("Wichtig", "Essential")}",
                                    accentColor = palette.sageDeep,
                                    softBg = palette.card
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = tr(
                                    "Kein unnötiger Baby-Kram: Oben nur das wirklich Lebenswichtige & Sichere — weiter unten Dinge, die sich bei Eltern über Jahre echt bewährt haben. Tippe zum Abhaken!",
                                    "Zero marketing clutter: Top section covers truly safety-essential gear — below are optional helpers proven by parents over years. Tap any item to check it off!"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkSecondary
                            )
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { mustChecked.toFloat() / mustHaves.size.coerceAtLeast(1).toFloat() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = palette.sage,
                                trackColor = palette.card
                            )
                        }
                    }

                    item {
                        SectionHeader(
                            title = tr("Wirklich wichtig (Must-Have)", "Truly Essential (Must-Have)"),
                            subtitle = tr("Sicherheit, Schlaf, Transport & Pflege ab Tag 1", "Safety, sleep, travel & daily care from day 1")
                        )
                    }
                    items(mustHaves, key = { it.id }) { item ->
                        EssentialChecklistCard(
                            item = item,
                            checked = checkedEssentialIds.contains(item.id),
                            accent = palette.sage,
                            soft = palette.sageSoft,
                            onToggle = { onToggleEssential(item.id) }
                        )
                    }

                    item {
                        Spacer(Modifier.height(6.dp))
                        SectionHeader(
                            title = tr("Über Jahre bewährt (Optional)", "Years-Proven Favorites (Optional)"),
                            subtitle = tr("Kein Muss, aber im Alltag extrem hilfreich", "Not strictly required, yet deeply helpful in daily life")
                        )
                    }
                    items(proven, key = { it.id }) { item ->
                        EssentialChecklistCard(
                            item = item,
                            checked = checkedEssentialIds.contains(item.id),
                            accent = palette.lavender,
                            soft = palette.lavenderSoft,
                            onToggle = { onToggleEssential(item.id) }
                        )
                    }
                }

                1 -> {
                    item {
                        LuxuryCard(
                            containerColor = palette.peachSoft.copy(alpha = if (palette.isDark) 0.45f else 0.72f),
                            borderColor = palette.peach.copy(alpha = 0.35f)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                IconCircle(
                                    icon = Icons.Outlined.Verified,
                                    tint = palette.peachDeep,
                                    background = palette.card,
                                    size = 40.dp,
                                    iconSize = 20.dp
                                )
                                Column {
                                    Text(
                                        text = tr("Babynahrung & Inhaltsstoffe", "Baby Formula & Food Science"),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = palette.inkPrimary
                                    )
                                    Text(
                                        text = tr("Wissenschaftlich fundiert · Palmöl, Pre-Milch & Brei", "Evidence-based · Palm oil, Pre formula & solids"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.inkSecondary
                                    )
                                }
                            }
                        }
                    }

                    items(BabyEssentialsCatalog.nutritionTopics, key = { it.id }) { topic ->
                        val (accent, soft) = palette.accentPair(topic.accent)
                        LuxuryCard(borderColor = accent.copy(alpha = 0.30f)) {
                            PastelBadge(text = topic.badge.get(lang), accentColor = accent, softBg = soft)
                            Spacer(Modifier.height(8.dp))
                            Text(topic.title.get(lang), style = MaterialTheme.typography.titleMedium, color = palette.inkPrimary)
                            Spacer(Modifier.height(6.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = soft.copy(alpha = if (palette.isDark) 0.42f else 0.65f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = topic.verdict.get(lang),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = accent,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = topic.explanation.get(lang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.inkSecondary
                            )
                        }
                    }
                }

                else -> {
                    item {
                        LuxuryCard(
                            containerColor = palette.lavenderSoft.copy(alpha = if (palette.isDark) 0.45f else 0.68f),
                            borderColor = palette.lavender.copy(alpha = 0.35f)
                        ) {
                            Text(
                                text = tr("Kleidung von Kopf bis Fuß nach Saison", "Head-to-Toe Seasonal Clothing"),
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.inkPrimary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = tr(
                                    "Wähle eine Jahreszeit — inkl. Zwiebellook, Schlafsack-TOG & Autositz-Sicherheit. Goldene Regel: Temperatur immer im Nacken prüfen!",
                                    "Pick any season — including onion layering, sleep-sack TOG & car-seat safety. Golden rule: always check warmth at the back of baby's neck!"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkSecondary
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ClothingSeason.entries.forEach { season ->
                                    val seasonIcon = when (season) {
                                        ClothingSeason.SPRING -> Icons.Outlined.Eco
                                        ClothingSeason.SUMMER -> Icons.Outlined.WbSunny
                                        ClothingSeason.AUTUMN -> Icons.Outlined.Park
                                        ClothingSeason.WINTER -> Icons.Outlined.AcUnit
                                    }
                                    FilterChip(
                                        selected = selectedSeason == season,
                                        onClick = { selectedSeason = season },
                                        leadingIcon = { Icon(seasonIcon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                        label = {
                                            Text(
                                                text = season.label.get(lang),
                                                style = MaterialTheme.typography.labelMedium,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }

                    val (sAccent, sSoft) = palette.accentPair(selectedSeason.accent)
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(16.dp),
                                color = sSoft,
                                border = BorderStroke(1.dp, sAccent.copy(alpha = 0.25f))
                            ) {
                                Column(Modifier.padding(12.dp)) {
                                    Text(tr("Wetter", "Weather"), style = MaterialTheme.typography.labelSmall, color = sAccent)
                                    Text(selectedSeason.tempHint.get(lang), style = MaterialTheme.typography.labelLarge, color = palette.inkPrimary)
                                }
                            }
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(16.dp),
                                color = palette.card,
                                border = BorderStroke(1.dp, palette.hairline)
                            ) {
                                Column(Modifier.padding(12.dp)) {
                                    Text(tr("Nacht-TOG", "Night TOG"), style = MaterialTheme.typography.labelSmall, color = palette.inkSecondary)
                                    Text(selectedSeason.togHint.get(lang), style = MaterialTheme.typography.labelLarge, color = palette.inkPrimary)
                                }
                            }
                        }
                    }

                    val layers = BabyEssentialsCatalog.seasonalClothing[selectedSeason].orEmpty()
                    items(layers, key = { "${selectedSeason.name}_${it.zone.en}" }) { layer ->
                        LuxuryCard(borderColor = sAccent.copy(alpha = 0.28f)) {
                            PastelBadge(text = layer.zone.get(lang), accentColor = sAccent, softBg = sSoft)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = layer.items.get(lang),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.inkPrimary
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = layer.note.get(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EssentialChecklistCard(
    item: BabyEssentialItem,
    checked: Boolean,
    accent: Color,
    soft: Color,
    onToggle: () -> Unit
) {
    val palette = LocalPastelPalette.current
    val lang = LocalAppLanguage.current
    LuxuryCard(
        containerColor = if (checked) soft.copy(alpha = if (palette.isDark) 0.35f else 0.50f) else palette.card,
        borderColor = if (checked) accent.copy(alpha = 0.45f) else palette.hairline,
        onClick = onToggle
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(if (checked) accent else palette.linen)
                    .clickable(onClick = onToggle),
                contentAlignment = Alignment.Center
            ) {
                if (checked) {
                    Icon(Icons.Outlined.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PastelBadge(text = item.ageTag.get(lang), accentColor = accent, softBg = if (checked) palette.card else soft)
                    if (checked) {
                        Text(tr("Vorhanden ✓", "Got it ✓"), style = MaterialTheme.typography.labelSmall, color = accent)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(item.title.get(lang), style = MaterialTheme.typography.titleMedium, color = palette.inkPrimary)
                Spacer(Modifier.height(4.dp))
                Text(item.whyImportant.get(lang), style = MaterialTheme.typography.bodySmall, color = palette.inkSecondary)
                Spacer(Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (checked) palette.card else palette.linen,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${tr("Kauf-Tipp", "Buying Tip")}: ${item.buyingTip.get(lang)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkPrimary,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}

/*
 * LumaNest — All-in-One Offline Baby Companion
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BabyChangingStation
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.LocalDrink
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.outlined.TipsAndUpdates
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.officialmelock.lumanest.core.AppLanguage
import io.github.officialmelock.lumanest.core.BrandIdentity
import io.github.officialmelock.lumanest.core.DateTimeUtils
import io.github.officialmelock.lumanest.core.LocalAppLanguage
import io.github.officialmelock.lumanest.core.tr
import io.github.officialmelock.lumanest.data.knowledge.TipsCatalog
import io.github.officialmelock.lumanest.ui.LumaNestUiState
import io.github.officialmelock.lumanest.ui.components.ChildAvatar
import io.github.officialmelock.lumanest.ui.components.IconCircle
import io.github.officialmelock.lumanest.ui.components.KofiSupportStrip
import io.github.officialmelock.lumanest.ui.components.LuxuryCard
import io.github.officialmelock.lumanest.ui.components.OfficialMelockFooter
import io.github.officialmelock.lumanest.ui.components.PastelBadge
import io.github.officialmelock.lumanest.ui.components.SectionHeader
import io.github.officialmelock.lumanest.ui.theme.LocalPastelPalette

@Composable
fun HomeScreen(
    state: LumaNestUiState,
    bottomPadding: Dp,
    onSelectChild: (Long) -> Unit,
    onEditActiveChild: () -> Unit,
    onAddNewChild: () -> Unit,
    onToggleLanguage: (AppLanguage) -> Unit,
    onQuickTemperature: () -> Unit,
    onQuickMedication: () -> Unit,
    onQuickDiaper: () -> Unit,
    onOpenTab: (Int) -> Unit,
    onOpenSoundTool: () -> Unit,
    onOpenNightlight: () -> Unit,
    onOpenPhotoAlbum: () -> Unit,
    onOpenFirstAid: () -> Unit
) {
    val palette = LocalPastelPalette.current
    val lang = LocalAppLanguage.current
    val child = state.activeChild ?: return
    val (accentColor, accentSoft) = palette.accentPair(child.accentStyle)

    val activeEpisodes = state.illnessEpisodes.filter { it.endTimeMillis == null }
    val latestTemp = state.healthLogs.firstOrNull { it.type == "TEMPERATURE" }
    val latestMed = state.healthLogs.firstOrNull { it.type == "MEDICATION" }
    val latestFeed = state.feedingEntries.firstOrNull()
    val latestDiaper = state.careLogs.firstOrNull { it.kind.startsWith("DIAPER") }
    val spotlightTip = TipsCatalog.tips.first() // Bath shampoo rinsing highlight!

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Top Editorial Brand Bar & Child Switcher
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = BrandIdentity.APP_NAME,
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.inkPrimary
                    )
                    Text(
                        text = tr("100 % Offline · by Official Melock", "100% Offline · by Official Melock"),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.inkMuted
                    )
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (state.children.size > 1) {
                        state.children.forEach { c ->
                            val selected = c.id == child.id
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onSelectChild(c.id) },
                                shape = RoundedCornerShape(50),
                                color = if (selected) accentColor else palette.card,
                                border = BorderStroke(1.dp, if (selected) accentColor else palette.hairline)
                            ) {
                                Text(
                                    text = c.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) Color.White else palette.inkPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                onToggleLanguage(if (lang == AppLanguage.DE) AppLanguage.EN else AppLanguage.DE)
                            },
                        shape = RoundedCornerShape(50),
                        color = palette.card,
                        border = BorderStroke(1.dp, palette.hairline)
                    ) {
                        Text(
                            text = if (lang == AppLanguage.DE) "DE · EN" else "EN · DE",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.inkPrimary,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onAddNewChild),
                        shape = RoundedCornerShape(50),
                        color = palette.sageSoft,
                        border = BorderStroke(1.dp, palette.sage.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null, tint = palette.sageDeep, modifier = Modifier.size(15.dp))
                            Text(
                                text = tr("Kind", "Child"),
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.sageDeep,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }

        // 2. Hero Baby Card (Ultra-Clean Pastel Luxury Gradient — Only the Edit button opens Profile Editor!)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp)),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.28f)),
                shadowElevation = if (palette.isDark) 0.dp else 2.dp
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    accentSoft,
                                    palette.card,
                                    palette.peachSoft.copy(alpha = if (palette.isDark) 0.25f else 0.55f)
                                )
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            ChildAvatar(
                                name = child.name,
                                photoPath = child.photoPath,
                                accentColor = accentColor,
                                size = 60.dp,
                                initialStyle = MaterialTheme.typography.headlineMedium
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = child.name,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = palette.inkPrimary
                                )
                                Text(
                                    text = "${DateTimeUtils.formatBabyAge(child.birthDateEpochDay, lang)} · ${DateTimeUtils.formatDate(child.birthDateEpochDay, lang)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = accentColor
                                )
                            }
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable(onClick = onEditActiveChild),
                                shape = RoundedCornerShape(50),
                                color = palette.card.copy(alpha = 0.94f),
                                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Edit,
                                        contentDescription = tr("Profil bearbeiten", "Edit profile"),
                                        tint = accentColor,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = tr("Daten", "Edit"),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = accentColor,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                        if (activeEpisodes.isNotEmpty()) {
                            PastelBadge(
                                text = tr("Krankheit aktiv", "Active illness"),
                                accentColor = palette.coralAlert,
                                softBg = palette.coralSoft
                            )
                        }

                        // Compact status glance row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MiniStatusPill(
                                label = tr("Mahlzeit", "Last feed"),
                                value = latestFeed?.let { DateTimeUtils.formatRelativeAgo(it.timestampMillis, lang) }
                                    ?: tr("Noch keine", "None yet"),
                                modifier = Modifier.weight(1f)
                            )
                            MiniStatusPill(
                                label = tr("Temperatur", "Temp"),
                                value = latestTemp?.temperatureCelsius?.let { "${"%.1f".format(it)} °C" }
                                    ?: tr("Normal", "Normal"),
                                modifier = Modifier.weight(1f)
                            )
                            MiniStatusPill(
                                label = tr("Windel", "Diaper"),
                                value = latestDiaper?.let { DateTimeUtils.formatRelativeAgo(it.startTimeMillis, lang) }
                                    ?: "—",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // 3. One-Tap Quick Actions Row
        item {
            SectionHeader(
                title = tr("Schnell erfassen", "Quick Log"),
                subtitle = tr("Ein Tipp — mit exakter Uhrzeit gespeichert", "One tap — logged with exact timestamp")
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile(
                    icon = Icons.Outlined.Thermostat,
                    label = tr("Fieber", "Temp"),
                    tint = palette.peachDeep,
                    bg = palette.peachSoft,
                    onClick = onQuickTemperature,
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    icon = Icons.Outlined.Medication,
                    label = tr("Medizin", "Medicine"),
                    tint = palette.lavenderDeep,
                    bg = palette.lavenderSoft,
                    onClick = onQuickMedication,
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    icon = Icons.Outlined.LocalDrink,
                    label = tr("Nahrung", "Feeding"),
                    tint = palette.sageDeep,
                    bg = palette.sageSoft,
                    onClick = { onOpenTab(2) },
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    icon = Icons.Outlined.BabyChangingStation,
                    label = tr("Windel", "Diaper"),
                    tint = palette.oatDeep,
                    bg = palette.oatSoft,
                    onClick = onQuickDiaper,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 4. Baby Tools Fast-Launch Banner (Sound Machine & Nightlight)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LuxuryCard(
                    modifier = Modifier.weight(1f),
                    containerColor = palette.sageSoft.copy(alpha = if (palette.isDark) 0.5f else 0.72f),
                    borderColor = palette.sage.copy(alpha = 0.25f),
                    contentPadding = PaddingValues(14.dp),
                    onClick = onOpenSoundTool
                ) {
                    IconCircle(
                        icon = Icons.Outlined.GraphicEq,
                        tint = palette.sageDeep,
                        background = palette.card,
                        size = 38.dp,
                        iconSize = 20.dp
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = tr("HQ Wiegenlieder", "HQ Lullabies"),
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.inkPrimary
                    )
                    Text(
                        text = if (state.soundState.isPlaying) tr("Läuft aktiv", "Playing now")
                        else tr("Klavier, Harfe, Regen & Meer", "Piano, Harp, Rain & Ocean"),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                LuxuryCard(
                    modifier = Modifier.weight(1f),
                    containerColor = palette.lavenderSoft.copy(alpha = if (palette.isDark) 0.5f else 0.72f),
                    borderColor = palette.lavender.copy(alpha = 0.25f),
                    contentPadding = PaddingValues(14.dp),
                    onClick = onOpenNightlight
                ) {
                    IconCircle(
                        icon = Icons.Outlined.Bedtime,
                        tint = palette.lavenderDeep,
                        background = palette.card,
                        size = 38.dp,
                        iconSize = 20.dp
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = tr("Still-Lampe", "Nightlight"),
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.inkPrimary
                    )
                    Text(
                        text = tr("Sanftes Rot- & Bernsteinlicht", "Soft red & amber glow"),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // 4b. Fast-Launch Row 2: Photo Vault Time-Lapse & Illustrated First Aid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LuxuryCard(
                    modifier = Modifier.weight(1f),
                    containerColor = palette.oatSoft.copy(alpha = if (palette.isDark) 0.45f else 0.72f),
                    borderColor = palette.oat.copy(alpha = 0.25f),
                    contentPadding = PaddingValues(14.dp),
                    onClick = onOpenPhotoAlbum
                ) {
                    IconCircle(
                        icon = Icons.Outlined.PhotoLibrary,
                        tint = palette.oatDeep,
                        background = palette.card,
                        size = 38.dp,
                        iconSize = 20.dp
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = tr("Fotoalbum", "Photo Vault"),
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.inkPrimary
                    )
                    Text(
                        text = tr("Tages-Foto & Zeitraffer", "Daily Close-Up & MP4"),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                LuxuryCard(
                    modifier = Modifier.weight(1f),
                    containerColor = palette.coralSoft.copy(alpha = if (palette.isDark) 0.45f else 0.72f),
                    borderColor = palette.coralAlert.copy(alpha = 0.28f),
                    contentPadding = PaddingValues(14.dp),
                    onClick = onOpenFirstAid
                ) {
                    IconCircle(
                        icon = Icons.Outlined.LocalHospital,
                        tint = palette.coralAlert,
                        background = palette.card,
                        size = 38.dp,
                        iconSize = 20.dp
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = tr("Erste Hilfe", "First Aid"),
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.inkPrimary
                    )
                    Text(
                        text = tr("12 Notfälle, Bilder & CPR", "12 Visuals, CPR & 112"),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // 5. Smart Age-Aware Recommendations ("Was jetzt für [Name] ideal ist")
        item {
            SectionHeader(
                title = tr("Empfehlungen für ${child.name}", "Recommended for ${child.name}"),
                subtitle = tr("Automatisch berechnet anhand des Alters", "Automatically calculated for baby's age"),
                actionLabel = tr("U-Heft", "Schedule"),
                onAction = { onOpenTab(1) }
            )
        }

        items(state.smartRecommendations.size) { index ->
            val rec = state.smartRecommendations[index]
            val (recAccent, recSoft) = palette.accentPair(rec.accent)
            LuxuryCard(
                onClick = {
                    if (rec.id.startsWith("next_u") || rec.id.startsWith("next_vac")) onOpenTab(1)
                    else onOpenTab(3)
                }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (rec.id.startsWith("next_")) Icons.Outlined.EventAvailable else Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = recAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    PastelBadge(text = rec.badge.get(lang), accentColor = recAccent, softBg = recSoft)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = rec.title.get(lang),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.inkPrimary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = rec.body.get(lang),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkSecondary
                )
            }
        }

        // 6. Latest Medication reminder card if medication logged recently
        if (latestMed != null) {
            item {
                LuxuryCard(
                    containerColor = palette.lavenderSoft.copy(alpha = if (palette.isDark) 0.45f else 0.55f),
                    borderColor = palette.lavender.copy(alpha = 0.28f),
                    onClick = { onOpenTab(1) }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        IconCircle(
                            icon = Icons.Outlined.Medication,
                            tint = palette.lavenderDeep,
                            background = palette.card
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr("Letzte Medikamentengabe", "Last medication given"),
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.lavenderDeep
                            )
                            Text(
                                text = "${latestMed.medicationName} · ${latestMed.dosageAmount} ${latestMed.dosageUnit}",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.inkPrimary
                            )
                            Text(
                                text = "${DateTimeUtils.formatDateTime(latestMed.timestampMillis, lang)} (${DateTimeUtils.formatRelativeAgo(latestMed.timestampMillis, lang)})",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkSecondary
                            )
                        }
                    }
                }
            }
        }

        // 7. Curated Tip Spotlight
        item {
            SectionHeader(
                title = tr("Tipp des Tages", "Daily Parent Tip"),
                actionLabel = tr("Alle Tipps", "All Tips"),
                onAction = { onOpenTab(4) }
            )
            Spacer(Modifier.height(8.dp))
            LuxuryCard(onClick = { onOpenTab(4) }) {
                Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    IconCircle(
                        icon = Icons.Outlined.TipsAndUpdates,
                        tint = palette.oatDeep,
                        background = palette.oatSoft
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        PastelBadge(
                            text = spotlightTip.category.label.get(lang),
                            accentColor = palette.oatDeep,
                            softBg = palette.oatSoft
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = spotlightTip.title.get(lang),
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.inkPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = spotlightTip.keyTakeaway.get(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkSecondary
                        )
                    }
                }
            }
        }

        // 8. Unobtrusive Play-Store-friendly Ko-fi Support Strip & Official Melock Footer
        item {
            KofiSupportStrip(compact = true)
            Spacer(Modifier.height(8.dp))
            OfficialMelockFooter()
        }
    }
}

@Composable
private fun MiniStatusPill(label: String, value: String, modifier: Modifier = Modifier) {
    val palette = LocalPastelPalette.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = palette.card.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, palette.hairline)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = palette.inkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = palette.inkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    tint: Color,
    bg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPastelPalette.current
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.hairline)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconCircle(icon = icon, tint = tint, background = bg, size = 40.dp, iconSize = 20.dp)
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = palette.inkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Interactive Diaper Quick-Picker Dialog for the Home Screen.
 * Explicitly asks whether the diaper was Wet (Pipi), Dirty (Stuhlgang), or Both before saving!
 */
@Composable
fun QuickDiaperDialog(
    onDismiss: () -> Unit,
    onSave: (kind: String, notes: String) -> Unit
) {
    val palette = LocalPastelPalette.current
    var selectedKind by remember { mutableStateOf<String?>(null) }
    var notes by remember { mutableStateOf("") }

    data class DiaperChoice(
        val kind: String,
        val title: String,
        val subtitle: String,
        val icon: ImageVector,
        val accent: Color,
        val softBg: Color
    )

    val choices = listOf(
        DiaperChoice(
            kind = "DIAPER_WET",
            title = tr("Pipi", "Wet"),
            subtitle = tr("Nasse Windel (Flüssigkeits-Check)", "Wet diaper (hydration check)"),
            icon = Icons.Outlined.WaterDrop,
            accent = palette.sageDeep,
            softBg = palette.sageSoft
        ),
        DiaperChoice(
            kind = "DIAPER_DIRTY",
            title = tr("Stuhlgang", "Dirty"),
            subtitle = tr("Nur Stuhlgang in der Windel", "Stool only"),
            icon = Icons.Outlined.Spa,
            accent = palette.oatDeep,
            softBg = palette.oatSoft
        ),
        DiaperChoice(
            kind = "DIAPER_BOTH",
            title = tr("Beides (Pipi & Stuhl)", "Both (Wet & Dirty)"),
            subtitle = tr("Nasse Windel und Stuhlgang", "Both wet and dirty"),
            icon = Icons.Outlined.DoneAll,
            accent = palette.peachDeep,
            softBg = palette.peachSoft
        )
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        shape = RoundedCornerShape(28.dp),
        title = {
            Column {
                Text(
                    text = tr("Windelwechsel erfassen", "Log Diaper Change"),
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.inkPrimary
                )
                Text(
                    text = tr(
                        "Bitte wähle aus, was in der Windel war (${DateTimeUtils.formatTime(System.currentTimeMillis())} Uhr):",
                        "Select what was in the diaper (${DateTimeUtils.formatTime(System.currentTimeMillis())}):"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                choices.forEach { choice ->
                    val isSelected = selectedKind == choice.kind
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { selectedKind = choice.kind },
                        shape = RoundedCornerShape(18.dp),
                        color = if (isSelected) choice.softBg else palette.linen,
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) choice.accent else palette.hairline
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            IconCircle(
                                icon = choice.icon,
                                tint = choice.accent,
                                background = if (isSelected) palette.card else choice.softBg,
                                size = 40.dp,
                                iconSize = 20.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = choice.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isSelected) choice.accent else palette.inkPrimary
                                )
                                Text(
                                    text = choice.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.inkSecondary
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = null,
                                    tint = choice.accent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(tr("Notiz (optional, z. B. Farbe / Konsistenz)", "Note (optional, e.g. color / texture)")) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = selectedKind != null,
                onClick = { selectedKind?.let { onSave(it, notes) } },
                colors = ButtonDefaults.buttonColors(containerColor = palette.sage)
            ) {
                Text(tr("Speichern", "Save"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("Abbrechen", "Cancel"))
            }
        }
    )
}

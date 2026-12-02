/*
 * LumaNest — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Healing
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.outlined.Vaccines
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.officialmelock.lumanest.core.DateTimeUtils
import io.github.officialmelock.lumanest.core.LocalAppLanguage
import io.github.officialmelock.lumanest.core.PdfReportGenerator
import io.github.officialmelock.lumanest.core.tr
import io.github.officialmelock.lumanest.data.knowledge.ScheduleCategory
import io.github.officialmelock.lumanest.data.local.CheckupRecordEntity
import io.github.officialmelock.lumanest.data.local.GrowthEntryEntity
import io.github.officialmelock.lumanest.data.local.HealthLogEntity
import io.github.officialmelock.lumanest.data.local.IllnessEpisodeEntity
import io.github.officialmelock.lumanest.domain.ComputedScheduleItem
import io.github.officialmelock.lumanest.domain.ComputedWindowStatus
import io.github.officialmelock.lumanest.ui.LumaNestUiState
import io.github.officialmelock.lumanest.ui.components.FeverTimelineChart
import io.github.officialmelock.lumanest.ui.components.GrowthWeightChart
import io.github.officialmelock.lumanest.ui.components.IconCircle
import io.github.officialmelock.lumanest.ui.components.LuxuryCard
import io.github.officialmelock.lumanest.ui.components.PastelBadge
import io.github.officialmelock.lumanest.ui.components.SectionHeader
import io.github.officialmelock.lumanest.ui.theme.LocalPastelPalette
import java.time.LocalDate

@Composable
fun HealthScreen(
    state: LumaNestUiState,
    bottomPadding: Dp,
    initialSubTab: Int = 0,
    onAddEpisode: (IllnessEpisodeEntity) -> Unit,
    onCloseEpisode: (IllnessEpisodeEntity) -> Unit,
    onDeleteEpisode: (IllnessEpisodeEntity) -> Unit,
    onAddHealthLog: (HealthLogEntity) -> Unit,
    onDeleteHealthLog: (HealthLogEntity) -> Unit,
    onSaveCheckup: (CheckupRecordEntity) -> Unit,
    onResetCheckup: (Long, String) -> Unit,
    onAddGrowth: (GrowthEntryEntity) -> Unit,
    onDeleteGrowth: (GrowthEntryEntity) -> Unit
) {
    val palette = LocalPastelPalette.current
    val lang = LocalAppLanguage.current
    val context = LocalContext.current
    val child = state.activeChild ?: return

    var subTab by remember(initialSubTab) { mutableIntStateOf(initialSubTab) }
    var scheduleFilter by remember { mutableIntStateOf(0) } // 0 = U-Heft, 1 = STIKO Vaccines

    var showTempDialog by remember { mutableStateOf(false) }
    var showMedDialog by remember { mutableStateOf(false) }
    var showEpisodeDialog by remember { mutableStateOf(false) }
    var showGrowthDialog by remember { mutableStateOf(false) }
    var selectedScheduleItem by remember { mutableStateOf<ComputedScheduleItem?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        // Header + PDF Export action
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tr("Gesundheit & U-Heft", "Health & Checkups"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.inkPrimary
                )
                Text(
                    text = tr(
                        "Krankheiten, exakte Medizin-Zeiten & Vorsorge für ${child.name}",
                        "Illness logs, exact medicine times & checkups for ${child.name}"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary
                )
            }
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable {
                        val res = PdfReportGenerator.generateAndSharePediatricianReport(
                            context = context,
                            child = child,
                            episodes = state.illnessEpisodes,
                            healthLogs = state.healthLogs,
                            checkups = state.checkupRecords,
                            growthEntries = state.growthEntries,
                            lang = lang
                        )
                        if (res.isFailure) {
                            Toast.makeText(
                                context,
                                if (lang.code == "de") "PDF konnte nicht erstellt werden" else "Could not create PDF",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                shape = RoundedCornerShape(16.dp),
                color = palette.sageSoft,
                border = BorderStroke(1.dp, palette.sage.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, tint = palette.sageDeep, modifier = Modifier.size(16.dp))
                    Text(
                        text = tr("Arzt-PDF", "PDF"),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.sageDeep
                    )
                }
            }
        }

        // Clean 3-tab Pastel Segmented Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(palette.linen)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf(
                0 to tr("Medizin", "Health"),
                1 to tr("U-Heft", "Checkups"),
                2 to tr("Wachstum", "Growth")
            ).forEach { (idx, label) ->
                val selected = subTab == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) palette.card else Color.Transparent)
                        .clickable { subTab = idx }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) palette.inkPrimary else palette.inkSecondary,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        when (subTab) {
            0 -> IllnessAndMedicationTab(
                state = state,
                bottomPadding = bottomPadding,
                onOpenTempDialog = { showTempDialog = true },
                onOpenMedDialog = { showMedDialog = true },
                onOpenEpisodeDialog = { showEpisodeDialog = true },
                onCloseEpisode = onCloseEpisode,
                onDeleteEpisode = onDeleteEpisode,
                onDeleteLog = onDeleteHealthLog
            )
            1 -> CheckupsAndVaccinesTab(
                items = state.evaluatedSchedule,
                bottomPadding = bottomPadding,
                filter = scheduleFilter,
                onFilterChange = { scheduleFilter = it },
                onSelectItem = { selectedScheduleItem = it }
            )
            2 -> GrowthTab(
                state = state,
                bottomPadding = bottomPadding,
                onAddGrowthClick = { showGrowthDialog = true },
                onDeleteGrowth = onDeleteGrowth
            )
        }
    }

    if (showTempDialog) {
        AddTemperatureDialog(
            childId = child.id,
            onDismiss = { showTempDialog = false },
            onSave = {
                onAddHealthLog(it)
                showTempDialog = false
            }
        )
    }

    if (showMedDialog) {
        AddMedicationDialog(
            childId = child.id,
            onDismiss = { showMedDialog = false },
            onSave = {
                onAddHealthLog(it)
                showMedDialog = false
            }
        )
    }

    if (showEpisodeDialog) {
        AddIllnessEpisodeDialog(
            childId = child.id,
            onDismiss = { showEpisodeDialog = false },
            onSave = {
                onAddEpisode(it)
                showEpisodeDialog = false
            }
        )
    }

    if (showGrowthDialog) {
        AddGrowthDialog(
            childId = child.id,
            onDismiss = { showGrowthDialog = false },
            onSave = {
                onAddGrowth(it)
                showGrowthDialog = false
            }
        )
    }

    selectedScheduleItem?.let { item ->
        ScheduleItemDetailDialog(
            childId = child.id,
            computed = item,
            onDismiss = { selectedScheduleItem = null },
            onSave = { rec ->
                onSaveCheckup(rec)
                selectedScheduleItem = null
            },
            onReset = {
                onResetCheckup(child.id, item.item.code)
                selectedScheduleItem = null
            }
        )
    }
}

@Composable
private fun IllnessAndMedicationTab(
    state: LumaNestUiState,
    bottomPadding: Dp,
    onOpenTempDialog: () -> Unit,
    onOpenMedDialog: () -> Unit,
    onOpenEpisodeDialog: () -> Unit,
    onCloseEpisode: (IllnessEpisodeEntity) -> Unit,
    onDeleteEpisode: (IllnessEpisodeEntity) -> Unit,
    onDeleteLog: (HealthLogEntity) -> Unit
) {
    val palette = LocalPastelPalette.current
    val lang = LocalAppLanguage.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Quick Action buttons for Temp, Med, Illness Episode
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onOpenTempDialog,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.peach),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.Thermostat, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(tr("Fieber", "Temp"), style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false)
                }
                Button(
                    onClick = onOpenMedDialog,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.lavender),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.Medication, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(tr("Medizin", "Meds"), style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false)
                }
                OutlinedButton(
                    onClick = onOpenEpisodeDialog,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, palette.sage),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.Healing, contentDescription = null, tint = palette.sageDeep, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(tr("Verlauf", "Illness"), style = MaterialTheme.typography.labelMedium, color = palette.sageDeep, maxLines = 1, softWrap = false)
                }
            }
        }

        // Interactive Fever & Med Curve Chart
        if (state.healthLogs.any { it.type == "TEMPERATURE" }) {
            item {
                FeverTimelineChart(logs = state.healthLogs)
            }
        }

        // Illness Episodes section
        if (state.illnessEpisodes.isNotEmpty()) {
            item {
                SectionHeader(title = tr("Krankheitsverläufe", "Illness Episodes"))
            }
            items(state.illnessEpisodes, key = { "ep_${it.id}" }) { ep ->
                val isActive = ep.endTimeMillis == null
                LuxuryCard(
                    containerColor = if (isActive) palette.coralSoft.copy(alpha = if (palette.isDark) 0.4f else 0.55f) else palette.card,
                    borderColor = if (isActive) palette.coralAlert.copy(alpha = 0.35f) else palette.hairline
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PastelBadge(
                            text = if (isActive) tr("Aktiv", "Active") else tr("Überstanden", "Recovered"),
                            accentColor = if (isActive) palette.coralAlert else palette.sageDeep,
                            softBg = if (isActive) palette.card else palette.sageSoft
                        )
                        Row {
                            if (isActive) {
                                TextButton(onClick = { onCloseEpisode(ep) }) {
                                    Text(tr("Genesen ✓", "Recovered ✓"), color = palette.sageDeep)
                                }
                            }
                            IconButton(onClick = { onDeleteEpisode(ep) }, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = palette.inkMuted, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    Text(text = ep.title, style = MaterialTheme.typography.titleMedium, color = palette.inkPrimary)
                    Text(
                        text = tr(
                            "Beginn: ${DateTimeUtils.formatDateTime(ep.startTimeMillis, lang)}",
                            "Started: ${DateTimeUtils.formatDateTime(ep.startTimeMillis, lang)}"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkSecondary
                    )
                    if (ep.symptoms.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${tr("Symptome", "Symptoms")}: ${ep.symptoms}",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkPrimary
                        )
                    }
                    if (ep.notes.isNotBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(text = ep.notes, style = MaterialTheme.typography.bodySmall, color = palette.inkMuted)
                    }
                }
            }
        }

        // Exact Timestamped Medication & Temperature Log
        item {
            SectionHeader(
                title = tr("Zeitgenaues Protokoll", "Timestamped Log"),
                subtitle = tr("Jede Gabe & Temperatur exakt mit Datum & Uhrzeit", "Every dose & temperature with exact date & time")
            )
        }

        if (state.healthLogs.isEmpty()) {
            item {
                LuxuryCard(containerColor = palette.linen) {
                    Text(
                        text = tr(
                            "Noch keine Einträge — tippe oben auf „Fieber“ oder „Medizin“, um Uhrzeit, Wirkstoff und Dosis sicher festzuhalten.",
                            "No entries yet — tap 'Temp' or 'Medicine' above to record exact times, active ingredients, and dosages."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.inkSecondary
                    )
                }
            }
        } else {
            items(state.healthLogs, key = { "log_${it.id}" }) { log ->
                val isTemp = log.type == "TEMPERATURE"
                val tempVal = log.temperatureCelsius ?: 0f
                val badgeAccent = when {
                    isTemp && tempVal >= 38.5f -> palette.coralAlert
                    isTemp && tempVal >= 37.8f -> palette.oatDeep
                    isTemp -> palette.sageDeep
                    else -> palette.lavenderDeep
                }
                val badgeSoft = when {
                    isTemp && tempVal >= 38.5f -> palette.coralSoft
                    isTemp && tempVal >= 37.8f -> palette.oatSoft
                    isTemp -> palette.sageSoft
                    else -> palette.lavenderSoft
                }

                LuxuryCard(contentPadding = PaddingValues(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        IconCircle(
                            icon = if (isTemp) Icons.Outlined.Thermostat else Icons.Outlined.Medication,
                            tint = badgeAccent,
                            background = badgeSoft,
                            size = 40.dp,
                            iconSize = 20.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isTemp) "${"%.1f".format(tempVal)} °C"
                                    else log.medicationName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.inkPrimary
                                )
                                PastelBadge(
                                    text = DateTimeUtils.formatTime(log.timestampMillis),
                                    accentColor = badgeAccent,
                                    softBg = badgeSoft
                                )
                            }
                            Text(
                                text = "${DateTimeUtils.formatDateTime(log.timestampMillis, lang)} · ${DateTimeUtils.formatRelativeAgo(log.timestampMillis, lang)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.inkMuted
                            )
                            if (!isTemp) {
                                Spacer(Modifier.height(4.dp))
                                val ingPart = if (log.activeIngredient.isNotBlank()) " (${log.activeIngredient})" else ""
                                Text(
                                    text = "${tr("Dosis", "Dose")}: ${log.dosageAmount} ${log.dosageUnit}$ingPart",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.inkPrimary
                                )
                                log.nextDoseTimeMillis?.let { nextMs ->
                                    Text(
                                        text = "${tr("Nächste mögliche Gabe ab", "Next eligible dose")}: ${DateTimeUtils.formatDateTime(nextMs, lang)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.lavenderDeep
                                    )
                                }
                            }
                            if (log.notes.isNotBlank()) {
                                Spacer(Modifier.height(3.dp))
                                Text(text = log.notes, style = MaterialTheme.typography.bodySmall, color = palette.inkSecondary)
                            }
                        }
                        IconButton(onClick = { onDeleteLog(log) }, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = palette.inkMuted, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CheckupsAndVaccinesTab(
    items: List<ComputedScheduleItem>,
    bottomPadding: Dp,
    filter: Int,
    onFilterChange: (Int) -> Unit,
    onSelectItem: (ComputedScheduleItem) -> Unit
) {
    val palette = LocalPastelPalette.current
    val lang = LocalAppLanguage.current
    val targetCat = if (filter == 0) ScheduleCategory.U_CHECKUP else ScheduleCategory.VACCINATION
    val filtered = items.filter { it.item.category == targetCat }
    val doneCount = filtered.count { it.status == ComputedWindowStatus.DONE }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = filter == 0,
                    onClick = { onFilterChange(0) },
                    label = { Text(tr("Gelbes U-Heft (U1–U9)", "U-Checkups (U1–U9)"), maxLines = 1, softWrap = false) },
                    leadingIcon = { Icon(Icons.Outlined.EventAvailable, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                FilterChip(
                    selected = filter == 1,
                    onClick = { onFilterChange(1) },
                    label = { Text(tr("STIKO-Impfungen", "STIKO Vaccines"), maxLines = 1, softWrap = false) },
                    leadingIcon = { Icon(Icons.Outlined.Vaccines, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = tr(
                    "$doneCount von ${filtered.size} erledigt · Zeiträume automatisch ab Geburtsdatum berechnet (Antippen zum Abhaken).",
                    "$doneCount of ${filtered.size} completed · Windows auto-calculated from birth date (tap any item to update)."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkSecondary
            )
        }

        items(filtered, key = { it.item.code }) { computed ->
            val (statusLabel, accent, soft) = when (computed.status) {
                ComputedWindowStatus.DONE -> Triple(tr("Erledigt ✓", "Done ✓"), palette.sageDeep, palette.sageSoft)
                ComputedWindowStatus.DUE_NOW -> Triple(tr("Jetzt ideal!", "Ideal now!"), palette.peachDeep, palette.peachSoft)
                ComputedWindowStatus.OVERDUE -> Triple(tr("Fällig / Prüfen", "Check / Due"), palette.coralAlert, palette.coralSoft)
                ComputedWindowStatus.UPCOMING_SOON -> Triple(tr("In ${computed.daysUntilStart} Tagen", "In ${computed.daysUntilStart}d"), palette.oatDeep, palette.oatSoft)
                ComputedWindowStatus.SKIPPED -> Triple(tr("Übersprungen", "Skipped"), palette.inkMuted, palette.linen)
                ComputedWindowStatus.FUTURE -> Triple(tr("Geplant", "Upcoming"), palette.lavenderDeep, palette.lavenderSoft)
            }
            val startStr = DateTimeUtils.formatDate(computed.recommendedStartEpochDay, lang)
            val endStr = DateTimeUtils.formatDate(computed.recommendedEndEpochDay, lang)

            LuxuryCard(
                onClick = { onSelectItem(computed) },
                borderColor = if (computed.status == ComputedWindowStatus.DUE_NOW) palette.peach.copy(alpha = 0.5f) else palette.hairline
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = computed.item.ageLabel.get(lang),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.inkSecondary
                    )
                    PastelBadge(text = statusLabel, accentColor = accent, softBg = soft)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = computed.item.title.get(lang),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.inkPrimary
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = tr("Optimaler Zeitraum: $startStr – $endStr", "Recommended window: $startStr – $endStr"),
                    style = MaterialTheme.typography.labelMedium,
                    color = accent
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = computed.item.summary.get(lang),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary
                )
                computed.record?.completedDateEpochDay?.let { doneDay ->
                    Spacer(Modifier.height(6.dp))
                    val batchText = if (computed.record.batchNumber.isNotBlank()) " · Charge: ${computed.record.batchNumber}" else ""
                    Text(
                        text = "✓ ${tr("Durchgeführt am", "Completed on")} ${DateTimeUtils.formatDate(doneDay, lang)}$batchText",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.sageDeep
                    )
                }
            }
        }
    }
}

@Composable
private fun GrowthTab(
    state: LumaNestUiState,
    bottomPadding: Dp,
    onAddGrowthClick: () -> Unit,
    onDeleteGrowth: (GrowthEntryEntity) -> Unit
) {
    val palette = LocalPastelPalette.current
    val lang = LocalAppLanguage.current
    val child = state.activeChild ?: return

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Button(
                onClick = onAddGrowthClick,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = palette.sage),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(tr("Neue Messung eintragen", "Log Weight / Height"))
            }
        }

        item {
            GrowthWeightChart(
                birthWeightGrams = child.birthWeightGrams,
                birthEpochDay = child.birthDateEpochDay,
                entries = state.growthEntries
            )
        }

        item {
            LuxuryCard(containerColor = palette.sageSoft.copy(alpha = if (palette.isDark) 0.4f else 0.55f)) {
                Text(
                    text = tr("Geburtsmaße · ${DateTimeUtils.formatDate(child.birthDateEpochDay, lang)}", "Birth Measurements · ${DateTimeUtils.formatDate(child.birthDateEpochDay, lang)}"),
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.sageDeep
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${child.birthWeightGrams} g   ·   ${child.birthHeightCm} cm   ·   ${tr("Kopfumfang", "Head")}: ${child.birthHeadCm} cm",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkPrimary
                )
            }
        }

        items(state.growthEntries.reversed(), key = { "gr_${it.id}" }) { entry ->
            LuxuryCard(contentPadding = PaddingValues(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconCircle(
                        icon = Icons.Outlined.MonitorWeight,
                        tint = palette.sageDeep,
                        background = palette.sageSoft,
                        size = 40.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = DateTimeUtils.formatDate(entry.dateEpochDay, lang),
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.inkPrimary
                        )
                        val parts = buildList {
                            entry.weightGrams?.let { add("$it g (${"%.2f".format(it / 1000f)} kg)") }
                            entry.heightCm?.let { add("${"%.1f".format(it)} cm") }
                            entry.headCircumferenceCm?.let { add("${tr("Kopf", "Head")}: ${"%.1f".format(it)} cm") }
                        }
                        Text(
                            text = parts.joinToString("  ·  ").ifBlank { "—" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.inkSecondary
                        )
                        if (entry.note.isNotBlank()) {
                            Text(text = entry.note, style = MaterialTheme.typography.bodySmall, color = palette.inkMuted)
                        }
                    }
                    IconButton(onClick = { onDeleteGrowth(entry) }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = palette.inkMuted, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun AddTemperatureDialog(
    childId: Long,
    onDismiss: () -> Unit,
    onSave: (HealthLogEntity) -> Unit
) {
    val palette = LocalPastelPalette.current
    val lang = LocalAppLanguage.current
    var tempText by remember { mutableStateOf("37.5") }
    var offsetMinutes by remember { mutableIntStateOf(0) } // 0 = now, -15, -30, -60
    var notes by remember { mutableStateOf("") }
    val timestampMs = System.currentTimeMillis() - offsetMinutes * 60_000L

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        shape = RoundedCornerShape(28.dp),
        title = { Text(tr("Temperatur erfassen", "Log Temperature"), style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = tempText,
                    onValueChange = { tempText = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                    label = { Text(tr("Temperatur (°C)", "Temperature (°C)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("36.8", "37.8", "38.5", "39.2").forEach { quick ->
                        FilterChip(
                            selected = tempText == quick,
                            onClick = { tempText = quick },
                            label = { Text("$quick°") }
                        )
                    }
                }
                Text(
                    text = "${tr("Zeitpunkt", "Time")}: ${DateTimeUtils.formatDateTime(timestampMs, lang)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.inkSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0 to tr("Jetzt", "Now"), 15 to "-15m", 30 to "-30m", 60 to "-1h").forEach { (mins, lbl) ->
                        FilterChip(
                            selected = offsetMinutes == mins,
                            onClick = { offsetMinutes = mins },
                            label = { Text(lbl) }
                        )
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(tr("Notiz (z. B. rektal, Ohr, unruhig)", "Notes (e.g. rectal, ear, sleepy)")) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val temp = tempText.replace(',', '.').toFloatOrNull()?.coerceIn(34.0f, 43.0f) ?: 37.0f
                    onSave(
                        HealthLogEntity(
                            childId = childId,
                            timestampMillis = System.currentTimeMillis() - offsetMinutes * 60_000L,
                            type = "TEMPERATURE",
                            temperatureCelsius = temp,
                            notes = notes.trim()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = palette.peach)
            ) { Text(tr("Speichern", "Save")) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(tr("Abbrechen", "Cancel")) }
        }
    )
}

@Composable
fun AddMedicationDialog(
    childId: Long,
    onDismiss: () -> Unit,
    onSave: (HealthLogEntity) -> Unit
) {
    val palette = LocalPastelPalette.current
    val lang = LocalAppLanguage.current
    var medName by remember { mutableStateOf("") }
    var activeIngredient by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("2.5") }
    var unit by remember { mutableStateOf("ml") }
    var offsetMinutes by remember { mutableIntStateOf(0) }
    var nextHours by remember { mutableIntStateOf(6) } // 0 = none, 4h, 6h, 8h
    var notes by remember { mutableStateOf("") }

    val givenTimeMs = System.currentTimeMillis() - offsetMinutes * 60_000L

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        shape = RoundedCornerShape(28.dp),
        title = { Text(tr("Medikament zeitgenau eintragen", "Log Medication & Exact Time"), style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Quick common baby medication templates
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        Triple("Paracetamol", "Paracetamol", "Zäpfchen"),
                        Triple("Ibuprofen Saft", "Ibuprofen", "ml"),
                        Triple("Vitamin D", "Colecalciferol", "Tropfen")
                    ).forEach { (n, ing, u) ->
                        FilterChip(
                            selected = medName == n,
                            onClick = {
                                medName = n
                                activeIngredient = ing
                                unit = u
                            },
                            label = { Text(n, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                OutlinedTextField(
                    value = medName,
                    onValueChange = { medName = it },
                    label = { Text(tr("Medikament / Präparat", "Medication name")) },
                    placeholder = { Text(tr("z. B. Nurofen Saft, Ben-u-ron …", "e.g. Paracetamol, Ibuprofen…")) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = activeIngredient,
                    onValueChange = { activeIngredient = it },
                    label = { Text(tr("Wirkstoff (optional)", "Active ingredient (optional)")) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dosage,
                        onValueChange = { dosage = it },
                        label = { Text(tr("Menge", "Amount")) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text(tr("Einheit", "Unit")) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("ml", "mg", tr("Zäpfchen", "supp."), tr("Tropfen", "drops")).forEach { u ->
                        FilterChip(selected = unit == u, onClick = { unit = u }, label = { Text(u) })
                    }
                }
                Text(
                    text = "${tr("Verabreicht am", "Given at")}: ${DateTimeUtils.formatDateTime(givenTimeMs, lang)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.inkSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0 to tr("Jetzt", "Now"), 15 to "-15m", 30 to "-30m", 60 to "-1h").forEach { (m, l) ->
                        FilterChip(selected = offsetMinutes == m, onClick = { offsetMinutes = m }, label = { Text(l) })
                    }
                }
                Text(
                    text = tr("Mindestabstand nächste Gabe", "Next dose interval"),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.inkSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0 to tr("Keiner", "None"), 4 to "4h", 6 to "6h", 8 to "8h").forEach { (h, l) ->
                        FilterChip(selected = nextHours == h, onClick = { nextHours = h }, label = { Text(l) })
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(tr("Notiz (z. B. gut eingenommen)", "Notes")) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            val defaultMed = tr("Medikament", "Medication")
            Button(
                onClick = {
                    val ts = System.currentTimeMillis() - offsetMinutes * 60_000L
                    onSave(
                        HealthLogEntity(
                            childId = childId,
                            timestampMillis = ts,
                            type = "MEDICATION",
                            medicationName = medName.trim().ifBlank { defaultMed },
                            activeIngredient = activeIngredient.trim(),
                            dosageAmount = dosage.trim().ifBlank { "1" },
                            dosageUnit = unit.trim().ifBlank { "ml" },
                            nextDoseTimeMillis = if (nextHours > 0) ts + nextHours * 3_600_000L else null,
                            notes = notes.trim()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = palette.lavender)
            ) { Text(tr("Speichern", "Save")) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(tr("Abbrechen", "Cancel")) }
        }
    )
}

@Composable
private fun AddIllnessEpisodeDialog(
    childId: Long,
    onDismiss: () -> Unit,
    onSave: (IllnessEpisodeEntity) -> Unit
) {
    val palette = LocalPastelPalette.current
    var title by remember { mutableStateOf("") }
    var symptoms by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        shape = RoundedCornerShape(28.dp),
        title = { Text(tr("Krankheit festhalten", "Log Illness Episode"), style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(tr("Bezeichnung", "Title")) },
                    placeholder = { Text(tr("z. B. Erkältung, Dreitagefieber, Zahnen", "e.g. Cold, Ear infection, Roseola")) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = symptoms,
                    onValueChange = { symptoms = it },
                    label = { Text(tr("Symptome", "Symptoms")) },
                    placeholder = { Text(tr("z. B. Schnupfen, Husten, müde, Fieber", "e.g. Runny nose, cough, fever")) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(tr("Notizen / Arzt-Hinweis", "Notes / Doctor advice")) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            val defaultIllness = tr("Krankheitsverlauf", "Illness")
            Button(
                onClick = {
                    onSave(
                        IllnessEpisodeEntity(
                            childId = childId,
                            title = title.trim().ifBlank { defaultIllness },
                            symptoms = symptoms.trim(),
                            startTimeMillis = System.currentTimeMillis(),
                            notes = notes.trim()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = palette.sage)
            ) { Text(tr("Starten", "Start")) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(tr("Abbrechen", "Cancel")) }
        }
    )
}

@Composable
private fun AddGrowthDialog(
    childId: Long,
    onDismiss: () -> Unit,
    onSave: (GrowthEntryEntity) -> Unit
) {
    val palette = LocalPastelPalette.current
    var weightText by remember { mutableStateOf("") }
    var heightText by remember { mutableStateOf("") }
    var headText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        shape = RoundedCornerShape(28.dp),
        title = { Text(tr("Wachstum eintragen", "Add Growth Measurement"), style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it.filter { c -> c.isDigit() } },
                    label = { Text(tr("Gewicht in Gramm (z. B. 6250)", "Weight in grams (e.g. 6250)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = heightText,
                    onValueChange = { heightText = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                    label = { Text(tr("Körpergröße in cm (z. B. 64.5)", "Height in cm (e.g. 64.5)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = headText,
                    onValueChange = { headText = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                    label = { Text(tr("Kopfumfang in cm (optional)", "Head circumference cm (optional)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(tr("Notiz (z. B. bei U4 gemessen)", "Note (e.g. at U4 checkup)")) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val w = weightText.toIntOrNull()
                    val h = heightText.replace(',', '.').toFloatOrNull()
                    val hc = headText.replace(',', '.').toFloatOrNull()
                    if (w != null || h != null || hc != null) {
                        onSave(
                            GrowthEntryEntity(
                                childId = childId,
                                dateEpochDay = LocalDate.now().toEpochDay(),
                                weightGrams = w,
                                heightCm = h,
                                headCircumferenceCm = hc,
                                note = note.trim()
                            )
                        )
                    } else {
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = palette.sage)
            ) { Text(tr("Speichern", "Save")) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(tr("Abbrechen", "Cancel")) }
        }
    )
}

@Composable
private fun ScheduleItemDetailDialog(
    childId: Long,
    computed: ComputedScheduleItem,
    onDismiss: () -> Unit,
    onSave: (CheckupRecordEntity) -> Unit,
    onReset: () -> Unit
) {
    val palette = LocalPastelPalette.current
    val lang = LocalAppLanguage.current
    var doctor by remember { mutableStateOf(computed.record?.doctorName ?: "") }
    var batch by remember { mutableStateOf(computed.record?.batchNumber ?: "") }
    var notes by remember { mutableStateOf(computed.record?.notes ?: "") }
    val isVaccine = computed.item.category == ScheduleCategory.VACCINATION

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        shape = RoundedCornerShape(28.dp),
        title = {
            Column {
                Text(text = computed.item.title.get(lang), style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "${tr("Ideal", "Ideal")}: ${DateTimeUtils.formatDate(computed.recommendedStartEpochDay, lang)} – ${DateTimeUtils.formatDate(computed.recommendedEndEpochDay, lang)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.sageDeep
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = computed.item.details.get(lang),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkSecondary
                )
                OutlinedTextField(
                    value = doctor,
                    onValueChange = { doctor = it },
                    label = { Text(tr("Kinderarzt / Praxis (optional)", "Pediatrician (optional)")) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                if (isVaccine) {
                    OutlinedTextField(
                        value = batch,
                        onValueChange = { batch = it },
                        label = { Text(tr("Impf-Chargennummer / Lot (optional)", "Vaccine Lot / Batch # (optional)")) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(tr("Ergebnisse & Notizen", "Findings & Notes")) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        CheckupRecordEntity(
                            id = computed.record?.id ?: 0L,
                            childId = childId,
                            scheduleCode = computed.item.code,
                            category = computed.item.category.name,
                            status = "DONE",
                            completedDateEpochDay = computed.record?.completedDateEpochDay ?: LocalDate.now().toEpochDay(),
                            doctorName = doctor.trim(),
                            batchNumber = batch.trim(),
                            notes = notes.trim()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = palette.sage)
            ) {
                Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text(tr("Als erledigt markieren", "Mark Completed"))
            }
        },
        dismissButton = {
            Row {
                if (computed.record != null) {
                    TextButton(onClick = onReset) {
                        Text(tr("Zurücksetzen", "Reset"), color = palette.coralAlert)
                    }
                }
                TextButton(onClick = onDismiss) { Text(tr("Schließen", "Close")) }
            }
        }
    )
}

/*
 * LumaNest — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.BabyChangingStation
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LocalDrink
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import io.github.officialmelock.lumanest.core.AppLanguage
import io.github.officialmelock.lumanest.core.DateTimeUtils
import io.github.officialmelock.lumanest.core.LocalAppLanguage
import io.github.officialmelock.lumanest.core.tr
import io.github.officialmelock.lumanest.data.knowledge.AgeFeedingGuideline
import io.github.officialmelock.lumanest.data.knowledge.FeedingGuideCatalog
import io.github.officialmelock.lumanest.data.local.CareLogEntity
import io.github.officialmelock.lumanest.data.local.FeedingEntryEntity
import io.github.officialmelock.lumanest.ui.LumaNestUiState
import io.github.officialmelock.lumanest.ui.components.IconCircle
import io.github.officialmelock.lumanest.ui.components.LuxuryCard
import io.github.officialmelock.lumanest.ui.components.PastelBadge
import io.github.officialmelock.lumanest.ui.components.SectionHeader
import io.github.officialmelock.lumanest.ui.theme.LocalPastelPalette
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun FeedingScreen(
    state: LumaNestUiState,
    bottomPadding: Dp,
    onStartOrSwitchNursing: (String) -> Unit,
    onStopAndSaveNursing: () -> Unit,
    onCancelNursing: () -> Unit,
    onAddFeeding: (FeedingEntryEntity) -> Unit,
    onDeleteFeeding: (FeedingEntryEntity) -> Unit,
    onConfigureFeedingAlarm: (Boolean, Int, Long?, Boolean) -> Unit,
    onToggleSleepTimer: () -> Unit,
    onQuickDiaper: (String) -> Unit,
    onDeleteCareLog: (CareLogEntity) -> Unit
) {
    val palette = LocalPastelPalette.current
    val lang = LocalAppLanguage.current
    val context = LocalContext.current
    val child = state.activeChild ?: return

    var showBottleDialog by remember { mutableStateOf(false) }
    var showSolidsDialog by remember { mutableStateOf(false) }
    var showAllStagesDialog by remember { mutableStateOf(false) }

    val ageDays = (LocalDate.now().toEpochDay() - child.birthDateEpochDay).coerceAtLeast(0L)
    val ageMonths = ageDays / 30.4375
    val ageGuideline = remember(ageMonths) { FeedingGuideCatalog.forAgeMonths(ageMonths) }

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(state.prefs.feedingAlarmEnabled, state.prefs.feedingAlarmNextEpochMillis) {
        while (state.prefs.feedingAlarmEnabled) {
            nowMillis = System.currentTimeMillis()
            delay(15_000L)
        }
    }

    val notifPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            onConfigureFeedingAlarm(true, state.prefs.feedingAlarmIntervalMinutes, null, state.prefs.feedingAlarmAutoReset)
        } else {
            Toast.makeText(
                context,
                if (lang == AppLanguage.DE) "Benachrichtigungen benötigt für den Fütterungs-Alarm" else "Notification permission needed for feeding alarm",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun enableAlarmWithInterval(intervalMin: Int, autoReset: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            onConfigureFeedingAlarm(true, intervalMin, null, autoReset)
            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            onConfigureFeedingAlarm(true, intervalMin, null, autoReset)
        }
    }

    val startOfTodayMs = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val todaysFeeds = state.feedingEntries.filter { it.timestampMillis >= startOfTodayMs }
    val todayMl = todaysFeeds.sumOf { it.amountMl }
    val todayNurseMin = todaysFeeds.sumOf { it.durationSeconds } / 60
    val todaySolids = todaysFeeds.count { it.type == "SOLID_FOOD" }
    val todayDiapers = state.careLogs.count { it.startTimeMillis >= startOfTodayMs && it.kind.startsWith("DIAPER") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        // Header
        item {
            Column {
                Text(
                    text = tr("Ernährung & Alltag", "Feeding & Daily Care"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.inkPrimary
                )
                Text(
                    text = tr(
                        "Stillen, Fläschchen, Beikost, Schlaf & Windeln für ${child.name}",
                        "Nursing, bottles, solids, naps & diapers for ${child.name}"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary
                )
            }
        }

        // Today's Glance Summary Strip
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TodayMetricBox(
                    value = "$todayMl ml",
                    label = tr("Flasche heute", "Bottle today"),
                    accent = palette.sageDeep,
                    bg = palette.sageSoft,
                    modifier = Modifier.weight(1f)
                )
                TodayMetricBox(
                    value = "${todayNurseMin}m",
                    label = tr("Stillzeit", "Nursing"),
                    accent = palette.peachDeep,
                    bg = palette.peachSoft,
                    modifier = Modifier.weight(1f)
                )
                TodayMetricBox(
                    value = "$todaySolids",
                    label = tr("Beikost", "Solids"),
                    accent = palette.oatDeep,
                    bg = palette.oatSoft,
                    modifier = Modifier.weight(1f)
                )
                TodayMetricBox(
                    value = "$todayDiapers",
                    label = tr("Windeln", "Diapers"),
                    accent = palette.lavenderDeep,
                    bg = palette.lavenderSoft,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Next Feeding Alarm Card (100% Offline Local AlarmManager)
        item {
            val alarmOn = state.prefs.feedingAlarmEnabled
            val intervalMin = state.prefs.feedingAlarmIntervalMinutes
            val nextMs = state.prefs.feedingAlarmNextEpochMillis
            val autoReset = state.prefs.feedingAlarmAutoReset
            val remainingMin = if (alarmOn && nextMs > nowMillis) ((nextMs - nowMillis) / 60_000L).toInt() else 0
            val nextClockStr = if (alarmOn && nextMs > 0L) {
                val fmt = DateTimeFormatter.ofPattern("HH:mm")
                Instant.ofEpochMilli(nextMs).atZone(ZoneId.systemDefault()).format(fmt)
            } else ""

            LuxuryCard(
                containerColor = if (alarmOn) palette.oatSoft.copy(alpha = if (palette.isDark) 0.45f else 0.72f) else palette.card,
                borderColor = if (alarmOn) palette.oat.copy(alpha = 0.50f) else palette.hairline
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconCircle(
                        icon = Icons.Outlined.Alarm,
                        tint = palette.oatDeep,
                        background = if (alarmOn) palette.card else palette.oatSoft,
                        size = 40.dp,
                        iconSize = 20.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr("Fütterungs-Alarm", "Next Feeding Alarm"),
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.inkPrimary
                        )
                        Text(
                            text = when {
                                !alarmOn -> tr("Offline-Erinnerung für nächste Mahlzeit", "Offline reminder for next feeding")
                                remainingMin > 0 -> {
                                    val h = remainingMin / 60
                                    val m = remainingMin % 60
                                    val dur = if (h > 0) "${h}h ${m}m" else "${m}m"
                                    tr("In $dur · um $nextClockStr Uhr", "In $dur · at $nextClockStr")
                                }
                                else -> tr("Fütterungszeit erreicht ($nextClockStr Uhr)", "Feeding time reached ($nextClockStr)")
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (alarmOn) palette.oatDeep else palette.inkSecondary
                        )
                    }
                    Switch(
                        checked = alarmOn,
                        onCheckedChange = { on ->
                            if (on) {
                                enableAlarmWithInterval(intervalMin, autoReset)
                            } else {
                                onConfigureFeedingAlarm(false, intervalMin, null, autoReset)
                            }
                        }
                    )
                }

                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(
                        120 to tr("2 Std.", "2h"),
                        150 to tr("2,5 Std.", "2.5h"),
                        180 to tr("3 Std.", "3h"),
                        210 to tr("3,5 Std.", "3.5h"),
                        240 to tr("4 Std.", "4h")
                    ).forEach { (mins, lbl) ->
                        FilterChip(
                            selected = intervalMin == mins,
                            onClick = { enableAlarmWithInterval(mins, autoReset) },
                            label = { Text(lbl, style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false) }
                        )
                    }
                    FilterChip(
                        selected = autoReset,
                        onClick = {
                            if (alarmOn) {
                                enableAlarmWithInterval(intervalMin, !autoReset)
                            } else {
                                onConfigureFeedingAlarm(false, intervalMin, null, !autoReset)
                            }
                        },
                        label = { Text(tr("Auto-Reset", "Auto-Reset"), style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false) }
                    )
                }
            }
        }

        // Age-Tailored Nutrition & Feeding Amounts Guide (auto-matched to child's exact age!)
        item {
            LuxuryCard(
                containerColor = palette.sageSoft.copy(alpha = if (palette.isDark) 0.42f else 0.64f),
                borderColor = palette.sage.copy(alpha = 0.35f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PastelBadge(
                        text = ageGuideline.stageTitle.get(lang),
                        accentColor = palette.sageDeep,
                        softBg = palette.card
                    )
                    TextButton(
                        onClick = { showAllStagesDialog = true },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Icon(Icons.Outlined.MenuBook, contentDescription = null, tint = palette.sageDeep, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(tr("Alle Alter", "All Ages"), color = palette.sageDeep, maxLines = 1, softWrap = false)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = tr("Empfehlung für ${child.name} (aktuelles Alter)", "Feeding Guide for ${child.name}'s Age"),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.inkPrimary
                )
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        color = palette.card
                    ) {
                        Column(Modifier.padding(10.dp)) {
                            Text(tr("Wann / Rhythmus", "Timing / Rhythm"), style = MaterialTheme.typography.labelSmall, color = palette.sageDeep)
                            Spacer(Modifier.height(2.dp))
                            Text(ageGuideline.rhythmLabel.get(lang), style = MaterialTheme.typography.labelLarge, color = palette.inkPrimary)
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        color = palette.card
                    ) {
                        Column(Modifier.padding(10.dp)) {
                            Text(tr("Menge pro Mahlzeit", "Amount per Feed"), style = MaterialTheme.typography.labelSmall, color = palette.sageDeep)
                            Spacer(Modifier.height(2.dp))
                            Text(ageGuideline.perFeedAmount.get(lang), style = MaterialTheme.typography.labelLarge, color = palette.inkPrimary)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "${tr("Tagesbedarf", "Daily total")}: ${ageGuideline.dailyTotal.get(lang)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.sageDeep
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = ageGuideline.whatToFeed.get(lang),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkPrimary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${tr("Tipp", "Tip")}: ${ageGuideline.practicalTip.get(lang)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary
                )
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { enableAlarmWithInterval(ageGuideline.recommendedIntervalMinutes, true) },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, palette.sage),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Outlined.Alarm, contentDescription = null, tint = palette.sageDeep, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = tr(
                            "Optimalen Alarm übernehmen (${ageGuideline.recommendedIntervalMinutes / 60.0} Std.)",
                            "Set Recommended Alarm (${ageGuideline.recommendedIntervalMinutes / 60.0}h)"
                        ),
                        color = palette.sageDeep,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        // Live Breastfeeding Timer Card
        item {
            val timer = state.nursingTimer
            LuxuryCard(
                containerColor = if (timer.isRunning) palette.peachSoft.copy(alpha = if (palette.isDark) 0.5f else 0.72f) else palette.card,
                borderColor = if (timer.isRunning) palette.peach else palette.hairline
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        IconCircle(
                            icon = Icons.Outlined.Spa,
                            tint = palette.peachDeep,
                            background = if (timer.isRunning) palette.card else palette.peachSoft,
                            size = 40.dp
                        )
                        Column {
                            Text(
                                text = tr("Still-Timer", "Nursing Timer"),
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.inkPrimary
                            )
                            Text(
                                text = tr(
                                    "Letzte Seite: ${if (state.prefs.lastBreastSide == "LEFT") "Links" else "Rechts"}",
                                    "Last side: ${if (state.prefs.lastBreastSide == "LEFT") "Left" else "Right"}"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkSecondary
                            )
                        }
                    }
                    if (timer.isRunning) {
                        Text(
                            text = DateTimeUtils.formatDurationSeconds(timer.elapsedSeconds),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = palette.peachDeep
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onStartOrSwitchNursing("LEFT") },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (timer.isRunning && timer.side == "LEFT") palette.peachDeep else palette.peach
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(tr("Links", "Left"))
                    }
                    Button(
                        onClick = { onStartOrSwitchNursing("RIGHT") },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (timer.isRunning && timer.side == "RIGHT") palette.peachDeep else palette.peach
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(tr("Rechts", "Right"))
                    }
                }
                if (timer.isRunning) {
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onStopAndSaveNursing,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.sage),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(tr("Beenden & Speichern", "Stop & Save"))
                        }
                        TextButton(onClick = onCancelNursing) {
                            Text(tr("Verwerfen", "Discard"), color = palette.inkMuted)
                        }
                    }
                }
            }
        }

        // Bottle & Solids Buttons
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LuxuryCard(
                    modifier = Modifier.weight(1f),
                    containerColor = palette.sageSoft.copy(alpha = if (palette.isDark) 0.45f else 0.7f),
                    borderColor = palette.sage.copy(alpha = 0.25f),
                    contentPadding = PaddingValues(14.dp),
                    onClick = { showBottleDialog = true }
                ) {
                    IconCircle(icon = Icons.Outlined.LocalDrink, tint = palette.sageDeep, background = palette.card, size = 38.dp)
                    Spacer(Modifier.height(8.dp))
                    Text(tr("+ Fläschchen", "+ Bottle"), style = MaterialTheme.typography.titleMedium, color = palette.inkPrimary)
                    Text(tr("Pre, Muttermilch, Wasser", "Formula, Milk, Water"), style = MaterialTheme.typography.bodySmall, color = palette.inkSecondary)
                }

                LuxuryCard(
                    modifier = Modifier.weight(1f),
                    containerColor = palette.oatSoft.copy(alpha = if (palette.isDark) 0.45f else 0.75f),
                    borderColor = palette.oat.copy(alpha = 0.25f),
                    contentPadding = PaddingValues(14.dp),
                    onClick = { showSolidsDialog = true }
                ) {
                    IconCircle(icon = Icons.Outlined.Restaurant, tint = palette.oatDeep, background = palette.card, size = 38.dp)
                    Spacer(Modifier.height(8.dp))
                    Text(tr("+ Beikost & Brei", "+ Solid Food"), style = MaterialTheme.typography.titleMedium, color = palette.inkPrimary)
                    Text(tr("Zutaten & Verträglichkeit", "Foods & Allergy check"), style = MaterialTheme.typography.bodySmall, color = palette.inkSecondary)
                }
            }
        }

        // Compact Sleep Timer + Quick Diaper Row
        item {
            LuxuryCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IconCircle(
                            icon = Icons.Outlined.Bedtime,
                            tint = palette.lavenderDeep,
                            background = palette.lavenderSoft,
                            size = 38.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tr("Schlaf & Windeln", "Sleep & Diapers"), style = MaterialTheme.typography.titleMedium, color = palette.inkPrimary)
                            Text(
                                text = if (state.sleepTimer.isRunning)
                                    "${tr("Schläft seit", "Sleeping")}: ${DateTimeUtils.formatDurationSeconds(state.sleepTimer.elapsedSeconds)}"
                                else tr("Schlaf-Timer oder Windel loggen", "Start nap timer or log diaper"),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (state.sleepTimer.isRunning) palette.lavenderDeep else palette.inkSecondary
                            )
                        }
                    }
                    Button(
                        onClick = onToggleSleepTimer,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (state.sleepTimer.isRunning) palette.coralAlert else palette.lavender
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = if (state.sleepTimer.isRunning) tr("Wach", "Wake") else tr("Schläft", "Sleep"),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onQuickDiaper("DIAPER_WET") },
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) { Text(tr("Pipi", "Wet"), style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false) }
                    OutlinedButton(
                        onClick = { onQuickDiaper("DIAPER_DIRTY") },
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) { Text(tr("Stuhl", "Dirty"), style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false) }
                    OutlinedButton(
                        onClick = { onQuickDiaper("DIAPER_BOTH") },
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) { Text(tr("Beides", "Both"), style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false) }
                }
            }
        }

        // Chronological Feeding Diary
        item {
            SectionHeader(
                title = tr("Ernährungs-Tagebuch", "Feeding Journal"),
                subtitle = tr("${state.feedingEntries.size} Einträge gespeichert", "${state.feedingEntries.size} entries saved")
            )
        }

        if (state.feedingEntries.isEmpty()) {
            item {
                LuxuryCard(containerColor = palette.linen) {
                    Text(
                        text = tr(
                            "Noch keine Mahlzeiten geloggt — starte den Still-Timer oder tippe auf Fläschchen / Beikost.",
                            "No meals logged yet — start the nursing timer or tap Bottle / Solid Food."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.inkSecondary
                    )
                }
            }
        } else {
            items(state.feedingEntries.take(30), key = { "feed_${it.id}" }) { f ->
                val (title, detail, accent, soft) = when (f.type) {
                    "BREAST_LEFT" -> Quad4(tr("Stillen · Links", "Nursing · Left"), DateTimeUtils.formatDurationSeconds(f.durationSeconds.toLong()), palette.peachDeep, palette.peachSoft)
                    "BREAST_RIGHT" -> Quad4(tr("Stillen · Rechts", "Nursing · Right"), DateTimeUtils.formatDurationSeconds(f.durationSeconds.toLong()), palette.peachDeep, palette.peachSoft)
                    "BOTTLE_BREASTMILK" -> Quad4(tr("Fläschchen · Muttermilch", "Bottle · Breastmilk"), "${f.amountMl} ml", palette.sageDeep, palette.sageSoft)
                    "WATER_TEA" -> Quad4(tr("Wasser / Babytee", "Water / Tea"), "${f.amountMl} ml", palette.sageDeep, palette.sageSoft)
                    "SOLID_FOOD" -> Quad4(tr("Beikost / Brei", "Solid Food"), f.foodItems.ifBlank { tr("Mahlzeit", "Meal") }, palette.oatDeep, palette.oatSoft)
                    else -> Quad4(tr("Fläschchen · Pre-Nahrung", "Bottle · Formula"), "${f.amountMl} ml", palette.sageDeep, palette.sageSoft)
                }
                LuxuryCard(contentPadding = PaddingValues(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        IconCircle(
                            icon = if (f.type == "SOLID_FOOD") Icons.Outlined.Restaurant else Icons.Outlined.LocalDrink,
                            tint = accent,
                            background = soft,
                            size = 38.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(title, style = MaterialTheme.typography.titleSmall, color = palette.inkPrimary)
                                PastelBadge(text = DateTimeUtils.formatTime(f.timestampMillis), accentColor = accent, softBg = soft)
                            }
                            Text(detail, style = MaterialTheme.typography.bodyMedium, color = palette.inkPrimary)
                            Text(
                                text = DateTimeUtils.formatDateTime(f.timestampMillis, lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.inkMuted
                            )
                            if (f.reaction != "NONE" && f.type == "SOLID_FOOD") {
                                val rLabel = when (f.reaction) {
                                    "LIKED" -> tr("Hat gut geschmeckt ♥", "Loved it ♥")
                                    "DISLIKED" -> tr("Eher skeptisch", "Unsure / disliked")
                                    "MILD_REACTION" -> tr("Leichte Reaktion beobachten", "Watch mild reaction")
                                    "ALLERGY_ALERT" -> tr("Allergie-Hinweis!", "Allergy alert!")
                                    else -> ""
                                }
                                if (rLabel.isNotBlank()) {
                                    Text(
                                        text = rLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (f.reaction.contains("ALLERGY") || f.reaction.contains("REACTION")) palette.coralAlert else palette.sageDeep
                                    )
                                }
                            }
                            if (f.notes.isNotBlank()) {
                                Text(f.notes, style = MaterialTheme.typography.bodySmall, color = palette.inkSecondary)
                            }
                        }
                        IconButton(onClick = { onDeleteFeeding(f) }, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = palette.inkMuted, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        // Recent Sleep & Diaper entries
        if (state.careLogs.isNotEmpty()) {
            item {
                SectionHeader(title = tr("Letzte Schlaf- & Windel-Logs", "Recent Sleep & Diapers"))
            }
            items(state.careLogs.take(10), key = { "care_${it.id}" }) { cl ->
                val isSleep = cl.kind == "SLEEP"
                val title = when (cl.kind) {
                    "SLEEP" -> {
                        val durMin = if (cl.endTimeMillis != null) ((cl.endTimeMillis - cl.startTimeMillis) / 60_000L).coerceAtLeast(1) else 0L
                        tr("Schläfchen · $durMin Min.", "Nap · $durMin min")
                    }
                    "DIAPER_WET" -> tr("Windel · Pipi", "Diaper · Wet")
                    "DIAPER_DIRTY" -> tr("Windel · Stuhlgang", "Diaper · Dirty")
                    else -> tr("Windel · Pipi & Stuhl", "Diaper · Wet & Dirty")
                }
                LuxuryCard(contentPadding = PaddingValues(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        IconCircle(
                            icon = if (isSleep) Icons.Outlined.Bedtime else Icons.Outlined.BabyChangingStation,
                            tint = if (isSleep) palette.lavenderDeep else palette.oatDeep,
                            background = if (isSleep) palette.lavenderSoft else palette.oatSoft,
                            size = 34.dp,
                            iconSize = 18.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(title, style = MaterialTheme.typography.titleSmall, color = palette.inkPrimary)
                            Text(
                                text = DateTimeUtils.formatDateTime(cl.startTimeMillis, lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.inkMuted
                            )
                        }
                        IconButton(onClick = { onDeleteCareLog(cl) }, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = palette.inkMuted, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }

    if (showBottleDialog) {
        AddBottleDialog(
            childId = child.id,
            onDismiss = { showBottleDialog = false },
            onSave = {
                onAddFeeding(it)
                showBottleDialog = false
            }
        )
    }

    if (showSolidsDialog) {
        AddSolidsDialog(
            childId = child.id,
            onDismiss = { showSolidsDialog = false },
            onSave = {
                onAddFeeding(it)
                showSolidsDialog = false
            }
        )
    }

    if (showAllStagesDialog) {
        AllFeedingStagesDialog(
            currentStageId = ageGuideline.id,
            onDismiss = { showAllStagesDialog = false }
        )
    }
}

@Composable
private fun AllFeedingStagesDialog(
    currentStageId: String,
    onDismiss: () -> Unit
) {
    val palette = LocalPastelPalette.current
    val lang = LocalAppLanguage.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Ernährungs-Fahrplan (0 – 24+ Mon.)", "Feeding Timeline (0 – 24+ Mo)"), style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FeedingGuideCatalog.guidelines.forEach { g ->
                    val isNow = g.id == currentStageId
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isNow) palette.sageSoft else palette.linen,
                        border = BorderStroke(1.dp, if (isNow) palette.sage else palette.hairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = g.stageTitle.get(lang) + if (isNow) tr(" · Aktuell", " · Current") else "",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isNow) palette.sageDeep else palette.inkPrimary
                            )
                            Text(g.rhythmLabel.get(lang), style = MaterialTheme.typography.bodySmall, color = palette.inkPrimary)
                            Text(g.perFeedAmount.get(lang), style = MaterialTheme.typography.bodySmall, color = palette.inkSecondary)
                            Text(g.whatToFeed.get(lang), style = MaterialTheme.typography.bodySmall, color = palette.inkSecondary)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(tr("Schließen", "Close")) }
        }
    )
}

@Composable
private fun TodayMetricBox(
    value: String,
    label: String,
    accent: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    LuxuryCard(
        modifier = modifier,
        containerColor = bg,
        borderColor = accent.copy(alpha = 0.18f),
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
    ) {
        Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = accent, maxLines = 1)
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = accent.copy(alpha = 0.85f), maxLines = 1)
    }
}

@Composable
private fun AddBottleDialog(
    childId: Long,
    onDismiss: () -> Unit,
    onSave: (FeedingEntryEntity) -> Unit
) {
    val palette = LocalPastelPalette.current
    var type by remember { mutableStateOf("BOTTLE_FORMULA") }
    var mlText by remember { mutableStateOf("120") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        shape = RoundedCornerShape(28.dp),
        title = { Text(tr("Fläschchen eintragen", "Log Bottle Feed"), style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "BOTTLE_FORMULA" to tr("Pre", "Formula"),
                        "BOTTLE_BREASTMILK" to tr("Muttermilch", "Breastmilk"),
                        "WATER_TEA" to tr("Wasser", "Water")
                    ).forEach { (k, l) ->
                        FilterChip(selected = type == k, onClick = { type = k }, label = { Text(l) })
                    }
                }
                OutlinedTextField(
                    value = mlText,
                    onValueChange = { mlText = it.filter { c -> c.isDigit() } },
                    label = { Text(tr("Menge (ml)", "Amount (ml)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("60", "90", "120", "150", "180").forEach { preset ->
                        FilterChip(selected = mlText == preset, onClick = { mlText = preset }, label = { Text(preset) })
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(tr("Notiz (optional)", "Notes (optional)")) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        FeedingEntryEntity(
                            childId = childId,
                            timestampMillis = System.currentTimeMillis(),
                            type = type,
                            amountMl = mlText.toIntOrNull()?.coerceIn(5, 600) ?: 100,
                            notes = notes.trim()
                        )
                    )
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
private fun AddSolidsDialog(
    childId: Long,
    onDismiss: () -> Unit,
    onSave: (FeedingEntryEntity) -> Unit
) {
    val palette = LocalPastelPalette.current
    var foodItems by remember { mutableStateOf("") }
    var reaction by remember { mutableStateOf("LIKED") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        shape = RoundedCornerShape(28.dp),
        title = { Text(tr("Beikost & Brei festhalten", "Log Solid Food"), style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = foodItems,
                    onValueChange = { foodItems = it },
                    label = { Text(tr("Was gab es zu essen?", "Food / Ingredients")) },
                    placeholder = { Text(tr("z. B. Pastinake-Kartoffel-Brei, Banane …", "e.g. Avocado, Sweet potato puree…")) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(tr("Reaktion & Verträglichkeit", "Preference & Tolerance"), style = MaterialTheme.typography.labelMedium, color = palette.inkSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "LIKED" to tr("Geliebt ♥", "Loved ♥"),
                        "DISLIKED" to tr("Skeptisch", "Disliked"),
                        "ALLERGY_ALERT" to tr("Reaktion!", "Reaction!")
                    ).forEach { (k, l) ->
                        FilterChip(selected = reaction == k, onClick = { reaction = k }, label = { Text(l) })
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(tr("Menge / Notizen", "Portion / Notes")) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            val defaultMeal = tr("Beikost-Mahlzeit", "Solid meal")
            Button(
                onClick = {
                    onSave(
                        FeedingEntryEntity(
                            childId = childId,
                            timestampMillis = System.currentTimeMillis(),
                            type = "SOLID_FOOD",
                            foodItems = foodItems.trim().ifBlank { defaultMeal },
                            reaction = reaction,
                            notes = notes.trim()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = palette.oat)
            ) { Text(tr("Speichern", "Save")) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(tr("Abbrechen", "Cancel")) }
        }
    )
}

private data class Quad4<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)

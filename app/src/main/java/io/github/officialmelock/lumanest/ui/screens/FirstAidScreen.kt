/*
 * AllinOneBaby — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest.ui.screens

import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.officialmelock.lumanest.core.LocalAppLanguage
import io.github.officialmelock.lumanest.core.PdfReportGenerator
import io.github.officialmelock.lumanest.core.tr
import io.github.officialmelock.lumanest.data.knowledge.FirstAidCatalog
import io.github.officialmelock.lumanest.data.knowledge.FirstAidGuideItem
import io.github.officialmelock.lumanest.data.knowledge.FirstAidUrgency
import io.github.officialmelock.lumanest.ui.LumaNestUiState
import io.github.officialmelock.lumanest.ui.components.LuxuryCard
import io.github.officialmelock.lumanest.ui.components.PastelBadge
import io.github.officialmelock.lumanest.ui.components.SectionHeader
import io.github.officialmelock.lumanest.ui.theme.LocalPastelPalette
import kotlinx.coroutines.delay

/**
 * Comprehensive 100% Offline Visual Pediatric First-Aid Hub:
 * - All 12 critical baby & child emergencies with custom high-clarity medical illustrations
 * - Interactive Auto-Advancing Step-by-Step Guide
 * - Live Animated 110 BPM Baby CPR Compression & Breath Metronome
 * - 1-Tap Emergency Dialers (112, 116 117, Poison Control, Pediatrician) + Pediatrician PDF
 */
@Composable
fun FirstAidHubView(
    state: LumaNestUiState,
    bottomPadding: Dp,
    onBack: () -> Unit
) {
    val palette = LocalPastelPalette.current
    val lang = LocalAppLanguage.current
    val context = LocalContext.current

    var selectedUrgency by remember { mutableStateOf<FirstAidUrgency?>(null) }
    var activeGuide by remember { mutableStateOf<FirstAidGuideItem?>(null) }

    fun dial(number: String) {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")))
        }
    }

    if (activeGuide != null) {
        FirstAidDetailScreen(
            guide = activeGuide!!,
            bottomPadding = bottomPadding,
            onCall112 = { dial("112") },
            onBack = { activeGuide = null }
        )
        return
    }

    val filtered = remember(selectedUrgency) {
        if (selectedUrgency == null) FirstAidCatalog.items
        else FirstAidCatalog.items.filter { it.urgency == selectedUrgency }
    }

    Column(modifier = Modifier.fillMaxSize().background(palette.background)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = palette.inkPrimary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tr("Erste Hilfe & Notfall", "Baby First Aid & Emergency"),
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.inkPrimary
                )
                Text(
                    text = tr("12 Notfälle mit Bildern, CPR-Taktgeber & Direkt-Notruf", "12 illustrated emergencies, CPR metronome & 1-tap dial"),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = bottomPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Instant 1-Tap Emergency Call Strip
            item {
                LuxuryCard(
                    containerColor = palette.coralSoft.copy(alpha = if (palette.isDark) 0.45f else 0.78f),
                    borderColor = palette.coralAlert.copy(alpha = 0.45f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.LocalHospital, contentDescription = null, tint = palette.coralAlert)
                        Text(
                            text = tr("Im akuten Notfall immer sofort anrufen!", "In any life-threatening emergency, call immediately!"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.coralAlert
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { dial("112") },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.coralAlert),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("112", maxLines = 1, softWrap = false)
                        }
                        OutlinedButton(
                            onClick = { dial("116117") },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, palette.coralAlert),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("116 117", color = palette.coralAlert, maxLines = 1, softWrap = false)
                        }
                        OutlinedButton(
                            onClick = { dial("+493019240") },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, palette.coralAlert),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(tr("Giftnotruf", "Poison"), color = palette.coralAlert, maxLines = 1, softWrap = false)
                        }
                    }

                    state.activeChild?.let { child ->
                        Spacer(Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (child.pediatricianPhone.isNotBlank()) {
                                OutlinedButton(
                                    onClick = { dial(child.pediatricianPhone) },
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Outlined.Call, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(tr("Kinderarzt", "Doctor"), maxLines = 1, softWrap = false)
                                }
                            }
                            OutlinedButton(
                                onClick = {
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
                                        Toast.makeText(context, "PDF error", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(tr("Arzt-PDF", "Doctor PDF"), maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            }

            // Interactive Baby CPR Quick Card
            item {
                BabyCprLiveMetronomeCard()
            }

            // Urgency Filter Chips (Scrollable, zero broken words)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedUrgency == null,
                        onClick = { selectedUrgency = null },
                        label = { Text(tr("Alle (12)", "All (12)"), maxLines = 1, softWrap = false) }
                    )
                    FilterChip(
                        selected = selectedUrgency == FirstAidUrgency.CRITICAL,
                        onClick = { selectedUrgency = FirstAidUrgency.CRITICAL },
                        label = { Text(tr("SOFORT 112", "Critical 112"), maxLines = 1, softWrap = false) }
                    )
                    FilterChip(
                        selected = selectedUrgency == FirstAidUrgency.URGENT,
                        onClick = { selectedUrgency = FirstAidUrgency.URGENT },
                        label = { Text(tr("Schnell handeln", "Act Fast"), maxLines = 1, softWrap = false) }
                    )
                    FilterChip(
                        selected = selectedUrgency == FirstAidUrgency.WATCHFUL,
                        onClick = { selectedUrgency = FirstAidUrgency.WATCHFUL },
                        label = { Text(tr("Beobachten", "Monitor"), maxLines = 1, softWrap = false) }
                    )
                }
            }

            item {
                SectionHeader(
                    title = tr("Alle Notfälle Schritt für Schritt", "All Emergencies Step-by-Step"),
                    subtitle = tr("Tippe einen Notfall für große Illustration & geführte Anleitung an", "Tap any topic for large illustration & step-by-step guide")
                )
            }

            items(filtered, key = { it.id }) { guide ->
                val (badgeColor, badgeBg) = when (guide.urgency) {
                    FirstAidUrgency.CRITICAL -> palette.coralAlert to palette.coralSoft
                    FirstAidUrgency.URGENT -> palette.peachDeep to palette.peachSoft
                    FirstAidUrgency.WATCHFUL -> palette.sageDeep to palette.sageSoft
                }
                LuxuryCard(
                    borderColor = badgeColor.copy(alpha = 0.28f),
                    onClick = { activeGuide = guide }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = guide.illustrationRes),
                            contentDescription = guide.title.get(lang),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(78.dp)
                                .clip(RoundedCornerShape(18.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            PastelBadge(text = guide.urgency.label.get(lang), accentColor = badgeColor, softBg = badgeBg)
                            Spacer(Modifier.height(5.dp))
                            Text(guide.title.get(lang), style = MaterialTheme.typography.titleMedium, color = palette.inkPrimary)
                            Spacer(Modifier.height(3.dp))
                            Text(guide.shortSummary.get(lang), style = MaterialTheme.typography.bodySmall, color = palette.inkSecondary, maxLines = 2)
                        }
                    }
                }
            }

            item {
                Text(
                    text = tr(
                        "Medizinischer Hinweis: Dieser Leitfaden orientiert sich an ERC-/DRK-Empfehlungen und ersetzt keinen Erste-Hilfe-Kurs am Kind oder ärztliche Hilfe. Im Zweifel immer 112 wählen.",
                        "Medical note: Aligned with ERC pediatric guidelines. Does not replace certified infant first-aid training or professional medical care. When in doubt, always call emergency services."
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.inkMuted,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun FirstAidDetailScreen(
    guide: FirstAidGuideItem,
    bottomPadding: Dp,
    onCall112: () -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalPastelPalette.current
    val lang = LocalAppLanguage.current

    var activeStep by remember(guide.id) { mutableIntStateOf(0) }
    var autoPlay by remember(guide.id) { mutableStateOf(false) }

    LaunchedEffect(autoPlay, guide.id) {
        while (autoPlay) {
            delay(5000L)
            activeStep = (activeStep + 1) % guide.steps.size
        }
    }

    val (badgeColor, badgeBg) = when (guide.urgency) {
        FirstAidUrgency.CRITICAL -> palette.coralAlert to palette.coralSoft
        FirstAidUrgency.URGENT -> palette.peachDeep to palette.peachSoft
        FirstAidUrgency.WATCHFUL -> palette.sageDeep to palette.sageSoft
    }

    Column(modifier = Modifier.fillMaxSize().background(palette.background)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = palette.inkPrimary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(guide.title.get(lang), style = MaterialTheme.typography.titleLarge, color = palette.inkPrimary, maxLines = 1)
                Text(guide.ageHint.get(lang), style = MaterialTheme.typography.labelMedium, color = badgeColor)
            }
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onCall112),
                shape = RoundedCornerShape(50),
                color = palette.coralAlert
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Outlined.Call, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                    Text("112", style = MaterialTheme.typography.labelLarge, color = Color.White, maxLines = 1, softWrap = false)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = bottomPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Large Crisp Visual Medical Illustration Card
            item {
                LuxuryCard(
                    contentPadding = PaddingValues(12.dp),
                    borderColor = badgeColor.copy(alpha = 0.35f)
                ) {
                    Image(
                        painter = painterResource(id = guide.illustrationRes),
                        contentDescription = guide.title.get(lang),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.15f)
                            .clip(RoundedCornerShape(20.dp))
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PastelBadge(text = guide.urgency.label.get(lang), accentColor = badgeColor, softBg = badgeBg)
                        OutlinedButton(
                            onClick = { autoPlay = !autoPlay },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(if (autoPlay) Icons.Outlined.Pause else Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (autoPlay) tr("Pause", "Pause") else tr("Schritt-Modus", "Auto Guide"),
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            if (guide.hasCprMetronome) {
                item {
                    BabyCprLiveMetronomeCard()
                }
            }

            // Highlighted Step-by-Step Interactive Action List
            item {
                SectionHeader(
                    title = tr("Was du jetzt genau tust", "Exact Step-by-Step Actions"),
                    subtitle = tr("Tippe einen Schritt zum Hervorheben an", "Tap any step to highlight")
                )
            }

            items(guide.steps.indices.toList()) { idx ->
                val isCurrent = idx == activeStep
                LuxuryCard(
                    containerColor = if (isCurrent) palette.sageSoft.copy(alpha = if (palette.isDark) 0.55f else 0.85f) else palette.card,
                    borderColor = if (isCurrent) palette.sage else palette.hairline,
                    onClick = {
                        autoPlay = false
                        activeStep = idx
                    }
                ) {
                    Text(
                        text = guide.steps[idx].get(lang),
                        style = if (isCurrent) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isCurrent) FontWeight.Medium else FontWeight.Normal,
                        color = palette.inkPrimary
                    )
                }
            }

            // NEVER DO Safety Warning Box
            item {
                LuxuryCard(
                    containerColor = palette.coralSoft.copy(alpha = if (palette.isDark) 0.45f else 0.72f),
                    borderColor = palette.coralAlert.copy(alpha = 0.45f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = palette.coralAlert)
                        Text(tr("NIEMALS tun!", "NEVER do!"), style = MaterialTheme.typography.titleMedium, color = palette.coralAlert)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(guide.neverDo.get(lang), style = MaterialTheme.typography.bodyMedium, color = palette.inkPrimary)
                }
            }

            // Call 112 Red Flags
            item {
                LuxuryCard(
                    containerColor = palette.lavenderSoft.copy(alpha = if (palette.isDark) 0.45f else 0.65f),
                    borderColor = palette.lavender.copy(alpha = 0.40f)
                ) {
                    Text(
                        text = tr("Wann sofort 112 / Notaufnahme?", "When to call 112 / ER immediately?"),
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.lavenderDeep
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(guide.callEmergencyWhen.get(lang), style = MaterialTheme.typography.bodyMedium, color = palette.inkPrimary)
                }
            }
        }
    }
}

/**
 * Interactive 110 BPM Baby CPR Compression & Rescue-Breath Visual/Audible Metronome (15:2 rhythm).
 */
@Composable
private fun BabyCprLiveMetronomeCard() {
    val palette = LocalPastelPalette.current
    var running by remember { mutableStateOf(false) }
    var soundOn by remember { mutableStateOf(true) }
    var beatCount by remember { mutableIntStateOf(0) } // 1..15 compressions, 16..17 = 2 breaths
    var pulsePeak by remember { mutableStateOf(false) }

    val toneGen = remember {
        runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 65) }.getOrNull()
    }
    DisposableEffect(Unit) {
        onDispose { runCatching { toneGen?.release() } }
    }

    LaunchedEffect(running) {
        if (!running) {
            beatCount = 0
            pulsePeak = false
            return@LaunchedEffect
        }
        while (running) {
            beatCount = (beatCount % 17) + 1
            val isBreathPhase = beatCount > 15
            pulsePeak = true
            if (soundOn) {
                runCatching {
                    toneGen?.startTone(
                        if (isBreathPhase) ToneGenerator.TONE_PROP_ACK else ToneGenerator.TONE_PROP_BEEP,
                        if (isBreathPhase) 140 else 65
                    )
                }
            }
            delay(160L)
            pulsePeak = false
            // 110 BPM = ~545ms per compression; rescue breaths take ~1.5s each!
            delay(if (isBreathPhase) 1350L else 385L)
        }
    }

    val isBreath = beatCount > 15
    val scale by animateFloatAsState(
        targetValue = if (pulsePeak) 1.16f else 1.0f,
        animationSpec = tween(durationMillis = 120),
        label = "cprPulse"
    )

    LuxuryCard(
        containerColor = palette.card,
        borderColor = if (running) palette.coralAlert.copy(alpha = 0.6f) else palette.hairline
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .scale(scale)
                    .clip(CircleShape)
                    .background(
                        when {
                            !running -> palette.coralSoft
                            isBreath -> palette.sage
                            else -> palette.coralAlert
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (running) {
                    Text(
                        text = if (isBreath) "B${beatCount - 15}" else "$beatCount",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                } else {
                    Icon(Icons.Outlined.Favorite, contentDescription = null, tint = palette.coralAlert, modifier = Modifier.size(24.dp))
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tr("Baby-CPR Taktgeber (110 BPM)", "Baby CPR Metronome (110 BPM)"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.inkPrimary
                )
                Text(
                    text = when {
                        !running -> tr("Visueller & akustischer 15:2-Rhythmus für Notfälle", "Visual & audio 15:2 rhythm guide for emergencies")
                        isBreath -> tr("JETZT: Vorsichtig beatmen (${beatCount - 15}/2)", "NOW: Gentle rescue breath (${beatCount - 15}/2)")
                        else -> tr("JETZT: 2-Finger-Druck ($beatCount / 15)", "NOW: 2-finger compression ($beatCount / 15)")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (running) (if (isBreath) palette.sageDeep else palette.coralAlert) else palette.inkSecondary
                )
            }
            IconButton(onClick = { soundOn = !soundOn }) {
                Icon(
                    imageVector = if (soundOn) Icons.AutoMirrored.Outlined.VolumeUp else Icons.AutoMirrored.Outlined.VolumeOff,
                    contentDescription = "Sound",
                    tint = palette.inkSecondary
                )
            }
            Button(
                onClick = { running = !running },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = if (running) palette.inkPrimary else palette.coralAlert),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(if (running) tr("Stopp", "Stop") else tr("Start", "Start"), maxLines = 1, softWrap = false)
            }
        }
    }
}

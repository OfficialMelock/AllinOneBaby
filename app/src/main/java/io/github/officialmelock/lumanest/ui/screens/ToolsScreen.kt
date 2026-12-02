/*
 * AllinOneBaby — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.AutoAwesomeMotion
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Forward10
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Mood
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Replay10
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.StarBorder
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import io.github.officialmelock.lumanest.audio.AudioPlaybackController
import io.github.officialmelock.lumanest.audio.HqSoundCatalog
import io.github.officialmelock.lumanest.audio.HqSoundCategory
import io.github.officialmelock.lumanest.audio.StoryAudioManager
import io.github.officialmelock.lumanest.audio.StudioAudiobook
import io.github.officialmelock.lumanest.core.AppLanguage
import io.github.officialmelock.lumanest.core.BrandIdentity
import io.github.officialmelock.lumanest.core.DateTimeUtils
import io.github.officialmelock.lumanest.core.LocalAppLanguage
import io.github.officialmelock.lumanest.core.PdfReportGenerator
import io.github.officialmelock.lumanest.core.tr
import io.github.officialmelock.lumanest.data.knowledge.TogGuideCatalog
import io.github.officialmelock.lumanest.data.local.BabyPhotoEntity
import io.github.officialmelock.lumanest.data.local.CustomAudioStoryEntity
import io.github.officialmelock.lumanest.data.local.PhotoAlbumEntity
import io.github.officialmelock.lumanest.ui.LumaNestUiState
import io.github.officialmelock.lumanest.ui.components.AnimatedSoundBars
import io.github.officialmelock.lumanest.ui.components.ContrastCardArtCanvas
import io.github.officialmelock.lumanest.ui.components.ContrastCardsCatalog
import io.github.officialmelock.lumanest.ui.components.IconCircle
import io.github.officialmelock.lumanest.ui.components.InteractiveTeethingChart
import io.github.officialmelock.lumanest.ui.components.LuxuryCard
import io.github.officialmelock.lumanest.ui.components.PastelBadge
import io.github.officialmelock.lumanest.ui.components.SectionHeader
import io.github.officialmelock.lumanest.ui.theme.LocalPastelPalette
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class ActiveBabyTool {
    HUB,
    SOUND_MACHINE,
    AUDIOBOOKS,
    PHOTO_ALBUM,
    TOG_GUIDE,
    CONTRAST_CARDS,
    TEETHING_MAP,
    EMERGENCY_CARD
}

@Composable
fun ToolsScreen(
    state: LumaNestUiState,
    bottomPadding: Dp,
    storyAudioManager: StoryAudioManager,
    activeTool: ActiveBabyTool,
    onActiveToolChange: (ActiveBabyTool) -> Unit,
    onOpenNightlight: () -> Unit,
    onToggleTooth: (String, Boolean, Long) -> Unit,
    onToggleFavoriteContrastCard: (Int) -> Unit,
    onAddCustomAudioStory: (CustomAudioStoryEntity) -> Unit,
    onDeleteCustomAudioStory: (CustomAudioStoryEntity) -> Unit,
    onEnsureDefaultPhotoAlbums: () -> Unit,
    onCreatePhotoAlbum: (String, String, String) -> Unit,
    onDeletePhotoAlbum: (PhotoAlbumEntity) -> Unit,
    onAddBabyPhoto: (Long, String, String, Boolean) -> Unit,
    onDeleteBabyPhoto: (BabyPhotoEntity) -> Unit
) {
    when (activeTool) {
        ActiveBabyTool.HUB -> ToolsHubView(
            state = state,
            bottomPadding = bottomPadding,
            onSelectTool = onActiveToolChange,
            onOpenNightlight = onOpenNightlight
        )
        ActiveBabyTool.SOUND_MACHINE -> HqBabySoundsPlayerView(
            state = state,
            bottomPadding = bottomPadding,
            onBack = { onActiveToolChange(ActiveBabyTool.HUB) }
        )
        ActiveBabyTool.AUDIOBOOKS -> StudioAudiobooksView(
            state = state,
            bottomPadding = bottomPadding,
            storyAudioManager = storyAudioManager,
            onAddCustomAudio = onAddCustomAudioStory,
            onDeleteCustomAudio = onDeleteCustomAudioStory,
            onBack = { onActiveToolChange(ActiveBabyTool.HUB) }
        )
        ActiveBabyTool.PHOTO_ALBUM -> PhotoAlbumToolView(
            state = state,
            bottomPadding = bottomPadding,
            onEnsureDefaultAlbums = onEnsureDefaultPhotoAlbums,
            onCreateAlbum = onCreatePhotoAlbum,
            onDeleteAlbum = onDeletePhotoAlbum,
            onAddPhoto = onAddBabyPhoto,
            onDeletePhoto = onDeleteBabyPhoto,
            onBack = { onActiveToolChange(ActiveBabyTool.HUB) }
        )
        ActiveBabyTool.TOG_GUIDE -> TogGuideToolView(
            bottomPadding = bottomPadding,
            onBack = { onActiveToolChange(ActiveBabyTool.HUB) }
        )
        ActiveBabyTool.CONTRAST_CARDS -> ContrastCardsToolView(
            favoriteIds = state.prefs.favoriteContrastCardIds,
            bottomPadding = bottomPadding,
            onToggleFavorite = onToggleFavoriteContrastCard,
            onBack = { onActiveToolChange(ActiveBabyTool.HUB) }
        )
        ActiveBabyTool.TEETHING_MAP -> TeethingMapToolView(
            state = state,
            bottomPadding = bottomPadding,
            onToggleTooth = onToggleTooth,
            onBack = { onActiveToolChange(ActiveBabyTool.HUB) }
        )
        ActiveBabyTool.EMERGENCY_CARD -> FirstAidHubView(
            state = state,
            bottomPadding = bottomPadding,
            onBack = { onActiveToolChange(ActiveBabyTool.HUB) }
        )
    }
}

@Composable
private fun ToolsHubView(
    state: LumaNestUiState,
    bottomPadding: Dp,
    onSelectTool: (ActiveBabyTool) -> Unit,
    onOpenNightlight: () -> Unit
) {
    val palette = LocalPastelPalette.current
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = tr("Baby-Tools Studio", "Baby Tools Studio"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.inkPrimary
                )
                Text(
                    text = tr(
                        "HQ Stereo-Wiegenlieder, 30-Min.-Studio-Hörbücher, Still-Lampe & Helfer",
                        "HQ stereo lullabies, 30-min studio audiobooks, nightlight & utilities"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary
                )
            }
        }

        // HERO 1: HQ Baby Lullabies & Soothing Sound Loops Player
        item {
            LuxuryCard(
                containerColor = palette.sageSoft.copy(alpha = if (palette.isDark) 0.5f else 0.78f),
                borderColor = palette.sage.copy(alpha = 0.35f),
                onClick = { onSelectTool(ActiveBabyTool.SOUND_MACHINE) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    IconCircle(icon = Icons.Outlined.MusicNote, tint = palette.sageDeep, background = palette.card, size = 50.dp, iconSize = 26.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        PastelBadge(
                            text = if (state.soundState.isPlaying) tr("Läuft im HQ-Loop ●", "Playing HQ Loop ●") else tr("10 HQ Stereo-Tracks", "10 HQ Stereo Tracks"),
                            accentColor = palette.sageDeep,
                            softBg = palette.card
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(tr("HQ Wiegenlieder & Einschlaf-Klänge", "HQ Lullabies & Sleep Sounds"), style = MaterialTheme.typography.titleLarge, color = palette.inkPrimary)
                        Text(
                            text = tr(
                                "5 polyphone Stereo-Wiegenlieder (Klavier, Harfe, Celesta) + 5 organische HQ-Loops (Regen, Meer, Mutterleib, Kamin) mit Fade-Out.",
                                "5 studio stereo lullabies (piano, harp, celesta) + 5 organic HQ loops (rain, ocean, womb, fireplace) with smooth fade-out."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkSecondary
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable { AudioPlaybackController.togglePlay(context) },
                        shape = CircleShape,
                        color = palette.sage
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (state.soundState.isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        }

        // HERO 2: 30+ Minute Expressive Studio Audiobooks
        item {
            val totalBooks = state.storyState.audiobooks.size.coerceAtLeast(4)
            LuxuryCard(
                containerColor = palette.lavenderSoft.copy(alpha = if (palette.isDark) 0.5f else 0.78f),
                borderColor = palette.lavender.copy(alpha = 0.35f),
                onClick = { onSelectTool(ActiveBabyTool.AUDIOBOOKS) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    IconCircle(icon = Icons.Outlined.Headphones, tint = palette.lavenderDeep, background = palette.card, size = 50.dp, iconSize = 26.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        PastelBadge(
                            text = if (state.storyState.isPlayingAudiobook) tr("Hörbuch läuft ●", "Audiobook playing ●")
                            else tr("$totalBooks × 30+ Min. · DE & EN KI-Studio", "$totalBooks × 30+ min · DE & EN AI Studio"),
                            accentColor = palette.lavenderDeep,
                            softBg = palette.card
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(tr("Studio-Hörbücher (30+ Min.)", "Studio Audiobooks (30+ min)"), style = MaterialTheme.typography.titleLarge, color = palette.inkPrimary)
                        Text(
                            text = tr(
                                "Lebensechte weibliche & männliche KI-Erzählstimmen auf Deutsch & Englisch (Clara, Jonas & Liam), 6 Kapitel je Geschichte, 100 % offline + eigenes Aufnahmestudio.",
                                "Lifelike female & male AI storytelling voices in English & German (Clara, Jonas & Liam), 6 chapters each, 100% offline + parent voice recorder."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkSecondary
                        )
                    }
                }
            }
        }

        // HERO 3: Growth Photo Vault, Face-Guide Camera & Time-Lapse MP4
        item {
            LuxuryCard(
                containerColor = palette.oatSoft.copy(alpha = if (palette.isDark) 0.48f else 0.78f),
                borderColor = palette.oat.copy(alpha = 0.35f),
                onClick = { onSelectTool(ActiveBabyTool.PHOTO_ALBUM) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    IconCircle(icon = Icons.Outlined.PhotoLibrary, tint = palette.oatDeep, background = palette.card, size = 50.dp, iconSize = 26.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        PastelBadge(
                            text = tr("${state.babyPhotos.size} Fotos · Zeitraffer-MP4", "${state.babyPhotos.size} photos · Time-Lapse MP4"),
                            accentColor = palette.oatDeep,
                            softBg = palette.card
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(tr("Fotoalbum & Wachstums-Zeitraffer", "Photo Vault & Growth Time-Lapse"), style = MaterialTheme.typography.titleLarge, color = palette.inkPrimary)
                        Text(
                            text = tr(
                                "Eigene Foto-Kataloge anlegen, tägliches Close-Up mit Kopf-Rahmen knipsen & echtes Raffer-Video erstellen (100 % privat).",
                                "Custom photo albums, daily close-up camera with head-alignment silhouette & real HD time-lapse MP4 export (100% private)."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkSecondary
                        )
                    }
                }
            }
        }

        // HERO 4: Melatonin-Friendly Nightlight & Nursing Lamp
        item {
            LuxuryCard(
                containerColor = palette.peachSoft.copy(alpha = if (palette.isDark) 0.5f else 0.78f),
                borderColor = palette.peach.copy(alpha = 0.35f),
                onClick = onOpenNightlight
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    IconCircle(icon = Icons.Outlined.Bedtime, tint = palette.peachDeep, background = palette.card, size = 50.dp, iconSize = 26.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        PastelBadge(
                            text = tr("Rot- & Bernsteinlicht", "Red & Amber Glow"),
                            accentColor = palette.peachDeep,
                            softBg = palette.card
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(tr("Nachtlicht & Still-Lampe", "Nightlight & Nursing Lamp"), style = MaterialTheme.typography.titleLarge, color = palette.inkPrimary)
                        Text(
                            text = tr(
                                "Schlafschonendes Vollbild-Sanftlicht, per Wischgeste dimmbar, mit Atem-Puls & Touch-Sperre.",
                                "Sleep-safe full-screen soft glow with swipe dimming, breathing pulse & accidental-touch lock."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkSecondary
                        )
                    }
                }
            }
        }

        // Utility Tools Grid
        item {
            SectionHeader(
                title = tr("Weitere geniale Helfer", "More Smart Baby Helpers"),
                subtitle = tr("Jederzeit 100 % offline griffbereit", "Ready anytime, 100% offline")
            )
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CompactToolCard(
                    icon = Icons.Outlined.LocalHospital,
                    title = tr("Erste Hilfe (12)", "First Aid (12)"),
                    subtitle = tr("Notfälle, Bilder & CPR", "Visuals, CPR & 112"),
                    tint = palette.coralAlert,
                    bg = palette.coralSoft,
                    onClick = { onSelectTool(ActiveBabyTool.EMERGENCY_CARD) },
                    modifier = Modifier.weight(1f)
                )
                CompactToolCard(
                    icon = Icons.Outlined.Contrast,
                    title = tr("Kontrastkarten", "Contrast Cards"),
                    subtitle = tr("28 Karten · 0–6 Mon.", "28 Cards · 0–6 mo"),
                    tint = palette.inkPrimary,
                    bg = palette.linen,
                    onClick = { onSelectTool(ActiveBabyTool.CONTRAST_CARDS) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CompactToolCard(
                    icon = Icons.Outlined.Checkroom,
                    title = tr("TOG-Kleidung", "TOG Guide"),
                    subtitle = tr("Nach Raumtemperatur", "By room temp"),
                    tint = palette.oatDeep,
                    bg = palette.oatSoft,
                    onClick = { onSelectTool(ActiveBabyTool.TOG_GUIDE) },
                    modifier = Modifier.weight(1f)
                )
                CompactToolCard(
                    icon = Icons.Outlined.Mood,
                    title = tr("Zahnungs-Karte", "Teething Map"),
                    subtitle = tr("${state.toothRecords.size}/20 Zähnchen", "${state.toothRecords.size}/20 teeth"),
                    tint = palette.sageDeep,
                    bg = palette.sageSoft,
                    onClick = { onSelectTool(ActiveBabyTool.TEETHING_MAP) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun CompactToolCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    bg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPastelPalette.current
    LuxuryCard(
        modifier = modifier,
        contentPadding = PaddingValues(14.dp),
        onClick = onClick
    ) {
        IconCircle(icon = icon, tint = tint, background = bg, size = 40.dp, iconSize = 20.dp)
        Spacer(Modifier.height(10.dp))
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = palette.inkPrimary)
        Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = palette.inkSecondary)
    }
}

@Composable
private fun ToolTopBar(title: String, subtitle: String? = null, onBack: () -> Unit) {
    val palette = LocalPastelPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = palette.inkPrimary)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.headlineSmall, color = palette.inkPrimary)
            if (!subtitle.isNullOrBlank()) {
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = palette.inkSecondary)
            }
        }
    }
}

/**
 * TOOL 1: Studio HQ Baby Lullabies & Seamless Sleep-Sound Player (Spotify-grade clean player!)
 */
@Composable
private fun HqBabySoundsPlayerView(
    state: LumaNestUiState,
    bottomPadding: Dp,
    onBack: () -> Unit
) {
    val palette = LocalPastelPalette.current
    val lang = LocalAppLanguage.current
    val context = LocalContext.current
    val sound = state.soundState
    val track = sound.currentTrack
    val (trackAccent, trackSoft) = palette.accentPair(track.accent)

    var selectedCategory by remember { mutableStateOf(HqSoundCategory.LULLABY) }
    val filteredTracks = remember(selectedCategory) {
        HqSoundCatalog.tracks.filter { it.category == selectedCategory }
    }

    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
        AudioPlaybackController.togglePlay(context)
    }

    fun safeTogglePlay() {
        if (!sound.isPlaying && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }
        AudioPlaybackController.togglePlay(context)
    }

    Column(modifier = Modifier.fillMaxSize().background(palette.background)) {
        ToolTopBar(
            title = tr("HQ Wiegenlieder & Klänge", "HQ Lullabies & Sounds"),
            subtitle = tr("Stereo Studio-Audio · Nahtloser Endlos-Loop", "Stereo studio audio · Seamless endless loop"),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = bottomPadding),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Now Playing Studio Hero Card
            item {
                LuxuryCard(
                    containerColor = trackSoft.copy(alpha = if (palette.isDark) 0.55f else 0.80f),
                    borderColor = trackAccent.copy(alpha = 0.35f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            PastelBadge(
                                text = track.instrumentsOrMood.get(lang),
                                accentColor = trackAccent,
                                softBg = palette.card
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = track.title.get(lang),
                                style = MaterialTheme.typography.titleLarge,
                                color = palette.inkPrimary
                            )
                            Text(
                                text = track.subtitle.get(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkSecondary
                            )
                        }
                        AnimatedSoundBars(
                            isPlaying = sound.isPlaying,
                            barColor = trackAccent,
                            modifier = Modifier.width(34.dp).height(24.dp)
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    // Scrubbing timeline
                    val durMs = sound.durationMs.coerceAtLeast(1000)
                    Slider(
                        value = (sound.positionMs.toFloat() / durMs.toFloat()).coerceIn(0f, 1f),
                        onValueChange = { frac -> AudioPlaybackController.seekTo((frac * durMs).toInt()) },
                        colors = SliderDefaults.colors(thumbColor = trackAccent, activeTrackColor = trackAccent)
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(DateTimeUtils.formatDurationSeconds((sound.positionMs / 1000).toLong()), style = MaterialTheme.typography.labelSmall, color = palette.inkSecondary)
                        Text(
                            text = if (sound.loopEnabled) "∞ Loop" else DateTimeUtils.formatDurationSeconds((durMs / 1000).toLong()),
                            style = MaterialTheme.typography.labelSmall,
                            color = trackAccent
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    // Main Transport Controls (Prev / Play-Pause / Next / Loop)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { AudioPlaybackController.toggleLoop() }) {
                            Icon(
                                imageVector = Icons.Outlined.Repeat,
                                contentDescription = "Loop",
                                tint = if (sound.loopEnabled) trackAccent else palette.inkMuted
                            )
                        }
                        IconButton(onClick = { AudioPlaybackController.previousTrack(context) }) {
                            Icon(Icons.Outlined.SkipPrevious, contentDescription = "Previous", tint = palette.inkPrimary, modifier = Modifier.size(30.dp))
                        }
                        Button(
                            onClick = { safeTogglePlay() },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = trackAccent),
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.size(60.dp)
                        ) {
                            Icon(
                                imageVector = if (sound.isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        IconButton(onClick = { AudioPlaybackController.nextTrack(context) }) {
                            Icon(Icons.Outlined.SkipNext, contentDescription = "Next", tint = palette.inkPrimary, modifier = Modifier.size(30.dp))
                        }
                        IconButton(onClick = { AudioPlaybackController.stop(context) }) {
                            Icon(Icons.Outlined.Stop, contentDescription = "Stop", tint = palette.inkMuted)
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Volume Slider
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.AutoMirrored.Outlined.VolumeUp, contentDescription = null, tint = trackAccent, modifier = Modifier.size(18.dp))
                        Slider(
                            value = sound.volume,
                            onValueChange = { AudioPlaybackController.setVolume(it) },
                            valueRange = 0.08f..1.0f,
                            colors = SliderDefaults.colors(thumbColor = trackAccent, activeTrackColor = trackAccent),
                            modifier = Modifier.weight(1f)
                        )
                        Text("${(sound.volume * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = palette.inkSecondary)
                    }

                    // Sleep Timer Pills
                    Text(
                        text = tr("Schlaf-Timer (mit 30-Sek.-Ausblenden)", "Sleep Timer (30s gentle fade-out)"),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.inkSecondary
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(0 to "∞ Loop", 15 to "15m", 30 to "30m", 45 to "45m", 60 to "60m", 90 to "90m").forEach { (mins, lbl) ->
                            FilterChip(
                                selected = sound.timerMinutes == mins,
                                onClick = { AudioPlaybackController.setTimerMinutes(mins) },
                                label = { Text(lbl) }
                            )
                        }
                    }
                }
            }

            // 2-Category Segmented Switcher: Lullabies vs Sleep Loops
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(palette.linen)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    HqSoundCategory.entries.forEach { cat ->
                        val selected = selectedCategory == cat
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (selected) palette.card else Color.Transparent)
                                .clickable { selectedCategory = cat }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = cat.label.get(lang),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) palette.inkPrimary else palette.inkSecondary
                            )
                        }
                    }
                }
            }

            // HQ Track Playlist
            items(filteredTracks, key = { it.id }) { itemTrack ->
                val isCurrent = sound.currentTrack.id == itemTrack.id
                val isPlayingThis = isCurrent && sound.isPlaying
                val (accent, soft) = palette.accentPair(itemTrack.accent)

                LuxuryCard(
                    containerColor = if (isCurrent) soft.copy(alpha = if (palette.isDark) 0.5f else 0.72f) else palette.card,
                    borderColor = if (isCurrent) accent.copy(alpha = 0.5f) else palette.hairline,
                    contentPadding = PaddingValues(14.dp),
                    onClick = { AudioPlaybackController.playTrack(context, itemTrack) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(46.dp),
                            shape = CircleShape,
                            color = if (isPlayingThis) accent else soft
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isPlayingThis) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                    contentDescription = null,
                                    tint = if (isPlayingThis) Color.White else accent,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = itemTrack.title.get(lang),
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.inkPrimary
                            )
                            Text(
                                text = itemTrack.subtitle.get(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                PastelBadge(text = itemTrack.instrumentsOrMood.get(lang), accentColor = accent, softBg = if (isCurrent) palette.card else soft)
                                Text(
                                    text = DateTimeUtils.formatDurationSeconds(itemTrack.durationSec.toLong()),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.inkMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * TOOL 2: Studio 30+ Minute Expressive Audiobooks (Female & Male Narrators, 6 Chapters each)
 *         + Parent Voice Studio Recorder & Local MP3/M4A Import
 */
@Composable
private fun StudioAudiobooksView(
    state: LumaNestUiState,
    bottomPadding: Dp,
    storyAudioManager: StoryAudioManager,
    onAddCustomAudio: (CustomAudioStoryEntity) -> Unit,
    onDeleteCustomAudio: (CustomAudioStoryEntity) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalPastelPalette.current
    val lang = LocalAppLanguage.current
    val context = LocalContext.current
    val st = state.storyState

    var expandedChaptersBook by remember { mutableStateOf<StudioAudiobook?>(null) }
    var voiceFilter by remember { mutableStateOf("ALL") } // ALL, FEMALE, MALE
    var bookLangFilter by remember(lang) { mutableStateOf(lang.code.uppercase()) } // DE, EN, ALL
    var pendingRecordedPath by remember { mutableStateOf<Pair<String, Int>?>(null) }
    var recordTitle by remember { mutableStateOf("") }

    val filteredBooks = remember(st.audiobooks, voiceFilter, bookLangFilter) {
        val byLang = if (bookLangFilter == "ALL") st.audiobooks else {
            val matched = st.audiobooks.filter { it.languageCode == bookLangFilter }
            matched.ifEmpty { st.audiobooks }
        }
        if (voiceFilter == "ALL") byLang else byLang.filter { it.voiceGender == voiceFilter }
    }

    val micPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            storyAudioManager.startRecording().onFailure {
                Toast.makeText(context, "Recorder unavailable", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(
                context,
                if (lang == AppLanguage.DE) "Mikrofon-Berechtigung benötigt" else "Microphone permission required",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val importAudioLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            var displayName = if (lang == AppLanguage.DE) "Lokales Hörbuch" else "Local Audiobook"
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val raw = c.getString(0)
                    if (!raw.isNullOrBlank()) displayName = raw.substringBeforeLast('.')
                }
            }
            onAddCustomAudio(
                CustomAudioStoryEntity(
                    title = displayName,
                    narrator = if (lang == AppLanguage.DE) "Lokale Audiodatei" else "Local Audio File",
                    uriOrPath = uri.toString(),
                    sourceType = "IMPORTED"
                )
            )
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(palette.background)) {
        ToolTopBar(
            title = tr("Studio-Hörbücher (30+ Min.)", "Studio Audiobooks (30+ min)"),
            subtitle = tr("Ausdrucksstarke weibliche & männliche Profi-Stimmen · 100 % Offline", "Expressive female & male studio voices · 100% offline"),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = bottomPadding),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Active Studio Audiobook Player Card (when an audiobook is selected/playing)
            st.activeAudiobook?.let { activeBook ->
                item {
                    val (accent, soft) = palette.accentPair(activeBook.accent)
                    val durMs = st.durationMs.coerceAtLeast(activeBook.durationSec * 1000).coerceAtLeast(1000)
                    val curChapter = activeBook.chapters.getOrNull(st.currentChapterIndex)

                    LuxuryCard(
                        containerColor = soft.copy(alpha = if (palette.isDark) 0.58f else 0.82f),
                        borderColor = accent.copy(alpha = 0.45f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PastelBadge(text = activeBook.narrator.get(lang), accentColor = accent, softBg = palette.card)
                            AnimatedSoundBars(
                                isPlaying = st.isPlayingAudiobook,
                                barColor = accent,
                                modifier = Modifier.width(30.dp).height(20.dp)
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(activeBook.title.get(lang), style = MaterialTheme.typography.titleLarge, color = palette.inkPrimary)
                        if (curChapter != null) {
                            Text(
                                text = "${tr("Kapitel", "Chapter")} ${curChapter.index + 1}: ${curChapter.title.get(lang)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = accent
                            )
                        }

                        Spacer(Modifier.height(8.dp))

                        // Full 30-Minute Scrubber
                        Slider(
                            value = (st.positionMs.toFloat() / durMs.toFloat()).coerceIn(0f, 1f),
                            onValueChange = { frac -> storyAudioManager.seekAudiobookTo((frac * durMs).toInt()) },
                            colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent)
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(DateTimeUtils.formatDurationSeconds((st.positionMs / 1000).toLong()), style = MaterialTheme.typography.labelSmall, color = palette.inkSecondary)
                            Text(DateTimeUtils.formatDurationSeconds((durMs / 1000).toLong()), style = MaterialTheme.typography.labelSmall, color = palette.inkSecondary)
                        }

                        Spacer(Modifier.height(8.dp))

                        // Audible-style Transport: Loop | -15s | Play/Pause | +15s | Chapters
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { storyAudioManager.toggleLoopAudiobook() }) {
                                Icon(Icons.Outlined.Repeat, contentDescription = "Loop", tint = if (st.loopAudiobook) accent else palette.inkMuted)
                            }
                            IconButton(onClick = { storyAudioManager.skipBySeconds(-15) }) {
                                Icon(Icons.Outlined.Replay10, contentDescription = "-15s", tint = palette.inkPrimary, modifier = Modifier.size(28.dp))
                            }
                            Button(
                                onClick = { storyAudioManager.playOrPauseAudiobook(activeBook) },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = accent),
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.size(60.dp)
                            ) {
                                Icon(
                                    imageVector = if (st.isPlayingAudiobook) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            IconButton(onClick = { storyAudioManager.skipBySeconds(15) }) {
                                Icon(Icons.Outlined.Forward10, contentDescription = "+15s", tint = palette.inkPrimary, modifier = Modifier.size(28.dp))
                            }
                            IconButton(onClick = { expandedChaptersBook = activeBook }) {
                                Icon(Icons.AutoMirrored.Outlined.MenuBook, contentDescription = "Chapters", tint = accent)
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        // Speed & Sleep Timer Row
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(0.90f to "0.9×", 1.0f to "1.0×", 1.12f to "1.1×").forEach { (spd, lbl) ->
                                FilterChip(
                                    selected = kotlin.math.abs(st.playbackSpeed - spd) < 0.03f,
                                    onClick = { storyAudioManager.setPlaybackSpeed(spd) },
                                    label = { Text(lbl) }
                                )
                            }
                            Spacer(Modifier.width(4.dp))
                            listOf(0 to tr("Voll", "Full"), 15 to "15m", 30 to "30m", 45 to "45m").forEach { (m, lbl) ->
                                FilterChip(
                                    selected = st.sleepTimerMinutes == m,
                                    onClick = { storyAudioManager.setAudiobookSleepTimer(m) },
                                    label = { Text(lbl) }
                                )
                            }
                        }
                    }
                }
            }

            // Voice & Language Filter Pills (Horizontally scrollable — zero broken words!)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(
                        "DE" to "Deutsch",
                        "EN" to "English",
                        "ALL" to tr("Alle Sprachen", "All Languages")
                    ).forEach { (code, lbl) ->
                        FilterChip(
                            selected = bookLangFilter == code,
                            onClick = { bookLangFilter = code },
                            label = { Text(lbl, style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false) }
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(
                        "ALL" to tr("Alle Stimmen", "All Voices"),
                        "FEMALE" to tr("Weibliche Stimme", "Female Voice"),
                        "MALE" to tr("Männliche Stimme", "Male Voice")
                    ).forEach { (k, lbl) ->
                        FilterChip(
                            selected = voiceFilter == k,
                            onClick = { voiceFilter = k },
                            label = { Text(lbl, style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false) }
                        )
                    }
                }
            }

            // 30+ Minute Studio Audiobook Cards
            items(filteredBooks, key = { it.id }) { book ->
                val isSelected = st.activeAudiobookId == book.id
                val isPlayingThis = isSelected && st.isPlayingAudiobook
                val (accent, soft) = palette.accentPair(book.accent)

                LuxuryCard(
                    containerColor = if (isSelected) soft.copy(alpha = if (palette.isDark) 0.45f else 0.65f) else palette.card,
                    borderColor = if (isSelected) accent.copy(alpha = 0.55f) else palette.hairline,
                    onClick = { expandedChaptersBook = book }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .clickable { storyAudioManager.playOrPauseAudiobook(book) },
                            shape = CircleShape,
                            color = if (isPlayingThis) palette.peach else accent
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isPlayingThis) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PastelBadge(
                                    text = "${book.durationMinutes} ${tr("Min.", "min")} · ${book.chapters.size} ${tr("Kap.", "ch.")}",
                                    accentColor = accent,
                                    softBg = if (isSelected) palette.card else soft
                                )
                                Text(book.ageHint.get(lang), style = MaterialTheme.typography.labelSmall, color = palette.inkMuted)
                            }
                            Spacer(Modifier.height(5.dp))
                            Text(book.title.get(lang), style = MaterialTheme.typography.titleMedium, color = palette.inkPrimary)
                            Text(book.subtitle.get(lang), style = MaterialTheme.typography.bodySmall, color = palette.inkSecondary)
                            Spacer(Modifier.height(5.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Icon(Icons.Outlined.RecordVoiceOver, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
                                Text(book.narrator.get(lang), style = MaterialTheme.typography.labelMedium, color = accent)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = tr("Tippe für alle 6 Kapitel & Direkt-Start", "Tap for all 6 chapters & chapter jump"),
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.inkMuted
                        )
                        TextButton(onClick = { expandedChaptersBook = book }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                            Text(tr("Kapitel", "Chapters"), color = accent)
                        }
                    }
                }
            }

            // Parent Voice Studio + Local MP3/M4A Import
            item {
                Spacer(Modifier.height(4.dp))
                LuxuryCard(
                    containerColor = palette.linen,
                    borderColor = palette.hairline
                ) {
                    Text(
                        text = tr("Mama/Papa Studio & Eigene Hörbücher", "Parent Studio & Local Audiobooks"),
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.inkPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = tr(
                            "Nimm zusätzlich deine eigene Stimme auf oder importiere lokale MP3/M4A-Hörbücher vom Gerät (100 % offline).",
                            "Record your own voice or import local MP3/M4A audiobooks directly from your device (100% offline)."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkSecondary
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                if (st.isRecording) {
                                    val (file, dur) = storyAudioManager.stopRecording()
                                    if (file != null && file.exists()) {
                                        recordTitle = if (lang == AppLanguage.DE) "Gute-Nacht-Aufnahme" else "Bedtime Recording"
                                        pendingRecordedPath = file.absolutePath to dur
                                    }
                                } else {
                                    val ok = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                                    if (ok) {
                                        storyAudioManager.startRecording()
                                    } else {
                                        micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (st.isRecording) palette.coralAlert else palette.lavender
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(if (st.isRecording) Icons.Outlined.Stop else Icons.Outlined.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(if (st.isRecording) tr("Stopp", "Stop") else tr("Aufnehmen", "Record"), maxLines = 1, softWrap = false)
                        }
                        OutlinedButton(
                            onClick = { importAudioLauncher.launch(arrayOf("audio/*")) },
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, palette.lavender),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.FolderOpen, contentDescription = null, tint = palette.lavenderDeep, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(tr("MP3 wählen", "Import MP3"), color = palette.lavenderDeep, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }

            if (state.customAudioStories.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(tr("Deine Aufnahmen & Importe", "Your Recordings & Imports"), style = MaterialTheme.typography.titleMedium, color = palette.inkPrimary)
                        FilterChip(
                            selected = st.customLoopEnabled,
                            onClick = { storyAudioManager.toggleCustomLoop() },
                            label = { Text("Loop") },
                            leadingIcon = { Icon(Icons.Outlined.Repeat, contentDescription = null, modifier = Modifier.size(15.dp)) }
                        )
                    }
                }
                items(state.customAudioStories, key = { "cust_${it.id}" }) { story ->
                    val playing = st.isPlayingCustomAudio && st.activeCustomAudioId == story.id
                    LuxuryCard(
                        contentPadding = PaddingValues(14.dp),
                        borderColor = if (playing) palette.lavender else palette.hairline
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        storyAudioManager.playOrStopCustomAudio(story.id, story.uriOrPath).onFailure {
                                            Toast.makeText(context, "Audio file could not be played", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                shape = CircleShape,
                                color = if (playing) palette.peach else palette.lavender
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(if (playing) Icons.Outlined.Stop else Icons.Outlined.PlayArrow, contentDescription = null, tint = Color.White)
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(story.title, style = MaterialTheme.typography.titleSmall, color = palette.inkPrimary)
                                val dur = if (story.durationSeconds > 0) " · ${DateTimeUtils.formatDurationSeconds(story.durationSeconds.toLong())}" else ""
                                Text("${story.narrator}$dur", style = MaterialTheme.typography.bodySmall, color = palette.inkSecondary)
                            }
                            IconButton(onClick = {
                                if (playing) storyAudioManager.stopCustomAudio()
                                onDeleteCustomAudio(story)
                            }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = palette.inkMuted)
                            }
                        }
                    }
                }
            }
        }
    }

    // Chapter Picker Dialog for any 30-Minute Studio Audiobook
    expandedChaptersBook?.let { book ->
        val (accent, soft) = palette.accentPair(book.accent)
        val playingThis = st.activeAudiobookId == book.id && st.isPlayingAudiobook
        AlertDialog(
            onDismissRequest = { expandedChaptersBook = null },
            containerColor = palette.card,
            shape = RoundedCornerShape(28.dp),
            title = {
                Column {
                    Text(book.title.get(lang), style = MaterialTheme.typography.headlineSmall)
                    Text("${book.narrator.get(lang)} · ${book.durationMinutes} ${tr("Min.", "min")}", style = MaterialTheme.typography.labelMedium, color = accent)
                }
            },
            text = {
                LazyColumn(
                    modifier = Modifier.height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(book.chapters, key = { it.index }) { ch ->
                        val isCur = st.activeAudiobookId == book.id && st.currentChapterIndex == ch.index
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    storyAudioManager.jumpToChapter(book, ch)
                                    expandedChaptersBook = null
                                },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isCur) soft else palette.linen
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PastelBadge(
                                    text = DateTimeUtils.formatDurationSeconds(ch.startSec.toLong()),
                                    accentColor = if (isCur) Color.White else accent,
                                    softBg = if (isCur) accent else palette.card
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${ch.index + 1}. ${ch.title.get(lang)}", style = MaterialTheme.typography.titleSmall, color = palette.inkPrimary)
                                    if (ch.summary.get(lang).isNotBlank()) {
                                        Text(ch.summary.get(lang), style = MaterialTheme.typography.bodySmall, color = palette.inkSecondary)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        storyAudioManager.playOrPauseAudiobook(book)
                        expandedChaptersBook = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accent)
                ) {
                    Icon(if (playingThis) Icons.Outlined.Pause else Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(if (playingThis) tr("Pausieren", "Pause") else tr("Abspielen", "Play"))
                }
            },
            dismissButton = {
                TextButton(onClick = { expandedChaptersBook = null }) { Text(tr("Schließen", "Close")) }
            }
        )
    }

    // Save Recorded Story Title Dialog
    pendingRecordedPath?.let { (filePath, durSec) ->
        AlertDialog(
            onDismissRequest = { pendingRecordedPath = null },
            containerColor = palette.card,
            shape = RoundedCornerShape(26.dp),
            title = { Text(tr("Aufnahme speichern", "Save Voice Recording"), style = MaterialTheme.typography.headlineSmall) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = tr("Dauer: ${DateTimeUtils.formatDurationSeconds(durSec.toLong())}", "Duration: ${DateTimeUtils.formatDurationSeconds(durSec.toLong())}"),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.sageDeep
                    )
                    OutlinedTextField(
                        value = recordTitle,
                        onValueChange = { recordTitle = it },
                        label = { Text(tr("Titel deiner Geschichte / deines Liedes", "Title of your story or lullaby")) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                val defaultTitle = tr("Meine Aufnahme", "My Recording")
                val defaultNarrator = tr("Eigene Aufnahme", "Own Recording")
                Button(
                    onClick = {
                        onAddCustomAudio(
                            CustomAudioStoryEntity(
                                title = recordTitle.trim().ifBlank { defaultTitle },
                                narrator = defaultNarrator,
                                uriOrPath = filePath,
                                durationSeconds = durSec,
                                sourceType = "RECORDED"
                            )
                        )
                        pendingRecordedPath = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.sage)
                ) { Text(tr("Speichern", "Save")) }
            },
            dismissButton = {
                TextButton(onClick = { pendingRecordedPath = null }) { Text(tr("Verwerfen", "Discard")) }
            }
        )
    }
}

/**
 * TOOL 4: Interactive TOG & Sleepwear Temperature Guide
 */
@Composable
private fun TogGuideToolView(bottomPadding: Dp, onBack: () -> Unit) {
    val palette = LocalPastelPalette.current
    val lang = LocalAppLanguage.current
    var roomTemp by remember { mutableIntStateOf(18) }
    val rec = TogGuideCatalog.recommendationForCelsius(roomTemp)

    Column(modifier = Modifier.fillMaxSize().background(palette.background)) {
        ToolTopBar(
            title = tr("TOG- & Kleidungs-Guide", "TOG & Sleepwear Guide"),
            subtitle = tr("Was ziehe ich meinem Baby nachts an?", "What should baby wear for sleep?"),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = bottomPadding),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                LuxuryCard(
                    containerColor = palette.oatSoft.copy(alpha = if (palette.isDark) 0.45f else 0.72f),
                    borderColor = palette.oat.copy(alpha = 0.35f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(tr("Raumtemperatur", "Room Temperature"), style = MaterialTheme.typography.labelMedium, color = palette.oatDeep)
                            Text("$roomTemp °C", style = MaterialTheme.typography.displaySmall, color = palette.inkPrimary)
                        }
                        PastelBadge(text = rec.togBadge, accentColor = Color.White, softBg = palette.oat)
                    }
                    Spacer(Modifier.height(8.dp))
                    Slider(
                        value = roomTemp.toFloat(),
                        onValueChange = { roomTemp = it.toInt() },
                        valueRange = 14f..28f,
                        steps = 13,
                        colors = SliderDefaults.colors(thumbColor = palette.oatDeep, activeTrackColor = palette.oat)
                    )
                    Text(
                        text = "${rec.moodLabel.get(lang)} (${rec.rangeLabel})",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.oatDeep
                    )
                }
            }

            item {
                LuxuryCard {
                    Text(tr("Empfohlene Kleidungsschichten", "Recommended Sleep Layers"), style = MaterialTheme.typography.titleMedium, color = palette.inkPrimary)
                    Spacer(Modifier.height(10.dp))
                    rec.clothingLayers.forEach { layer ->
                        Row(
                            modifier = Modifier.padding(vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(palette.sage))
                            Text(layer.get(lang), style = MaterialTheme.typography.bodyLarge, color = palette.inkPrimary)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Surface(shape = RoundedCornerShape(14.dp), color = palette.sageSoft) {
                        Text(
                            text = rec.extraNote.get(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.sageDeep,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * TOOL 5: 28 Newborn High-Contrast Cards (0–6 months) with HorizontalPager Swipe,
 * Favorite Star Pinning & Horizontally Swipeable Bottom Mini-Thumbnail Picker Bar!
 */
@Composable
private fun ContrastCardsToolView(
    favoriteIds: Set<Int>,
    bottomPadding: Dp,
    onToggleFavorite: (Int) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalPastelPalette.current
    val lang = LocalAppLanguage.current
    val scope = rememberCoroutineScope()
    var onlyFavorites by remember { mutableStateOf(false) }

    val cards = remember(onlyFavorites, favoriteIds) {
        if (!onlyFavorites || favoriteIds.isEmpty()) ContrastCardsCatalog.cards
        else ContrastCardsCatalog.cards.filter { favoriteIds.contains(it.index) }
    }

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { cards.size })
    val thumbRowState = rememberLazyListState()

    LaunchedEffect(pagerState.currentPage, cards.size) {
        if (cards.isNotEmpty()) {
            val target = pagerState.currentPage.coerceIn(0, cards.lastIndex)
            thumbRowState.animateScrollToItem((target - 2).coerceAtLeast(0))
        }
    }

    val currentCard = cards[pagerState.currentPage.coerceIn(0, cards.lastIndex)]
    val isFav = favoriteIds.contains(currentCard.index)

    Column(modifier = Modifier.fillMaxSize().background(palette.background)) {
        ToolTopBar(
            title = tr("28 Kontrastkarten (0–6M)", "28 Contrast Cards (0–6M)"),
            subtitle = tr("Wische durch die Leiste unten für Lieblingskarten", "Swipe thumbnail bar below to jump to favorite cards"),
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(top = 4.dp, bottom = bottomPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Filter bar (All 28 vs Favorites) + Star button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !onlyFavorites,
                        onClick = { onlyFavorites = false },
                        label = { Text(tr("Alle (28)", "All (28)"), maxLines = 1, softWrap = false) }
                    )
                    FilterChip(
                        selected = onlyFavorites,
                        onClick = { if (favoriteIds.isNotEmpty()) onlyFavorites = !onlyFavorites },
                        leadingIcon = { Icon(Icons.Outlined.Star, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(tr("Favoriten (${favoriteIds.size})", "Favorites (${favoriteIds.size})"), maxLines = 1, softWrap = false) }
                    )
                }
                IconButton(onClick = { onToggleFavorite(currentCard.index) }) {
                    Icon(
                        imageVector = if (isFav) Icons.Outlined.Star else Icons.Outlined.StarBorder,
                        contentDescription = "Favorite",
                        tint = if (isFav) Color(0xFFD99A26) else palette.inkMuted
                    )
                }
            }

            // Main Swipeable High-Contrast Card Pager
            HorizontalPager(
                state = pagerState,
                contentPadding = PaddingValues(horizontal = 24.dp),
                pageSpacing = 14.dp,
                modifier = Modifier.fillMaxWidth()
            ) { page ->
                val spec = cards[page]
                ContrastCardArtCanvas(
                    patternIndex = spec.index,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val next = (page + 1) % cards.size
                            scope.launch { pagerState.animateScrollToPage(next) }
                        }
                )
            }

            // Active Card Title & Stage Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${currentCard.index + 1}/28 · ${currentCard.title.get(lang)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.inkPrimary
                )
                PastelBadge(
                    text = currentCard.stage.get(lang),
                    accentColor = palette.sageDeep,
                    softBg = palette.sageSoft
                )
            }

            // Horizontally Swipeable Mini-Thumbnail Bar Underneath!
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = tr("Schnellauswahl (nach links / rechts wischen)", "Quick-Pick Strip (swipe left / right)"),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.inkSecondary,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                LazyRow(
                    state = thumbRowState,
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(cards.indices.toList(), key = { cards[it].index }) { pageIdx ->
                        val spec = cards[pageIdx]
                        val selected = pageIdx == pagerState.currentPage
                        val fav = favoriteIds.contains(spec.index)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(72.dp)
                                .clickable {
                                    scope.launch { pagerState.animateScrollToPage(pageIdx) }
                                }
                        ) {
                            Box {
                                ContrastCardArtCanvas(
                                    patternIndex = spec.index,
                                    cornerRadius = 14.dp,
                                    borderColor = if (selected) palette.peach else palette.hairline,
                                    borderWidth = if (selected) 3.dp else 1.dp,
                                    modifier = Modifier.size(66.dp)
                                )
                                if (fav) {
                                    Surface(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(3.dp)
                                            .size(18.dp),
                                        shape = CircleShape,
                                        color = Color(0xFFD99A26)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Outlined.Star, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = "${spec.index + 1}. ${spec.title.get(lang)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) palette.peachDeep else palette.inkMuted,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Text(
                text = tr(
                    "Halte das Display in etwa 20–30 cm Abstand ruhig vor deinem Baby — tippe oben rechts auf ★, um seine Lieblingskarten zu merken.",
                    "Hold the screen steadily 20–30 cm (8–12 in) from baby's eyes — tap ★ to bookmark your baby's favorite cards."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkSecondary,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }
    }
}

/**
 * TOOL 6: Interactive Baby Teeth / Teething Map
 */
@Composable
private fun TeethingMapToolView(
    state: LumaNestUiState,
    bottomPadding: Dp,
    onToggleTooth: (String, Boolean, Long) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalPastelPalette.current
    val lang = LocalAppLanguage.current

    Column(modifier = Modifier.fillMaxSize().background(palette.background)) {
        ToolTopBar(
            title = tr("Zahnungs-Karte", "Teething Map"),
            subtitle = tr("Tippe ein Zähnchen an, sobald es durchbricht", "Tap any tooth to log when it erupts"),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = bottomPadding),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                LuxuryCard {
                    InteractiveTeethingChart(
                        records = state.toothRecords,
                        onToggleTooth = { spec, erupted ->
                            onToggleTooth(spec.code, erupted, LocalDate.now().toEpochDay())
                        }
                    )
                }
            }

            if (state.toothRecords.isNotEmpty()) {
                item {
                    SectionHeader(title = tr("Durchgebrochene Zähnchen", "Erupted Teeth"))
                }
                items(state.toothRecords.sortedByDescending { it.eruptedDateEpochDay }, key = { it.toothCode }) { rec ->
                    LuxuryCard(contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(rec.toothCode, style = MaterialTheme.typography.titleSmall, color = palette.sageDeep)
                            Text(DateTimeUtils.formatDate(rec.eruptedDateEpochDay, lang), style = MaterialTheme.typography.bodyMedium, color = palette.inkPrimary)
                        }
                    }
                }
            }
        }
    }
}

/**
 * TOOL 7: Emergency Quick-Card, Red-Flag Checklist & 1-Tap Pediatrician PDF Report
 */
@Composable
private fun EmergencyQuickCardView(
    state: LumaNestUiState,
    bottomPadding: Dp,
    onBack: () -> Unit
) {
    val palette = LocalPastelPalette.current
    val lang = LocalAppLanguage.current
    val context = LocalContext.current
    val child = state.activeChild

    Column(modifier = Modifier.fillMaxSize().background(palette.background)) {
        ToolTopBar(
            title = tr("Notfall-Card & Arztbericht", "Emergency Card & Doctor PDF"),
            subtitle = tr("Wichtige Nummern & Warnzeichen 100 % offline", "Critical numbers & warning signs 100% offline"),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = bottomPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (child != null) {
                item {
                    Button(
                        onClick = {
                            PdfReportGenerator.generateAndSharePediatricianReport(
                                context = context,
                                child = child,
                                episodes = state.illnessEpisodes,
                                healthLogs = state.healthLogs,
                                checkups = state.checkupRecords,
                                growthEntries = state.growthEntries,
                                lang = lang
                            )
                        },
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.sage),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Icon(Icons.Outlined.PictureAsPdf, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(tr("Kinderarzt-PDF für ${child.name} erstellen", "Create Pediatrician PDF for ${child.name}"))
                    }
                }

                if (child.pediatricianName.isNotBlank() || child.pediatricianPhone.isNotBlank()) {
                    item {
                        LuxuryCard(
                            containerColor = palette.sageSoft,
                            onClick = { BrandIdentity.dialPhoneNumber(context, child.pediatricianPhone) }
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tr("Euer Kinderarzt", "Your Pediatrician"), style = MaterialTheme.typography.labelMedium, color = palette.sageDeep)
                                    Text(child.pediatricianName.ifBlank { tr("Praxis", "Clinic") }, style = MaterialTheme.typography.titleMedium, color = palette.inkPrimary)
                                    if (child.pediatricianPhone.isNotBlank()) {
                                        Text(child.pediatricianPhone, style = MaterialTheme.typography.bodyMedium, color = palette.sageDeep)
                                    }
                                }
                                IconCircle(icon = Icons.Outlined.Call, tint = Color.White, background = palette.sage)
                            }
                        }
                    }
                }
            }

            items(TogGuideCatalog.emergencyContacts) { item ->
                LuxuryCard(
                    containerColor = if (item.isUrgent) palette.coralSoft.copy(alpha = if (palette.isDark) 0.45f else 0.72f) else palette.card,
                    borderColor = if (item.isUrgent) palette.coralAlert.copy(alpha = 0.35f) else palette.hairline,
                    onClick = { BrandIdentity.dialPhoneNumber(context, item.number) }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        IconCircle(
                            icon = Icons.Outlined.Call,
                            tint = if (item.isUrgent) Color.White else palette.sageDeep,
                            background = if (item.isUrgent) palette.coralAlert else palette.sageSoft
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title.get(lang), style = MaterialTheme.typography.titleSmall, color = palette.inkPrimary)
                            Text(item.number, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = if (item.isUrgent) palette.coralAlert else palette.sageDeep)
                            Text(item.description.get(lang), style = MaterialTheme.typography.bodySmall, color = palette.inkSecondary)
                        }
                    }
                }
            }

            item {
                LuxuryCard {
                    Text(tr("Warnzeichen — Wann sofort ärztliche Hilfe?", "Red-Flag Signs — When to Seek Care Now"), style = MaterialTheme.typography.titleMedium, color = palette.coralAlert)
                    Spacer(Modifier.height(8.dp))
                    TogGuideCatalog.redFlagSymptoms.forEach { symptom ->
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("•", color = palette.coralAlert, fontWeight = FontWeight.Bold)
                            Text(symptom.get(lang), style = MaterialTheme.typography.bodySmall, color = palette.inkPrimary)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = tr(
                            "Hinweis: AllinOneBaby ersetzt keine ärztliche Diagnose. Im Zweifel immer direkt medizinische Hilfe rufen.",
                            "Note: AllinOneBaby does not replace medical advice. When in doubt, always contact a healthcare professional."
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.inkMuted
                    )
                }
            }
        }
    }
}

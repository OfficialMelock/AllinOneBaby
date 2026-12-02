/*
 * LumaNest — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 * All rights reserved.
 */
package io.github.officialmelock.lumanest

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalDrink
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import io.github.officialmelock.lumanest.audio.AudioPlaybackController
import io.github.officialmelock.lumanest.core.BrandIdentity
import io.github.officialmelock.lumanest.core.LocalAppLanguage
import io.github.officialmelock.lumanest.core.tr
import io.github.officialmelock.lumanest.data.local.ChildEntity
import io.github.officialmelock.lumanest.ui.LumaNestViewModel
import io.github.officialmelock.lumanest.ui.components.ActiveSoundMiniBar
import io.github.officialmelock.lumanest.ui.components.GentleKofiSupportDialog
import io.github.officialmelock.lumanest.ui.components.PinLockGateScreen
import io.github.officialmelock.lumanest.ui.screens.ActiveBabyTool
import io.github.officialmelock.lumanest.ui.screens.AddMedicationDialog
import io.github.officialmelock.lumanest.ui.screens.AddTemperatureDialog
import io.github.officialmelock.lumanest.ui.screens.EditChildProfileDialog
import io.github.officialmelock.lumanest.ui.screens.FeedingScreen
import io.github.officialmelock.lumanest.ui.screens.FullscreenNightlightOverlay
import io.github.officialmelock.lumanest.ui.screens.HealthScreen
import io.github.officialmelock.lumanest.ui.screens.HomeScreen
import io.github.officialmelock.lumanest.ui.screens.OnboardingScreen
import io.github.officialmelock.lumanest.ui.screens.QuickDiaperDialog
import io.github.officialmelock.lumanest.ui.screens.TipsAndProfileScreen
import io.github.officialmelock.lumanest.ui.screens.ToolsScreen
import io.github.officialmelock.lumanest.ui.theme.LocalPastelPalette
import io.github.officialmelock.lumanest.ui.theme.LumaNestTheme
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    private val viewModel: LumaNestViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LumaNestAppRoot(viewModel = viewModel)
        }
    }
}

@Composable
fun LumaNestAppRoot(viewModel: LumaNestViewModel) {
    val state by viewModel.uiState.collectAsState()
    val pinUnlocked by viewModel.pinUnlocked.collectAsState()
    val showGentleKofi by viewModel.showGentleKofiPrompt.collectAsState()
    val context = LocalContext.current

    LumaNestTheme(softDarkMode = state.prefs.softDarkMode) {
        SideEffect {
            AudioPlaybackController.currentLanguage = state.prefs.language
        }
        CompositionLocalProvider(LocalAppLanguage provides state.prefs.language) {
            val palette = LocalPastelPalette.current

            if (!state.isLoaded) {
                Box(
                    modifier = Modifier.fillMaxSize().background(palette.background),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = palette.sage)
                }
                return@CompositionLocalProvider
            }

            if (state.prefs.isPinEnabled && !pinUnlocked) {
                PinLockGateScreen(
                    expectedHash = state.prefs.pinHash,
                    onUnlocked = { viewModel.unlockPin() }
                )
                return@CompositionLocalProvider
            }

            if (state.activeChild == null) {
                OnboardingScreen(
                    onLanguageChange = { viewModel.setLanguage(it) },
                    onCreateChild = { viewModel.saveChild(it, makeActive = true) }
                )
                return@CompositionLocalProvider
            }

            var currentTab by remember { mutableIntStateOf(0) }
            var activeBabyTool by remember { mutableStateOf(ActiveBabyTool.HUB) }
            var showNightlight by remember { mutableStateOf(false) }
            var showQuickTemp by remember { mutableStateOf(false) }
            var showQuickMed by remember { mutableStateOf(false) }
            var showQuickDiaper by remember { mutableStateOf(false) }
            var editingChildFromHome by remember { mutableStateOf<ChildEntity?>(null) }

            // Hide duplicate mini-bar when user is already viewing that player's full screen!
            val showMiniBar = when {
                state.soundState.isPlaying && currentTab == 3 && activeBabyTool == ActiveBabyTool.SOUND_MACHINE -> false
                state.storyState.isPlayingAudiobook && !state.soundState.isPlaying && currentTab == 3 && activeBabyTool == ActiveBabyTool.AUDIOBOOKS -> false
                else -> state.soundState.isPlaying || state.storyState.isPlayingAudiobook
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(palette.background)
            ) {
                Scaffold(
                    containerColor = palette.background,
                    bottomBar = {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                        ) {
                            if (showMiniBar) {
                                ActiveSoundMiniBar(
                                    soundState = state.soundState,
                                    storyState = state.storyState,
                                    onOpenSoundPlayer = {
                                        activeBabyTool = ActiveBabyTool.SOUND_MACHINE
                                        currentTab = 3
                                    },
                                    onOpenAudiobooks = {
                                        activeBabyTool = ActiveBabyTool.AUDIOBOOKS
                                        currentTab = 3
                                    },
                                    onStopSound = { AudioPlaybackController.stop(context) },
                                    onPauseAudiobook = { viewModel.storyAudioManager.pauseAudiobook() }
                                )
                            }
                            PastelLuxuryBottomBar(
                                selectedIndex = currentTab,
                                onSelect = { idx ->
                                    if (idx == 3 && currentTab != 3) activeBabyTool = ActiveBabyTool.HUB
                                    currentTab = idx
                                }
                            )
                        }
                    }
                ) { innerPadding ->
                    val dynamicBottom = innerPadding.calculateBottomPadding() + 28.dp
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                    ) {
                        when (currentTab) {
                            0 -> HomeScreen(
                                state = state,
                                bottomPadding = dynamicBottom,
                                onSelectChild = { viewModel.selectChild(it) },
                                onEditActiveChild = { editingChildFromHome = state.activeChild },
                                onAddNewChild = {
                                    editingChildFromHome = ChildEntity(
                                        name = "",
                                        birthDateEpochDay = LocalDate.now().minusMonths(1).toEpochDay()
                                    )
                                },
                                onToggleLanguage = { viewModel.setLanguage(it) },
                                onQuickTemperature = { showQuickTemp = true },
                                onQuickMedication = { showQuickMed = true },
                                onQuickDiaper = { showQuickDiaper = true },
                                onOpenTab = { tab ->
                                    activeBabyTool = ActiveBabyTool.HUB
                                    currentTab = tab
                                },
                                onOpenSoundTool = {
                                    activeBabyTool = ActiveBabyTool.SOUND_MACHINE
                                    currentTab = 3
                                },
                                onOpenNightlight = { showNightlight = true },
                                onOpenPhotoAlbum = {
                                    activeBabyTool = ActiveBabyTool.PHOTO_ALBUM
                                    currentTab = 3
                                },
                                onOpenFirstAid = {
                                    activeBabyTool = ActiveBabyTool.EMERGENCY_CARD
                                    currentTab = 3
                                }
                            )
                            1 -> HealthScreen(
                                state = state,
                                bottomPadding = dynamicBottom,
                                onAddEpisode = { viewModel.addIllnessEpisode(it) },
                                onCloseEpisode = { viewModel.closeIllnessEpisode(it) },
                                onDeleteEpisode = { viewModel.deleteIllnessEpisode(it) },
                                onAddHealthLog = { viewModel.addHealthLog(it) },
                                onDeleteHealthLog = { viewModel.deleteHealthLog(it) },
                                onSaveCheckup = { viewModel.saveCheckupRecord(it) },
                                onResetCheckup = { cid, code -> viewModel.resetCheckupRecord(cid, code) },
                                onAddGrowth = { viewModel.addGrowthEntry(it) },
                                onDeleteGrowth = { viewModel.deleteGrowthEntry(it) }
                            )
                            2 -> FeedingScreen(
                                state = state,
                                bottomPadding = dynamicBottom,
                                onStartOrSwitchNursing = { viewModel.startOrSwitchNursing(it) },
                                onStopAndSaveNursing = { viewModel.stopAndSaveNursing() },
                                onCancelNursing = { viewModel.cancelNursingTimer() },
                                onAddFeeding = { viewModel.addFeedingEntry(it) },
                                onDeleteFeeding = { viewModel.deleteFeedingEntry(it) },
                                onConfigureFeedingAlarm = { en, mins, customMs, auto ->
                                    viewModel.configureFeedingAlarm(en, mins, customMs, auto)
                                },
                                onToggleSleepTimer = { viewModel.toggleSleepTimer() },
                                onQuickDiaper = { viewModel.logQuickDiaper(it) },
                                onDeleteCareLog = { viewModel.deleteCareLog(it) }
                            )
                            3 -> ToolsScreen(
                                state = state,
                                bottomPadding = dynamicBottom,
                                storyAudioManager = viewModel.storyAudioManager,
                                activeTool = activeBabyTool,
                                onActiveToolChange = { activeBabyTool = it },
                                onOpenNightlight = { showNightlight = true },
                                onToggleTooth = { code, erupted, day -> viewModel.toggleTooth(code, erupted, day) },
                                onToggleFavoriteContrastCard = { viewModel.toggleFavoriteContrastCard(it) },
                                onAddCustomAudioStory = { viewModel.addCustomAudioStory(it) },
                                onDeleteCustomAudioStory = { viewModel.deleteCustomAudioStory(it) },
                                onEnsureDefaultPhotoAlbums = { viewModel.ensureDefaultPhotoAlbums() },
                                onCreatePhotoAlbum = { title, desc, accent -> viewModel.createPhotoAlbum(title, desc, accent) },
                                onDeletePhotoAlbum = { viewModel.deletePhotoAlbum(it) },
                                onAddBabyPhoto = { aid, path, cap, isTl -> viewModel.addBabyPhoto(aid, path, cap, isTl) },
                                onDeleteBabyPhoto = { viewModel.deleteBabyPhoto(it) }
                            )
                            else -> TipsAndProfileScreen(
                                state = state,
                                bottomPadding = dynamicBottom,
                                db = viewModel.db,
                                onToggleTipBookmark = { viewModel.toggleTipBookmark(it) },
                                onToggleCheckedEssential = { viewModel.toggleCheckedEssential(it) },
                                onSelectChild = { viewModel.selectChild(it) },
                                onSaveChild = { viewModel.saveChild(it, makeActive = true) },
                                onLanguageChange = { viewModel.setLanguage(it) },
                                onDarkModeChange = { viewModel.setSoftDarkMode(it) },
                                onSetPin = { viewModel.setPin(it) }
                            )
                        }
                    }
                }

                // Quick Temperature & Medication Dialogs from Home
                val activeChildId = state.activeChild!!.id
                if (showQuickTemp) {
                    AddTemperatureDialog(
                        childId = activeChildId,
                        onDismiss = { showQuickTemp = false },
                        onSave = {
                            viewModel.addHealthLog(it)
                            showQuickTemp = false
                        }
                    )
                }
                if (showQuickMed) {
                    AddMedicationDialog(
                        childId = activeChildId,
                        onDismiss = { showQuickMed = false },
                        onSave = {
                            viewModel.addHealthLog(it)
                            showQuickMed = false
                        }
                    )
                }
                if (showQuickDiaper) {
                    QuickDiaperDialog(
                        onDismiss = { showQuickDiaper = false },
                        onSave = { kind, notes ->
                            viewModel.logQuickDiaper(kind = kind, notes = notes)
                            showQuickDiaper = false
                            val label = when (kind) {
                                "DIAPER_WET" -> if (state.prefs.language == io.github.officialmelock.lumanest.core.AppLanguage.DE) "Windel (Pipi) gespeichert" else "Wet diaper saved"
                                "DIAPER_DIRTY" -> if (state.prefs.language == io.github.officialmelock.lumanest.core.AppLanguage.DE) "Windel (Stuhlgang) gespeichert" else "Dirty diaper saved"
                                else -> if (state.prefs.language == io.github.officialmelock.lumanest.core.AppLanguage.DE) "Windel (Beides) gespeichert" else "Wet & dirty diaper saved"
                            }
                            Toast.makeText(context, label, Toast.LENGTH_SHORT).show()
                        }
                    )
                }

                // Quick Child Profile Editor directly from Home Hero Card or "+ Kind" button
                editingChildFromHome?.let { targetChild ->
                    EditChildProfileDialog(
                        initial = targetChild,
                        onDismiss = { editingChildFromHome = null },
                        onSave = { updated ->
                            viewModel.saveChild(updated, makeActive = true)
                            editingChildFromHome = null
                        }
                    )
                }

                // Gentle, never-annoying Ko-fi prompt (only in GitHub flavor, never in Google Play flavor)
                if (BuildConfig.ENABLE_EXTERNAL_DONATIONS && showGentleKofi) {
                    GentleKofiSupportDialog(
                        onOpenKofi = {
                            viewModel.dismissGentleKofiPrompt(forever = false)
                            BrandIdentity.openExternalUrl(context, BrandIdentity.KOFI_URL)
                        },
                        onLater = { viewModel.dismissGentleKofiPrompt(forever = false) },
                        onDismissForever = { viewModel.dismissGentleKofiPrompt(forever = true) }
                    )
                }

                // Full-Screen Nightlight & Nursing Lamp Overlay
                if (showNightlight) {
                    FullscreenNightlightOverlay(onClose = { showNightlight = false })
                }
            }
        }
    }
}

private data class NavTabItem(
    val index: Int,
    val labelDe: String,
    val labelEn: String,
    val icon: ImageVector
)

private val MainNavTabs = listOf(
    NavTabItem(0, "Heute", "Home", Icons.Outlined.Home),
    NavTabItem(1, "Gesundheit", "Health", Icons.Outlined.FavoriteBorder),
    NavTabItem(2, "Nahrung", "Feeding", Icons.Outlined.LocalDrink),
    NavTabItem(3, "Tools", "Tools", Icons.Outlined.GraphicEq),
    NavTabItem(4, "Tipps", "Tips", Icons.Outlined.AutoAwesome)
)

@Composable
private fun PastelLuxuryBottomBar(
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    val palette = LocalPastelPalette.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        shape = RoundedCornerShape(28.dp),
        color = palette.card.copy(alpha = 0.97f),
        border = BorderStroke(1.dp, palette.hairline),
        shadowElevation = if (palette.isDark) 2.dp else 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MainNavTabs.forEach { tab ->
                val selected = tab.index == selectedIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (selected) palette.sageSoft else Color.Transparent)
                        .clickable { onSelect(tab.index) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tr(tab.labelDe, tab.labelEn),
                            tint = if (selected) palette.sageDeep else palette.inkMuted,
                            modifier = Modifier.size(21.dp)
                        )
                        Text(
                            text = tr(tab.labelDe, tab.labelEn),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) palette.sageDeep else palette.inkMuted,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

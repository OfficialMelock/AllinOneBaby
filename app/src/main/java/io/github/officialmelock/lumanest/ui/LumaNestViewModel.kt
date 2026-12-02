/*
 * LumaNest — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.officialmelock.lumanest.BuildConfig
import io.github.officialmelock.lumanest.LumaNestApplication
import io.github.officialmelock.lumanest.audio.AudioPlaybackController
import io.github.officialmelock.lumanest.audio.SoundPlaybackState
import io.github.officialmelock.lumanest.audio.StoryAudioManager
import io.github.officialmelock.lumanest.audio.StoryPlaybackUiState
import io.github.officialmelock.lumanest.core.AppLanguage
import io.github.officialmelock.lumanest.core.DateTimeUtils
import io.github.officialmelock.lumanest.core.FeedingAlarmScheduler
import io.github.officialmelock.lumanest.core.SecurityUtils
import io.github.officialmelock.lumanest.data.local.BabyPhotoEntity
import io.github.officialmelock.lumanest.data.local.CareLogEntity
import io.github.officialmelock.lumanest.data.local.CheckupRecordEntity
import io.github.officialmelock.lumanest.data.local.ChildEntity
import io.github.officialmelock.lumanest.data.local.CustomAudioStoryEntity
import io.github.officialmelock.lumanest.data.local.FeedingEntryEntity
import io.github.officialmelock.lumanest.data.local.GrowthEntryEntity
import io.github.officialmelock.lumanest.data.local.HealthLogEntity
import io.github.officialmelock.lumanest.data.local.IllnessEpisodeEntity
import io.github.officialmelock.lumanest.data.local.PhotoAlbumEntity
import io.github.officialmelock.lumanest.data.local.TipBookmarkEntity
import io.github.officialmelock.lumanest.data.local.ToothRecordEntity
import io.github.officialmelock.lumanest.data.prefs.UserPrefs
import io.github.officialmelock.lumanest.domain.BabyRecommendationEngine
import io.github.officialmelock.lumanest.domain.ComputedScheduleItem
import io.github.officialmelock.lumanest.domain.SmartBabyRecommendation
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

data class NursingTimerState(
    val isRunning: Boolean = false,
    val side: String = "LEFT", // LEFT, RIGHT
    val startEpochMillis: Long = 0L,
    val elapsedSeconds: Long = 0L
)

data class SleepTimerState(
    val isRunning: Boolean = false,
    val startEpochMillis: Long = 0L,
    val elapsedSeconds: Long = 0L
)

data class LumaNestUiState(
    val isLoaded: Boolean = false,
    val prefs: UserPrefs = UserPrefs(),
    val children: List<ChildEntity> = emptyList(),
    val activeChild: ChildEntity? = null,
    val growthEntries: List<GrowthEntryEntity> = emptyList(),
    val illnessEpisodes: List<IllnessEpisodeEntity> = emptyList(),
    val healthLogs: List<HealthLogEntity> = emptyList(),
    val feedingEntries: List<FeedingEntryEntity> = emptyList(),
    val careLogs: List<CareLogEntity> = emptyList(),
    val checkupRecords: List<CheckupRecordEntity> = emptyList(),
    val evaluatedSchedule: List<ComputedScheduleItem> = emptyList(),
    val smartRecommendations: List<SmartBabyRecommendation> = emptyList(),
    val toothRecords: List<ToothRecordEntity> = emptyList(),
    val photoAlbums: List<PhotoAlbumEntity> = emptyList(),
    val babyPhotos: List<BabyPhotoEntity> = emptyList(),
    val customAudioStories: List<CustomAudioStoryEntity> = emptyList(),
    val bookmarkedTipIds: Set<String> = emptySet(),
    val soundState: SoundPlaybackState = SoundPlaybackState(),
    val storyState: StoryPlaybackUiState = StoryPlaybackUiState(),
    val nursingTimer: NursingTimerState = NursingTimerState(),
    val sleepTimer: SleepTimerState = SleepTimerState()
)

@OptIn(ExperimentalCoroutinesApi::class)
class LumaNestViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as LumaNestApplication
    val db = app.database
    val prefsRepo = app.preferences
    val storyAudioManager: StoryAudioManager = app.storyAudioManager

    private val _nursingTimer = MutableStateFlow(NursingTimerState())
    private val _sleepTimer = MutableStateFlow(SleepTimerState())
    private val _pinUnlocked = MutableStateFlow(false)
    val pinUnlocked: StateFlow<Boolean> = _pinUnlocked.asStateFlow()

    private val _showGentleKofiPrompt = MutableStateFlow(false)
    val showGentleKofiPrompt: StateFlow<Boolean> = _showGentleKofiPrompt.asStateFlow()

    init {
        viewModelScope.launch {
            prefsRepo.recordAppLaunch()
        }
        // Live ticker for breastfeeding & sleep timers
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                val now = System.currentTimeMillis()
                val nt = _nursingTimer.value
                if (nt.isRunning) {
                    _nursingTimer.update { it.copy(elapsedSeconds = ((now - it.startEpochMillis) / 1000L).coerceAtLeast(0)) }
                }
                val st = _sleepTimer.value
                if (st.isRunning) {
                    _sleepTimer.update { it.copy(elapsedSeconds = ((now - it.startEpochMillis) / 1000L).coerceAtLeast(0)) }
                }
            }
        }
        // Evaluate once whether gentle, non-annoying Ko-fi appreciation sheet is due (GitHub flavor only)
        if (BuildConfig.ENABLE_EXTERNAL_DONATIONS) {
            viewModelScope.launch {
                delay(2500L)
                prefsRepo.prefsFlow.collect { p ->
                    if (p.shouldShowGentleSupportPrompt()) {
                        _showGentleKofiPrompt.value = true
                    }
                    return@collect
                }
            }
        }
    }

    private val activeChildFlow = combine(
        db.childDao().observeAll(),
        prefsRepo.prefsFlow
    ) { children, prefs ->
        val active = children.firstOrNull { it.id == prefs.activeChildId } ?: children.firstOrNull()
        Triple(children, active, prefs)
    }

    private val childDataFlow = activeChildFlow.flatMapLatest { (children, active, prefs) ->
        if (active == null) {
            flowOf(
                ChildBundle(
                    children = children,
                    activeChild = null,
                    prefs = prefs
                )
            )
        } else {
            val childId = active.id
            val healthFlow = combine(
                db.growthDao().observeForChild(childId),
                db.healthDao().observeEpisodes(childId),
                db.healthDao().observeLogs(childId)
            ) { growth, episodes, logs -> Triple(growth, episodes, logs) }

            val dailyFlow = combine(
                db.feedingDao().observeForChild(childId),
                db.careLogDao().observeForChild(childId),
                db.checkupDao().observeForChild(childId),
                db.toothDao().observeForChild(childId)
            ) { feed, care, checkups, teeth -> Quad(feed, care, checkups, teeth) }

            val photoFlow = combine(
                db.photoDao().observeAlbumsForChild(childId),
                db.photoDao().observePhotosForChild(childId)
            ) { albums, photos -> albums to photos }

            combine(healthFlow, dailyFlow, photoFlow) { (growth, episodes, logs), (feed, care, checkups, teeth), (albums, photos) ->
                val evaluated = BabyRecommendationEngine.evaluateSchedule(active, checkups)
                val recs = BabyRecommendationEngine.buildSmartRecommendations(active, evaluated, prefs.language)
                ChildBundle(
                    children = children,
                    activeChild = active,
                    prefs = prefs,
                    growth = growth,
                    episodes = episodes,
                    logs = logs,
                    feedings = feed,
                    careLogs = care,
                    checkups = checkups,
                    evaluatedSchedule = evaluated,
                    recommendations = recs,
                    teeth = teeth,
                    photoAlbums = albums,
                    babyPhotos = photos
                )
            }
        }
    }

    private val auxiliaryFlow = combine(
        db.customAudioDao().observeAll(),
        db.tipBookmarkDao().observeBookmarkedIds().map { it.toSet() },
        AudioPlaybackController.state,
        storyAudioManager.state
    ) { audioStories, bookmarks, sound, story -> Quad(audioStories, bookmarks, sound, story) }

    val uiState: StateFlow<LumaNestUiState> = combine(
        childDataFlow,
        auxiliaryFlow,
        _nursingTimer,
        _sleepTimer
    ) { bundle, aux, nursing, sleep ->
        LumaNestUiState(
            isLoaded = true,
            prefs = bundle.prefs,
            children = bundle.children,
            activeChild = bundle.activeChild,
            growthEntries = bundle.growth,
            illnessEpisodes = bundle.episodes,
            healthLogs = bundle.logs,
            feedingEntries = bundle.feedings,
            careLogs = bundle.careLogs,
            checkupRecords = bundle.checkups,
            evaluatedSchedule = bundle.evaluatedSchedule,
            smartRecommendations = bundle.recommendations,
            toothRecords = bundle.teeth,
            photoAlbums = bundle.photoAlbums,
            babyPhotos = bundle.babyPhotos,
            customAudioStories = aux.first,
            bookmarkedTipIds = aux.second,
            soundState = aux.third,
            storyState = aux.fourth,
            nursingTimer = nursing,
            sleepTimer = sleep
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LumaNestUiState()
    )

    // --- PIN & Preferences ---
    fun unlockPin() {
        _pinUnlocked.value = true
    }

    fun setPin(newPin: String) = viewModelScope.launch {
        prefsRepo.setPinHash(if (newPin.isBlank()) "" else SecurityUtils.hashPin(newPin))
        _pinUnlocked.value = true
    }

    fun setLanguage(lang: AppLanguage) = viewModelScope.launch {
        prefsRepo.setLanguage(lang)
    }

    fun setSoftDarkMode(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setSoftDarkMode(enabled)
    }

    fun dismissGentleKofiPrompt(forever: Boolean) = viewModelScope.launch {
        _showGentleKofiPrompt.value = false
        prefsRepo.markKofiPromptShown(dismissForever = forever)
    }

    // --- Children ---
    fun saveChild(child: ChildEntity, makeActive: Boolean = true) = viewModelScope.launch {
        val id = if (child.id == 0L) {
            db.childDao().insert(child)
        } else {
            db.childDao().update(child)
            child.id
        }
        if (makeActive) prefsRepo.setActiveChildId(id)
    }

    fun selectChild(childId: Long) = viewModelScope.launch {
        prefsRepo.setActiveChildId(childId)
    }

    fun deleteChild(child: ChildEntity) = viewModelScope.launch {
        db.childDao().delete(child)
    }

    // --- Health, Illness & Medication ---
    fun addIllnessEpisode(episode: IllnessEpisodeEntity) = viewModelScope.launch {
        db.healthDao().insertEpisode(episode)
    }

    fun closeIllnessEpisode(episode: IllnessEpisodeEntity) = viewModelScope.launch {
        db.healthDao().updateEpisode(episode.copy(endTimeMillis = System.currentTimeMillis()))
    }

    fun deleteIllnessEpisode(episode: IllnessEpisodeEntity) = viewModelScope.launch {
        db.healthDao().deleteEpisode(episode)
    }

    fun addHealthLog(log: HealthLogEntity) = viewModelScope.launch {
        db.healthDao().insertLog(log)
    }

    fun deleteHealthLog(log: HealthLogEntity) = viewModelScope.launch {
        db.healthDao().deleteLog(log)
    }

    // --- Growth ---
    fun addGrowthEntry(entry: GrowthEntryEntity) = viewModelScope.launch {
        db.growthDao().insert(entry)
    }

    fun deleteGrowthEntry(entry: GrowthEntryEntity) = viewModelScope.launch {
        db.growthDao().delete(entry)
    }

    // --- Feeding & Timers ---
    fun startOrSwitchNursing(side: String) {
        val current = _nursingTimer.value
        if (current.isRunning && current.side == side) return
        if (current.isRunning) {
            stopAndSaveNursing()
        }
        _nursingTimer.value = NursingTimerState(
            isRunning = true,
            side = side,
            startEpochMillis = System.currentTimeMillis(),
            elapsedSeconds = 0L
        )
        viewModelScope.launch { prefsRepo.setLastBreastSide(side) }
    }

    fun stopAndSaveNursing(notes: String = "") {
        val current = _nursingTimer.value
        val childId = uiState.value.activeChild?.id ?: return
        if (!current.isRunning) return
        val secs = ((System.currentTimeMillis() - current.startEpochMillis) / 1000L).toInt().coerceAtLeast(10)
        val type = if (current.side == "LEFT") "BREAST_LEFT" else "BREAST_RIGHT"
        _nursingTimer.value = NursingTimerState(isRunning = false, side = current.side)
        viewModelScope.launch {
            db.feedingDao().insert(
                FeedingEntryEntity(
                    childId = childId,
                    timestampMillis = current.startEpochMillis,
                    type = type,
                    durationSeconds = secs,
                    notes = notes
                )
            )
            autoResetFeedingAlarmIfEnabled()
        }
    }

    fun cancelNursingTimer() {
        _nursingTimer.value = NursingTimerState()
    }

    fun addFeedingEntry(entry: FeedingEntryEntity) = viewModelScope.launch {
        db.feedingDao().insert(entry)
        autoResetFeedingAlarmIfEnabled()
    }

    private suspend fun autoResetFeedingAlarmIfEnabled() {
        val st = uiState.value
        if (st.prefs.feedingAlarmEnabled && st.prefs.feedingAlarmAutoReset) {
            val nextMillis = System.currentTimeMillis() + st.prefs.feedingAlarmIntervalMinutes * 60_000L
            prefsRepo.updateFeedingAlarm(
                enabled = true,
                intervalMinutes = st.prefs.feedingAlarmIntervalMinutes,
                nextEpochMillis = nextMillis,
                autoReset = true
            )
            FeedingAlarmScheduler.schedule(
                context = app,
                triggerAtMillis = nextMillis,
                childName = st.activeChild?.name.orEmpty(),
                lang = st.prefs.language
            )
        }
    }

    // --- Feeding Alarm ---
    fun configureFeedingAlarm(
        enabled: Boolean,
        intervalMinutes: Int,
        customTriggerMillis: Long? = null,
        autoReset: Boolean = uiState.value.prefs.feedingAlarmAutoReset
    ) = viewModelScope.launch {
        val st = uiState.value
        val nextMillis = if (enabled) {
            customTriggerMillis ?: (System.currentTimeMillis() + intervalMinutes.coerceAtLeast(15) * 60_000L)
        } else 0L
        prefsRepo.updateFeedingAlarm(
            enabled = enabled,
            intervalMinutes = intervalMinutes.coerceAtLeast(15),
            nextEpochMillis = nextMillis,
            autoReset = autoReset
        )
        if (enabled) {
            FeedingAlarmScheduler.schedule(
                context = app,
                triggerAtMillis = nextMillis,
                childName = st.activeChild?.name.orEmpty(),
                lang = st.prefs.language
            )
        } else {
            FeedingAlarmScheduler.cancel(app)
        }
    }

    // --- Essentials Checklist & Favorite Contrast Cards ---
    fun toggleCheckedEssential(itemId: String) = viewModelScope.launch {
        prefsRepo.toggleCheckedEssential(itemId)
    }

    fun toggleFavoriteContrastCard(cardIndex: Int) = viewModelScope.launch {
        prefsRepo.toggleFavoriteContrastCard(cardIndex)
    }

    // --- Photo Albums & Daily Growth Time-Lapse ---
    fun ensureDefaultPhotoAlbums() = viewModelScope.launch {
        val child = uiState.value.activeChild ?: return@launch
        val existing = db.photoDao().getAlbumsForChild(child.id)
        if (existing.isEmpty()) {
            val lang = uiState.value.prefs.language
            db.photoDao().insertAlbum(
                PhotoAlbumEntity(
                    childId = child.id,
                    title = if (lang == AppLanguage.DE) "Tägliches Wachstums-Selfie" else "Daily Growth Close-Up",
                    description = if (lang == AppLanguage.DE) "Tägliche Gesichts-Aufnahmen für dein Wachstums-Zeitraffer-Video" else "Daily aligned portraits for your growth time-lapse video",
                    accentStyle = "PEACH",
                    isTimelapseAlbum = true
                )
            )
            db.photoDao().insertAlbum(
                PhotoAlbumEntity(
                    childId = child.id,
                    title = if (lang == AppLanguage.DE) "Erste Momente & Meilensteine" else "First Moments & Milestones",
                    description = if (lang == AppLanguage.DE) "Erstes Lächeln, erster Zahn, Ausflüge & Lieblingsfotos" else "First smile, first tooth, outings & treasured memories",
                    accentStyle = "SAGE",
                    isTimelapseAlbum = false
                )
            )
        }
    }

    fun createPhotoAlbum(title: String, description: String, accentStyle: String) = viewModelScope.launch {
        val childId = uiState.value.activeChild?.id ?: return@launch
        if (title.isBlank()) return@launch
        db.photoDao().insertAlbum(
            PhotoAlbumEntity(
                childId = childId,
                title = title.trim(),
                description = description.trim(),
                accentStyle = accentStyle,
                isTimelapseAlbum = false
            )
        )
    }

    fun deletePhotoAlbum(album: PhotoAlbumEntity) = viewModelScope.launch {
        if (album.isTimelapseAlbum) return@launch
        val photos = db.photoDao().getPhotosInAlbumAsc(album.id)
        photos.forEach { runCatching { File(it.filePath).delete() } }
        db.photoDao().deleteAlbum(album)
    }

    fun addBabyPhoto(
        albumId: Long,
        filePath: String,
        caption: String = "",
        isTimelapseFrame: Boolean = false
    ) = viewModelScope.launch {
        val child = uiState.value.activeChild ?: return@launch
        val ageSnapshot = DateTimeUtils.formatBabyAge(child.birthDateEpochDay, uiState.value.prefs.language)
        db.photoDao().insertPhoto(
            BabyPhotoEntity(
                childId = child.id,
                albumId = albumId,
                filePath = filePath,
                caption = caption.trim(),
                takenAtMillis = System.currentTimeMillis(),
                isTimelapseFrame = isTimelapseFrame,
                ageLabelSnapshot = ageSnapshot
            )
        )
    }

    fun deleteBabyPhoto(photo: BabyPhotoEntity) = viewModelScope.launch {
        runCatching { File(photo.filePath).delete() }
        db.photoDao().deletePhoto(photo)
    }

    fun deleteFeedingEntry(entry: FeedingEntryEntity) = viewModelScope.launch {
        db.feedingDao().delete(entry)
    }

    // --- Sleep & Diaper Care Logs ---
    fun toggleSleepTimer() {
        val childId = uiState.value.activeChild?.id ?: return
        val st = _sleepTimer.value
        if (!st.isRunning) {
            _sleepTimer.value = SleepTimerState(
                isRunning = true,
                startEpochMillis = System.currentTimeMillis(),
                elapsedSeconds = 0L
            )
        } else {
            val end = System.currentTimeMillis()
            _sleepTimer.value = SleepTimerState()
            viewModelScope.launch {
                db.careLogDao().insert(
                    CareLogEntity(
                        childId = childId,
                        startTimeMillis = st.startEpochMillis,
                        endTimeMillis = end,
                        kind = "SLEEP"
                    )
                )
            }
        }
    }

    fun logQuickDiaper(kind: String, detail: String = "", notes: String = "") = viewModelScope.launch {
        val childId = uiState.value.activeChild?.id ?: return@launch
        db.careLogDao().insert(
            CareLogEntity(
                childId = childId,
                startTimeMillis = System.currentTimeMillis(),
                kind = kind,
                detail = detail,
                notes = notes.trim()
            )
        )
    }

    fun deleteCareLog(entry: CareLogEntity) = viewModelScope.launch {
        db.careLogDao().delete(entry)
    }

    // --- Checkups & Vaccinations ---
    fun saveCheckupRecord(record: CheckupRecordEntity) = viewModelScope.launch {
        db.checkupDao().upsert(record)
    }

    fun resetCheckupRecord(childId: Long, scheduleCode: String) = viewModelScope.launch {
        db.checkupDao().deleteByCode(childId, scheduleCode)
    }

    // --- Teeth ---
    fun toggleTooth(toothCode: String, erupted: Boolean, epochDay: Long) = viewModelScope.launch {
        val childId = uiState.value.activeChild?.id ?: return@launch
        if (erupted) {
            db.toothDao().upsert(
                ToothRecordEntity(
                    childId = childId,
                    toothCode = toothCode,
                    eruptedDateEpochDay = epochDay
                )
            )
        } else {
            db.toothDao().deleteByCode(childId, toothCode)
        }
    }

    // --- Custom Audio Stories & Recordings ---
    fun addCustomAudioStory(story: CustomAudioStoryEntity) = viewModelScope.launch {
        db.customAudioDao().insert(story)
    }

    fun deleteCustomAudioStory(story: CustomAudioStoryEntity) = viewModelScope.launch {
        if (story.sourceType == "RECORDED") {
            runCatching { File(story.uriOrPath).delete() }
        }
        db.customAudioDao().delete(story)
    }

    // --- Tip Bookmarks ---
    fun toggleTipBookmark(tipId: String) = viewModelScope.launch {
        if (uiState.value.bookmarkedTipIds.contains(tipId)) {
            db.tipBookmarkDao().delete(tipId)
        } else {
            db.tipBookmarkDao().insert(TipBookmarkEntity(tipId = tipId))
        }
    }
}

private data class ChildBundle(
    val children: List<ChildEntity>,
    val activeChild: ChildEntity?,
    val prefs: UserPrefs,
    val growth: List<GrowthEntryEntity> = emptyList(),
    val episodes: List<IllnessEpisodeEntity> = emptyList(),
    val logs: List<HealthLogEntity> = emptyList(),
    val feedings: List<FeedingEntryEntity> = emptyList(),
    val careLogs: List<CareLogEntity> = emptyList(),
    val checkups: List<CheckupRecordEntity> = emptyList(),
    val evaluatedSchedule: List<ComputedScheduleItem> = emptyList(),
    val recommendations: List<SmartBabyRecommendation> = emptyList(),
    val teeth: List<ToothRecordEntity> = emptyList(),
    val photoAlbums: List<PhotoAlbumEntity> = emptyList(),
    val babyPhotos: List<BabyPhotoEntity> = emptyList()
)

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

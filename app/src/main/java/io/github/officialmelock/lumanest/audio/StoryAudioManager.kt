/*
 * AllinOneBaby — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import io.github.officialmelock.lumanest.core.BiText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.io.File

data class StudioAudiobookChapter(
    val index: Int,
    val title: BiText,
    val startSec: Int,
    val summary: BiText
)

data class StudioAudiobook(
    val id: String,
    val languageCode: String, // "DE" or "EN"
    val assetPath: String,
    val title: BiText,
    val subtitle: BiText,
    val narrator: BiText,
    val voiceGender: String, // FEMALE, MALE
    val ageHint: BiText,
    val accent: String,
    val durationSec: Int,
    val chapters: List<StudioAudiobookChapter>
) {
    val durationMinutes: Int get() = ((durationSec + 30) / 60).coerceAtLeast(1)
}

data class StoryPlaybackUiState(
    val audiobooks: List<StudioAudiobook> = emptyList(),
    val activeAudiobookId: String? = null,
    val isPlayingAudiobook: Boolean = false,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val playbackSpeed: Float = 1.0f,
    val loopAudiobook: Boolean = false,
    val sleepTimerMinutes: Int = 0, // 0 = Off / Play full story
    val sleepTimerEndEpochMs: Long = 0L,
    val isRecording: Boolean = false,
    val recordingStartMillis: Long = 0L,
    val activeCustomAudioId: Long? = null,
    val isPlayingCustomAudio: Boolean = false,
    val customLoopEnabled: Boolean = true
) {
    val activeAudiobook: StudioAudiobook?
        get() = audiobooks.firstOrNull { it.id == activeAudiobookId }

    val currentChapterIndex: Int
        get() {
            val book = activeAudiobook ?: return 0
            val posSec = positionMs / 1000
            return book.chapters.indexOfLast { posSec >= it.startSec }.coerceAtLeast(0)
        }
}

/**
 * 100% Offline Studio Audiobook Player & Parent Recording Studio:
 * 1) Plays full 30+ minute pre-mastered expressive Neural Studio Audiobooks (female & male voices)
 *    with chapter navigation, scrubbing, -15s/+15s skip, playback speed, sleep timer fade-out & lock-screen service.
 * 2) Local Voice Recorder ("Mama/Papa liest vor") saved privately on device.
 * 3) Local MediaPlayer for recorded stories & imported MP3/M4A audiobooks.
 */
class StoryAudioManager(private val appContext: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _state = MutableStateFlow(StoryPlaybackUiState())
    val state: StateFlow<StoryPlaybackUiState> = _state.asStateFlow()

    private var audiobookPlayer: MediaPlayer? = null
    private var audiobookTicker: Job? = null
    private var customPlayer: MediaPlayer? = null
    private var mediaRecorder: MediaRecorder? = null
    private var activeRecordingFile: File? = null

    init {
        loadBundledAudiobooks()
    }

    private fun loadBundledAudiobooks() {
        runCatching {
            val raw = appContext.assets.open("audio/audiobooks/catalog.json").bufferedReader().use { it.readText() }
            val arr = JSONArray(raw)
            val list = mutableListOf<StudioAudiobook>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val chArr = o.optJSONArray("chapters") ?: JSONArray()
                val chapters = mutableListOf<StudioAudiobookChapter>()
                for (c in 0 until chArr.length()) {
                    val co = chArr.getJSONObject(c)
                    chapters += StudioAudiobookChapter(
                        index = co.optInt("index", c),
                        title = BiText(co.optString("title_de"), co.optString("title_en")),
                        startSec = co.optInt("start_sec", 0),
                        summary = BiText(co.optString("summary_de"), co.optString("summary_en"))
                    )
                }
                list += StudioAudiobook(
                    id = o.optString("id"),
                    languageCode = o.optString("language", "DE").uppercase(),
                    assetPath = o.optString("asset_path"),
                    title = BiText(o.optString("title_de"), o.optString("title_en")),
                    subtitle = BiText(o.optString("subtitle_de"), o.optString("subtitle_en")),
                    narrator = BiText(o.optString("narrator_de"), o.optString("narrator_en")),
                    voiceGender = o.optString("voice_gender", "FEMALE"),
                    ageHint = BiText(o.optString("age_de"), o.optString("age_en")),
                    accent = o.optString("accent", "LAVENDER"),
                    durationSec = o.optInt("duration_sec", 1800),
                    chapters = chapters
                )
            }
            _state.update { it.copy(audiobooks = list) }
        }
    }

    fun playOrPauseAudiobook(book: StudioAudiobook, startAtSec: Int? = null) {
        val st = _state.value
        if (st.activeAudiobookId == book.id && audiobookPlayer != null && startAtSec == null) {
            if (st.isPlayingAudiobook) {
                pauseAudiobook()
            } else {
                resumeAudiobook()
            }
            return
        }

        // Stop any custom recording playback before starting studio audiobook
        stopCustomAudio()
        releaseAudiobookPlayer()

        val timerMin = _state.value.sleepTimerMinutes
        val endMs = if (timerMin > 0) System.currentTimeMillis() + timerMin * 60_000L else 0L

        runCatching {
            val afd = appContext.assets.openFd(book.assetPath)
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                isLooping = _state.value.loopAudiobook
                setVolume(1f, 1f)
                setOnCompletionListener {
                    if (!_state.value.loopAudiobook) {
                        _state.update { s -> s.copy(isPlayingAudiobook = false, positionMs = 0) }
                        AudioPlaybackController.clearExternalNotificationIfIdle(appContext)
                    }
                }
                prepare()
                runCatching {
                    playbackParams = playbackParams.setSpeed(_state.value.playbackSpeed)
                }
                if (startAtSec != null && startAtSec > 0) {
                    seekTo((startAtSec * 1000).coerceIn(0, duration))
                }
                start()
            }
            audiobookPlayer = mp
            _state.update {
                it.copy(
                    activeAudiobookId = book.id,
                    isPlayingAudiobook = true,
                    positionMs = mp.currentPosition,
                    durationMs = mp.duration.coerceAtLeast(book.durationSec * 1000),
                    sleepTimerEndEpochMs = endMs
                )
            }
            AudioPlaybackController.setExternalNotification(
                appContext,
                book.title.get(AudioPlaybackController.currentLanguage)
            )
            startAudiobookTicker()
        }
    }

    fun pauseAudiobook() {
        runCatching { audiobookPlayer?.pause() }
        audiobookTicker?.cancel()
        _state.update { it.copy(isPlayingAudiobook = false) }
        AudioPlaybackController.clearExternalNotificationIfIdle(appContext)
    }

    fun resumeAudiobook() {
        val mp = audiobookPlayer ?: return
        val book = _state.value.activeAudiobook ?: return
        runCatching {
            mp.setVolume(1f, 1f)
            mp.start()
        }
        _state.update { it.copy(isPlayingAudiobook = true) }
        AudioPlaybackController.setExternalNotification(
            appContext,
            book.title.get(AudioPlaybackController.currentLanguage)
        )
        startAudiobookTicker()
    }

    fun stopAudiobook() {
        releaseAudiobookPlayer()
        _state.update {
            it.copy(
                isPlayingAudiobook = false,
                positionMs = 0,
                sleepTimerEndEpochMs = 0L
            )
        }
        AudioPlaybackController.clearExternalNotificationIfIdle(appContext)
    }

    fun seekAudiobookTo(ms: Int) {
        val dur = _state.value.durationMs.coerceAtLeast(1000)
        val clamped = ms.coerceIn(0, dur)
        runCatching { audiobookPlayer?.seekTo(clamped) }
        _state.update { it.copy(positionMs = clamped) }
    }

    fun skipBySeconds(deltaSec: Int) {
        seekAudiobookTo(_state.value.positionMs + deltaSec * 1000)
    }

    fun jumpToChapter(book: StudioAudiobook, chapter: StudioAudiobookChapter) {
        if (_state.value.activeAudiobookId == book.id && audiobookPlayer != null) {
            seekAudiobookTo(chapter.startSec * 1000)
            if (!_state.value.isPlayingAudiobook) resumeAudiobook()
        } else {
            playOrPauseAudiobook(book, startAtSec = chapter.startSec)
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.8f, 1.25f)
        runCatching {
            audiobookPlayer?.let { mp ->
                val wasPlaying = mp.isPlaying
                mp.playbackParams = mp.playbackParams.setSpeed(clamped)
                if (!wasPlaying) mp.pause()
            }
        }
        _state.update { it.copy(playbackSpeed = clamped) }
    }

    fun toggleLoopAudiobook() {
        val next = !_state.value.loopAudiobook
        runCatching { audiobookPlayer?.isLooping = next }
        _state.update { it.copy(loopAudiobook = next) }
    }

    fun setAudiobookSleepTimer(minutes: Int) {
        val endMs = if (minutes > 0 && _state.value.isPlayingAudiobook) {
            System.currentTimeMillis() + minutes * 60_000L
        } else 0L
        _state.update { it.copy(sleepTimerMinutes = minutes, sleepTimerEndEpochMs = endMs) }
    }

    private fun startAudiobookTicker() {
        audiobookTicker?.cancel()
        audiobookTicker = scope.launch {
            while (_state.value.isPlayingAudiobook) {
                delay(500L)
                val mp = audiobookPlayer ?: break
                val pos = runCatching { mp.currentPosition }.getOrDefault(0)
                val dur = runCatching { mp.duration }.getOrDefault(_state.value.durationMs).coerceAtLeast(1000)
                val endAt = _state.value.sleepTimerEndEpochMs
                if (endAt > 0L) {
                    val rem = endAt - System.currentTimeMillis()
                    if (rem <= 0L) {
                        pauseAudiobook()
                        _state.update { it.copy(sleepTimerEndEpochMs = 0L) }
                        break
                    }
                    if (rem < 20_000L) {
                        val f = (rem / 20_000f).coerceIn(0f, 1f)
                        runCatching { mp.setVolume(f * f, f * f) }
                    }
                }
                _state.update { it.copy(positionMs = pos, durationMs = dur) }
            }
        }
    }

    private fun releaseAudiobookPlayer() {
        audiobookTicker?.cancel()
        audiobookTicker = null
        runCatching {
            audiobookPlayer?.stop()
            audiobookPlayer?.release()
        }
        audiobookPlayer = null
    }

    // --- Custom Recordings & Imported Local MP3/M4A ---

    fun toggleCustomLoop() {
        val next = !_state.value.customLoopEnabled
        runCatching { customPlayer?.isLooping = next }
        _state.update { it.copy(customLoopEnabled = next) }
    }

    fun startRecording(): Result<File> = runCatching {
        pauseAudiobook()
        stopCustomAudio()
        val dir = File(appContext.filesDir, "recordings").apply { mkdirs() }
        val file = File(dir, "story_${System.currentTimeMillis()}.m4a")
        val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(appContext)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }
        recorder.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setAudioEncodingBitRate(128_000)
            setAudioSamplingRate(44_100)
            setOutputFile(file.absolutePath)
            prepare()
            start()
        }
        mediaRecorder = recorder
        activeRecordingFile = file
        _state.update { it.copy(isRecording = true, recordingStartMillis = System.currentTimeMillis()) }
        file
    }

    fun stopRecording(): Pair<File?, Int> {
        val startedAt = _state.value.recordingStartMillis
        val durationSec = if (startedAt > 0L) ((System.currentTimeMillis() - startedAt) / 1000L).toInt().coerceAtLeast(1) else 0
        runCatching {
            mediaRecorder?.stop()
            mediaRecorder?.release()
        }
        mediaRecorder = null
        val saved = activeRecordingFile
        activeRecordingFile = null
        _state.update { it.copy(isRecording = false, recordingStartMillis = 0L) }
        return Pair(saved, durationSec)
    }

    fun playOrStopCustomAudio(storyId: Long, uriOrPath: String): Result<Unit> = runCatching {
        if (_state.value.isPlayingCustomAudio && _state.value.activeCustomAudioId == storyId) {
            stopCustomAudio()
            return@runCatching
        }
        pauseAudiobook()
        stopCustomAudio()

        val player = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            if (uriOrPath.startsWith("content://") || uriOrPath.startsWith("file://")) {
                setDataSource(appContext, Uri.parse(uriOrPath))
            } else {
                setDataSource(uriOrPath)
            }
            isLooping = _state.value.customLoopEnabled
            setOnCompletionListener {
                if (!it.isLooping) {
                    _state.update { st -> st.copy(isPlayingCustomAudio = false, activeCustomAudioId = null) }
                }
            }
            prepare()
            start()
        }
        customPlayer = player
        _state.update { it.copy(activeCustomAudioId = storyId, isPlayingCustomAudio = true) }
    }

    fun stopCustomAudio() {
        runCatching {
            customPlayer?.stop()
            customPlayer?.release()
        }
        customPlayer = null
        _state.update { it.copy(isPlayingCustomAudio = false, activeCustomAudioId = null) }
    }

    fun release() {
        releaseAudiobookPlayer()
        stopCustomAudio()
        if (_state.value.isRecording) stopRecording()
    }
}

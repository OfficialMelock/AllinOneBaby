/*
 * AllinOneBaby — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest.audio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import io.github.officialmelock.lumanest.MainActivity
import io.github.officialmelock.lumanest.R
import io.github.officialmelock.lumanest.core.AppLanguage
import io.github.officialmelock.lumanest.core.BrandIdentity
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

data class SoundPlaybackState(
    val isPlaying: Boolean = false,
    val currentTrack: HqSoundTrack = HqSoundCatalog.tracks.first(),
    val loopEnabled: Boolean = true,
    val volume: Float = 0.85f,
    val positionMs: Int = 0,
    val durationMs: Int = HqSoundCatalog.tracks.first().durationSec * 1000,
    val timerMinutes: Int = 30, // 0 = Endless Loop
    val timerEndEpochMs: Long = 0L
) {
    val activeTrackTitleDe: String get() = currentTrack.title.de
    val activeTrackTitleEn: String get() = currentTrack.title.en
}

/**
 * Studio HQ Lullaby & Sleep-Sound Player Controller.
 * Plays stereo 44.1 kHz studio-mastered M4A tracks from assets with seamless looping,
 * smooth 30-second sleep-timer fade-out, track skipping, and lock-screen ForegroundService.
 */
object AudioPlaybackController {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _state = MutableStateFlow(SoundPlaybackState())
    val state: StateFlow<SoundPlaybackState> = _state.asStateFlow()

    private var player: MediaPlayer? = null
    private var tickerJob: Job? = null
    @Volatile private var notificationSubtitle: String = ""
    @Volatile var currentLanguage: AppLanguage = AppLanguage.DE

    fun getNotificationSubtitle(): String =
        notificationSubtitle.ifBlank { _state.value.currentTrack.title.get(currentLanguage) }

    fun setExternalNotification(context: Context, subtitle: String) {
        notificationSubtitle = subtitle
        startServiceSafely(context)
    }

    fun clearExternalNotificationIfIdle(context: Context) {
        if (!_state.value.isPlaying) {
            notificationSubtitle = ""
            runCatching { context.stopService(Intent(context, BabyAudioService::class.java)) }
        }
    }

    fun playTrack(context: Context, track: HqSoundTrack) {
        val current = _state.value
        if (current.currentTrack.id == track.id && current.isPlaying) {
            pause(context)
            return
        }
        if (current.currentTrack.id == track.id && player != null && !current.isPlaying) {
            resume(context)
            return
        }

        releasePlayerOnly()
        val appCtx = context.applicationContext
        val timerMin = _state.value.timerMinutes
        val endMs = if (timerMin > 0) System.currentTimeMillis() + timerMin * 60_000L else 0L

        runCatching {
            val afd = appCtx.assets.openFd(track.assetPath)
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                isLooping = _state.value.loopEnabled
                val v = _state.value.volume
                setVolume(v, v)
                setOnCompletionListener {
                    if (!_state.value.loopEnabled) {
                        nextTrack(appCtx)
                    }
                }
                prepare()
                start()
            }
            player = mp
            notificationSubtitle = track.title.get(currentLanguage)
            _state.update {
                it.copy(
                    isPlaying = true,
                    currentTrack = track,
                    positionMs = 0,
                    durationMs = mp.duration.coerceAtLeast(1000),
                    timerEndEpochMs = endMs
                )
            }
            startTicker(appCtx)
            startServiceSafely(appCtx)
        }
    }

    fun togglePlay(context: Context) {
        val st = _state.value
        if (st.isPlaying) {
            pause(context)
        } else if (player != null) {
            resume(context)
        } else {
            playTrack(context, st.currentTrack)
        }
    }

    fun pause(context: Context) {
        runCatching { player?.pause() }
        tickerJob?.cancel()
        _state.update { it.copy(isPlaying = false) }
        runCatching { context.stopService(Intent(context, BabyAudioService::class.java)) }
    }

    fun resume(context: Context) {
        val mp = player ?: return playTrack(context, _state.value.currentTrack)
        val timerMin = _state.value.timerMinutes
        val endMs = if (timerMin > 0 && _state.value.timerEndEpochMs <= System.currentTimeMillis()) {
            System.currentTimeMillis() + timerMin * 60_000L
        } else _state.value.timerEndEpochMs

        val v = _state.value.volume
        runCatching {
            mp.setVolume(v, v)
            mp.start()
        }
        notificationSubtitle = _state.value.currentTrack.title.get(currentLanguage)
        _state.update { it.copy(isPlaying = true, timerEndEpochMs = endMs) }
        startTicker(context.applicationContext)
        startServiceSafely(context.applicationContext)
    }

    fun nextTrack(context: Context) {
        val list = HqSoundCatalog.tracks
        val idx = list.indexOfFirst { it.id == _state.value.currentTrack.id }.coerceAtLeast(0)
        val next = list[(idx + 1) % list.size]
        playTrack(context, next)
    }

    fun previousTrack(context: Context) {
        val list = HqSoundCatalog.tracks
        val idx = list.indexOfFirst { it.id == _state.value.currentTrack.id }.coerceAtLeast(0)
        val prev = list[(idx + list.size - 1) % list.size]
        playTrack(context, prev)
    }

    fun seekTo(ms: Int) {
        val clamped = ms.coerceIn(0, _state.value.durationMs)
        runCatching { player?.seekTo(clamped) }
        _state.update { it.copy(positionMs = clamped) }
    }

    fun toggleLoop() {
        val next = !_state.value.loopEnabled
        runCatching { player?.isLooping = next }
        _state.update { it.copy(loopEnabled = next) }
    }

    fun setVolume(vol: Float) {
        val clamped = vol.coerceIn(0.05f, 1f)
        runCatching { player?.setVolume(clamped, clamped) }
        _state.update { it.copy(volume = clamped) }
    }

    fun setTimerMinutes(minutes: Int) {
        val endMs = if (minutes > 0 && _state.value.isPlaying) {
            System.currentTimeMillis() + minutes * 60_000L
        } else 0L
        _state.update { it.copy(timerMinutes = minutes, timerEndEpochMs = endMs) }
    }

    fun stop(context: Context) {
        releasePlayerOnly()
        notificationSubtitle = ""
        _state.update { it.copy(isPlaying = false, positionMs = 0, timerEndEpochMs = 0L) }
        runCatching { context.stopService(Intent(context, BabyAudioService::class.java)) }
    }

    private fun releasePlayerOnly() {
        tickerJob?.cancel()
        tickerJob = null
        runCatching {
            player?.stop()
            player?.release()
        }
        player = null
    }

    private fun startTicker(appContext: Context) {
        tickerJob?.cancel()
        tickerJob = scope.launch {
            while (_state.value.isPlaying) {
                delay(500L)
                val mp = player ?: break
                val pos = runCatching { mp.currentPosition }.getOrDefault(0)
                val dur = runCatching { mp.duration }.getOrDefault(_state.value.durationMs).coerceAtLeast(1000)
                val endAt = _state.value.timerEndEpochMs
                if (endAt > 0L) {
                    val remaining = endAt - System.currentTimeMillis()
                    if (remaining <= 0L) {
                        stop(appContext)
                        break
                    }
                    // Gentle 30-second fade-out before stopping
                    if (remaining < 30_000L) {
                        val frac = (remaining / 30_000f).coerceIn(0f, 1f)
                        val faded = _state.value.volume * frac * frac
                        runCatching { mp.setVolume(faded, faded) }
                    }
                }
                _state.update { it.copy(positionMs = pos, durationMs = dur) }
            }
        }
    }

    private fun startServiceSafely(context: Context) {
        runCatching {
            val intent = Intent(context, BabyAudioService::class.java).apply {
                action = BabyAudioService.ACTION_START
            }
            ContextCompat.startForegroundService(context, intent)
        }
    }
}

class BabyAudioService : Service() {

    companion object {
        const val CHANNEL_ID = "lumanest_sleep_audio"
        const val NOTIFICATION_ID = 7011
        const val ACTION_START = "io.github.officialmelock.lumanest.AUDIO_START"
        const val ACTION_STOP = "io.github.officialmelock.lumanest.AUDIO_STOP"
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createChannelIfNeeded()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            AudioPlaybackController.stop(applicationContext)
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        val notification = buildNotification()
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        }
        return START_STICKY
    }

    private fun createChannelIfNeeded() {
        val mgr = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val isDe = AudioPlaybackController.currentLanguage == AppLanguage.DE
        val channel = NotificationChannel(
            CHANNEL_ID,
            if (isDe) "AllinOneBaby Audio & Hörbücher" else "AllinOneBaby Audio & Audiobooks",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = if (isDe) {
                "HQ Wiegenlieder, Einschlaf-Klänge & 30-Minuten-Hörbücher im Hintergrund"
            } else {
                "HQ Lullabies, Sleep Sounds & 30-Minute Studio Audiobooks in background"
            }
            setSound(null, null)
            enableVibration(false)
        }
        mgr.createNotificationChannel(channel)
    }

    private fun buildNotification(): Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, BabyAudioService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_lumanest)
            .setContentTitle("${BrandIdentity.APP_NAME} · Audio")
            .setContentText(AudioPlaybackController.getNotificationSubtitle())
            .setContentIntent(openIntent)
            .setOngoing(true)
            .setSilent(true)
            .addAction(android.R.drawable.ic_media_pause, "Stop", stopIntent)
            .build()
    }
}

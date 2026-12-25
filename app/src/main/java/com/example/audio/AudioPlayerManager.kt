package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.audiofx.Equalizer
import android.media.audiofx.PresetReverb
import android.os.Build
import com.example.data.remote.NetworkClient
import com.example.domain.AudioPlaybackState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

/**
 * Standalone global AudioPlayerManager decoupled from the Quran Mushaf screen.
 * - Plays full verified Surah MP3 files (online or downloaded offline) and live Islamic radio streams.
 * - Respects AudioFocus cleanly for calls & background playback.
 * - Provides optional, subtle, non-destructive Android AudioFX (gentle voice clarity EQ,
 *   warmth, and light small-room reverb) without changing speed, pitch, or words.
 * - Automatically retries live radio streams briefly on transient network drops.
 */
class AudioPlayerManager(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private var mediaPlayer: MediaPlayer? = null
    private var equalizer: Equalizer? = null
    private var presetReverb: PresetReverb? = null
    private var progressJob: Job? = null
    private var reconnectJob: Job? = null
    private var onTrackCompleted: (() -> Unit)? = null
    private var focusRequest: AudioFocusRequest? = null

    private var lastSourceUrl: String? = null
    private var lastTitleAr: String = ""
    private var lastSubtitleAr: String = ""
    private var lastIsLive: Boolean = false
    private var lastReciterId: Int? = null
    private var lastSurahNumber: Int? = null
    private var reconnectAttempts: Int = 0

    private var currentVolume: Float = 1.0f
    private var clarityEnabled: Boolean = false
    private var warmthEnabled: Boolean = false
    private var softReverbEnabled: Boolean = false

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    private val focusChangeListener = AudioManager.OnAudioFocusChangeListener { focus ->
        when (focus) {
            AudioManager.AUDIOFOCUS_LOSS,
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                runCatching {
                    if (mediaPlayer?.isPlaying == true) {
                        mediaPlayer?.pause()
                        _state.value = _state.value.copy(isPlaying = false)
                        stopProgressUpdates()
                    }
                }
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                runCatching { mediaPlayer?.setVolume(currentVolume * 0.25f, currentVolume * 0.25f) }
            }
            AudioManager.AUDIOFOCUS_GAIN -> {
                runCatching { mediaPlayer?.setVolume(currentVolume, currentVolume) }
            }
        }
    }

    fun setOnTrackCompletedListener(listener: (() -> Unit)?) {
        onTrackCompleted = listener
    }

    fun playSource(
        urlOrLocalPath: String,
        titleAr: String,
        subtitleAr: String,
        isLiveStream: Boolean,
        reciterId: Int? = null,
        surahNumber: Int? = null,
        isRetry: Boolean = false
    ) {
        if (!isRetry) {
            reconnectAttempts = 0
            reconnectJob?.cancel()
        }
        lastSourceUrl = urlOrLocalPath
        lastTitleAr = titleAr
        lastSubtitleAr = subtitleAr
        lastIsLive = isLiveStream
        lastReciterId = reciterId
        lastSurahNumber = surahNumber

        releasePlayer()
        requestAudioFocus()

        _state.value = AudioPlaybackState(
            isPlaying = false,
            isBuffering = true,
            isLiveStream = isLiveStream,
            reconnecting = isRetry,
            titleAr = titleAr,
            subtitleAr = subtitleAr,
            reciterId = reciterId,
            surahNumber = surahNumber,
            repeatEnabled = _state.value.repeatEnabled,
            effectsSupported = true,
            clarityEnabled = clarityEnabled,
            warmthEnabled = warmthEnabled,
            softReverbEnabled = softReverbEnabled
        )

        val player = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            setOnPreparedListener { mp ->
                reconnectAttempts = 0
                mp.isLooping = !isLiveStream && _state.value.repeatEnabled
                mp.setVolume(currentVolume, currentVolume)
                attachAndApplyEffects(mp)
                mp.start()
                _state.value = _state.value.copy(
                    isPlaying = true,
                    isBuffering = false,
                    reconnecting = false,
                    durationMs = if (isLiveStream) 0L else mp.duration.toLong().coerceAtLeast(0L),
                    errorMessageAr = null
                )
                if (!isLiveStream) startProgressUpdates()
            }
            setOnCompletionListener {
                if (!_state.value.isLiveStream) {
                    if (_state.value.repeatEnabled) {
                        seekTo(0)
                        start()
                    } else {
                        _state.value = _state.value.copy(isPlaying = false, currentPositionMs = _state.value.durationMs)
                        stopProgressUpdates()
                        onTrackCompleted?.invoke()
                    }
                } else {
                    scheduleLiveReconnect()
                }
            }
            setOnErrorListener { _, what, extra ->
                stopProgressUpdates()
                if (isLiveStream && reconnectAttempts < 2) {
                    scheduleLiveReconnect()
                } else {
                    _state.value = _state.value.copy(
                        isPlaying = false,
                        isBuffering = false,
                        reconnecting = false,
                        errorMessageAr = "تعذّر تشغيل الصوت حاليًا (رمز $what/$extra). تحقّق من الاتصال بالإنترنت أو جرّب مصدرًا آخر."
                    )
                }
                true
            }
        }

        try {
            player.setDataSource(urlOrLocalPath)
            player.prepareAsync()
            mediaPlayer = player
        } catch (e: Exception) {
            player.release()
            _state.value = _state.value.copy(
                isPlaying = false,
                isBuffering = false,
                reconnecting = false,
                errorMessageAr = "تعذّر فتح الرابط الصوتي: ${e.localizedMessage ?: "خطأ غير معروف"}"
            )
        }
    }

    private fun scheduleLiveReconnect() {
        val url = lastSourceUrl ?: return
        reconnectAttempts++
        _state.value = _state.value.copy(
            isPlaying = false,
            isBuffering = true,
            reconnecting = true,
            errorMessageAr = "انقطع البث مؤقتًا — جارٍ إعادة الاتصال ($reconnectAttempts/2)..."
        )
        reconnectJob?.cancel()
        reconnectJob = scope.launch {
            delay(2500L)
            playSource(
                urlOrLocalPath = url,
                titleAr = lastTitleAr,
                subtitleAr = lastSubtitleAr,
                isLiveStream = true,
                reciterId = lastReciterId,
                surahNumber = lastSurahNumber,
                isRetry = true
            )
        }
    }

    fun applyEnhancementPrefs(clarity: Boolean, warmth: Boolean, softReverb: Boolean) {
        clarityEnabled = clarity
        warmthEnabled = warmth
        softReverbEnabled = softReverb
        _state.value = _state.value.copy(
            clarityEnabled = clarity,
            warmthEnabled = warmth,
            softReverbEnabled = softReverb
        )
        val mp = mediaPlayer
        if (mp != null) {
            applyEffectsToActiveSession()
        }
    }

    private fun attachAndApplyEffects(mp: MediaPlayer) {
        releaseEffects()
        val sessionId = runCatching { mp.audioSessionId }.getOrDefault(0)
        if (sessionId == 0) return

        var supported = false
        runCatching {
            equalizer = Equalizer(0, sessionId)
            supported = true
        }
        runCatching {
            presetReverb = PresetReverb(0, sessionId)
            mp.attachAuxEffect(presetReverb!!.id)
            mp.setAuxEffectSendLevel(if (softReverbEnabled) 0.14f else 0f)
            supported = true
        }
        _state.value = _state.value.copy(effectsSupported = supported)
        applyEffectsToActiveSession()
    }

    private fun applyEffectsToActiveSession() {
        runCatching {
            val eq = equalizer
            if (eq != null) {
                val wantEq = clarityEnabled || warmthEnabled
                eq.enabled = wantEq
                if (wantEq) {
                    val bands = eq.numberOfBands
                    val maxLevel = eq.bandLevelRange[1].toInt()
                    val minLevel = eq.bandLevelRange[0].toInt()
                    for (b in 0 until bands) {
                        val centerHz = eq.getCenterFreq(b.toShort()) / 1000 // Hz
                        var delta = 0
                        // Very subtle non-distorting voice presence & warmth boosts (capped well below clipping)
                        if (clarityEnabled && centerHz in 1800..4500) {
                            delta += (maxLevel * 0.22f).toInt()
                        }
                        if (clarityEnabled && centerHz < 120) {
                            delta += (minLevel * 0.10f).toInt() // trim subtle low rumble
                        }
                        if (warmthEnabled && centerHz in 140..420) {
                            delta += (maxLevel * 0.16f).toInt()
                        }
                        if (warmthEnabled && centerHz >= 6000) {
                            delta += (maxLevel * 0.08f).toInt()
                        }
                        eq.setBandLevel(b.toShort(), delta.coerceIn(minLevel, maxLevel).toShort())
                    }
                }
            }
        }
        runCatching {
            val rev = presetReverb
            if (rev != null) {
                rev.preset = PresetReverb.PRESET_SMALLROOM
                rev.enabled = softReverbEnabled
                mediaPlayer?.setAuxEffectSendLevel(if (softReverbEnabled) 0.14f else 0f)
            }
        }
    }

    private fun releaseEffects() {
        runCatching { equalizer?.release() }
        equalizer = null
        runCatching { presetReverb?.release() }
        presetReverb = null
    }

    private fun requestAudioFocus() {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    .setOnAudioFocusChangeListener(focusChangeListener)
                    .build()
                focusRequest = req
                audioManager.requestAudioFocus(req)
            } else {
                @Suppress("DEPRECATION")
                audioManager.requestAudioFocus(
                    focusChangeListener,
                    AudioManager.STREAM_MUSIC,
                    AudioManager.AUDIOFOCUS_GAIN
                )
            }
        }
    }

    private fun abandonAudioFocus() {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                focusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
            } else {
                @Suppress("DEPRECATION")
                audioManager.abandonAudioFocus(focusChangeListener)
            }
        }
    }

    fun togglePlayPause() {
        val mp = mediaPlayer ?: return
        try {
            if (mp.isPlaying) {
                mp.pause()
                _state.value = _state.value.copy(isPlaying = false)
                stopProgressUpdates()
            } else {
                requestAudioFocus()
                mp.start()
                _state.value = _state.value.copy(isPlaying = true)
                if (!_state.value.isLiveStream) startProgressUpdates()
            }
        } catch (_: Exception) {
            // Ignored if player not prepared yet
        }
    }

    fun seekTo(positionMs: Long) {
        val mp = mediaPlayer ?: return
        if (_state.value.isLiveStream) return
        try {
            val clamped = positionMs.coerceIn(0L, _state.value.durationMs.coerceAtLeast(0L))
            mp.seekTo(clamped.toInt())
            _state.value = _state.value.copy(currentPositionMs = clamped)
        } catch (_: Exception) {
        }
    }

    fun seekBy(deltaMs: Long) {
        seekTo(_state.value.currentPositionMs + deltaMs)
    }

    fun toggleRepeat() {
        val next = !_state.value.repeatEnabled
        _state.value = _state.value.copy(repeatEnabled = next)
        runCatching {
            if (!_state.value.isLiveStream) mediaPlayer?.isLooping = next
        }
    }

    fun setVolume(volume: Float) {
        currentVolume = volume.coerceIn(0f, 1f)
        runCatching {
            mediaPlayer?.setVolume(currentVolume, currentVolume)
        }
    }

    fun stopAndDismiss() {
        reconnectJob?.cancel()
        releasePlayer()
        abandonAudioFocus()
        _state.value = AudioPlaybackState(
            clarityEnabled = clarityEnabled,
            warmthEnabled = warmthEnabled,
            softReverbEnabled = softReverbEnabled
        )
    }

    private fun startProgressUpdates() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                val mp = mediaPlayer
                if (mp != null && _state.value.isPlaying) {
                    runCatching {
                        _state.value = _state.value.copy(
                            currentPositionMs = mp.currentPosition.toLong().coerceAtLeast(0L),
                            durationMs = mp.duration.toLong().coerceAtLeast(0L)
                        )
                    }
                }
                delay(400L)
            }
        }
    }

    private fun stopProgressUpdates() {
        progressJob?.cancel()
        progressJob = null
    }

    private fun releasePlayer() {
        stopProgressUpdates()
        releaseEffects()
        runCatching { mediaPlayer?.stop() }
        runCatching { mediaPlayer?.release() }
        mediaPlayer = null
    }

    fun recitationsDir(): File = File(context.filesDir, "recitations").apply { mkdirs() }

    /** Downloads a full Surah MP3 for offline playback without modifying audio speed or style. */
    suspend fun downloadSurahMp3(
        url: String,
        reciterId: Int,
        surahNumber: Int
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val outFile = File(recitationsDir(), "${reciterId}_${surahNumber}.mp3")
            val tmpFile = File(recitationsDir(), "${reciterId}_${surahNumber}.tmp")
            val request = Request.Builder().url(url).build()
            NetworkClient.okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("فشل التنزيل (HTTP ${response.code})")
                }
                val body = response.body ?: error("الملف الصوتي فارغ")
                FileOutputStream(tmpFile).use { fos ->
                    body.byteStream().use { input ->
                        input.copyTo(fos)
                    }
                }
            }
            if (outFile.exists()) outFile.delete()
            if (!tmpFile.renameTo(outFile)) {
                tmpFile.copyTo(outFile, overwrite = true)
                tmpFile.delete()
            }
            outFile
        }
    }

    fun calculateDownloadsSizeBytes(): Long {
        return recitationsDir().listFiles()?.sumOf { it.length() } ?: 0L
    }

    fun clearDownloadedFiles() {
        recitationsDir().listFiles()?.forEach { it.delete() }
    }
}

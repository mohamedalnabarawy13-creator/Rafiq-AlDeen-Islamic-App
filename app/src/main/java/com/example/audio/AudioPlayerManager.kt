package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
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
 * Plays full verified Surah MP3 files (online or downloaded offline) and live Islamic radio streams.
 */
class AudioPlayerManager(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null
    private var onTrackCompleted: (() -> Unit)? = null

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    fun setOnTrackCompletedListener(listener: (() -> Unit)?) {
        onTrackCompleted = listener
    }

    fun playSource(
        urlOrLocalPath: String,
        titleAr: String,
        subtitleAr: String,
        isLiveStream: Boolean,
        reciterId: Int? = null,
        surahNumber: Int? = null
    ) {
        releasePlayer()
        _state.value = AudioPlaybackState(
            isPlaying = false,
            isBuffering = true,
            isLiveStream = isLiveStream,
            titleAr = titleAr,
            subtitleAr = subtitleAr,
            reciterId = reciterId,
            surahNumber = surahNumber,
            repeatEnabled = _state.value.repeatEnabled
        )

        val player = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            setOnPreparedListener { mp ->
                mp.isLooping = !isLiveStream && _state.value.repeatEnabled
                mp.setVolume(currentVolume, currentVolume)
                mp.start()
                _state.value = _state.value.copy(
                    isPlaying = true,
                    isBuffering = false,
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
                }
            }
            setOnErrorListener { _, what, extra ->
                _state.value = _state.value.copy(
                    isPlaying = false,
                    isBuffering = false,
                    errorMessageAr = "تعذّر تشغيل الصوت حاليًا (رمز $what/$extra). تحقّق من الاتصال بالإنترنت أو جرّب مصدرًا آخر."
                )
                stopProgressUpdates()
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
                errorMessageAr = "تعذّر فتح الرابط الصوتي: ${e.localizedMessage ?: "خطأ غير معروف"}"
            )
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

    private var currentVolume: Float = 1.0f

    fun setVolume(volume: Float) {
        currentVolume = volume.coerceIn(0f, 1f)
        runCatching {
            mediaPlayer?.setVolume(currentVolume, currentVolume)
        }
    }

    fun stopAndDismiss() {
        releasePlayer()
        _state.value = AudioPlaybackState()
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
        runCatching {
            mediaPlayer?.stop()
        }
        runCatching {
            mediaPlayer?.release()
        }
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

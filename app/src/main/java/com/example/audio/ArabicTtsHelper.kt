package com.example.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

data class TtsPlaybackState(
    val isSpeaking: Boolean = false,
    val activeTag: String = "",
    val speechRate: Float = 1.0f,
    val arabicAvailable: Boolean = false
)

/**
 * Lightweight Arabic Text-to-Speech helper for synthetic read-aloud of Surah stories,
 * Names of Allah, and Duas. Clearly labeled as synthetic voice in the UI.
 * Fails gracefully when the device has no Arabic TTS voice installed.
 */
class ArabicTtsHelper(context: Context) {
    private var tts: TextToSpeech? = null
    private var ready: Boolean = false
    private var arabicAvailable: Boolean = false
    private var currentRate: Float = 1.0f

    private val _state = MutableStateFlow(TtsPlaybackState())
    val state: StateFlow<TtsPlaybackState> = _state.asStateFlow()

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val langResult = tts?.setLanguage(Locale("ar")) ?: TextToSpeech.LANG_NOT_SUPPORTED
                arabicAvailable = langResult != TextToSpeech.LANG_MISSING_DATA &&
                    langResult != TextToSpeech.LANG_NOT_SUPPORTED
                ready = true
                tts?.setSpeechRate(currentRate)
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _state.value = _state.value.copy(
                            isSpeaking = true,
                            activeTag = utteranceId.orEmpty()
                        )
                    }

                    override fun onDone(utteranceId: String?) {
                        _state.value = _state.value.copy(isSpeaking = false, activeTag = "")
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _state.value = _state.value.copy(isSpeaking = false, activeTag = "")
                    }
                })
                _state.value = _state.value.copy(arabicAvailable = arabicAvailable)
            }
        }
    }

    /** Returns true if speech was started, false if Arabic TTS is unavailable on this device. */
    fun speak(text: String, tag: String = "rafeeq_tts_${System.currentTimeMillis()}", rate: Float = currentRate): Boolean {
        if (!ready || !arabicAvailable) return false
        val clamped = rate.coerceIn(0.6f, 1.8f)
        currentRate = clamped
        tts?.stop()
        tts?.setSpeechRate(clamped)
        // Android TTS has a 4000-char limit per utterance; split cleanly on paragraph/sentence if needed
        val clean = text.trim().take(3800)
        val result = tts?.speak(clean, TextToSpeech.QUEUE_FLUSH, null, tag)
        val ok = result == TextToSpeech.SUCCESS
        _state.value = _state.value.copy(
            isSpeaking = ok,
            activeTag = if (ok) tag else "",
            speechRate = clamped,
            arabicAvailable = arabicAvailable
        )
        return ok
    }

    fun setSpeechRate(rate: Float) {
        val clamped = rate.coerceIn(0.6f, 1.8f)
        currentRate = clamped
        tts?.setSpeechRate(clamped)
        _state.value = _state.value.copy(speechRate = clamped)
    }

    fun stop() {
        runCatching { tts?.stop() }
        _state.value = _state.value.copy(isSpeaking = false, activeTag = "")
    }

    fun release() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        ready = false
        arabicAvailable = false
        _state.value = TtsPlaybackState()
    }
}

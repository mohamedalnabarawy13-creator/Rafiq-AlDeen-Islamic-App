package com.example.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * Lightweight Arabic Text-to-Speech helper for pronouncing the Names of Allah.
 * Fails gracefully when the device has no Arabic TTS voice installed.
 */
class ArabicTtsHelper(context: Context) {
    private var tts: TextToSpeech? = null
    private var ready: Boolean = false
    private var arabicAvailable: Boolean = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val langResult = tts?.setLanguage(Locale("ar")) ?: TextToSpeech.LANG_NOT_SUPPORTED
                arabicAvailable = langResult != TextToSpeech.LANG_MISSING_DATA &&
                    langResult != TextToSpeech.LANG_NOT_SUPPORTED
                ready = true
            }
        }
    }

    /** Returns true if speech was started, false if Arabic TTS is unavailable on this device. */
    fun speak(text: String): Boolean {
        if (!ready || !arabicAvailable) return false
        tts?.stop()
        val result = tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "rafeeq_name_${System.currentTimeMillis()}")
        return result == TextToSpeech.SUCCESS
    }

    fun release() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        ready = false
        arabicAvailable = false
    }
}

package com.example.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class AudioHelper(context: Context) {
    private var tts: TextToSpeech? = null
    private var isInitialized = false

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentlyPlayingId = MutableStateFlow<String?>(null)
    val currentlyPlayingId: StateFlow<String?> = _currentlyPlayingId.asStateFlow()

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isInitialized = true
                // Try to set Arabic locale, fallback to default if not present
                val arabic = Locale("ar")
                val result = tts?.setLanguage(arabic)
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts?.language = Locale.getDefault()
                }
                tts?.setSpeechRate(0.85f)
                tts?.setPitch(1.0f)
            }
        }

        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                _isPlaying.value = true
                _currentlyPlayingId.value = utteranceId
            }

            override fun onDone(utteranceId: String?) {
                _isPlaying.value = false
                _currentlyPlayingId.value = null
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                _isPlaying.value = false
                _currentlyPlayingId.value = null
            }
        })
    }

    fun speak(id: String, arabicText: String, englishFallback: String = "") {
        if (!isInitialized || tts == null) return

        if (_isPlaying.value && _currentlyPlayingId.value == id) {
            stop()
            return
        }

        stop()

        val arabic = Locale("ar")
        val isArabicAvailable = tts?.isLanguageAvailable(arabic)
        if (isArabicAvailable != null && isArabicAvailable >= TextToSpeech.LANG_AVAILABLE) {
            tts?.language = arabic
            tts?.speak(arabicText, TextToSpeech.QUEUE_FLUSH, null, id)
        } else {
            tts?.language = Locale.getDefault()
            val textToRead = if (englishFallback.isNotBlank()) englishFallback else arabicText
            tts?.speak(textToRead, TextToSpeech.QUEUE_FLUSH, null, id)
        }
    }

    fun stop() {
        tts?.stop()
        _isPlaying.value = false
        _currentlyPlayingId.value = null
    }

    fun shutdown() {
        stop()
        tts?.shutdown()
        tts = null
    }
}

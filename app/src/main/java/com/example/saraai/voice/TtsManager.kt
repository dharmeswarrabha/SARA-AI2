package com.example.saraai.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import java.util.Locale

class TtsManager(
    private val context: Context,
    private val onSpeakingStarted: () -> Unit,
    private val onSpeakingFinished: () -> Unit
) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    var isInitialized: Boolean = false
        private set
    var isSpeaking: Boolean = false
        private set

    init {
        tts = TextToSpeech(context, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isInitialized = true
            tts?.apply {
                language = Locale("en", "IN")
                setPitch(1.05f)
                setSpeechRate(1.05f)

                // Try selecting a male voice if available in system
                try {
                    val availableVoices = voices
                    if (availableVoices != null) {
                        val maleVoice = availableVoices.find { voice ->
                            val name = voice.name.lowercase(Locale.ROOT)
                            (name.contains("male") || name.contains("man") || name.contains("en-in") || name.contains("hi-in")) && !name.contains("female")
                        }
                        if (maleVoice != null) {
                            setVoice(maleVoice)
                        }
                    }
                } catch (e: Exception) {
                    // Fallback to default language voice
                }

                setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        this@TtsManager.isSpeaking = true
                        onSpeakingStarted()
                    }

                    override fun onDone(utteranceId: String?) {
                        this@TtsManager.isSpeaking = false
                        onSpeakingFinished()
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        this@TtsManager.isSpeaking = false
                        onSpeakingFinished()
                    }
                })
            }
        }
    }

    fun speak(text: String) {
        if (!isInitialized || text.isBlank()) return

        stop()

        // Detect if text contains Devanagari script for Hindi
        val isHindi = text.any { it in '\u0900'..'\u097F' }
        if (isHindi) {
            try {
                tts?.language = Locale("hi", "IN")
            } catch (e: Exception) {
                // Keep default
            }
        } else {
            try {
                tts?.language = Locale("en", "IN")
            } catch (e: Exception) {
                // Keep default
            }
        }

        val utteranceId = "SARA_TTS_${System.currentTimeMillis()}"
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stop() {
        if (isSpeaking) {
            isSpeaking = false
            try {
                tts?.stop()
            } catch (e: Exception) {
                // Ignore
            }
            onSpeakingFinished()
        }
    }

    fun setPitch(pitch: Float) {
        tts?.setPitch(pitch)
    }

    fun setSpeechRate(rate: Float) {
        tts?.setSpeechRate(rate)
    }

    fun destroy() {
        try {
            tts?.stop()
            tts?.shutdown()
            tts = null
        } catch (e: Exception) {
            // Ignore
        }
    }
}

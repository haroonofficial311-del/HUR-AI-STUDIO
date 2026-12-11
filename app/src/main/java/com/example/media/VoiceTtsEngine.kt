package com.example.media

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.File
import java.util.Locale
import java.util.UUID
import kotlin.coroutines.resume

data class TtsVoiceOption(
    val id: String,
    val displayName: String,
    val localeTag: String,
    val qualityLabel: String
)

class VoiceTtsEngine(context: Context) {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var availableVoices: List<Voice> = emptyList()

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _voices = MutableStateFlow<List<TtsVoiceOption>>(emptyList())
    val voices: StateFlow<List<TtsVoiceOption>> = _voices.asStateFlow()

    private val _statusMessage = MutableStateFlow("Initializing Android TTS engine...")
    val statusMessage: StateFlow<String> = _statusMessage.asStateFlow()

    init {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val engine = tts
                if (engine != null) {
                    val voiceSet = runCatching { engine.voices?.toList().orEmpty() }.getOrDefault(emptyList())
                    availableVoices = voiceSet
                        .filter { !it.isNetworkConnectionRequired || it.locale != null }
                        .sortedBy { it.locale?.displayLanguage.orEmpty() }
                        .take(30)

                    val mapped = availableVoices.mapIndexed { idx, voice ->
                        val loc = voice.locale ?: Locale.US
                        val q = if (voice.quality >= Voice.QUALITY_HIGH) "HD" else "Std"
                        TtsVoiceOption(
                            id = voice.name,
                            displayName = "${loc.displayLanguage} (${loc.country.ifBlank { "Global" }}) #${idx + 1}",
                            localeTag = loc.toLanguageTag(),
                            qualityLabel = q
                        )
                    }
                    _voices.value = mapped
                    engine.language = Locale.US
                    _isReady.value = true
                    _statusMessage.value = if (mapped.isNotEmpty()) {
                        "Ready (${mapped.size} device voices available)"
                    } else {
                        "Ready (Default system voice active)"
                    }
                }
            } else {
                _isReady.value = false
                _statusMessage.value = "System Text-to-Speech unavailable on this device."
            }
        }
    }

    fun applyConfig(languageLabel: String, voiceId: String?, pitch: Float, speed: Float) {
        val engine = tts ?: return
        val locale = when (languageLabel) {
            "Urdu" -> Locale("ur", "PK")
            "Hindi" -> Locale("hi", "IN")
            "Arabic" -> Locale("ar", "SA")
            "Spanish" -> Locale("es", "ES")
            "English (UK)" -> Locale.UK
            else -> Locale.US
        }
        val selectedVoice = availableVoices.firstOrNull { it.name == voiceId }
        if (selectedVoice != null) {
            engine.voice = selectedVoice
        } else {
            val res = engine.setLanguage(locale)
            if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                _statusMessage.value = "$languageLabel voice pack not installed on device; using fallback."
            } else {
                _statusMessage.value = "Voice language set to $languageLabel"
            }
        }
        engine.setPitch(pitch.coerceIn(0.5f, 1.8f))
        engine.setSpeechRate(speed.coerceIn(0.5f, 2.0f))
    }

    fun speakPreview(text: String) {
        val engine = tts ?: return
        if (!_isReady.value || text.isBlank()) return
        val utteranceId = UUID.randomUUID().toString()
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(id: String?) {
                _isSpeaking.value = true
            }
            override fun onDone(id: String?) {
                _isSpeaking.value = false
            }
            @Deprecated("Deprecated in API")
            override fun onError(id: String?) {
                _isSpeaking.value = false
            }
        })
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, Bundle(), utteranceId)
    }

    fun stop() {
        tts?.stop()
        _isSpeaking.value = false
    }

    suspend fun synthesizeToWav(text: String, outputFile: File): Result<File> =
        suspendCancellableCoroutine { cont ->
            val engine = tts
            if (engine == null || !_isReady.value) {
                cont.resume(Result.failure(IllegalStateException("TTS engine is not ready.")))
                return@suspendCancellableCoroutine
            }
            if (text.isBlank()) {
                cont.resume(Result.failure(IllegalArgumentException("Enter voiceover text first.")))
                return@suspendCancellableCoroutine
            }

            val utteranceId = UUID.randomUUID().toString()
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(id: String?) {}
                override fun onDone(id: String?) {
                    if (id == utteranceId && cont.isActive) {
                        cont.resume(Result.success(outputFile))
                    }
                }
                @Deprecated("Deprecated in API")
                override fun onError(id: String?) {
                    if (id == utteranceId && cont.isActive) {
                        cont.resume(Result.failure(IllegalStateException("TTS synthesis failed.")))
                    }
                }
                override fun onError(id: String?, errorCode: Int) {
                    if (id == utteranceId && cont.isActive) {
                        cont.resume(Result.failure(IllegalStateException("TTS error code $errorCode")))
                    }
                }
            })

            val params = Bundle()
            val result = engine.synthesizeToFile(text, params, outputFile, utteranceId)
            if (result != TextToSpeech.SUCCESS && cont.isActive) {
                cont.resume(Result.failure(IllegalStateException("Could not queue TTS audio synthesis.")))
            }
        }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}

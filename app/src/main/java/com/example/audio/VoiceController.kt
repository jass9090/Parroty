package com.example.audio

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

private const val TAG = "VoiceController"

data class VoiceUiState(
    val ttsReady: Boolean = false,
    val ttsError: String? = null,
    val recognitionAvailable: Boolean = false,
    val listening: Boolean = false,
    val partialTranscript: String = "",
    val finalTranscript: String? = null,
    val rmsLevel: Float = 0f,
    val recognitionError: String? = null
)

/**
 * Wraps real Android TextToSpeech and SpeechRecognizer lifecycles without simulation.
 */
class VoiceController(context: Context) {
    private val appContext = context.applicationContext
    private val _state = MutableStateFlow(
        VoiceUiState(
            recognitionAvailable = SpeechRecognizer.isRecognitionAvailable(appContext)
        )
    )
    val state: StateFlow<VoiceUiState> = _state.asStateFlow()

    private var tts: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private var onFinalResultCallback: ((String) -> Unit)? = null
    private var disposed = false

    init {
        tts = TextToSpeech(appContext) { status ->
            if (disposed) return@TextToSpeech
            if (status == TextToSpeech.SUCCESS) {
                val result = tts?.setLanguage(Locale.US)
                val unsupported = result == TextToSpeech.LANG_MISSING_DATA ||
                    result == TextToSpeech.LANG_NOT_SUPPORTED
                _state.value = _state.value.copy(
                    ttsReady = !unsupported,
                    ttsError = if (unsupported) "English voice data is not installed on this device." else null
                )
            } else {
                _state.value = _state.value.copy(
                    ttsReady = false,
                    ttsError = "Text-to-Speech engine is unavailable on this device."
                )
            }
        }
    }

    fun speak(text: String, rate: Float = 0.9f) {
        val engine = tts
        if (engine == null || !_state.value.ttsReady) {
            Log.w(TAG, "TTS requested before ready or unavailable")
            return
        }
        engine.setSpeechRate(rate.coerceIn(0.5f, 1.5f))
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "parrot_${System.currentTimeMillis()}")
    }

    fun stopSpeaking() {
        try {
            tts?.stop()
        } catch (e: Exception) {
            Log.w(TAG, "Failed stopping TTS", e)
        }
    }

    fun startListening(onResult: (String) -> Unit) {
        if (!SpeechRecognizer.isRecognitionAvailable(appContext)) {
            _state.value = _state.value.copy(
                recognitionAvailable = false,
                listening = false,
                recognitionError = "Speech recognition service is not installed on this device. You can still type answers or test on a device with Google Speech Services."
            )
            return
        }
        stopSpeaking()
        onFinalResultCallback = onResult

        try {
            speechRecognizer?.destroy()
            val recognizer = SpeechRecognizer.createSpeechRecognizer(appContext)
            speechRecognizer = recognizer
            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    _state.value = _state.value.copy(
                        listening = true,
                        partialTranscript = "",
                        finalTranscript = null,
                        recognitionError = null
                    )
                }

                override fun onBeginningOfSpeech() {}

                override fun onRmsChanged(rmsdB: Float) {
                    val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                    _state.value = _state.value.copy(rmsLevel = normalized)
                }

                override fun onBufferReceived(buffer: ByteArray?) {}

                override fun onEndOfSpeech() {
                    _state.value = _state.value.copy(listening = false, rmsLevel = 0f)
                }

                override fun onError(error: Int) {
                    val message = when (error) {
                        SpeechRecognizer.ERROR_AUDIO -> "Audio recording error. Check microphone availability."
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is required to listen."
                        SpeechRecognizer.ERROR_NETWORK,
                        SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Speech recognition needs a network connection or offline English speech pack."
                        SpeechRecognizer.ERROR_NO_MATCH -> "Couldn't catch that clearly. Please tap the mic and try again."
                        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Speech recognizer is busy. Wait a moment and retry."
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No voice heard. Tap the mic and speak right away."
                        else -> "Speech recognition stopped (code $error). Please try again."
                    }
                    _state.value = _state.value.copy(
                        listening = false,
                        rmsLevel = 0f,
                        recognitionError = message
                    )
                }

                override fun onResults(results: Bundle?) {
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val best = matches?.firstOrNull()?.trim().orEmpty()
                    _state.value = _state.value.copy(
                        listening = false,
                        rmsLevel = 0f,
                        partialTranscript = best,
                        finalTranscript = best.ifBlank { null },
                        recognitionError = if (best.isBlank()) "No speech recognized. Please try again." else null
                    )
                    if (best.isNotBlank()) {
                        onFinalResultCallback?.invoke(best)
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val partial = partialResults
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        .orEmpty()
                    if (partial.isNotBlank()) {
                        _state.value = _state.value.copy(partialTranscript = partial)
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) {}
            })

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "en-US")
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            recognizer.startListening(intent)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start SpeechRecognizer", e)
            _state.value = _state.value.copy(
                listening = false,
                rmsLevel = 0f,
                recognitionError = e.localizedMessage ?: "Unable to start speech recognition."
            )
        }
    }

    fun stopListening() {
        try {
            speechRecognizer?.stopListening()
        } catch (_: Exception) {
        }
        _state.value = _state.value.copy(listening = false, rmsLevel = 0f)
    }

    fun clearError() {
        _state.value = _state.value.copy(recognitionError = null)
    }

    fun release() {
        disposed = true
        try {
            speechRecognizer?.destroy()
            speechRecognizer = null
        } catch (_: Exception) {
        }
        try {
            tts?.stop()
            tts?.shutdown()
            tts = null
        } catch (_: Exception) {
        }
    }
}

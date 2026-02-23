package com.tnm.voxreview.sdk.core

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.withContext
import java.util.Locale

class VoxSystemTranscriber(private val context: Context) {

    private var speechRecognizer: SpeechRecognizer? = null
    private var resultDeferred: CompletableDeferred<String>? = null
    private val mainHandler = Handler(Looper.getMainLooper())

    // Volume updates as Flow
    private val _volumeFlow = MutableSharedFlow<Float>(extraBufferCapacity = 10)
    val volumeFlow: SharedFlow<Float> = _volumeFlow.asSharedFlow()

    /**
     * Start listening safely. Returns a Deferred<String> that completes with the recognized text.
     */
    fun startListening(): Deferred<String> {
        val deferred = CompletableDeferred<String>()
        resultDeferred = deferred

        mainHandler.post {
            try {
                if (speechRecognizer == null) {
                    speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)
                }

                speechRecognizer?.setRecognitionListener(object : RecognitionListener {
                    override fun onResults(results: Bundle?) {
                        val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            ?.firstOrNull()
                            ?: ""
                        completeDeferredSafely(text)
                    }

                    override fun onRmsChanged(rmsdB: Float) {
                        _volumeFlow.tryEmit(rmsdB)
                    }

                    override fun onError(error: Int) {
                        val message = when (error) {
                            SpeechRecognizer.ERROR_NO_MATCH -> "No speech detected"
                            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech input"
                            SpeechRecognizer.ERROR_NETWORK -> "Network error"
                            else -> "Error code: $error"
                        }
                        Log.e("SpeechRecognizer", message)
                        completeDeferredSafely("")
                    }

                    override fun onReadyForSpeech(params: Bundle?) {}
                    override fun onBeginningOfSpeech() {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {}
                    override fun onPartialResults(partialResults: Bundle?) {}
                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })

                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                }

                speechRecognizer?.startListening(intent)

            } catch (e: Exception) {
                Log.e("SpeechRecognizer", e.toString())
                completeDeferredSafely("")
            }
        }

        return deferred
    }

    /**
     * Stop listening and get the result. Returns recognized text or empty string.
     */
    suspend fun stopAndGetResult(): String {
        withContext(Dispatchers.Main) {
            speechRecognizer?.stopListening()
        }
        val result = resultDeferred?.await() ?: ""
        withContext(Dispatchers.Main) {
            destroy()
        }
        return result
    }

    /**
     * Cancel any ongoing session
     */
    fun cancel() {
        mainHandler.post {
            speechRecognizer?.cancel()
            destroy()
        }
        completeDeferredSafely("")
    }

    /**
     * Destroy the recognizer safely
     */
    private fun destroy() {
        speechRecognizer?.destroy()
        speechRecognizer = null
        resultDeferred = null
    }

    /**
     * Complete deferred if not already completed
     */
    private fun completeDeferredSafely(value: String) {
        resultDeferred?.let { deferred ->
            if (!deferred.isCompleted) {
                deferred.complete(value)
            }
        }
    }
}
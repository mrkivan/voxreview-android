package com.tnm.voxreview.sdk

import android.content.Context
import com.tnm.voxreview.sdk.core.VoxSystemTranscriber
import com.tnm.voxreview.sdk.vendors.VoxVendor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class VoxReviewSdk private constructor(
    context: Context,
    private var vendor: VoxVendor,
    private val maxRecordTimeMs: Long = 60_000L
) {

    private val transcriber = VoxSystemTranscriber(context)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var timerJob: Job? = null

    @Volatile
    private var isRecording = false

    @Volatile
    private var isStopping = false

    /** UI and Result Events */
    private val _stateFlow = MutableStateFlow<VoxRecordingState>(VoxRecordingState.Idle)
    val stateFlow: StateFlow<VoxRecordingState> = _stateFlow.asStateFlow()

    private val _progressFlow = MutableStateFlow(0f)
    val progressFlow: StateFlow<Float> = _progressFlow.asStateFlow()

    val volumeFlow: SharedFlow<Float> = transcriber.volumeFlow

    /**
     * Start recording safely
     */
    fun startRecording(retry: Boolean = false) {
        if (isRecording) {
            if (!retry) return
            stopInternal()
        }

        isRecording = true
        isStopping = false
        _stateFlow.value = VoxRecordingState.Recording
        _progressFlow.value = 0f

        // Start transcriber
        val deferredResult = transcriber.startListening()

        // Start progress timer
        startProgressTimer()

        // Timeout timer
        timerJob = scope.launch {
            delay(maxRecordTimeMs)
            if (isRecording && !isStopping) {
                stopInternal()
            }
        }

        // Handle result from transcriber (only once)
        scope.launch {
            try {
                val text = deferredResult.await()
                stopInternalWithText(text)
            } catch (e: Exception) {
                _stateFlow.value = VoxRecordingState.Error(e.message ?: "Unknown error")
                isRecording = false
                isStopping = false
                timerJob?.cancel()
            }
        }
    }

    // Internal stop function that only processes vendor once
    private var hasProcessed = false
    private fun stopInternalWithText(text: String) {
        if (hasProcessed) return // prevent multiple vendor calls
        hasProcessed = true

        scope.launch {
            _stateFlow.value = VoxRecordingState.Processing
            timerJob?.cancel()

            try {
                if (text.isBlank()) {
                    _stateFlow.value = VoxRecordingState.Error("No speech detected")
                    return@launch
                }

                val result = vendor.processTextReview(text)
                result.onSuccess {
                    _stateFlow.value = VoxRecordingState.Success(it)
                }.onFailure {
                    _stateFlow.value = VoxRecordingState.Error(it.message ?: "Failed to process")
                }
            } catch (e: Exception) {
                _stateFlow.value = VoxRecordingState.Error(e.message ?: "Failed to process")
            } finally {
                isRecording = false
                isStopping = false
            }
        }
    }

    // Called by timer or manual stop
    fun stopRecording() {
        if (!isRecording || isStopping) return
        isStopping = true

        scope.launch {
            val text = transcriber.stopAndGetResult()
            stopInternalWithText(text)
        }
    }

    private fun stopInternal() {
        scope.launch {
            _stateFlow.value = VoxRecordingState.Processing
            timerJob?.cancel()
            try {
                val text = transcriber.stopAndGetResult()
                if (text.isBlank()) {
                    _stateFlow.value = VoxRecordingState.Error("No speech detected")
                    return@launch
                }
                val result = vendor.processTextReview(text)
                result.onSuccess {
                    _stateFlow.value = VoxRecordingState.Success(it)
                }
            } catch (e: Exception) {
                _stateFlow.value = VoxRecordingState.Error(e.message ?: "Failed to process")
            } finally {
                isRecording = false
                isStopping = false
            }
        }
    }

    private fun startProgressTimer() {
        scope.launch {
            var elapsed = 0L
            while (elapsed < maxRecordTimeMs && isRecording) {
                delay(100L)
                elapsed += 100L
                _progressFlow.value = elapsed.toFloat() / maxRecordTimeMs
            }
        }
    }

    /**
     * Retry the recording
     */
    fun retry() {
        stopInternal()
        startRecording(retry = true)
    }

    /**
     * Cancel recording
     */
    fun cancel() {
        isStopping = true
        timerJob?.cancel()
        transcriber.cancel()
        isRecording = false
        isStopping = false
        _stateFlow.value = VoxRecordingState.Idle
    }

    /**
     * Release resources
     */
    fun release() {
        cancel()
        scope.cancel()
    }

    /**
     * Builder
     */
    class Builder(private val context: Context) {

        private var vendor: VoxVendor? = null
        private var maxRecordTimeMs: Long = 60_000L

        fun setVendor(vendor: VoxVendor) = apply { this.vendor = vendor }
        fun setMaxRecordTime(ms: Long) = apply { this.maxRecordTimeMs = ms }

        fun build(): VoxReviewSdk {
            return VoxReviewSdk(
                context.applicationContext,
                vendor ?: throw IllegalStateException("Vendor must be set"),
                maxRecordTimeMs
            )
        }
    }
}
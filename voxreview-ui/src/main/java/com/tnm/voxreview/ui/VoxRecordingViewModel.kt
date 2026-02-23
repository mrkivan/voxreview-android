package com.tnm.voxreview.ui

import androidx.lifecycle.ViewModel
import com.tnm.voxreview.sdk.VoxRecordingState
import com.tnm.voxreview.sdk.VoxReviewSdk
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

class VoxRecordingViewModel(
    private val sdk: VoxReviewSdk
) : ViewModel() {

    // Expose SDK flows directly
    val stateFlow: StateFlow<VoxRecordingState> = sdk.stateFlow
    val progressFlow: StateFlow<Float> = sdk.progressFlow
    val volumeFlow: SharedFlow<Float> = sdk.volumeFlow

    // Start recording
    fun startRecording() {
        sdk.startRecording()
    }

    // Stop recording manually
    fun stopRecording() {
        sdk.stopRecording()
    }

    // Retry recording
    fun retryRecording() {
        sdk.retry()
    }

    // Cancel recording
    fun cancelRecording() {
        sdk.cancel()
    }

    override fun onCleared() {
        sdk.release()
        super.onCleared()
    }
}
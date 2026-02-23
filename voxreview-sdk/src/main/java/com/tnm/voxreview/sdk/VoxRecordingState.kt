package com.tnm.voxreview.sdk

import com.tnm.voxreview.sdk.models.VoxResponse

sealed class VoxRecordingState {
    object Idle : VoxRecordingState()
    object Recording : VoxRecordingState()
    object Processing : VoxRecordingState()
    data class Success(val response: VoxResponse) : VoxRecordingState()
    data class Error(val message: String) : VoxRecordingState()
}
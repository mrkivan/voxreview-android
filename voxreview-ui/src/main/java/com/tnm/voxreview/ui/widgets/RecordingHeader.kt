package com.tnm.voxreview.ui.widgets

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.tnm.voxreview.sdk.VoxRecordingState
import com.tnm.voxreview.ui.R

@Composable
fun RecordingHeader(state: VoxRecordingState) {
    val stringResId = when (state) {
        VoxRecordingState.Recording -> R.string.state_listening
        VoxRecordingState.Processing -> R.string.state_analyzing
        is VoxRecordingState.Success -> R.string.state_ai_result
        is VoxRecordingState.Error -> R.string.state_error
        else -> R.string.state_default
    }

    Text(
        text = stringResource(stringResId),
        style = MaterialTheme.typography.headlineMedium,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()

    )
}
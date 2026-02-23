package com.tnm.voxreview.ui.widgets

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun RecordingContent(
    volume: Float,
    progress: Float,
    onStop: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {

        LiveWaveform(volume = volume)

        Spacer(Modifier.height(32.dp))

        CircularStopButton(
            progress = progress,
            onClick = onStop
        )
    }
}
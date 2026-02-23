package com.tnm.voxreview.ui.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun CircularStopButton(
    progress: Float,
    onClick: () -> Unit
) {
    Box(contentAlignment = Alignment.Center) {

        CircularProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier.size(100.dp),
            color = ProgressIndicatorDefaults.circularColor,
            strokeWidth = 6.dp,
            trackColor = ProgressIndicatorDefaults.circularIndeterminateTrackColor,
            strokeCap = ProgressIndicatorDefaults.CircularDeterminateStrokeCap,
        )

        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(72.dp)
                .background(
                    MaterialTheme.colorScheme.errorContainer,
                    CircleShape
                )
        ) {
            Icon(
                imageVector = Icons.Default.Stop,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error
            )
        }
    }
}


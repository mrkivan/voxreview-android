package com.tnm.voxreview.ui.widgets

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp

@Composable
fun LiveWaveform(volume: Float) {
    val barCount = 20
    val amplitudes = remember {
        mutableStateListOf<Float>().apply {
            repeat(barCount) { add(0.05f) }
        }
    }

    val animatedVolume by animateFloatAsState(
        targetValue = volume,
        animationSpec = tween(80),
        label = ""
    )

    LaunchedEffect(animatedVolume) {
        for (i in 0 until barCount - 1)
            amplitudes[i] = amplitudes[i + 1]

        amplitudes[barCount - 1] =
            ((animatedVolume + 2f) / 12f)
                .coerceIn(0.05f, 1f)
    }
    val primaryColor = MaterialTheme.colorScheme.primary
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
    ) {
        val barWidth = 10f
        val gap = 8f
        val totalWidth = barCount * (barWidth + gap)
        val startX = (size.width - totalWidth) / 2

        amplitudes.forEachIndexed { i, amp ->
            val height = size.height * amp
            val x = startX + i * (barWidth + gap)
            drawRoundRect(
                color = primaryColor,
                topLeft = Offset(x, (size.height - height) / 2),
                size = Size(barWidth, height),
                cornerRadius = CornerRadius(12f)
            )
        }
    }
}
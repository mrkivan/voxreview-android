package com.tnm.voxreview.ui.sheets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.tnm.voxreview.sdk.models.VoxResponse
import com.tnm.voxreview.ui.R

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun VoxFinalReviewSheet(
    response: VoxResponse,
    initialText: String,
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var text by remember { mutableStateOf(initialText) }
    val scrollState = rememberScrollState()
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        tonalElevation = 8.dp
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.75f)
                .imePadding()
                .navigationBarsPadding()
        ) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {

                // 🔹 Scrollable Content Area
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(scrollState)
                ) {

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = stringResource(R.string.text_final_generated_review),
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(20.dp))

                    // Rating Section
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            repeat(5) { index ->
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = if (index < response.rating)
                                        Color(0xFFFFD700)
                                    else Color(0xFFB0B0B0),
                                    modifier = Modifier.size(48.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = Color(0xFFFFD700),
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(
                                    id = R.string.rating_with_label,
                                    response.rating,
                                    stringResource(getRatingLabelRes(response.rating))
                                ),
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    // Tags Section
                    if (response.tags.isNotEmpty()) {
                        Text(
                            text = stringResource(R.string.text_tags),
                            style = MaterialTheme.typography.labelLarge
                        )

                        Spacer(Modifier.height(8.dp))

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            response.tags.forEach { tag ->
                                AssistChip(
                                    onClick = {},
                                    label = { Text(tag) },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        }

                        Spacer(Modifier.height(20.dp))
                    }

                    // Review Text
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        label = { Text(stringResource(R.string.label_review_text)) },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 15
                    )

                    Spacer(Modifier.height(24.dp))
                }

                // Fixed Bottom Button
                Button(
                    onClick = { onSubmit(text) },
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    Text(stringResource(R.string.btn_done))
                }

                Spacer(Modifier.height(12.dp))
            }
        }
    }
}
// ────────────────────────────────────────────────
// Previews
// ────────────────────────────────────────────────

@Preview(showBackground = true)
@Composable
private fun Preview_VoxFinalReviewSheet_Clean() {
    MaterialTheme {
        val sample = VoxResponse(
            originalTranscription = "bro wtf this is fire af frfr",
            englishTranslation = "Brother, what the f***, this is awesome as f***, for real for real",
            rating = 4,
            sentiment = "POSITIVE",
            tags = listOf("slang", "enthusiastic", "youth"),
            isProfane = true,
            sanitizedTranscript = "bro this is awesome for real"
        )

        VoxFinalReviewSheet(
            response = sample,
            initialText = sample.sanitizedTranscript,
            onSubmit = {},
            onDismiss = {}
        )
    }
}

private fun getRatingLabelRes(rating: Int): Int {
    return when (rating) {
        1 -> R.string.rating_poor
        2 -> R.string.rating_fair
        3 -> R.string.rating_average
        4 -> R.string.rating_good
        5 -> R.string.rating_excellent
        else -> R.string.rating_unknown
    }
}

@Preview(showBackground = true, name = "Clean - no profanity")
@Composable
private fun Preview_VoxFinalReviewSheet_NoProfanity() {
    MaterialTheme {
        val sample = VoxResponse(
            originalTranscription = "The lecture was very informative today",
            englishTranslation = "The lecture was very informative today",
            rating = 5,
            sentiment = "POSITIVE",
            tags = listOf("education", "formal"),
            isProfane = false,
            sanitizedTranscript = "The lecture was very informative today"
        )

        VoxFinalReviewSheet(
            response = sample,
            initialText = sample.originalTranscription,
            onSubmit = {},
            onDismiss = {}
        )
    }
}

@Preview(showBackground = true, name = "Negative sentiment")
@Composable
private fun Preview_VoxFinalReviewSheet_Negative() {
    MaterialTheme {
        val sample = VoxResponse(
            englishTranslation = "this product is absolute garbage never buying again",
            originalTranscription = "this product is absolute garbage never buying again",
            rating = 1,
            sentiment = "VERY_NEGATIVE",
            tags = listOf("complaint", "anger"),
            isProfane = false,
            sanitizedTranscript = "this product is very bad, never buying again this"
        )

        VoxFinalReviewSheet(
            response = sample,
            initialText = sample.sanitizedTranscript,
            onSubmit = {},
            onDismiss = {}
        )
    }
}
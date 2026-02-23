package com.tnm.voxreview.ui.widgets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tnm.voxreview.sdk.models.VoxResponse
import com.tnm.voxreview.ui.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VendorResultReview(
    response: VoxResponse,
    onNext: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // Original Card
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(Modifier.padding(20.dp)) {

                Text(
                    stringResource(R.string.section_original),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = response.originalTranscription,
                    style = MaterialTheme.typography.bodyLarge,
                    lineHeight = 22.sp
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // AI Suggestion Card
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(Modifier.padding(20.dp)) {

                Text(
                    stringResource(R.string.section_gen_ai_suggestion),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = response.englishTranslation,
                    style = MaterialTheme.typography.bodyLarge,
                    lineHeight = 22.sp
                )
            }
        }

        Spacer(Modifier.height(32.dp))

        // Accept Gen AI Button
        Button(
            onClick = {
                onNext(response.englishTranslation)
            },
            modifier = Modifier
                .fillMaxWidth(0.8f),
            shape = RoundedCornerShape(50)
        ) {
            Text(stringResource(R.string.btn_accept_gen_ai))
        }

        Spacer(Modifier.height(16.dp))

        // Keep Original - Underlined Text Button
        Text(
            text = stringResource(R.string.btn_keep_original),
            style = MaterialTheme.typography.bodyMedium.copy(
                textDecoration = TextDecoration.Underline,
                color = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier
                .clickable {
                    onNext(response.originalTranscription)
                }
                .padding(8.dp)
        )

        Spacer(Modifier.height(16.dp))
    }
}
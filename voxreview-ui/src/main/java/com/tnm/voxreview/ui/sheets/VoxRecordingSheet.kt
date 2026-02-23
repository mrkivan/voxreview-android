package com.tnm.voxreview.ui.sheets

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tnm.voxreview.sdk.VoxRecordingState
import com.tnm.voxreview.sdk.models.VoxResponse
import com.tnm.voxreview.ui.R
import com.tnm.voxreview.ui.VoxRecordingViewModel
import com.tnm.voxreview.ui.widgets.ErrorView
import com.tnm.voxreview.ui.widgets.ProcessingView
import com.tnm.voxreview.ui.widgets.RecordingContent
import com.tnm.voxreview.ui.widgets.RecordingHeader
import com.tnm.voxreview.ui.widgets.VendorResultReview

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoxRecordingSheet(
    viewModel: VoxRecordingViewModel,
    onDismiss: () -> Unit,
    showResultScreen: (VoxResponse, String) -> Unit
) {
    val uiState by viewModel.stateFlow.collectAsState()
    val volume by viewModel.volumeFlow.collectAsState(initial = 0f)
    val progress by viewModel.progressFlow.collectAsState()

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(Unit) {
        viewModel.startRecording()
    }

    ModalBottomSheet(
        onDismissRequest = {
            viewModel.cancelRecording()
            onDismiss()
        },
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        tonalElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            RecordingHeader(uiState)

            Spacer(Modifier.height(24.dp))

            // Dynamic content based on state
            when (uiState) {
                VoxRecordingState.Recording -> {
                    RecordingContent(
                        volume = volume,
                        progress = progress,
                        onStop = { viewModel.stopRecording() },
                    )
                }

                VoxRecordingState.Processing -> {
                    ProcessingView()

                }

                is VoxRecordingState.Error -> {
                    ErrorView((uiState as VoxRecordingState.Error).message) {
                        viewModel.retryRecording()
                    }
                }

                is VoxRecordingState.Success -> {
                    val response = (uiState as VoxRecordingState.Success).response
                    VendorResultReview(
                        response = response,
                        onNext = {
                            showResultScreen(response, it)
                        }
                    )
                }

                else -> {}
            }

            Spacer(Modifier.height(24.dp))

            if (uiState == VoxRecordingState.Recording) {
                TextButton(onClick = {
                    viewModel.cancelRecording()
                    onDismiss()
                }) {
                    Text(stringResource(R.string.btn_cancel))
                }
            }
        }
    }
}
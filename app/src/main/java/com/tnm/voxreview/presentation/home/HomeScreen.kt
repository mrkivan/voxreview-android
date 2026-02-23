package com.tnm.voxreview.presentation.home

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale
import com.tnm.voxreview.R
import com.tnm.voxreview.sdk.VoxReviewSdk
import com.tnm.voxreview.sdk.core.VoxVendorType
import com.tnm.voxreview.sdk.models.VoxResponse
import com.tnm.voxreview.sdk.vendors.DeepSeekVendor
import com.tnm.voxreview.sdk.vendors.GeminiVendor
import com.tnm.voxreview.sdk.vendors.OllamaVendor
import com.tnm.voxreview.sdk.vendors.OpenAiVendor
import com.tnm.voxreview.sdk.vendors.VoxVendor
import com.tnm.voxreview.ui.VoxRecordingViewModel
import com.tnm.voxreview.ui.sheets.VoxFinalReviewSheet
import com.tnm.voxreview.ui.sheets.VoxRecordingSheet
import kotlinx.coroutines.launch

object PermissionMode {
    const val RATIONALE = "Rationale"
    const val SETTINGS = "Settings"
}

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onSettingsClick: () -> Unit,
    homeViewModel: HomeViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Collect state properly (THIS FIXES YOUR ISSUE)
    val homeState by homeViewModel.state.collectAsState()

    // Bottom sheet states
    val recordingSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val finalSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // UI state
    var showVoiceSheet by remember { mutableStateOf(false) }
    var showFinalSheet by remember { mutableStateOf(false) }
    var selectedVendor by remember { mutableStateOf<VoxVendorType?>(null) }

    var currentResponse by remember { mutableStateOf<VoxResponse?>(null) }
    var currentText by remember { mutableStateOf("") }

    // Permission
    val recordPermissionState = rememberPermissionState(
        Manifest.permission.RECORD_AUDIO
    )

    // Ask permission on first launch
    LaunchedEffect(Unit) {
        if (!recordPermissionState.status.isGranted) {
            recordPermissionState.launchPermissionRequest()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Optional loading indicator
            if (homeState.vendorConfigs.isEmpty()) {
                CircularProgressIndicator()
            }

            VoxVendorType.entries.forEach { vendor ->

                // Use collected state instead of function call
                val config = homeState.vendorConfigs[vendor]
                val message = stringResource(R.string.vendor_not_configured, vendor.label)
                Button(
                    onClick = {
                        selectedVendor = vendor

                        if (!recordPermissionState.status.isGranted) {
                            recordPermissionState.launchPermissionRequest()
                            return@Button
                        }

                        if (config == null) {
                            Toast.makeText(
                                context,
                                message,
                                Toast.LENGTH_SHORT
                            ).show()
                            return@Button
                        }

                        showVoiceSheet = true
                        scope.launch { recordingSheetState.show() }
                    },
                    enabled = config != null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.voice_review_with, vendor.label)
                    )
                }
            }
        }
    }

    // ===========================
    // Recording Sheet
    // ===========================
    if (showVoiceSheet && selectedVendor != null) {

        val vendorConfig = homeState.vendorConfigs[selectedVendor]

        vendorConfig?.let { config ->

            // IMPORTANT: recreate SDK when vendor changes
            val voxSdk = remember(selectedVendor) {
                val vendorInstance: VoxVendor = when (selectedVendor!!) {
                    VoxVendorType.OLLAMA -> OllamaVendor(config)
                    VoxVendorType.GEMINI -> GeminiVendor(config)
                    VoxVendorType.OPENAI -> OpenAiVendor(config)
                    VoxVendorType.DEEPSEEK -> DeepSeekVendor(config)
                }

                VoxReviewSdk.Builder(context)
                    .setVendor(vendorInstance)
                    .build()
            }

            val viewModel = remember(selectedVendor) {
                VoxRecordingViewModel(voxSdk)
            }

            VoxRecordingSheet(
                viewModel = viewModel,
                onDismiss = {
                    showVoiceSheet = false
                    selectedVendor = null
                    scope.launch { recordingSheetState.hide() }
                },
                showResultScreen = { response, initialText ->
                    currentResponse = response
                    currentText = initialText

                    showVoiceSheet = false
                    showFinalSheet = true

                    scope.launch {
                        recordingSheetState.hide()
                        finalSheetState.show()
                    }
                }
            )
        }
    }

    // ===========================
    // Final Review Sheet
    // ===========================
    if (showFinalSheet && currentResponse != null) {

        VoxFinalReviewSheet(
            response = currentResponse!!,
            initialText = currentText,
            onDismiss = {
                showFinalSheet = false
                currentResponse = null
                currentText = ""
                scope.launch { finalSheetState.hide() }
            },
            onSubmit = { updatedText ->
                Toast.makeText(
                    context,
                    "Submitted: $updatedText",
                    Toast.LENGTH_SHORT
                ).show()

                showFinalSheet = false
                scope.launch { finalSheetState.hide() }
            }
        )
    }

    // ===========================
    // Permission Dialog
    // ===========================
    if (!recordPermissionState.status.isGranted && showVoiceSheet) {

        val mode = if (recordPermissionState.status.shouldShowRationale)
            PermissionMode.RATIONALE
        else
            PermissionMode.SETTINGS

        AlertDialog(
            onDismissRequest = {},
            title = { Text(stringResource(R.string.mic_permission_title)) },
            text = {
                Text(
                    text = if (mode == PermissionMode.RATIONALE)
                        stringResource(R.string.mic_permission_rationale)
                    else
                        stringResource(R.string.mic_permission_settings)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (mode == PermissionMode.RATIONALE) {
                        recordPermissionState.launchPermissionRequest()
                    } else {
                        val intent = Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                        ).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        context.startActivity(intent)
                    }
                }) {
                    Text(
                        if (mode == PermissionMode.RATIONALE)
                            stringResource(R.string.mic_permission_retry)
                        else
                            stringResource(R.string.mic_permission_open_settings)
                    )
                }
            }
        )
    }
}
package com.tnm.voxreview.presentation.settings

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.tnm.voxreview.R
import com.tnm.voxreview.presentation.settings.viewmodel.SettingsViewModel
import com.tnm.voxreview.presentation.settings.widgets.SettingsItem
import com.tnm.voxreview.presentation.settings.widgets.VendorConfigBottomSheet
import com.tnm.voxreview.presentation.settings.widgets.VoxSystemPromptBottomSheet
import com.tnm.voxreview.presentation.settings.widgets.appThemeSpinner
import com.tnm.voxreview.sdk.core.VoxVendorType
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsState()
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val showThemeSheet = appThemeSpinner(state.appTheme) {
        viewModel.updateAppTheme(it)
    }

    var showSystemPrompt by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.successMessageEvent.collectLatest { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.title_settings)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                    }
                }
            )
        }
    ) { padding ->

        val notConfigMessage = stringResource(R.string.desc_not_configured)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            // 1. App Theme
            SettingsItem(
                title = stringResource(R.string.settings_dark_theme_title),
                description = state.appTheme.label,
                onClick = { showThemeSheet.value = true }
            )

            // 2. Ollama
            SettingsItem(
                title = stringResource(R.string.title_configure_ollama),
                description = state.ollamaConfig?.modelId ?: notConfigMessage,
                onClick = { viewModel.openVendorSheet(VoxVendorType.OLLAMA) }
            )

            // 3. Gemini
            SettingsItem(
                title = stringResource(R.string.title_configure_gemini),
                description = state.geminiConfig?.modelId ?: notConfigMessage,
                onClick = { viewModel.openVendorSheet(VoxVendorType.GEMINI) }
            )

            // 4. OpenAI
            SettingsItem(
                title = stringResource(R.string.title_configure_openai),
                description = state.openAiConfig?.modelId ?: notConfigMessage,
                onClick = { viewModel.openVendorSheet(VoxVendorType.OPENAI) }
            )

            // 5. DeepSeek
            SettingsItem(
                title = stringResource(R.string.title_configure_deepseek),
                description = state.deepseekConfig?.modelId ?: notConfigMessage,
                onClick = { viewModel.openVendorSheet(VoxVendorType.DEEPSEEK) }
            )

            // 6. System Prompt
            SettingsItem(
                title = stringResource(R.string.widget_system_prompt),
                description = stringResource(R.string.desc_voice_review_prompt),
                onClick = {
                    showSystemPrompt = true
                    scope.launch { sheetState.show() }
                }
            )
        }

        // Vendor Sheet
        if (state.isVendorSheetOpen && viewModel.selectedVendor != null) {
            // TODO
            VendorConfigBottomSheet(
                vendor = viewModel.selectedVendor ?: VoxVendorType.OLLAMA,
                apiKey = state.apiKey,
                modelId = state.modelId,
                baseUrl = state.ollamaUrl,
                onApiKeyChange = viewModel::updateApiKey,
                onModelChange = viewModel::updateModelId,
                onBaseUrlChange = viewModel::updateOllamaUrl,
                onSave = viewModel::saveVendorConfig,
                onDismiss = viewModel::closeVendorSheet
            )
        }

        if (showSystemPrompt) {
            VoxSystemPromptBottomSheet(
                sheetState = sheetState,
                onDismiss = {
                    showSystemPrompt = false
                }
            )
        }
    }
}
package com.tnm.voxreview.presentation.settings.state

import com.tnm.voxreview.domain.model.AppTheme
import com.tnm.voxreview.sdk.core.VoxVendorConfig

data class SettingsUiState(

    val ollamaConfig: VoxVendorConfig? = null,
    val geminiConfig: VoxVendorConfig? = null,
    val openAiConfig: VoxVendorConfig? = null,
    val deepseekConfig: VoxVendorConfig? = null,

    // Remote vendor inputs
    val apiKey: String = "",
    val modelId: String = "",

    // Ollama input
    val ollamaUrl: String = "",

    // UI
    val isVendorSheetOpen: Boolean = false,

    val appTheme: AppTheme = AppTheme.SYSTEM,
)
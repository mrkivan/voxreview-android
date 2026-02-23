package com.tnm.voxreview.presentation.settings.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tnm.voxreview.R
import com.tnm.voxreview.domain.model.AppTheme
import com.tnm.voxreview.domain.usecase.ClearVendorUseCase
import com.tnm.voxreview.domain.usecase.GetDarkModeUseCase
import com.tnm.voxreview.domain.usecase.GetVendorConfigUseCase
import com.tnm.voxreview.domain.usecase.SaveOllamaConfigUseCase
import com.tnm.voxreview.domain.usecase.SaveRemoteVendorUseCase
import com.tnm.voxreview.domain.usecase.SetDarkModeUseCase
import com.tnm.voxreview.presentation.settings.state.SettingsUiState
import com.tnm.voxreview.sdk.core.VoxVendorType
import com.tnm.voxreview.utils.ResourceManager
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val getVendorConfigUseCase: GetVendorConfigUseCase,
    private val saveRemoteVendorUseCase: SaveRemoteVendorUseCase,
    private val saveOllamaConfigUseCase: SaveOllamaConfigUseCase,
    private val clearVendorUseCase: ClearVendorUseCase,
    private val getDarkModeUseCase: GetDarkModeUseCase,
    private val setDarkModeUseCase: SetDarkModeUseCase,
    private val resourceManager: ResourceManager
) : ViewModel() {

    // ---------------- UI State ----------------
    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    private val _successMessageEvent = MutableSharedFlow<String>()
    val successMessageEvent = _successMessageEvent.asSharedFlow()

    var selectedVendor: VoxVendorType? = null

    init {
        loadAllVendorConfigs()
        observeTheme()
    }

    // ---------------- Load Vendor Configs ----------------
    private fun loadAllVendorConfigs() {
        VoxVendorType.entries.forEach { vendor ->
            viewModelScope.launch {
                getVendorConfigUseCase(vendor).collect { config ->
                    _state.update { current ->
                        when (vendor) {
                            VoxVendorType.OLLAMA -> current.copy(ollamaConfig = config)
                            VoxVendorType.GEMINI -> current.copy(geminiConfig = config)
                            VoxVendorType.OPENAI -> current.copy(openAiConfig = config)
                            VoxVendorType.DEEPSEEK -> current.copy(deepseekConfig = config)
                        }
                    }
                }
            }
        }
    }

    // ---------------- Observe Theme ----------------
    private fun observeTheme() {
        viewModelScope.launch {
            getDarkModeUseCase().collect { theme ->
                _state.update { it.copy(appTheme = theme) }
            }
        }
    }

    // ---------------- Vendor Bottom Sheet ----------------
    fun openVendorSheet(vendor: VoxVendorType) {
        selectedVendor = vendor

        val config = when (vendor) {
            VoxVendorType.OLLAMA -> _state.value.ollamaConfig
            VoxVendorType.GEMINI -> _state.value.geminiConfig
            VoxVendorType.OPENAI -> _state.value.openAiConfig
            VoxVendorType.DEEPSEEK -> _state.value.deepseekConfig
        }

        _state.update {
            it.copy(
                isVendorSheetOpen = true,
                apiKey = config?.credential.orEmpty(),
                modelId = config?.modelId.orEmpty(),
                ollamaUrl = config?.credential.orEmpty()
            )
        }
    }

    fun closeVendorSheet() {
        selectedVendor = null
        _state.update { it.copy(isVendorSheetOpen = false) }
    }

    // ---------------- Save Vendor Config ----------------
    fun saveVendorConfig() {
        val vendor = selectedVendor ?: return
        val state = _state.value

        viewModelScope.launch {
            when (vendor) {
                VoxVendorType.OLLAMA -> {
                    saveOllamaConfigUseCase(
                        serverUrl = state.ollamaUrl,
                        modelId = state.modelId
                    )
                }

                else -> {
                    saveRemoteVendorUseCase(
                        vendor = vendor,
                        apiKey = state.apiKey,
                        modelId = state.modelId
                    )
                }
            }

            _successMessageEvent.emit("Config saved!")
            closeVendorSheet()
        }
    }

    // ---------------- Clear Vendor Config ----------------
    fun clearVendorConfig(vendor: VoxVendorType) {
        viewModelScope.launch {
            clearVendorUseCase(vendor)
        }
    }

    // ---------------- Theme ----------------
    fun updateAppTheme(theme: AppTheme) = viewModelScope.launch {
        setDarkModeUseCase(theme).collect {
            _successMessageEvent.emit(
                resourceManager.getString(R.string.settings_theme_updated)
            )
        }
    }

    // ---------------- Update Input Fields ----------------
    fun updateApiKey(value: String) {
        _state.update { it.copy(apiKey = value) }
    }

    fun updateModelId(value: String) {
        _state.update { it.copy(modelId = value) }
    }

    fun updateOllamaUrl(value: String) {
        _state.update { it.copy(ollamaUrl = value) }
    }
}
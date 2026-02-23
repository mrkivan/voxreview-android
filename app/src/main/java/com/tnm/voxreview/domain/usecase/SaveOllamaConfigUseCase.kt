package com.tnm.voxreview.domain.usecase

import com.tnm.voxreview.domain.repository.AppPreferencesRepository
import javax.inject.Inject

class SaveOllamaConfigUseCase @Inject constructor(
    private val repository: AppPreferencesRepository
) {
    suspend operator fun invoke(
        serverUrl: String,
        modelId: String
    ) {
        repository.saveOllamaConfig(
            serverUrl = serverUrl,
            modelId = modelId
        )
    }
}
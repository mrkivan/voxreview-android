package com.tnm.voxreview.domain.usecase

import com.tnm.voxreview.domain.repository.AppPreferencesRepository
import com.tnm.voxreview.sdk.core.VoxVendorType
import javax.inject.Inject

class SaveRemoteVendorUseCase @Inject constructor(
    private val repository: AppPreferencesRepository
) {
    suspend operator fun invoke(
        vendor: VoxVendorType,
        apiKey: String,
        modelId: String
    ) {
        require(vendor != VoxVendorType.OLLAMA) {
            "Use SaveOllamaConfigUseCase for Ollama"
        }

        repository.saveRemoteVendor(
            vendor = vendor,
            apiKey = apiKey,
            modelId = modelId
        )
    }
}
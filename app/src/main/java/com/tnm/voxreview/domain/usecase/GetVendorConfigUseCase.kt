package com.tnm.voxreview.domain.usecase

import com.tnm.voxreview.domain.repository.AppPreferencesRepository
import com.tnm.voxreview.sdk.core.VoxVendorConfig
import com.tnm.voxreview.sdk.core.VoxVendorType
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow

class GetVendorConfigUseCase @Inject constructor(
    private val repository: AppPreferencesRepository
) {
    operator fun invoke(
        vendor: VoxVendorType
    ): Flow<VoxVendorConfig?> {
        return repository.getVendorConfig(vendor)
    }
}
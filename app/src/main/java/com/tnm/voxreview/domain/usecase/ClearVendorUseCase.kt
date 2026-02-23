package com.tnm.voxreview.domain.usecase

import com.tnm.voxreview.domain.repository.AppPreferencesRepository
import com.tnm.voxreview.sdk.core.VoxVendorType
import javax.inject.Inject

class ClearVendorUseCase @Inject constructor(
    private val repository: AppPreferencesRepository
) {
    suspend operator fun invoke(vendor: VoxVendorType) {
        repository.clearVendor(vendor)
    }
}
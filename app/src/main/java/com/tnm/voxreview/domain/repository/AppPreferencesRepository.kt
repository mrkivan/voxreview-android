package com.tnm.voxreview.domain.repository

import com.tnm.voxreview.sdk.core.VoxVendorConfig
import com.tnm.voxreview.sdk.core.VoxVendorType
import kotlinx.coroutines.flow.Flow

interface AppPreferencesRepository {

    // --------------------------------------------
    // Vendor Config (Unified for all vendors)
    // --------------------------------------------

    fun getVendorConfig(vendor: VoxVendorType): Flow<VoxVendorConfig?>

    suspend fun saveRemoteVendor(
        vendor: VoxVendorType,
        apiKey: String,
        modelId: String
    )

    suspend fun saveOllamaConfig(
        serverUrl: String,
        modelId: String
    )

    suspend fun clearVendor(vendor: VoxVendorType)

    // --------------------------------------------
    // Dark Mode
    // --------------------------------------------

    fun darkModeFlow(): Flow<Int>

    suspend fun setDarkMode(appTheme: Int)
}
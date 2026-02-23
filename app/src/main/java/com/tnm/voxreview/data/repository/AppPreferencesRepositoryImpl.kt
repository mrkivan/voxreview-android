package com.tnm.voxreview.data.repository

import com.tnm.voxreview.data.preferences.AppPreferencesDataSource
import com.tnm.voxreview.domain.repository.AppPreferencesRepository
import com.tnm.voxreview.sdk.core.VoxVendorConfig
import com.tnm.voxreview.sdk.core.VoxVendorType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppPreferencesRepositoryImpl @Inject constructor(
    private val dataSource: AppPreferencesDataSource
) : AppPreferencesRepository {

    // --------------------------------------------
    // Vendor Config
    // --------------------------------------------

    override fun getVendorConfig(
        vendor: VoxVendorType
    ): Flow<VoxVendorConfig?> {
        return dataSource.getVendorConfig(vendor)
            .map { config ->
                if (
                    config == null ||
                    config.credential.isBlank() ||
                    config.modelId.isBlank()
                ) {
                    null
                } else {
                    config
                }
            }
    }

    override suspend fun saveRemoteVendor(
        vendor: VoxVendorType,
        apiKey: String,
        modelId: String
    ) {
        dataSource.saveRemoteVendor(
            vendor = vendor,
            apiKey = apiKey,
            modelId = modelId
        )
    }

    override suspend fun saveOllamaConfig(
        serverUrl: String,
        modelId: String
    ) {
        dataSource.saveOllamaConfig(
            serverUrl = serverUrl,
            modelId = modelId
        )
    }

    override suspend fun clearVendor(vendor: VoxVendorType) {
        dataSource.clearVendor(vendor)
    }

    // --------------------------------------------
    // Dark Mode
    // --------------------------------------------

    override fun darkModeFlow(): Flow<Int> =
        dataSource.darkModeFlow()

    override suspend fun setDarkMode(appTheme: Int) =
        dataSource.setDarkMode(appTheme)
}
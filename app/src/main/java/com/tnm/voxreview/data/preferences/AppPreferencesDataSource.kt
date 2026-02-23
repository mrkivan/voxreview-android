package com.tnm.voxreview.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.tnm.voxreview.sdk.core.VoxVendorConfig
import com.tnm.voxreview.sdk.core.VoxVendorType
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app_preferences")

@Singleton
class AppPreferencesDataSource @Inject constructor(
    @ApplicationContext context: Context
) {

    private val dataStore = context.dataStore

    companion object {
        private val KEY_DARK_MODE = intPreferencesKey("dark_mode_enabled")
    }

    // --------------------------------------------
    // Dynamic Keys (Scalable for any vendor)
    // --------------------------------------------

    private fun keyCredential(modelKey: String) =
        stringPreferencesKey("${modelKey}_credential")

    private fun keyModelId(modelKey: String) =
        stringPreferencesKey("${modelKey}_model_id")

    // --------------------------------------------
    // Save Remote Vendor (Gemini / OpenAI / DeepSeek)
    // --------------------------------------------

    suspend fun saveRemoteVendor(
        vendor: VoxVendorType,
        apiKey: String,
        modelId: String
    ) {
        require(vendor != VoxVendorType.OLLAMA) {
            "Use saveOllamaConfig() for Ollama"
        }

        dataStore.edit { preferences ->
            preferences[keyCredential(vendor.modelKey)] = apiKey
            preferences[keyModelId(vendor.modelKey)] = modelId
        }
    }

    // --------------------------------------------
    // Save Ollama (Local)
    // --------------------------------------------

    suspend fun saveOllamaConfig(
        serverUrl: String,
        modelId: String
    ) {
        val vendor = VoxVendorType.OLLAMA

        dataStore.edit { preferences ->
            preferences[keyCredential(vendor.modelKey)] = serverUrl
            preferences[keyModelId(vendor.modelKey)] = modelId
        }
    }

    // --------------------------------------------
    // Get Vendor Config (Unified for ALL vendors)
    // --------------------------------------------

    fun getVendorConfig(
        vendor: VoxVendorType
    ): Flow<VoxVendorConfig?> {

        return dataStore.data.map { preferences ->

            val credential = preferences[keyCredential(vendor.modelKey)]
            val modelId = preferences[keyModelId(vendor.modelKey)]

            if (credential.isNullOrBlank() || modelId.isNullOrBlank()) {
                null
            } else {
                VoxVendorConfig(
                    modelKey = vendor.modelKey,
                    credential = credential,
                    modelId = modelId
                )
            }
        }
    }

    // --------------------------------------------
    // Clear Vendor Config (Optional but useful)
    // --------------------------------------------

    suspend fun clearVendor(vendor: VoxVendorType) {
        dataStore.edit { preferences ->
            preferences.remove(keyCredential(vendor.modelKey))
            preferences.remove(keyModelId(vendor.modelKey))
        }
    }

    // --------------------------------------------
    // Dark Mode
    // --------------------------------------------

    suspend fun setDarkMode(appTheme: Int) {
        dataStore.edit { preferences ->
            preferences[KEY_DARK_MODE] = appTheme
        }
    }

    fun darkModeFlow(): Flow<Int> =
        dataStore.data.map { preferences ->
            preferences[KEY_DARK_MODE] ?: 0
        }
}
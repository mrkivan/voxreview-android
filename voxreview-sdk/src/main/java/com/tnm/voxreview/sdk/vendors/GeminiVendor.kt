package com.tnm.voxreview.sdk.vendors

import android.util.Log
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.google.ai.client.generativeai.type.generationConfig
import com.tnm.voxreview.sdk.core.VoxConstants
import com.tnm.voxreview.sdk.core.VoxVendorConfig
import com.tnm.voxreview.sdk.models.VoxResponse
import kotlinx.serialization.json.Json

class GeminiVendor(
    private val vendorConfig: VoxVendorConfig
) : BaseVendor() {

    // Move configuration here so it uses the LATEST vendorConfig.credential
    private fun getModel() = GenerativeModel(
        modelName = vendorConfig.modelId, // e.g., "gemini-1.5-flash"
        apiKey = vendorConfig.credential,
        // 1. Separate System Instructions (The "Persona")
        systemInstruction = content { text(VoxConstants.SYSTEM_PROMPT) },
        // 2. Force JSON Mode (No more markdown backticks!)
        generationConfig = generationConfig {
            responseMimeType = "application/json"
        }
    )

    override suspend fun processTextReview(text: String): Result<VoxResponse> =
        safeApiCall("GeminiVendor") {

            val model = getModel()

            // 3. Send ONLY the user text here
            val response = model.generateContent(
                content { text(text) }
            )

            val rawJson = response.text
                ?: throw IllegalStateException("Gemini returned an empty response")

            Log.d("GeminiVendor", "Raw JSON Response: $rawJson")

            // 4. Direct Parsing (No extraction needed thanks to JSON Mode)
            val jsonParser = Json {
                ignoreUnknownKeys = true
                coerceInputValues = true
            }

            jsonParser.decodeFromString<VoxResponse>(rawJson)
        }
}
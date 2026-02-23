package com.tnm.voxreview.sdk.vendors

import com.tnm.voxreview.sdk.core.VoxConstants
import com.tnm.voxreview.sdk.core.VoxVendorConfig
import com.tnm.voxreview.sdk.models.VoxResponse
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class OpenAiVendor(
    private val vendorConfig: VoxVendorConfig
) : BaseVendor() {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()


    override suspend fun processTextReview(text: String): Result<VoxResponse> {
        return safeApiCall("OpenAiVendor") {
            val requestBody = buildJsonObject {
                put("model", vendorConfig.modelId)
                putJsonArray("messages") {
                    addJsonObject {
                        put("role", "system")
                        put("content", VoxConstants.SYSTEM_PROMPT)
                    }
                    addJsonObject {
                        put("role", "user")
                        put("content", text)
                    }
                }
                // Ensures the model outputs valid JSON
                put("response_format", buildJsonObject { put("type", "json_object") })
            }.toString().toRequestBody("application/json".toMediaType())

            val request = Request.Builder()
                .url("https://api.openai.com/v1/chat/completions")
                .header("Authorization", "Bearer ${vendorConfig.credential}")
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw Exception("Something went wrong") // friendly error

                val body = response.body.string()
                val jsonRes = json.parseToJsonElement(body).jsonObject

                // Extract AI response
                val aiContentRaw = jsonRes["choices"]?.jsonArray?.getOrNull(0)?.jsonObject
                    ?.get("message")?.jsonObject?.get("content")?.jsonPrimitive?.content ?: ""

                // Clean and parse JSON safely
                val aiJson = extractJson(aiContentRaw)
                parseJson<VoxResponse>(aiJson)
            }
        }
    }
}
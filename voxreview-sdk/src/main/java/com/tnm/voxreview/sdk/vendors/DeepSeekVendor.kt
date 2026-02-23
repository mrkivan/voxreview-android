package com.tnm.voxreview.sdk.vendors

import android.util.Log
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

class DeepSeekVendor(
    private val vendorConfig: VoxVendorConfig
) : BaseVendor() {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    override suspend fun processTextReview(text: String): Result<VoxResponse> =
        safeApiCall("DeepSeekVendor") {

            // Build request body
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
                put("response_format", buildJsonObject { put("type", "json_object") })
            }.toString().toRequestBody("application/json".toMediaType())

            // Build request
            val request = Request.Builder()
                .url("https://api.deepseek.com/chat/completions")
                .header("Authorization", "Bearer ${vendorConfig.credential}")
                .post(requestBody)
                .build()

            // Execute request
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw Exception("DeepSeek Error: ${response.code}")
                }

                val body = response.body.string()
                Log.d("DeepSeekVendor", "Raw Response: $body")

                // Extract JSON from AI response
                val jsonRes = json.parseToJsonElement(body).jsonObject

                val aiContent = jsonRes["choices"]?.jsonArray?.getOrNull(0)?.jsonObject
                    ?.get("message")?.jsonObject?.get("content")?.jsonPrimitive?.content
                    ?: throw Exception("No content in response")

                // Clean JSON (remove markdown/code blocks if any)
                val cleanedJson = extractJson(aiContent)

                // Parse into VoxResponse
                val voxResponse = parseJson<VoxResponse>(cleanedJson)
                Log.d("DeepSeekVendor", "Parsed VoxResponse: $voxResponse")

                voxResponse
            }
        }
}
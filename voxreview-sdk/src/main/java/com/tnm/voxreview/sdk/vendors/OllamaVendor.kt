package com.tnm.voxreview.sdk.vendors

import android.util.Log
import com.tnm.voxreview.sdk.core.VoxConstants.OLLAMA_PORT
import com.tnm.voxreview.sdk.core.VoxConstants.SYSTEM_PROMPT_OLLAMA
import com.tnm.voxreview.sdk.core.VoxVendorConfig
import com.tnm.voxreview.sdk.models.VoxResponse
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class OllamaVendor(
    private val vendorConfig: VoxVendorConfig
) : BaseVendor() {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    override suspend fun processTextReview(text: String): Result<VoxResponse> =
        safeApiCall("OllamaVendor") {

            Log.d("OllamaVendor", "processTextReview: $text")

            val requestBody = buildJsonObject {
                put("model", vendorConfig.modelId)
                put("prompt", text)
                put("system", SYSTEM_PROMPT_OLLAMA.trimIndent())
                put("stream", false)
                put("format", "json")
            }.toString().toRequestBody("application/json; charset=utf-8".toMediaType())

            val requestUrl = buildString {
                append("http://")
                append(vendorConfig.credential)
                append(":")
                append(OLLAMA_PORT)
                append("/api/generate")
            }

            val request = Request.Builder()
                .url(requestUrl)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->

                if (!response.isSuccessful) {
                    throw IllegalStateException("Ollama HTTP error: ${response.code}")
                }

                val body = response.body.string()

                Log.d("OllamaVendor", "Raw body: $body")

                val root = json.parseToJsonElement(body).jsonObject

                val aiRaw = root["response"]
                    ?.jsonPrimitive
                    ?.contentOrNull
                    ?: throw IllegalStateException("No 'response' field in Ollama output")

                val cleanedJson = extractJson(aiRaw)

                Log.d("OllamaVendor", "Extracted JSON: $cleanedJson")

                parseJson<VoxResponse>(cleanedJson)
            }
        }
}
package com.tnm.voxreview.sdk.vendors

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

abstract class BaseVendor : VoxVendor {

    protected val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    /**
     * Ensures execution on IO dispatcher
     */
    protected suspend fun <T> safeApiCall(
        tag: String,
        block: suspend () -> T
    ): Result<T> = withContext(Dispatchers.IO) {
        try {
            Result.success(block())
        } catch (e: Exception) {
            Log.e(tag, "Vendor error", e)
            Result.failure(Exception("Something went wrong: Vendor error"))
        }
    }

    /**
     * Extracts pure JSON from AI response safely.
     */
    protected fun extractJson(rawText: String): String {
        val cleaned = rawText
            .trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()

        val start = cleaned.indexOf("{")
        val end = cleaned.lastIndexOf("}")

        if (start == -1 || end == -1 || start >= end) {
            throw Exception("Invalid Data from AI") // friendly error

        }

        return cleaned.substring(start, end + 1)
    }

    protected inline fun <reified T> parseJson(jsonString: String): T {
        return try {
            json.decodeFromString(jsonString)
        } catch (e: Exception) {
            Log.e("BaseVendor", "Vendor parse error", e)
            throw Exception("Something went wrong") // friendly error
        }
    }

}
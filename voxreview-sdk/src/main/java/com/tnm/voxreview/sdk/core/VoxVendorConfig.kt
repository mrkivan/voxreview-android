package com.tnm.voxreview.sdk.core

data class VoxVendorConfig(
    val modelKey: String,   // openai-gpt / google-gemini / deepseek-ai / local-ollama
    val credential: String, // apiKey OR serverUrl
    val modelId: String     // gpt-4.1 / gemini-1.5-pro / llama3.2 etc.
)
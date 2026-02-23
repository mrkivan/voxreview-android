package com.tnm.voxreview.sdk.core

enum class VoxVendorType(val label: String, val modelKey: String) {
    OLLAMA("Local (Ollama)", "local-ollama"),
    GEMINI("Google Gemini", "google-gemini"),
    OPENAI("OpenAI GPT", "openai-gpt"),
    DEEPSEEK("DeepSeek AI", "deepseek-ai");

    companion object {
        fun fromModelKey(modelKey: String?): VoxVendorType? {
            if (modelKey.isNullOrBlank()) return null
            return entries.firstOrNull { it.modelKey == modelKey }
        }
    }

}
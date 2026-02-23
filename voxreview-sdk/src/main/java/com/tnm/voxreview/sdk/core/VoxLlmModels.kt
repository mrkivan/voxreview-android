package com.tnm.voxreview.sdk.core

interface VendorModel {
    val label: String
    val modelId: String
}

enum class OllamaModel(override val label: String, override val modelId: String) : VendorModel {
    LLAMA_3_2_3B("Llama 3.2 (Fastest)", "llama3.2:3b"),
    MISTRAL_7B("Mistral (Balanced)", "mistral"),
    PHI_3_MINI("Phi-3 (Ultra Light)", "phi3"),
    GEMMA_2_2B("Gemma 2 (Google Local)", "gemma2:2b"),
    DEEPSEEK_R1_8B("DeepSeek R1 (Reasoning)", "deepseek-r1:8b")
}

enum class GeminiModel(override val label: String, override val modelId: String) : VendorModel {
    GEMINI_1_5_FLASH("Gemini 1.5 Flash (Fast)", "gemini-1.5-flash"),
    GEMINI_1_5_PRO("Gemini 1.5 Pro (Smart)", "gemini-1.5-pro"),
    GEMINI_2_5_FLASH_LITE("Gemini 2.5 Flash (Lite)", "gemini-2.5-flash-lite"),
    GEMINI_2_0_FLASH("Gemini 2.0 Flash (Newest)", "gemini-2.0-flash")
}

enum class OpenAiModel(override val label: String, override val modelId: String) : VendorModel {
    GPT_34_TURBO("GPT-3.5 Turbo (Cheaper)", "gpt-3.5-turbo"),
    GPT_4O_MINI("GPT-4o Mini (Efficient)", "gpt-4o-mini"),
    GPT_4O("GPT-4o (Powerful)", "gpt-4o"),
    O4_MINI("o4 Mini (Deep Logic)", "o4-mini")
}

enum class DeepSeekModel(override val label: String, override val modelId: String) : VendorModel {
    V3_CHAT("DeepSeek V3 (Chat)", "deepseek-chat"),
    R1_REASONER("DeepSeek R1 (Reasoner)", "deepseek-reasoner")
}
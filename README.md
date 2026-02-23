# VoxReview SDK

VoxReview SDK is a modular voice review system with AI-powered text analysis. It allows recording user speech, transcribing it, and generating structured review data including sentiment, rating, tags, and more. It supports multiple AI vendors such as OpenAI, Google Gemini, DeepSeek, and local Ollama models.

---

## Project Modules

```
:app
:voxreview-sdk
:voxreview-ui
```

* `app` and `voxreview-ui` depend on `voxreview-sdk`.
* Core functionalities are implemented in `voxreview-sdk`.

---

## Setup

### 1. Configure AI Vendor

Define a vendor configuration using `VoxVendorConfig`:

```kotlin
data class VoxVendorConfig(
    val modelKey: String,   // openai-gpt / google-gemini / deepseek-ai / local-ollama
    val credential: String, // apiKey OR serverUrl
    val modelId: String     // gpt-4.1 / gemini-1.5-pro / llama3.2 etc.
)
```

### 2. Initialize SDK

You can create a vendor instance and setup the SDK like this:

```kotlin
val voxSdk = remember(selectedVendor) {
    val vendorInstance: VoxVendor = when (selectedVendor!!) {
        VoxVendorType.OLLAMA -> OllamaVendor(config)
        VoxVendorType.GEMINI -> GeminiVendor(config)
        VoxVendorType.OPENAI -> OpenAiVendor(config)
        VoxVendorType.DEEPSEEK -> DeepSeekVendor(config)
    }

    VoxReviewSdk.Builder(context)
        .setVendor(vendorInstance)
        .build()
}
```

> 💡 You can setup Ollama on your local network for testing, or test with OpenAI / Gemini API keys. DeepSeek vendor is experimental.

---

## Main Voice Review Flow

1. Configure AI vendor using `VoxVendorConfig`.
2. Record user speech using `VoxSystemTranscriber`.
3. Call the vendor's AI API via `VoxReviewSdk` to generate a final review with metrics:

    * `englishTranslation`
    * `rating`
    * `sentiment`
    * `tags`
    * `isProfane`

---

## Common AI Prompt

Use this prompt to generate structured JSON review data:

```
You are a review analyzer. User input may be English and other languages or mixed.
Follow these steps:
1. Detect the language.
2. Translate to English.
3. Analyze sentiment.

Return ONLY a JSON object with these exact keys:
"originalTranscription": (The original text spoke by user),
"englishTranslation": (The English translation),
"rating": (Integer 1-5),
"sentiment": (String: "Positive", "Negative", or "Neutral"),
"tags": (Array of strings),
"isProfane": (Boolean),
"sanitizedTranscript": (The original text with bad words masked)
```

---
## Check App Demo and Sdk Uses

[![Watch on YouTube](https://img.youtube.com/vi/rHBb-ILxiA0/0.jpg)](https://youtube.com/shorts/rHBb-ILxiA0)

---

## Contributing

Contributions are welcome!

- Try the SDK with different AI vendors.
- Test voice transcription, translation, and review analysis.
- Report issues or open pull requests to improve AI vendor support.
- Fork the repo and submit PRs.
- Follow Kotlin/Compose best practices.

---

## License

Apache 2.0. See [LICENSE](LICENSE) for details.

For issues or features, open a GitHub issue!

---

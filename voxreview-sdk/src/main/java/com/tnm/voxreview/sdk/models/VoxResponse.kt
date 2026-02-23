package com.tnm.voxreview.sdk.models

import kotlinx.serialization.Serializable

@Serializable
data class VoxResponse(
    val originalTranscription: String,
    val englishTranslation: String,
    val rating: Int,
    val sentiment: String,
    val tags: List<String>,
    val isProfane: Boolean,
    val sanitizedTranscript: String
)
package com.tnm.voxreview.sdk.vendors

import com.tnm.voxreview.sdk.models.VoxResponse

interface VoxVendor {
    //suspend fun processReview(audioFile: File): Result<VoxResponse>
    suspend fun processTextReview(text: String): Result<VoxResponse>
}
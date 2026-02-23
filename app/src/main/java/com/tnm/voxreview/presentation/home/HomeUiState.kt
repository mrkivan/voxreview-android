package com.tnm.voxreview.presentation.home

import com.tnm.voxreview.sdk.core.VoxVendorConfig
import com.tnm.voxreview.sdk.core.VoxVendorType

data class HomeUiState(
    val vendorConfigs: Map<VoxVendorType, VoxVendorConfig?> = emptyMap()
)
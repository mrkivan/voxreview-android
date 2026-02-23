package com.tnm.voxreview.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tnm.voxreview.domain.usecase.GetVendorConfigUseCase
import com.tnm.voxreview.sdk.core.VoxVendorType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getVendorConfigUseCase: GetVendorConfigUseCase,
) : ViewModel() {

    val state: StateFlow<HomeUiState> =
        combine(
            VoxVendorType.entries.map { vendor ->
                getVendorConfigUseCase(vendor)
                    .map { config -> vendor to config }
            }
        ) { pairs ->
            HomeUiState(
                vendorConfigs = pairs.toMap()
            )
        }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                HomeUiState() // initial state
            )

}
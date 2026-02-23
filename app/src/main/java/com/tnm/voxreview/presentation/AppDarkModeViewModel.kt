package com.tnm.voxreview.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tnm.voxreview.domain.model.AppTheme
import com.tnm.voxreview.domain.usecase.GetDarkModeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class AppDarkModeViewModel @Inject constructor(
    getDarkModeUseCase: GetDarkModeUseCase,
) : ViewModel() {

    val appTheme: StateFlow<AppTheme> =
        getDarkModeUseCase()
            .map { it }
            .stateIn(
                viewModelScope,
                SharingStarted.Eagerly,
                AppTheme.SYSTEM
            )

}
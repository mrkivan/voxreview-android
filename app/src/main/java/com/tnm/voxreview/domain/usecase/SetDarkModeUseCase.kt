package com.tnm.voxreview.domain.usecase

import com.tnm.voxreview.domain.model.AppTheme
import com.tnm.voxreview.domain.repository.AppPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class SetDarkModeUseCase @Inject constructor(
    private val repo: AppPreferencesRepository
) {
    operator fun invoke(data: AppTheme): Flow<Unit> = flow {
        repo.setDarkMode(data.ordinal)
        emit(Unit)
    }
}
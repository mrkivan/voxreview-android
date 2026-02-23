package com.tnm.voxreview.domain.usecase

import com.tnm.voxreview.domain.model.AppTheme
import com.tnm.voxreview.domain.repository.AppPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetDarkModeUseCase @Inject constructor(
    private val repo: AppPreferencesRepository
) {
    operator fun invoke(): Flow<AppTheme> =
        repo.darkModeFlow().map {
            when (it) {
                1 -> AppTheme.LIGHT
                2 -> AppTheme.DARK
                else -> AppTheme.SYSTEM
            }
        }
}
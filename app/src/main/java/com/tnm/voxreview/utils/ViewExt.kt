package com.tnm.voxreview.utils

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import com.tnm.voxreview.domain.model.AppTheme

@Composable
fun AppTheme.isDarkMode(): Boolean {
    return when (this) {
        AppTheme.DARK -> true
        AppTheme.LIGHT -> false
        AppTheme.SYSTEM -> isSystemInDarkTheme()
    }
}

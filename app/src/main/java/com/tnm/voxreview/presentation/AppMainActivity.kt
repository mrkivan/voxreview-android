package com.tnm.voxreview.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.tnm.voxreview.presentation.navigation.AppNavHost
import com.tnm.voxreview.theme.VoxReviewTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AppMainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProvideTheme {
                AppNavHost()
            }
        }
    }

    @Composable
    fun ProvideTheme(content: @Composable () -> Unit) {
        val viewModel: AppDarkModeViewModel = hiltViewModel()
        val appTheme by viewModel.appTheme.collectAsState()
        VoxReviewTheme(appTheme = appTheme) {
            content()
        }

    }
}
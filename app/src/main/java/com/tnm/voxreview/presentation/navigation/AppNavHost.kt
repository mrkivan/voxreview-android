package com.tnm.voxreview.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tnm.voxreview.presentation.home.HomeScreen
import com.tnm.voxreview.presentation.settings.SettingsScreen

@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppNavDestination.ROUTE_HOME
    ) {
        composable(AppNavDestination.ROUTE_HOME) {
            HomeScreen(
                onSettingsClick = { navController.navigate(AppNavDestination.ROUTE_SETTINGS) },
            )
        }

        composable(AppNavDestination.ROUTE_SETTINGS) {
            SettingsScreen(
                onBackClick = {
                    navController.navigateUp()
                }
            )
        }
    }
}
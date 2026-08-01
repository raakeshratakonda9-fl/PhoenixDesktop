package com.raakesh.phoenixdesktop.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.raakesh.phoenixdesktop.feature.desktop.DesktopScreen
import com.raakesh.phoenixdesktop.feature.diagnostics.DiagnosticsScreen
import com.raakesh.phoenixdesktop.feature.home.HomeScreen

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {

        composable(Screen.Home.route) {
            HomeScreen(
                onDiagnosticsClick = {
                    navController.navigate(Screen.Diagnostics.route)
                },
                onDesktopClick = {
                    navController.navigate(Screen.Desktop.route)
                }
            )
        }

        composable(Screen.Diagnostics.route) {
            DiagnosticsScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Desktop.route) {
            DesktopScreen()
        }
    }
}
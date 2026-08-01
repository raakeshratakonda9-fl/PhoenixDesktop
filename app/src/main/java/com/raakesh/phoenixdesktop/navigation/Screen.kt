package com.raakesh.phoenixdesktop.navigation


sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Diagnostics : Screen("diagnostics")
    data object Desktop : Screen("desktop")
}
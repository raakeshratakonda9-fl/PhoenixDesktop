package com.raakesh.phoenixdesktop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.raakesh.phoenixdesktop.feature.diagnostics.DiagnosticsScreen
import com.raakesh.phoenixdesktop.navigation.AppNavigation
import com.raakesh.phoenixdesktop.ui.theme.PhoenixDesktopTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            PhoenixDesktopTheme {
                AppNavigation()
            }
        }
    }
}
package com.raakesh.phoenixdesktop.feature.diagnostics

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DiagnosticsScreen(
    onBackClick: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Device Diagnostics",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Button(
            onClick = onBackClick
        ) {
            Text("Back")
        }

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                Text("Manufacturer: ${Build.MANUFACTURER}")
                Text("Brand: ${Build.BRAND}")
                Text("Model: ${Build.MODEL}")
                Text("Device: ${Build.DEVICE}")
                Text("Android: ${Build.VERSION.RELEASE}")
                Text("SDK: ${Build.VERSION.SDK_INT}")

            }

        }

    }
}
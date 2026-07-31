package com.raakesh.phoenixdesktop.feature.diagnostics


import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Button
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height

@Composable
fun DiagnosticsScreen(
    onBackClick: () -> Unit
)  {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Device Diagnostics",
            style = MaterialTheme.typography.headlineMedium
        )

        Card(
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onBackClick
            ) {
                Text("Back")
            }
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
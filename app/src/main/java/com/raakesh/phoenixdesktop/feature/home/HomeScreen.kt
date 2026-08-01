package com.raakesh.phoenixdesktop.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.raakesh.phoenixdesktop.ui.components.PhoenixButton
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

@Composable
fun HomeScreen(
    onDiagnosticsClick: () -> Unit,
    onDesktopClick: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(30.dp),

        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "PHOENIX",
            fontSize = 42.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "Desktop for Android",
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = .7f)
        )

        Spacer(modifier = Modifier.height(40.dp))

        ElevatedCard {

            Column(
                modifier = Modifier.padding(24.dp)
            ) {

                Text(
                    "System Status",
                    style = MaterialTheme.typography.headlineSmall
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text("✓ Ready")
                Text("Android Connected")
                Text("Phoenix v0.1.0")

            }

        }

        Spacer(modifier = Modifier.height(30.dp))

        PhoenixButton(
            text = "🚀 Enter Desktop",
            onClick = onDesktopClick
        )

        Spacer(modifier = Modifier.height(16.dp))

        PhoenixButton(
            text = "🔍 Run Diagnostics",
            onClick = onDiagnosticsClick
        )

    }

}
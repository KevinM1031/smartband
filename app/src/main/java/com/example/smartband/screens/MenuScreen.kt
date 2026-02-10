package com.example.smartband.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MenuScreen(
    onNavigateToStatus: () -> Unit,
    onNavigateToBattery: () -> Unit,
    onNavigateToImpedance: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Main Menu", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(40.dp))

        val buttonModifier = Modifier.fillMaxWidth().height(48.dp)

        Button(onClick = onNavigateToStatus, modifier = buttonModifier) { Text("Device Status") }
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onNavigateToBattery, modifier = buttonModifier) { Text("Battery Info") }
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onNavigateToImpedance, modifier = buttonModifier) { Text("Impedance Test") }
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onNavigateToSettings, modifier = buttonModifier) { Text("Settings") }
    }
}
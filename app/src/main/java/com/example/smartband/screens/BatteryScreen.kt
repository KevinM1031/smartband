package com.example.smartband.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun BatteryScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = { /* Reuse the same TopBar layout with onBack */ },
        containerColor = Color.Black
    ) { innerPadding ->
        Column(modifier = Modifier.padding(20.dp).fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(40.dp))

            Text("Battery", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(75.dp))
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = 0.85f,
                    modifier = Modifier.size(200.dp),
                    strokeWidth = 12.dp,
                    color = Color(0xFF007AFF) // Blue from image
                )
                Text("85%", color = Color.White, fontSize = 60.sp)
            }
            Text("Normal", color = Color.LightGray, fontSize = 24.sp, modifier = Modifier.padding(top = 26.dp))
        }
    }
}
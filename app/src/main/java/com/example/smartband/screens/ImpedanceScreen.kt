package com.example.smartband.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ImpedanceScreen(onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(modifier = Modifier.height(40.dp))
        Text("Impedance", color = Color.Gray, fontSize = 30.sp)
        Spacer(modifier = Modifier.height(40.dp))
        Text("1,2 kΩ", color = Color.White, fontSize = 96.sp)
        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = {},
            modifier = Modifier.width(200.dp).height(80.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF195799))
        ) {
            Text("START", fontSize = 32.sp)
        }

        Spacer(modifier = Modifier.height(60.dp))
        Text("Battery", color = Color.Gray, fontSize = 30.sp)
        Spacer(modifier = Modifier.height(30.dp))
        Text("85%", color = Color.White, fontSize = 48.sp)
        Spacer(modifier = Modifier.height(40.dp))
    }
}
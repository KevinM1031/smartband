package com.example.smartband.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material3.*
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartband.MainViewModel

@Composable
fun StatusScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val isStimulationOn by viewModel.isStimulationOn.collectAsState()
    Column(modifier = Modifier.fillMaxSize().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(modifier = Modifier.height(40.dp))

        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.KeyboardArrowLeft,
                contentDescription = "Back to Menu",
                tint = Color.White,
                modifier = Modifier
                    .size(32.dp)
                    .clickable { onBack() }
            )

            Spacer(modifier = Modifier.weight(1f))
            Text("Status", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.weight(1.2f))
        }

        Spacer(modifier = Modifier.height(45.dp))

        StatusCard {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Stimulation", color = Color.White, fontSize = 26.sp)
                Text(
                    text = if (isStimulationOn) "On" else "Off",
                    color = Color.Gray,
                    fontSize = 22.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .border(
                            width = 1.dp,
                            color = Color.Gray,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { viewModel.toggleStimulation() }
                        .width(80.dp)
                        .padding(vertical = 8.dp)
                )
            }
            Spacer(modifier = Modifier.height(30.dp))
            Text("Battery Level", color = Color.White, fontSize = 26.sp)
            Spacer(modifier = Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                LinearProgressIndicator(
                    progress = 0.85f,
                    modifier = Modifier.weight(1f).height(18.dp),
                    color = Color(0xFF2E7D32),
                    trackColor = Color(0xFF1A1A1A)
                )
                Spacer(modifier = Modifier.width(15.dp))
                Text("85%", color = Color.White, fontSize = 26.sp)
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        StatusCard {
            Text("Battery", color = Color.White, fontSize = 26.sp)
            Spacer(modifier = Modifier.height(20.dp))
            LinearProgressIndicator(
                progress = 0.85f,
                modifier = Modifier.fillMaxWidth().height(18.dp),
                color = Color(0xFF2E7D32),
                trackColor = Color(0xFF1A1A1A)
            )
        }
    }
}

@Composable
fun StatusCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF121212)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(30.dp)) { content() }
    }
}
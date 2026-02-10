package com.example.smartband

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val bleService: BleService
) : ViewModel() {

    // --- DEBUG SETTINGS ---
    // Set this to true to bypass the "Searching Device" screen and see the UI immediately
    val isDebugMode = true

    // Logic to switch between real BLE state and debug state
    private val _debugConnectionState = MutableStateFlow(2) // 2 = Connected
    val connectionState = if (isDebugMode) _debugConnectionState.asStateFlow() else bleService.connectionState

    private val _isStimulationOn = MutableStateFlow(false)
    val isStimulationOn = _isStimulationOn.asStateFlow()

    fun startAutoConnect() {
        if (isDebugMode) return

        // Use a placeholder MAC or your specific device address
        bleService.startScanning()
    }

    fun toggleStimulation() {
        if (_isStimulationOn.value) {
            if (!isDebugMode) bleService.sendCommand(ProtocolCommands.POWER_OFF)
            _isStimulationOn.value = false
        } else {
            if (!isDebugMode) bleService.sendCommand(ProtocolCommands.POWER_ON)
            _isStimulationOn.value = true
        }
    }
}
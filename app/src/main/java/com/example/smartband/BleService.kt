package com.example.smartband

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.*
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.content.Context
import android.util.Log
import androidx.annotation.RequiresPermission
import com.example.smartband.BleConstants.Companion.SERVICE_UUID
import com.example.smartband.BleConstants.Companion.WRITE_CHAR_UUID
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BleService @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val TAG = "BleService"

    // Bluetooth Basics
    private val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager.adapter
    private val bleScanner = bluetoothAdapter?.bluetoothLeScanner
    private var bluetoothGatt: BluetoothGatt? = null

    // Connection State Flow
    private val _connectionState = MutableStateFlow(BluetoothProfile.STATE_DISCONNECTED)
    val connectionState: StateFlow<Int> = _connectionState.asStateFlow()

    // --- SCANNING LOGIC ---

    private val scanCallback = object : ScanCallback() {
        @SuppressLint("MissingPermission")
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val device = result.device
            val deviceName = device.name ?: "Unknown"
            val rssi = result.rssi

            Log.d(TAG, "Detected: $deviceName [${device.address}] RSSI: $rssi")

            if (deviceName == BleConstants.DEVICE_NAME) {
                Log.i(TAG, "MATCH FOUND: Connecting to ${device.address}")
                stopScanning()
                connectToAddress(device.address)
            }
        }

        override fun onScanFailed(errorCode: Int) {
            Log.e(TAG, "Scan failed with code: $errorCode")
        }
    }

    @SuppressLint("MissingPermission")
    fun startScanning() {
        if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled) {
            Log.e(TAG, "Bluetooth disabled or unavailable")
            return
        }
        Log.d(TAG, "Searching for ${BleConstants.DEVICE_NAME}...")
        bleScanner?.startScan(scanCallback)
    }

    @SuppressLint("MissingPermission")
    fun stopScanning() {
        Log.d(TAG, "Stopping scan.")
        bleScanner?.stopScan(scanCallback)
    }

    // --- CONNECTION & GATT LOGIC ---

    @SuppressLint("MissingPermission")
    private fun connectToAddress(address: String) {
        try {
            val device = bluetoothAdapter?.getRemoteDevice(address)
            // TRANSPORT_LE is preferred for BLE devices
            bluetoothGatt = device?.connectGatt(context, false, gattCallback, BluetoothDevice.TRANSPORT_LE)
        } catch (e: Exception) {
            Log.e(TAG, "Connect error: ${e.message}")
        }
    }

    private val gattCallback = object : BluetoothGattCallback() {
        @SuppressLint("MissingPermission")
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            _connectionState.value = newState
            if (newState == BluetoothProfile.STATE_CONNECTED) {
                Log.i(TAG, "Connected. Discovering services...")
                gatt.discoverServices()
            } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                Log.w(TAG, "Disconnected.")
                close()
            }
        }

        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                Log.i(TAG, "Services discovered successfully.")
                logServices(gatt) // Diagnostic log to confirm UUIDs
            } else {
                Log.e(TAG, "onServicesDiscovered received error: $status")
            }
        }

        // Logs confirmation of Write commands from the hardware
        override fun onCharacteristicWrite(gatt: BluetoothGatt?, char: BluetoothGattCharacteristic?, status: Int) {
            val hex = char?.value?.toHexString()
            if (status == BluetoothGatt.GATT_SUCCESS) {
                Log.d(TAG, "WRITE SUCCESS: $hex")
            } else {
                Log.e(TAG, "WRITE FAIL ($status): $hex")
            }
        }
    }

    // --- COMMANDS ---

    @SuppressLint("MissingPermission")
    fun sendCommand(command: BleCommand) {
        val gatt = bluetoothGatt
        if (gatt == null) {
            Log.e(TAG, "Cannot send command: GATT is null (Not connected)")
            return
        }

        // Using UUID objects from BleConstants for the Nordic UART Service
        val service = gatt.getService(SERVICE_UUID)
        val writeChar = service?.getCharacteristic(WRITE_CHAR_UUID)

        if (writeChar == null) {
            Log.e(TAG, "Write Characteristic NOT found. Check if SERVICE_UUID and WRITE_CHAR_UUID match Logcat.")
            return
        }

        Log.d(TAG, "Attempting to send command: ${command.name} -> ${command.packet.toHexString()}")

        writeChar.value = command.packet
        writeChar.writeType = BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT

        val success = gatt.writeCharacteristic(writeChar)
        if (!success) {
            Log.e(TAG, "GATT writeCharacteristic failed to initiate")
        }
    }

    @SuppressLint("MissingPermission")
    fun disconnect() {
        stopScanning()
        bluetoothGatt?.disconnect()
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    private fun close() {
        bluetoothGatt?.close()
        bluetoothGatt = null
    }

    // --- HELPERS ---

    private fun ByteArray.toHexString(): String =
        joinToString(separator = " ", prefix = "[", postfix = "]") { String.format("0x%02X", it) }

    private fun logServices(gatt: BluetoothGatt) {
        Log.d(TAG, "--- Listing All Discovered Services ---")
        for (service in gatt.services) {
            Log.d(TAG, "Service: ${service.uuid}")
            for (char in service.characteristics) {
                val props = char.properties
                val isWrite = (props and BluetoothGattCharacteristic.PROPERTY_WRITE) != 0 ||
                        (props and BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE) != 0
                val isRead = (props and BluetoothGattCharacteristic.PROPERTY_READ) != 0

                Log.d(TAG, "   └─ Characteristic: ${char.uuid} | Read: $isRead | Write: $isWrite")
            }
        }
        Log.d(TAG, "--- End of Services ---")
    }
}
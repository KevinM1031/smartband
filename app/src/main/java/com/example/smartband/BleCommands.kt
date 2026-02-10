package com.example.smartband


import java.util.UUID

data class BleCommand(val name: String, val packet: ByteArray) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as BleCommand

        if (name != other.name) return false
        if (!packet.contentEquals(other.packet)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = name.hashCode()
        result = 31 * result + packet.contentHashCode()
        return result
    }
}

object ProtocolCommands {
    private const val HEADER: Byte = 0x5A.toByte()
    private const val LENGTH: Byte = 0x01.toByte()
    private const val TAIL: Byte = 0xA5.toByte()

    private fun createPacket(function: Byte, data: Byte): ByteArray {
        return byteArrayOf(HEADER, LENGTH, function, data, TAIL)
    }

    val POWER_ON = BleCommand("POWER_ON", createPacket(0x01.toByte(), 0xA1.toByte()))
    val POWER_OFF = BleCommand("POWER_OFF", createPacket(0x01.toByte(), 0xA2.toByte()))
}

class BleConstants {
    companion object {

        val DEVICE_NAME = "SmartBand"

        // --- GATT UUIDs ---
        val SERVICE_UUID = UUID.fromString("6e400001-b5a3-f393-e0a9-e50e24dcca9e")
        val WRITE_CHAR_UUID = UUID.fromString("6e400002-b5a3-f393-e0a9-e50e24dcca9e")
        val READ_CHAR_UUID = UUID.fromString("6e400003-b5a3-f393-e0a9-e50e24dcca9e")

    }
}

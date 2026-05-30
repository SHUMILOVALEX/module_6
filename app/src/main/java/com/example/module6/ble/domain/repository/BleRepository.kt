package com.example.module6.ble.domain.repository

import com.example.module6.ble.domain.model.BleDevice
import com.example.module6.ble.domain.model.HeartRateData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface BleRepository {
    val scannedDevices: StateFlow<List<BleDevice>>
    val isScanning: StateFlow<Boolean>
    val connectionState: StateFlow<ConnectionState>
    val heartRateData: StateFlow<HeartRateData?>
    
    fun startScan()
    fun stopScan()
    fun connect(address: String)
    fun disconnect()
    fun readHeartRate()
}

enum class ConnectionState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    DISCONNECTING
}

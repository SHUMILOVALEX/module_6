package com.example.module6.ble.presentation

import com.example.module6.ble.domain.model.BleDevice
import com.example.module6.ble.domain.model.HeartRateData
import com.example.module6.ble.domain.repository.ConnectionState

data class BleState(
    val devices: List<BleDevice> = emptyList(),
    val isScanning: Boolean = false,
    val connectionState: ConnectionState = ConnectionState.DISCONNECTED,
    val connectedDeviceAddress: String? = null,
    val heartRateData: HeartRateData? = null,
    val permissionsGranted: Boolean = false
)

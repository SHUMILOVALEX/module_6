package com.example.module6.ble.domain.model

data class BleDevice(
    val name: String?,
    val address: String,
    val rssi: Int
)

data class HeartRateData(
    val heartRate: Int,
    val timestamp: Long = System.currentTimeMillis()
)

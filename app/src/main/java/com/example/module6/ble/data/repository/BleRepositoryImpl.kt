package com.example.module6.ble.data.repository

import android.annotation.SuppressLint
import android.bluetooth.*
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.os.Build
import android.util.Log
import com.example.module6.ble.domain.model.BleDevice
import com.example.module6.ble.domain.model.HeartRateData
import com.example.module6.ble.domain.repository.BleRepository
import com.example.module6.ble.domain.repository.ConnectionState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.*
import javax.inject.Inject

@SuppressLint("MissingPermission")
class BleRepositoryImpl @Inject constructor(
    private val context: Context
) : BleRepository {
    
    companion object {
        private const val TAG = "BleRepository"
        
        // Heart Rate Service UUID
        val HEART_RATE_SERVICE_UUID: UUID = UUID.fromString("0000180d-0000-1000-8000-00805f9b34fb")
        // Heart Rate Measurement Characteristic UUID
        val HEART_RATE_MEASUREMENT_UUID: UUID = UUID.fromString("00002a37-0000-1000-8000-00805f9b34fb")
        // Client Characteristic Configuration Descriptor UUID
        val CCC_DESCRIPTOR_UUID: UUID = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")
    }
    
    private val bluetoothManager: BluetoothManager = 
        context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager.adapter
    private val bluetoothLeScanner: BluetoothLeScanner? = bluetoothAdapter?.bluetoothLeScanner
    
    private var bluetoothGatt: BluetoothGatt? = null
    
    private val _scannedDevices = MutableStateFlow<List<BleDevice>>(emptyList())
    override val scannedDevices: StateFlow<List<BleDevice>> = _scannedDevices.asStateFlow()
    
    private val _isScanning = MutableStateFlow(false)
    override val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()
    
    private val _connectionState = MutableStateFlow(ConnectionState.DISCONNECTED)
    override val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()
    
    private val _heartRateData = MutableStateFlow<HeartRateData?>(null)
    override val heartRateData: StateFlow<HeartRateData?> = _heartRateData.asStateFlow()
    
    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val device = BleDevice(
                name = result.device.name,
                address = result.device.address,
                rssi = result.rssi
            )
            
            val currentList = _scannedDevices.value.toMutableList()
            val existingIndex = currentList.indexOfFirst { it.address == device.address }
            
            if (existingIndex >= 0) {
                currentList[existingIndex] = device
            } else {
                currentList.add(device)
            }
            
            _scannedDevices.value = currentList
        }
        
        override fun onScanFailed(errorCode: Int) {
            Log.e(TAG, "Scan failed with error: $errorCode")
            _isScanning.value = false
        }
    }
    
    private val gattCallback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            when (newState) {
                BluetoothProfile.STATE_CONNECTED -> {
                    Log.d(TAG, "Connected to GATT server")
                    _connectionState.value = ConnectionState.CONNECTED
                    gatt.discoverServices()
                }
                BluetoothProfile.STATE_DISCONNECTED -> {
                    Log.d(TAG, "Disconnected from GATT server")
                    _connectionState.value = ConnectionState.DISCONNECTED
                    _heartRateData.value = null
                    bluetoothGatt?.close()
                    bluetoothGatt = null
                }
            }
        }
        
        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                Log.d(TAG, "Services discovered")
                enableHeartRateNotifications(gatt)
            } else {
                Log.e(TAG, "Service discovery failed: $status")
            }
        }
        
        override fun onCharacteristicRead(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            value: ByteArray,
            status: Int
        ) {
            if (status == BluetoothGatt.GATT_SUCCESS && 
                characteristic.uuid == HEART_RATE_MEASUREMENT_UUID) {
                parseHeartRate(value)
            }
        }
        
        @Deprecated("Deprecated in Java")
        override fun onCharacteristicRead(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            status: Int
        ) {
            if (status == BluetoothGatt.GATT_SUCCESS && 
                characteristic.uuid == HEART_RATE_MEASUREMENT_UUID) {
                characteristic.value?.let { parseHeartRate(it) }
            }
        }
        
        override fun onCharacteristicChanged(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            value: ByteArray
        ) {
            if (characteristic.uuid == HEART_RATE_MEASUREMENT_UUID) {
                parseHeartRate(value)
            }
        }
        
        @Deprecated("Deprecated in Java")
        override fun onCharacteristicChanged(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic
        ) {
            if (characteristic.uuid == HEART_RATE_MEASUREMENT_UUID) {
                characteristic.value?.let { parseHeartRate(it) }
            }
        }
    }
    
    private fun enableHeartRateNotifications(gatt: BluetoothGatt) {
        val heartRateService = gatt.getService(HEART_RATE_SERVICE_UUID)
        if (heartRateService == null) {
            Log.e(TAG, "Heart Rate Service not found")
            return
        }
        
        val heartRateCharacteristic = heartRateService.getCharacteristic(HEART_RATE_MEASUREMENT_UUID)
        if (heartRateCharacteristic == null) {
            Log.e(TAG, "Heart Rate Measurement Characteristic not found")
            return
        }
        
        gatt.setCharacteristicNotification(heartRateCharacteristic, true)
        
        val descriptor = heartRateCharacteristic.getDescriptor(CCC_DESCRIPTOR_UUID)
        if (descriptor != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                gatt.writeDescriptor(descriptor, BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE)
            } else {
                @Suppress("DEPRECATION")
                descriptor.value = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                @Suppress("DEPRECATION")
                gatt.writeDescriptor(descriptor)
            }
            Log.d(TAG, "Notifications enabled for Heart Rate")
        }
    }
    
    private fun parseHeartRate(data: ByteArray) {
        if (data.isEmpty()) return
        
        val flags = data[0].toInt()
        val isHeartRateFormat16Bit = (flags and 0x01) != 0
        
        val heartRate = if (isHeartRateFormat16Bit && data.size >= 3) {
            (data[1].toInt() and 0xFF) or ((data[2].toInt() and 0xFF) shl 8)
        } else if (data.size >= 2) {
            data[1].toInt() and 0xFF
        } else {
            0
        }
        
        Log.d(TAG, "Heart Rate: $heartRate bpm")
        _heartRateData.value = HeartRateData(heartRate = heartRate)
    }
    
    override fun startScan() {
        if (_isScanning.value) {
            stopScan()
        }
        
        _scannedDevices.value = emptyList()
        
        val scanSettings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .build()
        
        bluetoothLeScanner?.startScan(null, scanSettings, scanCallback)
        _isScanning.value = true
        Log.d(TAG, "BLE scan started")
    }
    
    override fun stopScan() {
        bluetoothLeScanner?.stopScan(scanCallback)
        _isScanning.value = false
        Log.d(TAG, "BLE scan stopped")
    }
    
    override fun connect(address: String) {
        stopScan()
        
        val device = bluetoothAdapter?.getRemoteDevice(address)
        if (device == null) {
            Log.e(TAG, "Device not found: $address")
            return
        }
        
        _connectionState.value = ConnectionState.CONNECTING
        bluetoothGatt = device.connectGatt(context, false, gattCallback)
    }
    
    override fun disconnect() {
        _connectionState.value = ConnectionState.DISCONNECTING
        bluetoothGatt?.disconnect()
    }
    
    override fun readHeartRate() {
        val gatt = bluetoothGatt ?: return
        
        val heartRateService = gatt.getService(HEART_RATE_SERVICE_UUID) ?: return
        val heartRateCharacteristic = heartRateService.getCharacteristic(HEART_RATE_MEASUREMENT_UUID) ?: return
        
        gatt.readCharacteristic(heartRateCharacteristic)
    }
}

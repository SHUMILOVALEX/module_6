package com.example.module6.ble.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.module6.ble.domain.repository.BleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BleViewModel @Inject constructor(
    private val bleRepository: BleRepository
) : ViewModel() {
    
    private val _state = MutableStateFlow(BleState())
    val state: StateFlow<BleState> = _state.asStateFlow()
    
    init {
        observeRepository()
    }
    
    private fun observeRepository() {
        viewModelScope.launch {
            bleRepository.scannedDevices.collect { devices ->
                _state.update { it.copy(devices = devices) }
            }
        }
        
        viewModelScope.launch {
            bleRepository.isScanning.collect { isScanning ->
                _state.update { it.copy(isScanning = isScanning) }
            }
        }
        
        viewModelScope.launch {
            bleRepository.connectionState.collect { connectionState ->
                _state.update { it.copy(connectionState = connectionState) }
            }
        }
        
        viewModelScope.launch {
            bleRepository.heartRateData.collect { heartRateData ->
                _state.update { it.copy(heartRateData = heartRateData) }
            }
        }
    }
    
    fun onPermissionsGranted() {
        _state.update { it.copy(permissionsGranted = true) }
    }
    
    fun startScan() {
        bleRepository.startScan()
    }
    
    fun stopScan() {
        bleRepository.stopScan()
    }
    
    fun toggleScan() {
        if (_state.value.isScanning) {
            stopScan()
        } else {
            startScan()
        }
    }
    
    fun connect(address: String) {
        _state.update { it.copy(connectedDeviceAddress = address) }
        bleRepository.connect(address)
    }
    
    fun disconnect() {
        _state.update { it.copy(connectedDeviceAddress = null) }
        bleRepository.disconnect()
    }
    
    fun readHeartRate() {
        bleRepository.readHeartRate()
    }
    
    override fun onCleared() {
        super.onCleared()
        bleRepository.stopScan()
        bleRepository.disconnect()
    }
}

package com.example.safefall.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.safefall.sensors.AccelerometerManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SensorDiagnosticsViewModel(private val accelerometerManager: AccelerometerManager) : ViewModel() {

    private val _uiState = MutableStateFlow(SensorDiagnosticsUiState(isSensorAvailable = accelerometerManager.isAvailable()))

    val uiState = _uiState.asStateFlow()

    init {
        observeReadings()
    }

    private fun observeReadings() {
        viewModelScope.launch {
            accelerometerManager.readings.collect { reading ->
                _uiState.update { state ->
                    state.copy(
                        currentReading = reading,
                        magnitudeHistory = (
                                state.magnitudeHistory + reading.magnitude
                                ).takeLast(100)
                    )

                }
            }
        }
    }

    fun startMonitoring() {

        if (_uiState.value.isMonitoring) return

        val started = accelerometerManager.startMonitoring()

        _uiState.update { state ->

            state.copy(
                isMonitoring = started,
                errorMessage = if (started) null
                else "No se pudo iniciar el acelerómetro"
            )
        }
    }

    fun stopMonitoring() {
        accelerometerManager.stopMonitoring()
        _uiState.update { state ->
            state.copy(isMonitoring = false)
        }
    }

    fun toggleMonitoring() {

        if (_uiState.value.isMonitoring) {
            stopMonitoring()
        } else {
            startMonitoring()
        }
    }

    override fun onCleared() {

        accelerometerManager.stopMonitoring()

        super.onCleared()
    }
}
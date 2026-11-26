package com.example.safefall.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.safefall.sensors.AccelerometerManager
import com.example.safefall.domain.detector.FallDetector
import com.example.safefall.domain.detector.FallDetectionConfig
import com.example.safefall.domain.detector.FallDetectionState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SensorDiagnosticsViewModel(
    private val accelerometerManager: AccelerometerManager
) : ViewModel() {

    private val fallDetectionConfig = FallDetectionConfig(
        freeFallThreshold = 3.0f,
        impactThreshold = 25.0f,
        inactivityThreshold = 0.5f,
        maxTimeToImpactMs = 1000L,
        inactivityDurationMs = 2000L,
        maxInactivityCheckTimeMs = 5000L,
        cooldownDurationMs = 10000L
    )

    private val fallDetector = FallDetector(fallDetectionConfig)

    private val _uiState = MutableStateFlow(
        SensorDiagnosticsUiState(
            isSensorAvailable = accelerometerManager.isAvailable()
        )
    )

    val uiState = _uiState.asStateFlow()

    init {
        observeReadings()
    }

    private fun observeReadings() {

        viewModelScope.launch {

            accelerometerManager.readings.collect { reading ->

                if (!_uiState.value.isMonitoring) {
                    return@collect
                }

                val previousState = fallDetector.getCurrentState()

                val newState = fallDetector.processReading(reading)

                val fallDetected =
                    previousState != FallDetectionState.FALL_DETECTED &&
                            newState == FallDetectionState.FALL_DETECTED

                _uiState.update { state ->

                    state.copy(
                        currentReading = reading,

                        magnitudeHistory = (
                                state.magnitudeHistory + reading.magnitude
                                ).takeLast(100),

                        fallDetectionState = newState,

                        detectedFalls = if (fallDetected)
                            state.detectedFalls + 1
                        else
                            state.detectedFalls
                    )
                }
            }
        }
    }

    fun startMonitoring() {

        if (_uiState.value.isMonitoring) return

        fallDetector.reset()

        val started = accelerometerManager.startMonitoring()

        _uiState.update { state ->

            state.copy(
                isMonitoring = started,
                fallDetectionState = FallDetectionState.NORMAL,
                currentReading = null,
                magnitudeHistory = emptyList(),
                errorMessage = if (started) null
                else "No se pudo iniciar el acelerómetro"
            )
        }
    }

    fun stopMonitoring() {

        accelerometerManager.stopMonitoring()

        fallDetector.reset()

        _uiState.update { state ->

            state.copy(
                isMonitoring = false,
                fallDetectionState = FallDetectionState.NORMAL
            )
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
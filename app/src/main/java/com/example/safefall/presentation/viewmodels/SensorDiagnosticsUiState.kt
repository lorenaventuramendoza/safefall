package com.example.safefall.presentation.viewmodels

import com.example.safefall.domain.models.AccelerationReading
import com.example.safefall.domain.detector.FallDetectionState

data class SensorDiagnosticsUiState(
    val currentReading: AccelerationReading? = null,
    val isMonitoring: Boolean = false,
    val isSensorAvailable: Boolean = false,
    val magnitudeHistory: List<Float> = emptyList(),
    val errorMessage: String? = null,
    val fallDetectionState: FallDetectionState = FallDetectionState.NORMAL,
    val detectedFalls: Int = 0
)
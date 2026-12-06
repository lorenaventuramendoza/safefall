package com.example.safefall.data.repositories

import com.example.safefall.presentation.viewmodels.SensorDiagnosticsUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object MonitoringRepository {

    private val _uiState = MutableStateFlow(
        SensorDiagnosticsUiState()
    )

    val uiState = _uiState.asStateFlow()

    internal fun updateState(
        transform: (SensorDiagnosticsUiState) -> SensorDiagnosticsUiState
    ) {
        _uiState.update(transform)
    }
}
package com.example.safefall.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.safefall.sensors.AccelerometerManager

class SensorDiagnosticsViewModelFactory(
    private val accelerometerManager: AccelerometerManager
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        if (modelClass.isAssignableFrom(SensorDiagnosticsViewModel::class.java)) {

            return SensorDiagnosticsViewModel(
                accelerometerManager
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
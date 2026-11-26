package com.example.safefall

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.safefall.presentation.screens.SensorDiagnosticsScreen
import com.example.safefall.presentation.viewmodels.SensorDiagnosticsViewModel
import com.example.safefall.presentation.viewmodels.SensorDiagnosticsViewModelFactory
import com.example.safefall.sensors.AccelerometerManager

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: SensorDiagnosticsViewModel

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val accelerometerManager =
            AccelerometerManager(applicationContext)

        val factory =
            SensorDiagnosticsViewModelFactory(accelerometerManager)

        viewModel = ViewModelProvider(
            this,
            factory
        )[SensorDiagnosticsViewModel::class.java]

        setContent {

            val uiState by
            viewModel.uiState.collectAsStateWithLifecycle()

            SensorDiagnosticsScreen(
                uiState = uiState,
                onToggleMonitoring = viewModel::toggleMonitoring
            )
        }
    }

    override fun onStop() {
        super.onStop()
        viewModel.stopMonitoring()
    }
}
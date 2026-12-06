package com.example.safefall

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.safefall.presentation.screens.SensorDiagnosticsScreen
import com.example.safefall.presentation.viewmodels.SensorDiagnosticsViewModel
import com.example.safefall.presentation.viewmodels.SensorDiagnosticsViewModelFactory

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: SensorDiagnosticsViewModel

    private val notificationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->

            if (granted) {

                viewModel.startMonitoring()

            } else {

                viewModel.reportNotificationPermissionDenied()
            }
        }


    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val factory =
            SensorDiagnosticsViewModelFactory(
                applicationContext
            )

        viewModel = ViewModelProvider(

            this,

            factory

        )[SensorDiagnosticsViewModel::class.java]


        setContent {

            val uiState by
            viewModel.uiState.collectAsStateWithLifecycle()

            SensorDiagnosticsScreen(

                uiState = uiState,

                onToggleMonitoring = {
                    handleMonitoringButton()
                },

                onAcknowledgeFall =
                    viewModel::acknowledgeFall
            )
        }
    }


    private fun handleMonitoringButton() {

        if (viewModel.uiState.value.isMonitoring) {

            viewModel.stopMonitoring()

            return
        }

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            notificationPermissionLauncher.launch(
                Manifest.permission.POST_NOTIFICATIONS
            )

        } else {

            viewModel.startMonitoring()
        }
    }
}
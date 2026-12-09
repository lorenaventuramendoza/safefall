package com.example.safefall.presentation.viewmodels

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import com.example.safefall.data.repositories.MonitoringRepository
import com.example.safefall.sensors.AccelerometerManager
import com.example.safefall.services.FallDetectionService

class SensorDiagnosticsViewModel(
    context: Context
) : ViewModel() {

    private val applicationContext =
        context.applicationContext

    val uiState = MonitoringRepository.uiState

    init {

        val sensorAvailable =
            AccelerometerManager(applicationContext)
                .isAvailable()

        MonitoringRepository.updateState {

            it.copy(
                isSensorAvailable = sensorAvailable
            )
        }
    }


    fun startMonitoring() {

        if (uiState.value.isMonitoring) return

        val intent = Intent(

            applicationContext,

            FallDetectionService::class.java

        ).apply {

            action = FallDetectionService.ACTION_START
        }

        try {

            ContextCompat.startForegroundService(
                applicationContext,
                intent
            )

        } catch (exception: Exception) {

            MonitoringRepository.updateState {

                it.copy(
                    errorMessage =
                        exception.message
                            ?: "No se pudo iniciar el servicio"
                )
            }
        }
    }


    fun stopMonitoring() {

        if (!uiState.value.isMonitoring) return

        if (uiState.value.isFallPending) return

        val intent = Intent(

            applicationContext,

            FallDetectionService::class.java

        ).apply {

            action = FallDetectionService.ACTION_STOP
        }

        applicationContext.startService(intent)
    }


    fun toggleMonitoring() {

        if (uiState.value.isMonitoring) {

            stopMonitoring()

        } else {

            startMonitoring()
        }
    }


    fun cancelAlert() {

        sendAlertAction(
            FallDetectionService.ACTION_CANCEL_ALERT
        )
    }

    fun confirmFall() {

        sendAlertAction(
            FallDetectionService.ACTION_CONFIRM_FALL
        )
    }

    private fun sendAlertAction(action: String) {

        val incidentID =
            uiState.value.alertState.incidentID ?: return

        if (!uiState.value.isFallPending) return

        val intent = Intent(
            applicationContext,
            FallDetectionService::class.java
        ).apply {

            this.action = action

            putExtra(
                FallDetectionService.EXTRA_INCIDENT_ID,
                incidentID
            )
        }

        try {

            applicationContext.startService(intent)

        } catch (exception: Exception) {

            MonitoringRepository.updateState {

                it.copy(
                    errorMessage = "No se pudo procesar la respuesta"
                )
            }
        }
    }


    fun reportNotificationPermissionDenied() {

        MonitoringRepository.updateState {

            it.copy(
                errorMessage =
                    "Permite las notificaciones para recibir alertas de SafeFall"
            )
        }
    }
}
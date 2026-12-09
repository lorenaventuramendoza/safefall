package com.example.safefall

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.compose.ui.unit.dp
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

import androidx.core.content.ContextCompat

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.example.safefall.domain.alerts.FallAlertStatus
import com.example.safefall.domain.models.UserRole

import com.example.safefall.presentation.screens.AuthScreen
import com.example.safefall.presentation.screens.CaregiverHomeScreen
import com.example.safefall.presentation.screens.CaregiverLinkScreen
import com.example.safefall.presentation.screens.FallAlertScreen
import com.example.safefall.presentation.screens.SensorDiagnosticsScreen

import com.example.safefall.presentation.viewmodels.AuthViewModel
import com.example.safefall.presentation.viewmodels.CaregiverLinkViewModel
import com.example.safefall.presentation.viewmodels.CaregiverLinkViewModelFactory
import com.example.safefall.presentation.viewmodels.SensorDiagnosticsViewModel
import com.example.safefall.presentation.viewmodels.SensorDiagnosticsViewModelFactory


class MainActivity : ComponentActivity() {

    private lateinit var authViewModel: AuthViewModel


    private lateinit var diagnosticsViewModel:
            SensorDiagnosticsViewModel

    private lateinit var caregiverLinkViewModel:
            CaregiverLinkViewModel


    // ==========================================
    // PERMISO DE NOTIFICACIONES
    // ==========================================

    private val notificationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->

            if (granted) {

                diagnosticsViewModel.startMonitoring()

            } else {

                diagnosticsViewModel
                    .reportNotificationPermissionDenied()
            }
        }


    // ==========================================
    // ON CREATE
    // ==========================================

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()


        // AUTENTICACIÓN

        authViewModel = ViewModelProvider(
            this
        )[AuthViewModel::class.java]


        // DIAGNÓSTICO

        val diagnosticsFactory =
            SensorDiagnosticsViewModelFactory(
                applicationContext
            )

        diagnosticsViewModel = ViewModelProvider(
            this,
            diagnosticsFactory
        )[SensorDiagnosticsViewModel::class.java]


        // VINCULACIÓN

        val caregiverFactory =
            CaregiverLinkViewModelFactory()

        caregiverLinkViewModel = ViewModelProvider(
            this,
            caregiverFactory
        )[CaregiverLinkViewModel::class.java]


        // ==========================================
        // INTERFAZ PRINCIPAL
        // ==========================================

        setContent {

            val authState by
            authViewModel.uiState.collectAsStateWithLifecycle()

            val diagnosticsState by
            diagnosticsViewModel.uiState.collectAsStateWithLifecycle()

            val caregiverState by
            caregiverLinkViewModel.uiState.collectAsStateWithLifecycle()


            // Navegación local para el adulto mayor
            var showingCaregiverLink by remember {
                mutableStateOf(false)
            }


            // Cargar adultos cuando el usuario sea cuidador
            LaunchedEffect(
                authState.userId,
                authState.userRole,
                authState.isAuthenticated
            ) {

                if (
                    authState.isAuthenticated &&
                    authState.userRole == UserRole.CAREGIVER
                ) {

                    caregiverLinkViewModel.loadCaregiverData()
                }
            }


            MaterialTheme {

                when {

                    // ==================================
                    // COMPROBANDO SESIÓN
                    // ==================================

                    authState.isCheckingAuth -> {

                        AuthLoadingScreen()
                    }


                    // ==================================
                    // SIN SESIÓN O PERFIL INCOMPLETO
                    // ==================================

                    !authState.isAuthenticated ||
                            !authState.isProfileReady -> {

                        AuthScreen(

                            uiState = authState,

                            onNameChange =
                                authViewModel::onNameChange,

                            onEmailChange =
                                authViewModel::onEmailChange,

                            onPasswordChange =
                                authViewModel::onPasswordChange,

                            onConfirmPasswordChange =
                                authViewModel::onConfirmPasswordChange,

                            onRoleChange =
                                authViewModel::onRoleChange,

                            onSubmit =
                                authViewModel::submit,

                            onToggleAuthMode =
                                authViewModel::toggleAuthMode
                        )
                    }


                    // ==================================
                    // ADULTO MAYOR CON ALERTA ACTIVA
                    // ==================================

                    authState.userRole == UserRole.ADULT &&

                            diagnosticsState.alertState.status ==
                            FallAlertStatus.AWAITING_RESPONSE -> {

                        FallAlertScreen(

                            alertState =
                                diagnosticsState.alertState,

                            onCancelAlert =
                                diagnosticsViewModel::cancelAlert,

                            onConfirmFall =
                                diagnosticsViewModel::confirmFall
                        )
                    }


                    // ==================================
                    // CUIDADOR
                    // ==================================

                    authState.userRole == UserRole.CAREGIVER -> {

                        CaregiverHomeScreen(

                            caregiverName =
                                authState.displayName,

                            caregiverUid =
                                authState.userId ?: "",

                            linkedAdults =
                                caregiverState.linkedAdults,

                            isLoading =
                                caregiverState.isLoadingAdults,

                            errorMessage =
                                caregiverState.errorMessage,

                            linkedIncidents =
                                caregiverState.linkedIncidents,

                            isLoadingIncidents =
                                caregiverState.isLoadingIncidents,

                            incidentsErrorMessage =
                                caregiverState.incidentsErrorMessage,

                            onRefresh = {
                                caregiverLinkViewModel.loadCaregiverData()
                            },

                            onLogout = {
                                authViewModel.logout()
                            }
                        )
                    }


                    // ==================================
                    // ADULTO MAYOR: VINCULAR CUIDADOR
                    // ==================================

                    authState.userRole == UserRole.ADULT &&
                            showingCaregiverLink -> {

                        CaregiverLinkScreen(

                            caregiverUid =
                                caregiverState.caregiverUid,

                            isLoading =
                                caregiverState.isLoading,

                            errorMessage =
                                caregiverState.errorMessage,

                            successMessage =
                                caregiverState.successMessage,

                            onCaregiverUidChange =
                                caregiverLinkViewModel::onCaregiverUidChange,

                            onLinkCaregiver =
                                caregiverLinkViewModel::linkCaregiver,

                            onBack = {
                                showingCaregiverLink = false
                            }
                        )
                    }


                    // ==================================
                    // ADULTO MAYOR: DIAGNÓSTICO
                    // ==================================

                    authState.userRole == UserRole.ADULT -> {

                        SensorDiagnosticsScreen(

                            uiState = diagnosticsState,

                            onToggleMonitoring = {
                                handleMonitoringButton()
                            },

                            onLogout = {
                                authViewModel.logout()
                            },

                            onOpenCaregiverLink = {
                                caregiverLinkViewModel
                                    .clearMessages()

                                showingCaregiverLink = true
                            }
                        )
                    }


                    // ESTADO NO RECONOCIDO

                    else -> {

                        AuthLoadingScreen()
                    }
                }
            }
        }
    }


    // ==========================================
    // CONTROL DEL MONITOREO
    // ==========================================

    private fun handleMonitoringButton() {

        if (diagnosticsViewModel.uiState.value.isMonitoring) {

            diagnosticsViewModel.stopMonitoring()

            return
        }

        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.TIRAMISU &&

            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            notificationPermissionLauncher.launch(
                Manifest.permission.POST_NOTIFICATIONS
            )

        } else {

            diagnosticsViewModel.startMonitoring()
        }
    }
}


// ==========================================
// PANTALLA DE CARGA
// ==========================================

@Composable
private fun AuthLoadingScreen() {

    Box(
        modifier = Modifier.fillMaxSize(),

        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            CircularProgressIndicator()

            Text(
                text = "Comprobando sesión...",
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

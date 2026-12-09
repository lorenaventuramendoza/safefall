package com.example.safefall.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.safefall.presentation.viewmodels.SensorDiagnosticsUiState

private val Background = Color(0xFFC4CFD9)
private val CardBackground = Color(0xFFD1DAE2)
private val PrimaryText = Color(0xFF263B50)
private val SecondaryText = Color(0xFF405466)
private val ActionBlue = Color(0xFF416B91)
private val ActiveBackground = Color(0xFFC4D8C9)
private val ActiveText = Color(0xFF264C38)
private val WarningBackground = Color(0xFFE3D3AE)
private val WarningText = Color(0xFF59451F)
private val ErrorBackground = Color(0xFFE7C7C7)
private val ErrorText = Color(0xFF702D2D)
private val DisabledButton = Color(0xFFAAB8C5)

@Composable
fun SensorDiagnosticsScreen(
    uiState: SensorDiagnosticsUiState,
    onToggleMonitoring: () -> Unit,
    onLogout: () -> Unit,
    onOpenCaregiverLink: () -> Unit
) {
    val sensorUnavailable = !uiState.isSensorAvailable
    val monitoringActive = uiState.isMonitoring
    val fallPending = uiState.isFallPending

    val statusTitle = when {
        sensorUnavailable -> "Sensor no disponible"
        monitoringActive -> "Monitoreo activo"
        else -> "Monitoreo detenido"
    }

    val statusDescription = when {
        sensorUnavailable ->
            "No se puede acceder al sensor de movimiento. Revisa tu dispositivo."
        monitoringActive ->
            "SafeFall está supervisando tus movimientos. Puedes continuar con tus actividades."
        else ->
            "El monitoreo está pausado. Inícialo para que SafeFall pueda supervisar tus movimientos."
    }

    val statusBackground = when {
        sensorUnavailable -> ErrorBackground
        monitoringActive -> ActiveBackground
        else -> WarningBackground
    }

    val statusForeground = when {
        sensorUnavailable -> ErrorText
        monitoringActive -> ActiveText
        else -> WarningText
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Encabezado
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "SAFEFALL",
                    color = PrimaryText,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp
                )
                Text(
                    text = "SEGURIDAD PERSONAL",
                    color = SecondaryText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.8.sp
                )
            }

            Card(
                shape = CircleShape,
                colors = CardDefaults.cardColors(containerColor = CardBackground)
            ) {
                Text(
                    text = "SF",
                    modifier = Modifier.padding(horizontal = 15.dp, vertical = 12.dp),
                    color = PrimaryText,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Saludo
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "¡Hola!",
                color = PrimaryText,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Tu seguridad es importante.",
                color = SecondaryText,
                fontSize = 18.sp
            )
        }

        // Estado general del monitoreo
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = statusBackground)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Indicador visual de estado; el icono de acción va en el botón.
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(statusForeground, CircleShape)
                    )
                    Text(
                        text = statusTitle,
                        color = statusForeground,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = statusDescription,
                    color = statusForeground,
                    fontSize = 17.sp,
                    lineHeight = 24.sp
                )
            }
        }

        // Alerta pendiente: el flujo normal de alerta se presenta desde MainActivity.
        if (fallPending) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = WarningBackground)
            ) {
                Text(
                    text = "Hay una alerta pendiente. Atiéndela antes de modificar el monitoreo.",
                    modifier = Modifier.padding(18.dp),
                    color = WarningText,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 24.sp
                )
            }
        }

        // Acción principal
        Button(
            onClick = onToggleMonitoring,
            enabled = uiState.isSensorAvailable && !fallPending,
            modifier = Modifier
                .fillMaxWidth()
                .height(76.dp),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ActionBlue,
                contentColor = Color.White,
                disabledContainerColor = DisabledButton,
                disabledContentColor = SecondaryText
            )
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // El icono representa la acción que realizará el botón.
                Text(
                    text = if (monitoringActive) "■" else "▶",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (monitoringActive)
                        "Detener monitoreo"
                    else
                        "Iniciar monitoreo",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Acceso a la vinculación del cuidador
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onOpenCaregiverLink),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Mi cuidador",
                    color = PrimaryText,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Consulta o administra la vinculación con la persona que está pendiente de ti.",
                    color = SecondaryText,
                    fontSize = 16.sp,
                    lineHeight = 23.sp
                )
                Text(
                    text = "Ver información de vinculación  →",
                    color = ActionBlue,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Mensaje de error del monitoreo, si existe
        uiState.errorMessage?.let { message ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = ErrorBackground)
            ) {
                Text(
                    text = message,
                    modifier = Modifier.padding(16.dp),
                    color = ErrorText,
                    fontSize = 16.sp,
                    lineHeight = 22.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        TextButton(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = !monitoringActive && !fallPending
        ) {
            Text(
                text = "Cerrar sesión",
                color = PrimaryText,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Text(
            text = "SafeFall · Tu seguridad nos importa",
            modifier = Modifier.fillMaxWidth(),
            color = SecondaryText,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
    }
}

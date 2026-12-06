package com.example.safefall.presentation.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.safefall.domain.detector.FallDetectionState
import com.example.safefall.presentation.viewmodels.SensorDiagnosticsUiState
import java.util.Locale

private val Background = Color(0xFF101827)
private val CardBackground = Color(0xFF1F2937)
private val Blue = Color(0xFF60A5FA)
private val Green = Color(0xFF34D399)
private val Red = Color(0xFFF87171)
private val SecondaryText = Color(0xFFCBD5E1)

@Composable
fun SensorDiagnosticsScreen(
    uiState: SensorDiagnosticsUiState,
    onToggleMonitoring: () -> Unit,
    onAcknowledgeFall: () -> Unit
) {
    val reading = uiState.currentReading

    val statusColor = when {
        !uiState.isSensorAvailable -> Red
        uiState.isMonitoring -> Green
        else -> SecondaryText
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "SAFEFALL · DEBUG MODE",
            color = SecondaryText,
            fontSize = 12.sp,
            letterSpacing = 1.sp
        )

        Text(
            text = "Sensor Diagnostics",
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .background(statusColor, CircleShape)
            )

            Text(
                text = when {
                    !uiState.isSensorAvailable -> "Sensor no disponible"
                    uiState.isMonitoring -> "Sensor activo"
                    else -> "Sensor inactivo"
                },
                color = statusColor,
                fontSize = 14.sp
            )
        }

        DiagnosticCard {
            Text(
                text = "Acelerómetro",
                color = SecondaryText,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                AxisValue("X", reading?.x)
                AxisValue("Y", reading?.y)
                AxisValue("Z", reading?.z)
            }
        }

        DiagnosticCard {
            Text(
                text = "Magnitud de aceleración",
                color = SecondaryText,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${formatValue(reading?.magnitude)} m/s²",
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            AccelerationChart(
                values = uiState.magnitudeHistory
            )
        }

        DiagnosticCard {
            Text(
                text = "Estado del detector",
                color = SecondaryText,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            val detectorColor = when (uiState.fallDetectionState) {
                FallDetectionState.NORMAL -> Green
                FallDetectionState.FREE_FALL -> Color(0xFFFBBF24)
                FallDetectionState.IMPACT -> Color(0xFFFB923C)
                FallDetectionState.CHECKING_INACTIVITY -> Blue
                FallDetectionState.FALL_DETECTED -> Red
                FallDetectionState.COOLDOWN -> Color(0xFFA78BFA)
            }

            val detectorText = when {
                uiState.isFallPending -> "Posible caída detectada"
                !uiState.isMonitoring -> "Monitoreo inactivo"
                else -> when (uiState.fallDetectionState) {
                    FallDetectionState.NORMAL -> "Normal"
                    FallDetectionState.FREE_FALL -> "Posible caída libre"
                    FallDetectionState.IMPACT -> "Impacto detectado"
                    FallDetectionState.CHECKING_INACTIVITY -> "Evaluando posible caída"
                    FallDetectionState.FALL_DETECTED -> "Posible caída detectada"
                    FallDetectionState.COOLDOWN -> "Periodo de recuperación"
                }
            }

            Text(
                text = detectorText,
                color = detectorColor,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Puntuación: ${uiState.detectionScore}",
                color = SecondaryText,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Impacto máximo: ${formatValue(uiState.peakMagnitude)} m/s²",
                color = SecondaryText,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Posibles caídas detectadas: ${uiState.detectedFalls}",
                color = SecondaryText,
                fontSize = 14.sp
            )

            if (uiState.isFallPending) {
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Incidente pendiente de atención",
                    color = Red,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        uiState.errorMessage?.let { message ->
            DiagnosticCard {
                Text(
                    text = message,
                    color = Red,
                    fontSize = 14.sp
                )
            }
        }

        if (uiState.isFallPending) {
            Button(
                onClick = onAcknowledgeFall,
                enabled = uiState.isMonitoring,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFDC2626),
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Liberar incidente (prueba)",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Button(
            onClick = onToggleMonitoring,
            enabled = uiState.isSensorAvailable && !uiState.isFallPending,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF2563EB),
                contentColor = Color.White
            )
        ) {
            Text(
                text = if (uiState.isMonitoring)
                    "Detener monitoreo"
                else
                    "Iniciar monitoreo",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun DiagnosticCard(
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardBackground
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            content = content
        )
    }
}

@Composable
private fun AxisValue(
    axis: String,
    value: Float?
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = axis,
            color = SecondaryText,
            fontSize = 14.sp
        )

        Text(
            text = formatValue(value),
            color = Blue,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "m/s²",
            color = SecondaryText,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun AccelerationChart(
    values: List<Float>
) {
    if (values.size < 2) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Esperando lecturas...",
                color = SecondaryText,
                fontSize = 13.sp
            )
        }
        return
    }

    val maxValue = maxOf(
        20f,
        values.maxOrNull() ?: 20f
    )

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
    ) {
        for (i in 0..4) {
            val y = size.height * i / 4
            drawLine(
                color = Color(0xFF374151),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        val gravityY = size.height * (1f - 9.81f / maxValue)

        drawLine(
            color = Green.copy(alpha = 0.5f),
            start = Offset(0f, gravityY),
            end = Offset(size.width, gravityY),
            strokeWidth = 1.dp.toPx()
        )

        val path = Path()
        val step = size.width / (values.size - 1)

        values.forEachIndexed { index, value ->
            val x = index * step
            val normalizedValue = (value / maxValue).coerceIn(0f, 1f)
            val y = size.height * (1f - normalizedValue)

            if (index == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
        }

        drawPath(
            path = path,
            color = Blue,
            style = Stroke(width = 2.dp.toPx())
        )
    }

    Spacer(modifier = Modifier.height(8.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "${values.size} muestras",
            color = SecondaryText,
            fontSize = 11.sp
        )

        Text(
            text = "Referencia: 9.81 m/s²",
            color = Green,
            fontSize = 11.sp
        )
    }
}

private fun formatValue(value: Float?): String {
    return value?.let {
        String.format(Locale.US, "%.2f", it)
    } ?: "--"
}
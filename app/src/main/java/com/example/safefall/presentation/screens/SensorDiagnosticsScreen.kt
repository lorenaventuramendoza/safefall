package com.example.safefall.presentation.screens


import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF101827)
private val CardBackground = Color(0xFF1F2937)
private val Blue = Color(0xFF60A5FA)
private val Green = Color(0xFF34D399)
private val SecondaryText = Color(0xFFCBD5E1)

@Composable
fun SensorDiagnosticsScreen() {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .safeDrawingPadding()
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

        // Estado del sensor
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .background(Green, CircleShape)
            )

            Text(
                text = "Sensor activo",
                color = Green,
                fontSize = 14.sp
            )
        }

        // Lecturas del acelerómetro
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
                AxisValue("X", "0.24")
                AxisValue("Y", "0.16")
                AxisValue("Z", "9.78")
            }
        }

        // Magnitud de aceleración
        DiagnosticCard {

            Text(
                text = "Magnitud de aceleración",
                color = SecondaryText,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "9.78 m/s²",
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(20.dp))

            AccelerationChart()
        }

        // Estado del detector
        DiagnosticCard {

            Text(
                text = "Estado del detector",
                color = SecondaryText,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Normal",
                color = Green,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Posibles caídas detectadas: 0",
                color = SecondaryText,
                fontSize = 14.sp
            )
        }

        // Botón de monitoreo
        Button(
            onClick = {},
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
                text = "Detener monitoreo",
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
    value: String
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
            text = value,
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
private fun AccelerationChart() {

    // Datos ilustrativos para la interfaz
    val values = listOf(
        0.40f, 0.42f, 0.38f, 0.45f,
        0.40f, 0.43f, 0.39f, 0.41f,
        0.56f, 0.38f, 0.45f, 0.41f,
        0.46f, 0.85f, 0.15f, 0.62f,
        0.44f, 0.40f, 0.38f, 0.45f,
        0.42f, 0.39f, 0.43f, 0.38f,
        0.41f, 0.42f
    )

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
    ) {

        // Líneas horizontales de referencia
        for (i in 0..4) {

            val y = size.height * i / 4

            drawLine(
                color = Color(0xFF374151),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        // Línea de la gráfica
        val path = Path()
        val step = size.width / (values.size - 1)

        values.forEachIndexed { index, value ->

            val x = index * step
            val y = size.height * (1f - value)

            if (index == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
        }

        drawPath(
            path = path,
            color = Blue,
            style = Stroke(
                width = 2.dp.toPx()
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SensorDiagnosticsPreview() {
    SensorDiagnosticsScreen()
}
package com.example.safefall.presentation.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.safefall.domain.models.FallIncident
import com.example.safefall.domain.models.UserProfile
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Paleta SafeFall: gris azulado, azul pizarra y acento azul petróleo.
private val ScreenBackground = Color(0xFFC4CFD9)
private val CardBackground = Color(0xFFD1DAE2)
private val PrimaryText = Color(0xFF263B50)
private val SecondaryText = Color(0xFF405466)
private val Accent = Color(0xFF416B91)
private val Teal = Color(0xFF247B91)
private val Success = Color(0xFF35664A)
private val SuccessBackground = Color(0xFFC4D8C9)
private val Warning = Color(0xFF795719)
private val WarningBackground = Color(0xFFE3D3AE)
private val Danger = Color(0xFF9E4141)
private val DangerBackground = Color(0xFFE5C9C9)

@Composable
fun CaregiverHomeScreen(
    caregiverName: String?,
    caregiverUid: String,
    linkedAdults: List<UserProfile>,
    isLoading: Boolean,
    errorMessage: String?,
    linkedIncidents: List<FallIncident>,
    isLoadingIncidents: Boolean,
    incidentsErrorMessage: String?,
    onRefresh: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBackground)
            .navigationBarsPadding()
            .padding(horizontal = 22.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Encabezado inspirado en la referencia.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(88.dp)
        ) {
            PeopleHeaderIcon(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 4.dp)
            )

            Column(
                modifier = Modifier.align(Alignment.BottomCenter),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Contactos",
                    color = PrimaryText,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Hola, ${caregiverName?.takeIf { it.isNotBlank() } ?: "cuidador"}",
                    color = SecondaryText,
                    fontSize = 15.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Contenido desplazable; el botón de actualización permanece al final.
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Personas vinculadas",
                color = PrimaryText,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold
            )

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Accent)
                }
            }

            errorMessage?.let { message ->
                InfoCard(
                    text = message,
                    textColor = Danger
                )
            }

            if (!isLoading && linkedAdults.isEmpty()) {
                InfoCard(
                    text = "Todavía no tienes adultos mayores vinculados. Comparte tu código de cuidador para que puedan agregarte.",
                    textColor = SecondaryText
                )
            }

            linkedAdults.forEach { adult ->
                ContactCard(
                    name = adult.name.ifBlank { "Adulto mayor" },
                    subtitle = "Adulto mayor vinculado",
                    detail = adult.email
                )
            }

            // Se conserva el código que el adulto necesita para vincular al cuidador.
            Text(
                text = "Mi código de cuidador",
                color = PrimaryText,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Text(
                        text = caregiverUid,
                        color = PrimaryText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    TextButton(
                        onClick = {
                            val clipboard = context.getSystemService(
                                Context.CLIPBOARD_SERVICE
                            ) as ClipboardManager
                            clipboard.setPrimaryClip(
                                ClipData.newPlainText("UID del cuidador", caregiverUid)
                            )
                            Toast.makeText(
                                context,
                                "Código copiado correctamente",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        enabled = caregiverUid.isNotBlank()
                    ) {
                        Text(
                            text = "Copiar código",
                            color = Accent,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // El historial se conserva, pero con tarjetas menos técnicas y más legibles.
            Text(
                text = "Historial de incidentes",
                color = PrimaryText,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold
            )

            if (isLoadingIncidents) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Accent)
                }
            }

            incidentsErrorMessage?.let { message ->
                InfoCard(
                    text = message,
                    textColor = Danger
                )
            }

            if (!isLoadingIncidents && linkedIncidents.isEmpty() && incidentsErrorMessage == null) {
                InfoCard(
                    text = "Todavía no hay incidentes registrados.",
                    textColor = SecondaryText
                )
            }

            linkedIncidents.forEach { incident ->
                IncidentCard(incident = incident)
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onRefresh,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
            enabled = !isLoading && !isLoadingIncidents,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Teal,
                contentColor = Color.White,
                disabledContainerColor = Teal.copy(alpha = 0.55f),
                disabledContentColor = Color.White.copy(alpha = 0.8f)
            )
        ) {
            Text(
                text = if (isLoading || isLoadingIncidents) "Actualizando..." else "Actualizar contactos",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        TextButton(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Cerrar sesión",
                color = PrimaryText,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun PeopleHeaderIcon(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier.size(width = 38.dp, height = 34.dp)
    ) {
        val strokeWidth = 2.dp.toPx()
        val iconColor = Teal

        // Cabeza izquierda.
        drawCircle(
            color = iconColor,
            radius = 4.dp.toPx(),
            center = Offset(12.dp.toPx(), 9.dp.toPx()),
            style = Stroke(width = strokeWidth)
        )
        // Cabeza derecha.
        drawCircle(
            color = iconColor,
            radius = 4.dp.toPx(),
            center = Offset(26.dp.toPx(), 9.dp.toPx()),
            style = Stroke(width = strokeWidth)
        )
        // Hombros de ambas personas.
        drawArc(
            color = iconColor,
            startAngle = 195f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(3.dp.toPx(), 14.dp.toPx()),
            size = Size(18.dp.toPx(), 16.dp.toPx()),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
        drawArc(
            color = iconColor,
            startAngle = 195f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(17.dp.toPx(), 14.dp.toPx()),
            size = Size(18.dp.toPx(), 16.dp.toPx()),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun ContactCard(
    name: String,
    subtitle: String,
    detail: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 17.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = name,
                color = PrimaryText,
                fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                color = SecondaryText,
                fontSize = 16.sp
            )
            if (detail.isNotBlank()) {
                Text(
                    text = detail,
                    color = SecondaryText,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun IncidentCard(incident: FallIncident) {
    val normalizedStatus = incident.status.uppercase(Locale.ROOT)
    val statusLabel = when (normalizedStatus) {
        "CONFIRMED" -> "Caída confirmada"
        "UNRESPONSIVE" -> "Sin respuesta"
        else -> "Estado no identificado"
    }
    val statusTextColor = when (normalizedStatus) {
        "CONFIRMED" -> Danger
        "UNRESPONSIVE" -> Warning
        else -> SecondaryText
    }
    val statusBackground = when (normalizedStatus) {
        "CONFIRMED" -> DangerBackground
        "UNRESPONSIVE" -> WarningBackground
        else -> CardBackground
    }
    val dateLabel = SimpleDateFormat(
        "dd/MM/yyyy · HH:mm",
        Locale.getDefault()
    ).format(Date(incident.detectedAt))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text(
                text = incident.adultName.ifBlank { "Adulto mayor" },
                color = PrimaryText,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = statusLabel,
                color = statusTextColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .background(statusBackground, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
            Text(
                text = dateLabel,
                color = SecondaryText,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun InfoCard(
    text: String,
    textColor: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(17.dp),
            color = textColor,
            fontSize = 15.sp
        )
    }
}

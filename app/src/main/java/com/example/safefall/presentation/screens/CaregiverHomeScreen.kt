package com.example.safefall.presentation.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.safefall.domain.models.UserProfile
import com.example.safefall.domain.models.FallIncident
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
            .background(Color(0xFF101827))
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),

        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // ENCABEZADO

        Text(
            text = "SAFEFALL",
            color = Color(0xFF60A5FA),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Panel del cuidador",
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Bienvenido, ${caregiverName ?: "Cuidador"}",
            color = Color(0xFFCBD5E1),
            fontSize = 15.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        // UID DEL CUIDADOR

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF1F2937)
            )
        ) {

            Column(
                modifier = Modifier.padding(18.dp)
            ) {

                Text(
                    text = "Tu identificador de cuidador",
                    color = Color(0xFFCBD5E1),
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = caregiverUid,
                    color = Color(0xFF60A5FA),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {

                        val clipboard =
                            context.getSystemService(
                                Context.CLIPBOARD_SERVICE
                            ) as ClipboardManager

                        val clip = ClipData.newPlainText(
                            "UID del cuidador",
                            caregiverUid
                        )

                        clipboard.setPrimaryClip(clip)

                        Toast.makeText(
                            context,
                            "UID copiado correctamente",
                            Toast.LENGTH_SHORT
                        ).show()
                    },

                    modifier = Modifier.fillMaxWidth(),

                    enabled = caregiverUid.isNotBlank()
                ) {

                    Text(
                        text = "Copiar identificador"
                    )
                }
            }
        }

        // ADULTOS VINCULADOS

        Text(
            text = "Adultos mayores vinculados",
            color = Color.White,
            fontSize = 19.sp,
            fontWeight = FontWeight.SemiBold
        )

        if (isLoading) {

            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                color = Color(0xFF60A5FA)
            )
        }

        errorMessage?.let { message ->

            Text(
                text = message,
                color = Color(0xFFF87171),
                fontSize = 14.sp
            )
        }

        if (!isLoading && linkedAdults.isEmpty()) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF1F2937)
                )
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Text(
                        text = "Todavía no tienes adultos vinculados.",
                        color = Color.White,
                        fontSize = 16.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Comparte tu UID con el adulto mayor " +
                                "para que pueda vincularte.",
                        color = Color(0xFFCBD5E1),
                        fontSize = 14.sp
                    )
                }
            }
        }

        linkedAdults.forEach { adult ->

            Card(
                modifier = Modifier.fillMaxWidth(),

                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF1F2937)
                )
            ) {

                Column(
                    modifier = Modifier.padding(18.dp)
                ) {

                    Text(
                        text = adult.name,
                        color = Color.White,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = adult.email,
                        color = Color(0xFFCBD5E1),
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Vinculado a tu cuenta",
                        color = Color(0xFF34D399),
                        fontSize = 12.sp
                    )
                }
            }
        }


        // HISTORIAL DE INCIDENTES

        Text(
            text = "Historial de incidentes",
            color = Color.White,
            fontSize = 19.sp,
            fontWeight = FontWeight.SemiBold
        )

        if (isLoadingIncidents) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                color = Color(0xFF60A5FA)
            )
        }

        incidentsErrorMessage?.let { message ->
            Text(
                text = message,
                color = Color(0xFFF87171),
                fontSize = 14.sp
            )
        }

        if (!isLoadingIncidents && linkedIncidents.isEmpty() && incidentsErrorMessage == null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF1F2937)
                )
            ) {
                Text(
                    text = "Todavía no hay incidentes registrados.",
                    color = Color(0xFFCBD5E1),
                    fontSize = 14.sp,
                    modifier = Modifier.padding(18.dp)
                )
            }
        }

        linkedIncidents.forEach { incident ->

            val normalizedStatus = incident.status.uppercase(Locale.ROOT)

            val statusLabel = when (normalizedStatus) {
                "CONFIRMED" -> "Caída confirmada"
                "UNRESPONSIVE" -> "Sin respuesta"
                else -> "Estado desconocido"
            }

            val statusColor = when (normalizedStatus) {
                "CONFIRMED" -> Color(0xFFF87171)
                "UNRESPONSIVE" -> Color(0xFFFBBF24)
                else -> Color(0xFFCBD5E1)
            }

            val dateLabel = SimpleDateFormat(
                "dd/MM/yyyy HH:mm",
                Locale.getDefault()
            ).format(Date(incident.detectedAt))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF1F2937)
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = incident.adultName.ifBlank { "Adulto mayor" },
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = statusLabel,
                        color = statusColor,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Fecha: $dateLabel",
                        color = Color(0xFFCBD5E1),
                        fontSize = 13.sp
                    )

                    Text(
                        text = "Puntuación de detección: ${incident.detectionScore}",
                        color = Color(0xFFCBD5E1),
                        fontSize = 13.sp
                    )

                    Text(
                        text = "Impacto máximo: ${String.format(Locale.getDefault(), "%.2f", incident.peakMagnitude)} m/s²",
                        color = Color(0xFFCBD5E1),
                        fontSize = 13.sp
                    )
                }
            }
        }

        // ACTUALIZAR LISTA

        Button(
            onClick = onRefresh,
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) {

            Text("Actualizar lista")
        }

        // CERRAR SESIÓN

        TextButton(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth()
        ) {

            Text(
                text = "Cerrar sesión",
                color = Color.White
            )
        }
    }
}

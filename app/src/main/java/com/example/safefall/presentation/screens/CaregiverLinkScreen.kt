package com.example.safefall.presentation.screens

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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CaregiverLinkScreen(
    caregiverUid: String,
    isLoading: Boolean,
    errorMessage: String?,
    successMessage: String?,
    onCaregiverUidChange: (String) -> Unit,
    onLinkCaregiver: () -> Unit,
    onBack: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),

        verticalArrangement = Arrangement.Center
    ) {

        // ==========================================
        // ENCABEZADO
        // ==========================================

        Text(
            text = "SAFEFALL",
            color = MaterialTheme.colorScheme.primary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Vincular cuidador",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Introduce el identificador de Firebase " +
                    "del cuidador que deseas vincular a tu cuenta.",
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(28.dp))


        // ==========================================
        // UID DEL CUIDADOR
        // ==========================================

        OutlinedTextField(
            value = caregiverUid,

            onValueChange = onCaregiverUidChange,

            modifier = Modifier.fillMaxWidth(),

            label = {
                Text("UID del cuidador")
            },

            placeholder = {
                Text("Introduce el identificador")
            },

            singleLine = true,

            enabled = !isLoading
        )

        Spacer(modifier = Modifier.height(20.dp))


        // ==========================================
        // MENSAJE DE ERROR
        // ==========================================

        errorMessage?.let { message ->

            Text(
                text = message,
                color = MaterialTheme.colorScheme.error,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(12.dp))
        }


        // ==========================================
        // MENSAJE DE ÉXITO
        // ==========================================

        successMessage?.let { message ->

            Text(
                text = message,
                color = MaterialTheme.colorScheme.primary,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(12.dp))
        }


        // ==========================================
        // BOTÓN VINCULAR
        // ==========================================

        Button(
            onClick = onLinkCaregiver,

            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),

            enabled = caregiverUid.isNotBlank() && !isLoading
        ) {

            if (isLoading) {

                CircularProgressIndicator(
                    modifier = Modifier.height(22.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )

            } else {

                Text(
                    text = "Vincular cuidador",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }


        // ==========================================
        // REGRESAR
        // ==========================================

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) {

            Text("Volver")
        }
    }
}
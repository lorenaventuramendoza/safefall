package com.example.safefall.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.safefall.domain.alerts.FallAlertState
import java.util.Locale

@Composable
fun FallAlertScreen(
    alertState: FallAlertState,
    onCancelAlert: () -> Unit,
    onConfirmFall: () -> Unit
) {

    val remaining = alertState.remainingSeconds

    val countdown = String.format(
        Locale.US,
        "%02d:%02d",
        remaining / 60,
        remaining % 60
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .safeDrawingPadding()
            .padding(24.dp),

        horizontalAlignment = Alignment.CenterHorizontally,

        verticalArrangement = Arrangement.Center
    ) {

        Box(
            modifier = Modifier
                .size(90.dp)
                .background(
                    Color(0xFFFEE2E2),
                    CircleShape
                ),

            contentAlignment = Alignment.Center
        ) {

            Text(
                text = "!",
                color = Color(0xFFDC2626),
                fontSize = 58.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "¿Has sufrido una caída?",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = Color(0xFF0F172A)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Detectamos un movimiento compatible con una caída.",
            fontSize = 18.sp,
            color = Color(0xFF475569),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        Box(
            modifier = Modifier.size(170.dp),

            contentAlignment = Alignment.Center
        ) {

            CircularProgressIndicator(
                progress = {
                    (remaining / 30f).coerceIn(0f, 1f)
                },
                modifier = Modifier.fillMaxSize(),
                color = Color(0xFFDC2626),
                trackColor = Color(0xFFFECACA),
                strokeWidth = 10.dp
            )

            Text(
                text = countdown,
                fontSize = 38.sp,
                color = Color(0xFFDC2626),
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Responde antes de que termine el tiempo.",
            fontSize = 17.sp,
            color = Color(0xFF475569),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onCancelAlert,

            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp),

            shape = RoundedCornerShape(16.dp),

            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF15803D)
            )
        ) {

            Text(
                text = "No me caí",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onConfirmFall,

            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp),

            shape = RoundedCornerShape(16.dp),

            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFDC2626)
            )
        ) {

            Text(
                text = "Sí, sufrí una caída",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}
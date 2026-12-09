package com.example.safefall.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.safefall.domain.models.UserRole
import com.example.safefall.presentation.viewmodels.AuthUiState

@Composable
fun AuthScreen(
    uiState: AuthUiState,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onRoleChange: (UserRole) -> Unit,
    onSubmit: () -> Unit,
    onToggleAuthMode: () -> Unit
) {

    val isProfileCompletion = uiState.requiresProfileCompletion

    val showProfileFields =
        uiState.isRegistering || isProfileCompletion

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),

        horizontalAlignment = Alignment.CenterHorizontally,

        verticalArrangement = Arrangement.Center
    ) {

        // ==========================================
        // ENCABEZADO
        // ==========================================

        Text(
            text = "SAFEFALL",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            letterSpacing = 3.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = when {
                isProfileCompletion -> "Completa tu perfil"
                uiState.isRegistering -> "Crear cuenta"
                else -> "Bienvenido"
            },
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = when {
                isProfileCompletion ->
                    "Necesitamos algunos datos para configurar tu cuenta."

                uiState.isRegistering ->
                    "Regístrate para comenzar a utilizar SafeFall."

                else ->
                    "Inicia sesión para continuar."
            },
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(32.dp))


        // ==========================================
        // NOMBRE
        // ==========================================

        if (showProfileFields) {

            OutlinedTextField(
                value = uiState.name,
                onValueChange = onNameChange,
                modifier = Modifier.fillMaxWidth(),
                label = {
                    Text("Nombre completo")
                },
                singleLine = true,
                enabled = !uiState.isLoading
            )

            Spacer(modifier = Modifier.height(16.dp))
        }


        // ==========================================
        // CORREO ELECTRÓNICO
        // ==========================================

        if (!isProfileCompletion) {

            OutlinedTextField(
                value = uiState.email,
                onValueChange = onEmailChange,
                modifier = Modifier.fillMaxWidth(),
                label = {
                    Text("Correo electrónico")
                },
                placeholder = {
                    Text("ejemplo@correo.com")
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email
                ),
                singleLine = true,
                enabled = !uiState.isLoading
            )

            Spacer(modifier = Modifier.height(16.dp))
        }


        // ==========================================
        // CONTRASEÑA
        // ==========================================

        if (!isProfileCompletion) {

            OutlinedTextField(
                value = uiState.password,
                onValueChange = onPasswordChange,
                modifier = Modifier.fillMaxWidth(),
                label = {
                    Text("Contraseña")
                },
                visualTransformation =
                    PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                ),
                singleLine = true,
                enabled = !uiState.isLoading
            )
        }


        // ==========================================
        // CONFIRMAR CONTRASEÑA
        // ==========================================

        if (uiState.isRegistering) {

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = uiState.confirmPassword,
                onValueChange = onConfirmPasswordChange,
                modifier = Modifier.fillMaxWidth(),
                label = {
                    Text("Confirmar contraseña")
                },
                visualTransformation =
                    PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                ),
                singleLine = true,
                enabled = !uiState.isLoading
            )
        }


        // ==========================================
        // SELECCIÓN DE ROL
        // ==========================================

        if (showProfileFields) {

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Tipo de cuenta",
                modifier = Modifier.fillMaxWidth(),
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier.fillMaxWidth()
            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    RadioButton(
                        selected =
                            uiState.selectedRole == UserRole.ADULT,
                        onClick = {
                            onRoleChange(UserRole.ADULT)
                        },
                        enabled = !uiState.isLoading
                    )

                    Text(
                        text = "Adulto mayor",
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    RadioButton(
                        selected =
                            uiState.selectedRole == UserRole.CAREGIVER,
                        onClick = {
                            onRoleChange(UserRole.CAREGIVER)
                        },
                        enabled = !uiState.isLoading
                    )

                    Text(
                        text = "Cuidador",
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }


        // ==========================================
        // MENSAJES
        // ==========================================

        uiState.errorMessage?.let { message ->

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = message,
                color = MaterialTheme.colorScheme.error,
                fontSize = 14.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }

        uiState.successMessage?.let { message ->

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = message,
                color = MaterialTheme.colorScheme.primary,
                fontSize = 14.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }


        // ==========================================
        // BOTÓN PRINCIPAL
        // ==========================================

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = onSubmit,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            enabled = !uiState.isLoading
        ) {

            if (uiState.isLoading) {

                CircularProgressIndicator(
                    modifier = Modifier.height(22.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )

            } else {

                Text(
                    text = when {
                        isProfileCompletion -> "Guardar perfil"
                        uiState.isRegistering -> "Crear cuenta"
                        else -> "Iniciar sesión"
                    },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }


        // ==========================================
        // CAMBIAR MODO
        // ==========================================

        if (!isProfileCompletion) {

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(
                onClick = onToggleAuthMode,
                enabled = !uiState.isLoading
            ) {

                Text(
                    text = if (uiState.isRegistering)
                        "¿Ya tienes cuenta? Inicia sesión"
                    else
                        "¿No tienes cuenta? Regístrate"
                )
            }
        }
    }
}
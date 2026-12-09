package com.example.safefall.presentation.viewmodels

import com.example.safefall.domain.models.UserRole

data class AuthUiState(

    // Datos del formulario
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",

    // Rol seleccionado durante el registro
    val selectedRole: UserRole = UserRole.ADULT,

    // Estado de autenticación
    val isLoading: Boolean = false,
    val isRegistering: Boolean = false,
    val isAuthenticated: Boolean = false,
    val isCheckingAuth: Boolean = true,
    val isProfileReady: Boolean = false,

    // Completar perfil de una cuenta existente
    val requiresProfileCompletion: Boolean = false,

    // Información del usuario
    val userId: String? = null,
    val displayName: String? = null,
    val userRole: UserRole? = null,

    // Mensajes
    val errorMessage: String? = null,
    val successMessage: String? = null
)
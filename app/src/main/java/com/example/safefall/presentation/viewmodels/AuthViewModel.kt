package com.example.safefall.presentation.viewmodels

import android.util.Patterns
import androidx.lifecycle.ViewModel
import com.example.safefall.data.repositories.AuthRepository
import com.example.safefall.data.repositories.UserRepository
import com.example.safefall.domain.models.UserProfile
import com.example.safefall.domain.models.UserRole
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class AuthViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val userRepository: UserRepository = UserRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())

    val uiState = _uiState.asStateFlow()

    private val authStateListener =
        authRepository.observeAuthState { user ->

            if (user == null) {

                _uiState.update { state ->

                    state.copy(
                        isCheckingAuth = false,
                        isLoading = false,
                        isAuthenticated = false,
                        isProfileReady = false,
                        requiresProfileCompletion = false,
                        userId = null,
                        displayName = null,
                        userRole = null
                    )
                }

            } else if (!_uiState.value.isLoading) {

                loadUserProfile(user)
            }
        }


    // ==========================================
    // ACTUALIZAR CAMPOS
    // ==========================================

    fun onNameChange(name: String) {

        _uiState.update {

            it.copy(
                name = name,
                errorMessage = null,
                successMessage = null
            )
        }
    }

    fun onEmailChange(email: String) {

        _uiState.update {

            it.copy(
                email = email,
                errorMessage = null,
                successMessage = null
            )
        }
    }

    fun onPasswordChange(password: String) {

        _uiState.update {

            it.copy(
                password = password,
                errorMessage = null,
                successMessage = null
            )
        }
    }

    fun onConfirmPasswordChange(password: String) {

        _uiState.update {

            it.copy(
                confirmPassword = password,
                errorMessage = null,
                successMessage = null
            )
        }
    }

    fun onRoleChange(role: UserRole) {

        _uiState.update {

            it.copy(
                selectedRole = role,
                errorMessage = null
            )
        }
    }


    // ==========================================
    // CAMBIAR MODO DE AUTENTICACIÓN
    // ==========================================

    fun toggleAuthMode() {

        if (_uiState.value.isLoading) return

        if (_uiState.value.requiresProfileCompletion) return

        _uiState.update { state ->

            state.copy(
                isRegistering = !state.isRegistering,
                name = "",
                password = "",
                confirmPassword = "",
                selectedRole = UserRole.ADULT,
                errorMessage = null,
                successMessage = null
            )
        }
    }


    // ==========================================
    // VALIDACIONES
    // ==========================================

    private fun validateForm(): Boolean {

        val state = _uiState.value

        if (state.name.isBlank() &&
            (state.isRegistering || state.requiresProfileCompletion)
        ) {

            setError("Introduce tu nombre completo.")

            return false
        }

        if (!state.requiresProfileCompletion) {

            val email = state.email.trim()

            if (email.isBlank()) {

                setError("Introduce tu correo electrónico.")

                return false
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {

                setError("Introduce un correo electrónico válido.")

                return false
            }

            if (state.password.isBlank()) {

                setError("Introduce tu contraseña.")

                return false
            }

            if (state.password.length < 6) {

                setError("La contraseña debe tener al menos 6 caracteres.")

                return false
            }

            if (
                state.isRegistering &&
                state.password != state.confirmPassword
            ) {

                setError("Las contraseñas no coinciden.")

                return false
            }
        }

        return true
    }


    // ==========================================
    // ENVIAR FORMULARIO
    // ==========================================

    fun submit() {

        if (_uiState.value.isLoading) return

        if (!validateForm()) return

        val state = _uiState.value

        _uiState.update {

            it.copy(
                isLoading = true,
                errorMessage = null,
                successMessage = null
            )
        }

        when {

            state.requiresProfileCompletion -> {
                completeExistingProfile()
            }

            state.isRegistering -> {
                register()
            }

            else -> {
                login()
            }
        }
    }


    // ==========================================
    // REGISTRO
    // ==========================================

    private fun register() {

        val state = _uiState.value

        authRepository.register(
            state.email.trim(),
            state.password
        ) { result ->

            result.fold(

                onSuccess = { user ->

                    createProfile(
                        user = user,
                        name = state.name,
                        role = state.selectedRole
                    )
                },

                onFailure = { exception ->

                    setError(
                        getFirebaseError(exception)
                    )
                }
            )
        }
    }


    // ==========================================
    // INICIO DE SESIÓN
    // ==========================================

    private fun login() {

        val state = _uiState.value

        authRepository.login(
            state.email.trim(),
            state.password
        ) { result ->

            result.fold(

                onSuccess = { user ->

                    loadUserProfile(user)
                },

                onFailure = { exception ->

                    setError(
                        getFirebaseError(exception)
                    )
                }
            )
        }
    }


    // ==========================================
    // CREAR PERFIL EN FIRESTORE
    // ==========================================

    private fun createProfile(
        user: FirebaseUser,
        name: String,
        role: UserRole
    ) {

        val profile = UserProfile(

            uid = user.uid,

            name = name.trim(),

            email = user.email ?: "",

            role = role,

            createdAt = System.currentTimeMillis()
        )

        userRepository.createUserProfile(profile) { result ->

            result.fold(

                onSuccess = {

                    _uiState.update { state ->

                        state.copy(
                            isLoading = false,
                            isCheckingAuth = false,
                            isAuthenticated = true,
                            isProfileReady = true,
                            requiresProfileCompletion = false,
                            userId = user.uid,
                            displayName = profile.name,
                            userRole = role,
                            name = profile.name,
                            password = "",
                            confirmPassword = "",
                            errorMessage = null,
                            successMessage = "Cuenta y perfil creados correctamente."
                        )
                    }
                },

                onFailure = { exception ->

                    _uiState.update { state ->

                        state.copy(
                            isLoading = false,
                            isCheckingAuth = false,
                            isAuthenticated = false,
                            isProfileReady = false,
                            requiresProfileCompletion = true,
                            userId = user.uid,
                            displayName = name,
                            name = name,
                            errorMessage =
                                "La cuenta se creó, pero no pudimos guardar tu perfil: " +
                                        (exception.message ?: "Error desconocido")
                        )
                    }
                }
            )
        }
    }


    // ==========================================
    // RECUPERAR PERFIL DE FIRESTORE
    // ==========================================

    private fun loadUserProfile(user: FirebaseUser) {

        _uiState.update {

            it.copy(
                isCheckingAuth = true,
                isLoading = true,
                userId = user.uid,
                errorMessage = null
            )
        }

        userRepository.getUserProfile(user.uid) { result ->

            result.fold(

                onSuccess = { profile ->

                    if (profile == null) {

                        // Cuenta antigua sin documento en Firestore
                        _uiState.update { state ->

                            state.copy(
                                isCheckingAuth = false,
                                isLoading = false,
                                isAuthenticated = false,
                                isProfileReady = false,
                                requiresProfileCompletion = true,
                                userId = user.uid,
                                email = user.email ?: "",
                                displayName = user.displayName
                                    ?: user.email,
                                errorMessage = null,
                                successMessage =
                                    "Completa tu perfil para continuar."
                            )
                        }

                    } else {

                        _uiState.update { state ->

                            state.copy(
                                isCheckingAuth = false,
                                isLoading = false,
                                isAuthenticated = true,
                                isProfileReady = true,
                                requiresProfileCompletion = false,
                                userId = profile.uid,
                                displayName = profile.name,
                                email = profile.email,
                                name = profile.name,
                                userRole = profile.role,
                                selectedRole = profile.role,
                                password = "",
                                confirmPassword = "",
                                errorMessage = null,
                                successMessage = null
                            )
                        }
                    }
                },

                onFailure = { exception ->

                    _uiState.update { state ->

                        state.copy(
                            isCheckingAuth = false,
                            isLoading = false,
                            isAuthenticated = false,
                            isProfileReady = false,
                            userId = user.uid,
                            errorMessage =
                                "No se pudo consultar tu perfil: " +
                                        (exception.message ?: "Error desconocido")
                        )
                    }
                }
            )
        }
    }


    // ==========================================
    // COMPLETAR PERFIL DE CUENTA EXISTENTE
    // ==========================================

    private fun completeExistingProfile() {

        val user = authRepository.getCurrentUser()

        if (user == null) {

            setError("Tu sesión expiró. Inicia sesión nuevamente.")

            return
        }

        createProfile(
            user = user,
            name = _uiState.value.name,
            role = _uiState.value.selectedRole
        )
    }


    // ==========================================
    // CERRAR SESIÓN
    // ==========================================

    fun logout() {

        authRepository.logout()

        _uiState.update {

            AuthUiState(
                isCheckingAuth = false,
                isAuthenticated = false,
                isProfileReady = false,
                successMessage = "Sesión cerrada correctamente."
            )
        }
    }


    // ==========================================
    // ERRORES
    // ==========================================

    private fun setError(message: String) {

        _uiState.update {

            it.copy(
                isLoading = false,
                isCheckingAuth = false,
                errorMessage = message,
                successMessage = null
            )
        }
    }

    private fun getFirebaseError(exception: Throwable): String {

        return when {
            exception.message?.contains(
                "email address is already in use",
                ignoreCase = true
            ) == true ->
                "Este correo ya está registrado."

            exception.message?.contains(
                "password is invalid",
                ignoreCase = true
            ) == true ->
                "La contraseña es incorrecta."

            exception.message?.contains(
                "no user record",
                ignoreCase = true
            ) == true ->
                "No existe una cuenta con ese correo."

            exception.message?.contains(
                "network",
                ignoreCase = true
            ) == true ->
                "Comprueba tu conexión a internet."

            else ->
                exception.message
                    ?: "Ocurrió un error durante la operación."
        }
    }


    // ==========================================
    // LIMPIAR MENSAJES
    // ==========================================

    fun clearMessages() {

        _uiState.update {

            it.copy(
                errorMessage = null,
                successMessage = null
            )
        }
    }


    // ==========================================
    // CICLO DE VIDA
    // ==========================================

    override fun onCleared() {

        authRepository.removeAuthStateListener(
            authStateListener
        )

        super.onCleared()
    }
}
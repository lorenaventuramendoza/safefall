package com.example.safefall.presentation.viewmodels

import androidx.lifecycle.ViewModel
import com.example.safefall.data.repositories.CaregiverRepository
import com.example.safefall.data.repositories.IncidentRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CaregiverLinkViewModel(
    private val caregiverRepository: CaregiverRepository =
        CaregiverRepository(),
    private val incidentRepository: IncidentRepository =
        IncidentRepository(
            FirebaseFirestore.getInstance(),
            FirebaseAuth.getInstance()
        )
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(CaregiverLinkUiState())

    val uiState = _uiState.asStateFlow()


    // ==========================================
    // ACTUALIZAR UID
    // ==========================================

    fun onCaregiverUidChange(uid: String) {

        _uiState.update {

            it.copy(
                caregiverUid = uid,
                errorMessage = null,
                successMessage = null,
                isLinked = false
            )
        }
    }


    // ==========================================
    // VINCULAR CUIDADOR
    // ==========================================

    fun linkCaregiver() {

        val state = _uiState.value

        if (state.isLoading || state.isLinked) return

        val caregiverUid = state.caregiverUid.trim()

        if (caregiverUid.isBlank()) {

            _uiState.update {

                it.copy(
                    errorMessage = "Introduce el UID del cuidador."
                )
            }

            return
        }

        _uiState.update {

            it.copy(
                isLoading = true,
                errorMessage = null,
                successMessage = null
            )
        }

        caregiverRepository.linkCaregiver(
            caregiverUid = caregiverUid
        ) { result ->

            result.fold(

                onSuccess = {

                    _uiState.update { currentState ->

                        currentState.copy(
                            isLoading = false,
                            isLinked = true,
                            errorMessage = null,
                            successMessage =
                                "Cuidador vinculado correctamente."
                        )
                    }
                },

                onFailure = { exception ->

                    _uiState.update { currentState ->

                        currentState.copy(
                            isLoading = false,
                            isLinked = false,
                            errorMessage =
                                exception.message
                                    ?: "No se pudo vincular el cuidador."
                        )
                    }
                }
            )
        }
    }


    // ==========================================
    // OBTENER ADULTOS VINCULADOS
    // ==========================================

    fun loadLinkedAdults() {

        if (_uiState.value.isLoadingAdults) return

        _uiState.update {

            it.copy(
                isLoadingAdults = true,
                errorMessage = null
            )
        }

        caregiverRepository.getLinkedAdults { result ->

            result.fold(

                onSuccess = { adults ->

                    _uiState.update {

                        it.copy(
                            isLoadingAdults = false,
                            linkedAdults = adults,
                            errorMessage = null
                        )
                    }
                },

                onFailure = { exception ->

                    _uiState.update {

                        it.copy(
                            isLoadingAdults = false,
                            errorMessage =
                                exception.message
                                    ?: "No se pudieron cargar los adultos vinculados."
                        )
                    }
                }
            )
        }
    }


    // ==========================================
    // OBTENER HISTORIAL DE INCIDENTES
    // ==========================================

    fun loadCaregiverIncidents() {

        if (_uiState.value.isLoadingIncidents) return

        _uiState.update {
            it.copy(
                isLoadingIncidents = true,
                incidentsErrorMessage = null
            )
        }

        incidentRepository.getCaregiverIncidents { result ->

            result.fold(
                onSuccess = { incidents ->
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoadingIncidents = false,
                            linkedIncidents = incidents,
                            incidentsErrorMessage = null
                        )
                    }
                },
                onFailure = { exception ->
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoadingIncidents = false,
                            incidentsErrorMessage = exception.message
                                ?: "No se pudo cargar el historial de incidentes."
                        )
                    }
                }
            )
        }
    }


    // ==========================================
    // CARGAR DATOS DEL PANEL DEL CUIDADOR
    // ==========================================

    fun loadCaregiverData() {
        loadLinkedAdults()
        loadCaregiverIncidents()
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
}

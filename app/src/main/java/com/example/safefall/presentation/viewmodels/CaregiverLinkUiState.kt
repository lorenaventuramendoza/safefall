
package com.example.safefall.presentation.viewmodels

import com.example.safefall.domain.models.UserProfile
import com.example.safefall.domain.models.FallIncident

data class CaregiverLinkUiState(
    val caregiverUid: String = "",
    val isLoading: Boolean = false,
    val isLinked: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,

    // Adultos vinculados
    val linkedAdults: List<UserProfile> = emptyList(),
    val isLoadingAdults: Boolean = false,

    // Historial de incidentes
    val linkedIncidents: List<FallIncident> = emptyList(),
    val isLoadingIncidents: Boolean = false,
    val incidentsErrorMessage: String? = null
)

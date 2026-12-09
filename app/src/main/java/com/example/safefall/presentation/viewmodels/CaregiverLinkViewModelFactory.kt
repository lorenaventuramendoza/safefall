package com.example.safefall.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.safefall.data.repositories.CaregiverRepository

class CaregiverLinkViewModelFactory(
    private val caregiverRepository: CaregiverRepository =
        CaregiverRepository()
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass == CaregiverLinkViewModel::class.java) {

            return CaregiverLinkViewModel(
                caregiverRepository
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}
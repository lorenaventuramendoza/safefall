package com.example.safefall.domain.models

enum class UserRole(val value: String) {

    ADULT("ADULT"),

    CAREGIVER("CAREGIVER");

    companion object {

        fun fromValue(value: String?): UserRole? {

            return entries.firstOrNull {
                it.value == value
            }
        }
    }
}
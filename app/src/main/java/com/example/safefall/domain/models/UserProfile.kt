package com.example.safefall.domain.models

data class UserProfile(

    val uid: String = "",

    val name: String = "",

    val email: String = "",

    val role: UserRole = UserRole.ADULT,

    val createdAt: Long = 0L
)
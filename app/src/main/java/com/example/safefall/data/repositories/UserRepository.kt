package com.example.safefall.data.repositories

import com.example.safefall.domain.models.UserProfile
import com.example.safefall.domain.models.UserRole
import com.google.firebase.firestore.FirebaseFirestore

class UserRepository(
    private val firestore: FirebaseFirestore =
        FirebaseFirestore.getInstance()
) {

    private val usersCollection =
        firestore.collection("users")


    // ==========================================
    // CREAR PERFIL
    // ==========================================

    fun createUserProfile(
        profile: UserProfile,
        onResult: (Result<Unit>) -> Unit
    ) {

        val userData = hashMapOf(
            "uid" to profile.uid,
            "name" to profile.name,
            "email" to profile.email,
            "role" to profile.role.value,
            "createdAt" to profile.createdAt
        )

        usersCollection
            .document(profile.uid)
            .set(userData)
            .addOnSuccessListener {

                onResult(Result.success(Unit))
            }
            .addOnFailureListener { exception ->

                onResult(Result.failure(exception))
            }
    }


    // ==========================================
    // OBTENER PERFIL
    // ==========================================

    fun getUserProfile(
        uid: String,
        onResult: (Result<UserProfile?>) -> Unit
    ) {

        usersCollection
            .document(uid)
            .get()
            .addOnSuccessListener { document ->

                if (!document.exists()) {

                    onResult(Result.success(null))

                    return@addOnSuccessListener
                }

                val role = UserRole.fromValue(
                    document.getString("role")
                )

                if (role == null) {

                    onResult(
                        Result.failure(
                            Exception("El rol del usuario no es válido")
                        )
                    )

                    return@addOnSuccessListener
                }

                val profile = UserProfile(

                    uid = document.getString("uid") ?: uid,

                    name = document.getString("name") ?: "",

                    email = document.getString("email") ?: "",

                    role = role,

                    createdAt = document.getLong("createdAt") ?: 0L
                )

                onResult(Result.success(profile))
            }
            .addOnFailureListener { exception ->

                onResult(Result.failure(exception))
            }
    }


    // ==========================================
    // ACTUALIZAR NOMBRE
    // ==========================================

    fun updateUserName(
        uid: String,
        newName: String,
        onResult: (Result<Unit>) -> Unit
    ) {

        usersCollection
            .document(uid)
            .update("name", newName)
            .addOnSuccessListener {

                onResult(Result.success(Unit))
            }
            .addOnFailureListener { exception ->

                onResult(Result.failure(exception))
            }
    }
}
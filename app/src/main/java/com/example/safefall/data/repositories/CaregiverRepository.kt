package com.example.safefall.data.repositories

import com.example.safefall.domain.models.UserProfile
import com.example.safefall.domain.models.UserRole
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class CaregiverRepository(
    private val firestore: FirebaseFirestore =
        FirebaseFirestore.getInstance(),

    private val firebaseAuth: FirebaseAuth =
        FirebaseAuth.getInstance()
) {

    private val usersCollection =
        firestore.collection("users")


    // ==========================================
    // VINCULAR CUIDADOR
    // ==========================================

    fun linkCaregiver(
        caregiverUid: String,
        onResult: (Result<Unit>) -> Unit
    ) {

        val adultUid = firebaseAuth.currentUser?.uid

        if (adultUid == null) {

            onResult(
                Result.failure(
                    Exception("Debes iniciar sesión.")
                )
            )

            return
        }

        val normalizedUid = caregiverUid.trim()

        if (normalizedUid.isBlank()) {

            onResult(
                Result.failure(
                    Exception("Introduce el UID del cuidador.")
                )
            )

            return
        }

        if (adultUid == normalizedUid) {

            onResult(
                Result.failure(
                    Exception("No puedes vincularte contigo mismo.")
                )
            )

            return
        }

        usersCollection
            .document(adultUid)
            .update("caregiverUid", normalizedUid)
            .addOnSuccessListener {

                onResult(Result.success(Unit))
            }
            .addOnFailureListener { exception ->

                onResult(
                    Result.failure(
                        Exception(
                            "No se pudo vincular el cuidador. " +
                                    "Comprueba que el UID sea correcto y " +
                                    "que corresponda a una cuenta de cuidador.",
                            exception
                        )
                    )
                )
            }
    }


    // ==========================================
    // OBTENER ADULTOS VINCULADOS AL CUIDADOR
    // ==========================================

    fun getLinkedAdults(
        onResult: (Result<List<UserProfile>>) -> Unit
    ) {

        val caregiverUid = firebaseAuth.currentUser?.uid

        if (caregiverUid == null) {

            onResult(
                Result.failure(
                    Exception("Debes iniciar sesión.")
                )
            )

            return
        }

        usersCollection
            .whereEqualTo("caregiverUid", caregiverUid)
            .get()
            .addOnSuccessListener { documents ->

                val adults = documents.documents.mapNotNull { document ->

                    val role = UserRole.fromValue(
                        document.getString("role")
                    )

                    if (role != UserRole.ADULT) {
                        return@mapNotNull null
                    }

                    UserProfile(

                        uid = document.getString("uid") ?: document.id,

                        name = document.getString("name") ?: "",

                        email = document.getString("email") ?: "",

                        role = role,

                        createdAt =
                            document.getLong("createdAt") ?: 0L
                    )
                }

                onResult(Result.success(adults))
            }
            .addOnFailureListener { exception ->

                onResult(Result.failure(exception))
            }
    }
}
package com.example.safefall.data.repositories

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser

class AuthRepository(private val firebaseAuth: FirebaseAuth =
        FirebaseAuth.getInstance()) {

    // ==========================================
    // REGISTRO
    // ==========================================

    fun register(email: String, password: String,
        onResult: (Result<FirebaseUser>) -> Unit
    ) {

        firebaseAuth
            .createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->

                if (task.isSuccessful) {

                    val user = firebaseAuth.currentUser

                    if (user != null) {

                        onResult(Result.success(user))

                    } else {

                        onResult(
                            Result.failure(
                                Exception("No se pudo obtener el usuario")
                            )
                        )
                    }

                } else {

                    onResult(
                        Result.failure(
                            task.exception
                                ?: Exception("Error al registrar la cuenta")
                        )
                    )
                }
            }
    }


    // ==========================================
    // INICIO DE SESIÓN
    // ==========================================

    fun login(
        email: String,
        password: String,
        onResult: (Result<FirebaseUser>) -> Unit
    ) {

        firebaseAuth
            .signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->

                if (task.isSuccessful) {

                    val user = firebaseAuth.currentUser

                    if (user != null) {

                        onResult(Result.success(user))

                    } else {

                        onResult(
                            Result.failure(
                                Exception("No se pudo obtener el usuario")
                            )
                        )
                    }

                } else {

                    onResult(
                        Result.failure(
                            task.exception
                                ?: Exception("Error al iniciar sesión")
                        )
                    )
                }
            }
    }


    // ==========================================
    // CERRAR SESIÓN
    // ==========================================

    fun logout() {

        firebaseAuth.signOut()
    }


    // ==========================================
    // OBTENER USUARIO ACTUAL
    // ==========================================

    fun getCurrentUser(): FirebaseUser? {

        return firebaseAuth.currentUser
    }


    // ==========================================
    // OBSERVAR CAMBIOS DE AUTENTICACIÓN
    // ==========================================

    fun observeAuthState(
        onChanged: (FirebaseUser?) -> Unit
    ): FirebaseAuth.AuthStateListener {

        val listener = FirebaseAuth.AuthStateListener { auth ->

            onChanged(auth.currentUser)
        }

        firebaseAuth.addAuthStateListener(listener)

        return listener
    }


    fun removeAuthStateListener(
        listener: FirebaseAuth.AuthStateListener
    ) {

        firebaseAuth.removeAuthStateListener(listener)
    }
}
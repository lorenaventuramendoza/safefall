package com.example.safefall.data.repositories

import com.example.safefall.domain.alerts.FallAlertState
import com.example.safefall.domain.alerts.FallAlertStatus
import com.example.safefall.domain.models.FallIncident
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class IncidentRepository(
    private val firestore: FirebaseFirestore =
        FirebaseFirestore.getInstance(),

    private val firebaseAuth: FirebaseAuth =
        FirebaseAuth.getInstance()
) {

    private val usersCollection =
        firestore.collection("users")

    private val incidentsCollection =
        firestore.collection("incidents")

    // ==========================================
    // REGISTRAR INCIDENTE
    // ==========================================

    fun saveIncident(
        alertState: FallAlertState,
        detectionScore: Int,
        peakMagnitude: Float,
        onResult: (Result<Unit>) -> Unit
    ) {

        val adultUid = firebaseAuth.currentUser?.uid

        if (adultUid == null) {
            onResult(
                Result.failure(
                    Exception("No existe una sesión activa.")
                )
            )
            return
        }

        if (
            alertState.status != FallAlertStatus.CONFIRMED &&
            alertState.status != FallAlertStatus.UNRESPONSIVE
        ) {
            onResult(Result.success(Unit))
            return
        }

        val incidentId = alertState.incidentID

        if (incidentId.isNullOrBlank()) {
            onResult(
                Result.failure(
                    Exception("El incidente no tiene identificador.")
                )
            )
            return
        }

        usersCollection
            .document(adultUid)
            .get()
            .addOnSuccessListener { userDocument ->

                if (!userDocument.exists()) {
                    onResult(
                        Result.failure(
                            Exception("No se encontró el perfil del adulto mayor.")
                        )
                    )
                    return@addOnSuccessListener
                }

                val caregiverUid =
                    userDocument.getString("caregiverUid")

                val incident = FallIncident(
                    incidentId = incidentId,
                    adultUid = adultUid,
                    adultName = userDocument.getString("name") ?: "",
                    caregiverUid = caregiverUid,
                    status = alertState.status.name,
                    detectedAt = alertState.detectedAt
                        ?: System.currentTimeMillis(),
                    resolvedAt = alertState.resolvedAt
                        ?: System.currentTimeMillis(),
                    detectionScore = detectionScore,
                    peakMagnitude = peakMagnitude
                )

                val incidentData = hashMapOf<String, Any?>(
                    "incidentId" to incident.incidentId,
                    "adultUid" to incident.adultUid,
                    "adultName" to incident.adultName,
                    "caregiverUid" to incident.caregiverUid,
                    "status" to incident.status,
                    "detectedAt" to incident.detectedAt,
                    "resolvedAt" to incident.resolvedAt,
                    "detectionScore" to incident.detectionScore,
                    "peakMagnitude" to incident.peakMagnitude
                )

                incidentsCollection
                    .document(incidentId)
                    .set(incidentData)
                    .addOnSuccessListener {
                        onResult(Result.success(Unit))
                    }
                    .addOnFailureListener { exception ->
                        onResult(Result.failure(exception))
                    }
            }
            .addOnFailureListener { exception ->
                onResult(Result.failure(exception))
            }
    }

    // ==========================================
    // OBTENER INCIDENTES DEL CUIDADOR
    // ==========================================

    fun getCaregiverIncidents(
        onResult: (Result<List<FallIncident>>) -> Unit
    ) {

        val caregiverUid = firebaseAuth.currentUser?.uid

        if (caregiverUid.isNullOrBlank()) {
            onResult(
                Result.failure(
                    Exception("No existe una sesión activa de cuidador.")
                )
            )
            return
        }

        incidentsCollection
            .whereEqualTo("caregiverUid", caregiverUid)
            .get()
            .addOnSuccessListener { querySnapshot ->

                val incidents = querySnapshot.documents.map { document ->
                    FallIncident(
                        incidentId =
                            document.getString("incidentId") ?: document.id,
                        adultUid =
                            document.getString("adultUid") ?: "",
                        adultName =
                            document.getString("adultName") ?: "",
                        caregiverUid =
                            document.getString("caregiverUid"),
                        status =
                            document.getString("status") ?: "",
                        detectedAt =
                            (document.get("detectedAt") as? Number)?.toLong() ?: 0L,
                        resolvedAt =
                            (document.get("resolvedAt") as? Number)?.toLong() ?: 0L,
                        detectionScore =
                            (document.get("detectionScore") as? Number)?.toInt() ?: 0,
                        peakMagnitude =
                            (document.get("peakMagnitude") as? Number)?.toFloat() ?: 0f
                    )
                }.sortedByDescending { incident -> incident.detectedAt }

                onResult(Result.success(incidents))
            }
            .addOnFailureListener { exception ->
                onResult(Result.failure(exception))
            }
    }
}

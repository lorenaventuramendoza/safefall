package com.example.safefall.domain.models

data class FallIncident(

    val incidentId: String = "",

    val adultUid: String = "",

    val adultName: String = "",

    val caregiverUid: String? = null,

    val status: String = "",

    val detectedAt: Long = 0L,

    val resolvedAt: Long = 0L,

    val detectionScore: Int = 0,

    val peakMagnitude: Float = 0f
)
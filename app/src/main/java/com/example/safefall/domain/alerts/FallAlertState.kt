package com.example.safefall.domain.alerts

data class FallAlertState(
    val incidentID: String? = null,
    val status: FallAlertStatus = FallAlertStatus.IDLE,
    val remainingSeconds: Int = 30,
    val detectedAt: Long? = null,
    val resolvedAt: Long? = null
)
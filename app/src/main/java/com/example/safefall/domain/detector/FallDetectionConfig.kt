package com.example.safefall.domain.detector

data class FallDetectionConfig(
    val freeFallThreshold: Float,
    val impactThreshold: Float,
    val inactivityThreshold: Float,
    val maxTimeToImpactMs: Long,
    val inactivityDurationMs: Long,
    val maxInactivityCheckTimeMs: Long,
    val cooldownDurationMs: Long
)
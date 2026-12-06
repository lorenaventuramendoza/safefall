package com.example.safefall.domain.detector

data class FallDetectionConfig(

    val freeFallThreshold: Float = 3.0f,
    val impactThreshold: Float = 25.0f,
    val strongImpactThreshold: Float = 35.0f,
    val inactivityThreshold: Float = 0.5f,

    val orientationThreshold: Float = 45.0f,

    val maxTimeToImpactMs: Long = 1000L,
    val inactivityDurationMs: Long = 1500L,
    val maxInactivityCheckTimeMs: Long = 3000L,
    val cooldownDurationMs: Long = 10000L,

    val historyDurationMs: Long = 2000L,
    val maxSampleGapMs: Long = 250L,

    val freeFallScore: Int = 25,
    val impactScore: Int = 40,
    val strongImpactBonus: Int = 10,
    val orientationScore: Int = 25,
    val inactivityScore: Int = 20,

    val detectionThreshold: Int = 65
)
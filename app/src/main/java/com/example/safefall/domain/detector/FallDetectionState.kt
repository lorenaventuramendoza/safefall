package com.example.safefall.domain.detector

enum class FallDetectionState {
    NORMAL,
    FREE_FALL,
    IMPACT,
    CHECKING_INACTIVITY,
    FALL_DETECTED,
    COOLDOWN
}
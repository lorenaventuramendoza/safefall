package com.example.safefall.domain.alerts

enum class FallAlertStatus {
    IDLE,
    AWAITING_RESPONSE,
    CANCELLED,
    CONFIRMED,
    UNRESPONSIVE
}
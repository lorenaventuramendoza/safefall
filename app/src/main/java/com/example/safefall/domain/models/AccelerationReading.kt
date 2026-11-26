package com.example.safefall.domain.models

import kotlin.math.sqrt

data class AccelerationReading(val x: Float, val y: Float, val z: Float, val timestamp: Long){
    val magnitude = sqrt((x * x + y * y + z * z).toFloat())
}

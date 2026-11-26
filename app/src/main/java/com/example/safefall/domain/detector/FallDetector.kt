package com.example.safefall.domain.detector

import com.example.safefall.domain.models.AccelerationReading
import kotlin.math.sqrt

class FallDetector(private val config: FallDetectionConfig) {

    private var currentState: FallDetectionState = FallDetectionState.NORMAL

    private var freeFallTimestamp: Long? = null

    private var impactTimestamp: Long? = null

    private var inactivityStartTimestamp: Long? = null

    private var lastFallTimestamp: Long? = null

    private var previousReading: AccelerationReading? = null


    fun getCurrentState(): FallDetectionState {
        return currentState
    }


    fun reset() {
        currentState = FallDetectionState.NORMAL
        freeFallTimestamp = null
        impactTimestamp = null
        inactivityStartTimestamp = null
        lastFallTimestamp = null
        previousReading = null
    }


    fun processReading(reading: AccelerationReading): FallDetectionState {

        val timestamp = reading.timestamp
        val magnitude = reading.magnitude

        when (currentState) {
            // ESTADO 1: Buscar una posible caída libre
            FallDetectionState.NORMAL -> {

                if (magnitude < config.freeFallThreshold) {

                    freeFallTimestamp = timestamp

                    currentState = FallDetectionState.FREE_FALL
                }
            }

            // ESTADO 2: Buscar un impacto
            FallDetectionState.FREE_FALL -> {
                val startTimestamp = freeFallTimestamp
                if (startTimestamp == null) {
                    reset()

                } else {

                    val elapsedTimeMs = (timestamp - startTimestamp) / 1_000_000L

                    if (elapsedTimeMs > config.maxTimeToImpactMs) {
                        reset()

                    } else if (magnitude >= config.impactThreshold) {

                        impactTimestamp = timestamp

                        currentState = FallDetectionState.IMPACT
                    }
                }
            }


            // ESTADO 3: Preparar evaluación posterior al impacto
            FallDetectionState.IMPACT -> {

                inactivityStartTimestamp = null

                currentState = FallDetectionState.CHECKING_INACTIVITY
            }


            // ESTADO 4: Comprobar inactividad
            FallDetectionState.CHECKING_INACTIVITY -> {

                val impactTime = impactTimestamp
                val previous = previousReading

                if (impactTime == null) {

                    reset()

                } else {

                    val elapsedSinceImpactMs =
                        (timestamp - impactTime) / 1_000_000L

                    if (elapsedSinceImpactMs >
                        config.maxInactivityCheckTimeMs
                    ) {

                        reset()

                    } else if (previous != null) {

                        // Diferencia entre la lectura actual y anterior
                        val dx = reading.x - previous.x
                        val dy = reading.y - previous.y
                        val dz = reading.z - previous.z

                        val difference = sqrt(
                            dx * dx + dy * dy + dz * dz
                        )

                        if (difference <= config.inactivityThreshold) {

                            val inactivityStart =
                                inactivityStartTimestamp

                            if (inactivityStart == null) {

                                inactivityStartTimestamp = timestamp

                            } else {

                                val inactivityTimeMs =
                                    (timestamp - inactivityStart) /
                                            1_000_000L

                                if (inactivityTimeMs >=
                                    config.inactivityDurationMs
                                ) {

                                    lastFallTimestamp = timestamp

                                    currentState =
                                        FallDetectionState.FALL_DETECTED
                                }
                            }

                        } else {

                            // Existe movimiento: reiniciar inactividad
                            inactivityStartTimestamp = null
                        }
                    }
                }
            }


            // ESTADO 5: Evitar detecciones duplicadas
            FallDetectionState.FALL_DETECTED -> {

                val lastFall = lastFallTimestamp

                if (lastFall == null) {

                    reset()

                } else {

                    val elapsedTimeMs =
                        (timestamp - lastFall) / 1_000_000L

                    if (elapsedTimeMs >= config.cooldownDurationMs) {

                        reset()
                    }
                }
            }
        }

        // Conservar la lectura para la siguiente ejecución
        previousReading = reading

        return currentState
    }
}
package com.example.safefall.domain.detector

import com.example.safefall.domain.models.AccelerationReading
import kotlin.math.acos
import kotlin.math.sqrt

class FallDetector(
    private val config: FallDetectionConfig = FallDetectionConfig()
) {

    private var currentState = FallDetectionState.NORMAL

    private var freeFallTimestamp: Long? = null
    private var impactTimestamp: Long? = null
    private var inactivityStartTimestamp: Long? = null
    private var cooldownTimestamp: Long? = null

    private var previousReading: AccelerationReading? = null

    private var detectedFreeFall = false
    private var detectedImpact = false
    private var detectedStrongImpact = false
    private var detectedOrientationChange = false
    private var detectedInactivity = false

    private var peakMagnitude = 0f
    private var currentScore = 0

    private var orientationBeforeImpact: AccelerationReading? = null

    private val readingHistory = ArrayDeque<AccelerationReading>()

    // ==========================================
    // MÉTODOS PÚBLICOS
    // ==========================================

    fun getCurrentState(): FallDetectionState {
        return currentState
    }

    fun getCurrentScore(): Int {
        return currentScore
    }

    fun getPeakMagnitude(): Float {
        return peakMagnitude
    }

    fun reset() {

        clearCandidate()

        cooldownTimestamp = null
        previousReading = null

        readingHistory.clear()

        currentState = FallDetectionState.NORMAL
    }

    fun acknowledgeFall() {

        if (currentState != FallDetectionState.FALL_DETECTED) {
            return
        }

        clearCandidate()

        readingHistory.clear()

        cooldownTimestamp = null

        currentState = FallDetectionState.COOLDOWN
    }

    // ==========================================
    // PROCESAMIENTO PRINCIPAL
    // ==========================================

    fun processReading(
        reading: AccelerationReading
    ): FallDetectionState {

        // Validar la lectura
        if (!reading.x.isFinite() ||
            !reading.y.isFinite() ||
            !reading.z.isFinite() ||
            !reading.magnitude.isFinite()
        ) {
            return currentState
        }

        val previous = previousReading

        // Descartar lecturas fuera de orden
        if (previous != null &&
            reading.timestamp <= previous.timestamp
        ) {
            return currentState
        }

        // Mantener bloqueada una caída detectada
        if (currentState == FallDetectionState.FALL_DETECTED) {

            previousReading = reading

            return currentState
        }

        // Comprobar continuidad de las muestras
        if (previous != null) {

            val sampleGap = calculateElapsedTimeMs(
                previous.timestamp,
                reading.timestamp
            )

            if (sampleGap > config.maxSampleGapMs &&
                currentState != FallDetectionState.COOLDOWN
            ) {
                reset()
            }
        }

        when (currentState) {

            FallDetectionState.NORMAL ->
                handleNormal(reading)

            FallDetectionState.FREE_FALL ->
                handleFreeFall(reading)

            FallDetectionState.IMPACT ->
                handleImpact(reading)

            FallDetectionState.CHECKING_INACTIVITY ->
                handleInactivity(reading)

            FallDetectionState.FALL_DETECTED ->
                Unit

            FallDetectionState.COOLDOWN ->
                handleCooldown(reading)
        }

        updateHistory(reading)

        previousReading = reading

        return currentState
    }

    // ==========================================
    // NORMAL
    // ==========================================

    private fun handleNormal(
        reading: AccelerationReading
    ) {

        val magnitude = reading.magnitude

        when {

            // Posible caída libre
            magnitude < config.freeFallThreshold -> {

                clearCandidate()

                detectedFreeFall = true

                freeFallTimestamp = reading.timestamp

                orientationBeforeImpact =
                    findStableOrientation()

                currentState = FallDetectionState.FREE_FALL

                updateScore()
            }

            // Impacto sin caída libre previa
            magnitude >= config.impactThreshold -> {

                clearCandidate()

                orientationBeforeImpact =
                    findStableOrientation()

                registerImpact(reading)
            }
        }
    }

    // ==========================================
    // FREE_FALL
    // ==========================================

    private fun handleFreeFall(
        reading: AccelerationReading
    ) {

        val startTimestamp = freeFallTimestamp

        if (startTimestamp == null) {

            reset()

            return
        }

        val elapsedTimeMs = calculateElapsedTimeMs(
            startTimestamp,
            reading.timestamp
        )

        if (elapsedTimeMs > config.maxTimeToImpactMs) {

            clearCandidate()

            currentState = FallDetectionState.NORMAL

            handleNormal(reading)

            return
        }

        if (reading.magnitude >= config.impactThreshold) {

            registerImpact(reading)
        }
    }

    // ==========================================
    // REGISTRAR IMPACTO
    // ==========================================

    private fun registerImpact(
        reading: AccelerationReading
    ) {

        detectedImpact = true

        detectedStrongImpact =
            reading.magnitude >= config.strongImpactThreshold

        peakMagnitude = reading.magnitude

        impactTimestamp = reading.timestamp

        inactivityStartTimestamp = null

        currentState = FallDetectionState.IMPACT

        updateScore()

        checkFallDetected()
    }

    // ==========================================
    // IMPACT
    // ==========================================

    private fun handleImpact(
        reading: AccelerationReading
    ) {

        currentState =
            FallDetectionState.CHECKING_INACTIVITY

        handleInactivity(reading)
    }

    // ==========================================
    // EVALUACIÓN POSTERIOR AL IMPACTO
    // ==========================================

    private fun handleInactivity(
        reading: AccelerationReading
    ) {

        val impactTime = impactTimestamp

        if (impactTime == null) {

            reset()

            return
        }

        val elapsedSinceImpactMs = calculateElapsedTimeMs(
            impactTime,
            reading.timestamp
        )

        // Evitar una evaluación indefinida
        if (elapsedSinceImpactMs >
            config.maxInactivityCheckTimeMs
        ) {

            reset()

            return
        }

        peakMagnitude = maxOf(
            peakMagnitude,
            reading.magnitude
        )

        if (peakMagnitude >= config.strongImpactThreshold) {

            detectedStrongImpact = true
        }

        evaluateInactivity(reading)

        evaluateOrientation(reading)

        updateScore()

        checkFallDetected()
    }

    // ==========================================
    // COMPROBAR DETECCIÓN
    // ==========================================

    private fun checkFallDetected() {

        if (detectedImpact &&
            currentScore >= config.detectionThreshold
        ) {

            currentState = FallDetectionState.FALL_DETECTED
        }
    }

    // ==========================================
    // EVALUAR INACTIVIDAD
    // ==========================================

    private fun evaluateInactivity(
        reading: AccelerationReading
    ) {

        val previous = previousReading ?: return

        val difference = calculateAccelerationDifference(
            previous,
            reading
        )

        val nearGravity =
            reading.magnitude in 8.0f..12.0f

        val isInactive =
            difference <= config.inactivityThreshold &&
                    nearGravity

        if (isInactive) {

            val inactivityStart = inactivityStartTimestamp

            if (inactivityStart == null) {

                inactivityStartTimestamp = reading.timestamp

            } else {

                val inactivityTime = calculateElapsedTimeMs(
                    inactivityStart,
                    reading.timestamp
                )

                if (inactivityTime >=
                    config.inactivityDurationMs
                ) {

                    detectedInactivity = true
                }
            }

        } else {

            inactivityStartTimestamp = null

            detectedInactivity = false
        }
    }

    // ==========================================
    // EVALUAR CAMBIO DE INCLINACIÓN
    // ==========================================

    private fun evaluateOrientation(
        reading: AccelerationReading
    ) {

        val before = orientationBeforeImpact ?: return

        val impactTime = impactTimestamp ?: return

        val previous = previousReading ?: return

        val elapsedSinceImpact = calculateElapsedTimeMs(
            impactTime,
            reading.timestamp
        )

        // No evaluar durante el impacto
        if (elapsedSinceImpact < 300L) return

        if (reading.magnitude !in 8.0f..12.0f) return

        val difference = calculateAccelerationDifference(
            previous,
            reading
        )

        if (difference > config.inactivityThreshold) return

        val angle = calculateOrientationDifference(
            before,
            reading
        )

        if (angle >= config.orientationThreshold) {

            detectedOrientationChange = true
        }
    }

    // ==========================================
    // SISTEMA DE PUNTUACIÓN
    // ==========================================

    private fun updateScore() {

        var score = 0

        if (detectedFreeFall) {
            score += config.freeFallScore
        }

        if (detectedImpact) {
            score += config.impactScore
        }

        if (detectedStrongImpact) {
            score += config.strongImpactBonus
        }

        if (detectedOrientationChange) {
            score += config.orientationScore
        }

        if (detectedInactivity) {
            score += config.inactivityScore
        }

        currentScore = score
    }

    // ==========================================
    // COOLDOWN
    // ==========================================

    private fun handleCooldown(
        reading: AccelerationReading
    ) {

        val startTimestamp = cooldownTimestamp

        if (startTimestamp == null) {

            cooldownTimestamp = reading.timestamp

            return
        }

        val elapsedTimeMs = calculateElapsedTimeMs(
            startTimestamp,
            reading.timestamp
        )

        if (elapsedTimeMs >= config.cooldownDurationMs) {

            reset()
        }
    }

    // ==========================================
    // HISTORIAL DE LECTURAS
    // ==========================================

    private fun updateHistory(
        reading: AccelerationReading
    ) {

        readingHistory.addLast(reading)

        while (readingHistory.isNotEmpty()) {

            val first = readingHistory.first()

            val elapsedTimeMs = calculateElapsedTimeMs(
                first.timestamp,
                reading.timestamp
            )

            if (elapsedTimeMs > config.historyDurationMs) {

                readingHistory.removeFirst()

            } else {

                break
            }
        }

        // Evitar crecimiento excesivo del historial
        while (readingHistory.size > 512) {

            readingHistory.removeFirst()
        }
    }

    // ==========================================
    // BUSCAR INCLINACIÓN DE REFERENCIA
    // ==========================================

    private fun findStableOrientation(): AccelerationReading? {

        if (readingHistory.size < 5) return null

        val recentReadings = readingHistory.toList()

        val latestTimestamp = recentReadings.last().timestamp

        for (index in recentReadings.lastIndex downTo 4) {

            val window = recentReadings.subList(
                index - 4,
                index + 1
            )

            val age = calculateElapsedTimeMs(
                window.last().timestamp,
                latestTimestamp
            )

            if (age < 200L) continue

            val nearGravity = window.all {

                it.magnitude in 8.0f..12.0f
            }

            if (!nearGravity) continue

            val stable = window.zipWithNext().all { pair ->

                calculateAccelerationDifference(
                    pair.first,
                    pair.second
                ) <= config.inactivityThreshold
            }

            if (!stable) continue

            return AccelerationReading(

                x = window.map { it.x }.average().toFloat(),

                y = window.map { it.y }.average().toFloat(),

                z = window.map { it.z }.average().toFloat(),

                timestamp = window.last().timestamp
            )
        }

        return null
    }

    // ==========================================
    // DIFERENCIA VECTORIAL
    // ==========================================

    private fun calculateAccelerationDifference(
        first: AccelerationReading,
        second: AccelerationReading
    ): Float {

        val dx = second.x - first.x
        val dy = second.y - first.y
        val dz = second.z - first.z

        return sqrt(
            dx * dx +
                    dy * dy +
                    dz * dz
        )
    }

    // ==========================================
    // DIFERENCIA DE INCLINACIÓN
    // ==========================================

    private fun calculateOrientationDifference(
        first: AccelerationReading,
        second: AccelerationReading
    ): Float {

        val dotProduct =
            first.x * second.x +
                    first.y * second.y +
                    first.z * second.z

        val magnitudeProduct =
            first.magnitude * second.magnitude

        if (magnitudeProduct <= 0f) return 0f

        val cosine = (
                dotProduct / magnitudeProduct
                ).coerceIn(-1f, 1f)

        return Math.toDegrees(
            acos(cosine.toDouble())
        ).toFloat()
    }

    // ==========================================
    // CONVERSIÓN DE TIEMPO
    // ==========================================

    private fun calculateElapsedTimeMs(
        startTimestamp: Long,
        endTimestamp: Long
    ): Long {

        return (endTimestamp - startTimestamp) / 1_000_000L
    }

    // ==========================================
    // LIMPIAR EVENTO
    // ==========================================

    private fun clearCandidate() {

        freeFallTimestamp = null

        impactTimestamp = null

        inactivityStartTimestamp = null

        orientationBeforeImpact = null

        detectedFreeFall = false

        detectedImpact = false

        detectedStrongImpact = false

        detectedOrientationChange = false

        detectedInactivity = false

        peakMagnitude = 0f

        currentScore = 0
    }
}
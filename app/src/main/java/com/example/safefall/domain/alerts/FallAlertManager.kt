package com.example.safefall.domain.alerts

import android.os.SystemClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID

class FallAlertManager(
    private val scope: CoroutineScope,
    private val onStateChanged: (FallAlertState) -> Unit,
    private val onAlertResolved: (FallAlertState) -> Unit
) {

    companion object {
        private const val ALERT_DURATION_MS = 30_000L
    }

    private var currentState = FallAlertState()

    private var countdownJob: Job? = null

    private var deadlineMs = 0L

    fun getCurrentState(): FallAlertState {
        return currentState
    }

    fun startAlert() {

        if (currentState.status ==
            FallAlertStatus.AWAITING_RESPONSE
        ) return

        countdownJob?.cancel()

        deadlineMs =
            SystemClock.elapsedRealtime() + ALERT_DURATION_MS

        updateState(
            FallAlertState(
                incidentID = UUID.randomUUID().toString(),
                status = FallAlertStatus.AWAITING_RESPONSE,
                remainingSeconds = 30,
                detectedAt = System.currentTimeMillis()
            )
        )

        countdownJob = scope.launch {

            while (
                currentState.status ==
                FallAlertStatus.AWAITING_RESPONSE
            ) {

                val remainingMs =
                    deadlineMs - SystemClock.elapsedRealtime()

                if (remainingMs <= 0L) {

                    resolveAlert(FallAlertStatus.UNRESPONSIVE)

                    break
                }

                val seconds =
                    ((remainingMs + 999L) / 1000L).toInt()

                if (seconds != currentState.remainingSeconds) {

                    updateState(
                        currentState.copy(
                            remainingSeconds = seconds
                        )
                    )
                }

                delay(200L)
            }
        }
    }

    fun cancelAlert(incidentID: String?) {

        if (incidentID != currentState.incidentID) return

        resolveAlert(FallAlertStatus.CANCELLED)
    }

    fun confirmFall(incidentID: String?) {

        if (incidentID != currentState.incidentID) return

        resolveAlert(FallAlertStatus.CONFIRMED)
    }

    private fun resolveAlert(status: FallAlertStatus) {

        if (currentState.status !=
            FallAlertStatus.AWAITING_RESPONSE
        ) return

        val finalStatus =
            if (SystemClock.elapsedRealtime() >= deadlineMs)
                FallAlertStatus.UNRESPONSIVE
            else
                status

        countdownJob?.cancel()

        countdownJob = null

        val resolvedState = currentState.copy(
            status = finalStatus,
            remainingSeconds = 0,
            resolvedAt = System.currentTimeMillis()
        )

        updateState(resolvedState)

        onAlertResolved(resolvedState)
    }

    private fun updateState(state: FallAlertState) {

        currentState = state

        onStateChanged(state)
    }

    fun reset() {

        countdownJob?.cancel()

        countdownJob = null

        deadlineMs = 0L

        updateState(FallAlertState())
    }
}
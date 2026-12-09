package com.example.safefall.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.safefall.MainActivity
import com.example.safefall.data.repositories.MonitoringRepository
import com.example.safefall.domain.detector.FallDetectionConfig
import com.example.safefall.domain.detector.FallDetectionState
import com.example.safefall.domain.detector.FallDetector
import com.example.safefall.sensors.AccelerometerManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import com.example.safefall.domain.alerts.FallAlertManager
import com.example.safefall.domain.alerts.FallAlertState
import com.example.safefall.domain.alerts.FallAlertStatus
import android.util.Log
import com.example.safefall.data.repositories.IncidentRepository

class FallDetectionService : Service() {

    companion object {

        const val ACTION_START =
            "com.example.safefall.START_MONITORING"

        const val ACTION_STOP =
            "com.example.safefall.STOP_MONITORING"

        private const val MONITORING_CHANNEL =
            "safefall_monitoring"

        private const val ALERT_CHANNEL =
            "safefall_alerts"

        const val ACTION_CANCEL_ALERT =
            "com.example.safefall.CANCEL_ALERT"

        const val ACTION_CONFIRM_FALL =
            "com.example.safefall.CONFIRM_FALL"

        const val EXTRA_INCIDENT_ID =
            "incidentID"

        private const val MONITORING_NOTIFICATION_ID = 1001

        private const val ALERT_NOTIFICATION_ID = 1002

        private val incidentRepository = IncidentRepository()
    }

    private lateinit var accelerometerManager: AccelerometerManager

    private val fallDetector = FallDetector(
        FallDetectionConfig()
    )

    private val serviceScope = CoroutineScope(
        SupervisorJob() + Dispatchers.Main.immediate
    )

    private var monitoringJob: Job? = null

    private var wakeLock: PowerManager.WakeLock? = null

    private var isMonitoring = false

    private lateinit var fallAlertManager: FallAlertManager


    override fun onCreate() {

        super.onCreate()

        accelerometerManager =
            AccelerometerManager(applicationContext)

        createNotificationChannels()

        MonitoringRepository.updateState {

            it.copy(
                isSensorAvailable =
                    accelerometerManager.isAvailable()
            )
        }

        fallAlertManager = FallAlertManager(

            scope = serviceScope,

            onStateChanged = { alertState ->

                MonitoringRepository.updateState {

                    it.copy(
                        alertState = alertState
                    )
                }
            },

            onAlertResolved = { alertState ->

                handleAlertResolved(alertState)
            }
        )
    }


    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        when (intent?.action) {

            ACTION_START -> startMonitoring()

            ACTION_STOP -> {

                if (!MonitoringRepository.uiState.value.isFallPending) {

                    stopMonitoring()

                    stopSelf()
                }
            }

            ACTION_CANCEL_ALERT -> {

                fallAlertManager.cancelAlert(
                    intent.getStringExtra(EXTRA_INCIDENT_ID)
                )
            }

            ACTION_CONFIRM_FALL -> {

                fallAlertManager.confirmFall(
                    intent.getStringExtra(EXTRA_INCIDENT_ID)
                )
            }

            else -> {

                if (!isMonitoring) {
                    stopSelf()
                }
            }
        }

        return START_NOT_STICKY
    }


    // ==================================================
    // INICIAR MONITOREO
    // ==================================================

    private fun startMonitoring() {

        if (isMonitoring) return

        try {

            val notification = createMonitoringNotification()

            if (Build.VERSION.SDK_INT >= 34) {

                startForeground(
                    MONITORING_NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                )

            } else {

                startForeground(
                    MONITORING_NOTIFICATION_ID,
                    notification
                )
            }

            fallDetector.reset()
            fallAlertManager.reset()

            if (!accelerometerManager.isAvailable()) {

                reportError("El dispositivo no tiene acelerómetro")

                stopMonitoring()

                stopSelf()

                return
            }

            acquireWakeLock()

            observeReadings()

            isMonitoring =
                accelerometerManager.startMonitoring()

            MonitoringRepository.updateState {

                it.copy(
                    isMonitoring = isMonitoring,
                    isSensorAvailable = true,
                    currentReading = null,
                    magnitudeHistory = emptyList(),
                    fallDetectionState = FallDetectionState.NORMAL,
                    detectionScore = 0,
                    peakMagnitude = 0f,
                    isFallPending = false,
                    errorMessage = if (isMonitoring)
                        null
                    else
                        "No se pudo iniciar el acelerómetro"
                )
            }

            if (!isMonitoring) {

                stopMonitoring()

                stopSelf()
            }

        } catch (exception: Exception) {

            reportError(
                exception.message ?: "Error al iniciar el monitoreo"
            )

            stopMonitoring()

            stopSelf()
        }
    }


    // ==================================================
    // PROCESAMIENTO DE LECTURAS
    // ==================================================

    private fun observeReadings() {

        monitoringJob?.cancel()

        monitoringJob = serviceScope.launch(
            start = CoroutineStart.UNDISPATCHED
        ) {

            accelerometerManager.readings.collect { reading ->

                if (!isMonitoring) return@collect

                val previousState =
                    fallDetector.getCurrentState()

                val newState =
                    fallDetector.processReading(reading)

                val newFallDetected =
                    previousState != FallDetectionState.FALL_DETECTED &&
                            newState == FallDetectionState.FALL_DETECTED

                MonitoringRepository.updateState { state ->

                    state.copy(

                        currentReading = reading,

                        magnitudeHistory = (
                                state.magnitudeHistory +
                                        reading.magnitude
                                ).takeLast(100),

                        fallDetectionState = newState,

                        detectionScore =
                            fallDetector.getCurrentScore(),

                        peakMagnitude =
                            fallDetector.getPeakMagnitude(),

                        detectedFalls =
                            if (newFallDetected)
                                state.detectedFalls + 1
                            else
                                state.detectedFalls,

                        isFallPending =
                            state.isFallPending || newFallDetected
                    )
                }

                if (newFallDetected) {

                    fallAlertManager.startAlert()

                    showFallNotification()
                }
            }
        }
    }

    private fun handleAlertResolved(
        alertState: FallAlertState
    ) {

        when (alertState.status) {

            FallAlertStatus.CANCELLED -> {

                Log.d(
                    "SafeFall",
                    "El usuario canceló la alerta."
                )

                acknowledgeFall()
            }

            FallAlertStatus.CONFIRMED,
            FallAlertStatus.UNRESPONSIVE -> {

                incidentRepository.saveIncident(

                    alertState = alertState,

                    detectionScore =
                        fallDetector.getCurrentScore(),

                    peakMagnitude =
                        fallDetector.getPeakMagnitude()

                ) { result ->

                    result.fold(

                        onSuccess = {

                            Log.d(
                                "SafeFall",
                                "Incidente guardado: ${alertState.incidentID}"
                            )

                            acknowledgeFall()
                        },

                        onFailure = { exception ->

                            Log.e(
                                "SafeFall",
                                "No se pudo guardar el incidente.",
                                exception
                            )

                            reportError(
                                "No se pudo guardar el incidente: " +
                                        (exception.message ?: "Error desconocido")
                            )

                            acknowledgeFall()
                        }
                    )
                }
            }

            else -> Unit
        }
    }
    // ==================================================
    // LIBERAR INCIDENTE
    // ==================================================

    private fun acknowledgeFall() {

        if (!isMonitoring) {

            stopSelf()

            return
        }

        if (!MonitoringRepository.uiState.value.isFallPending) {
            return
        }

        fallDetector.acknowledgeFall()

        MonitoringRepository.updateState {

            it.copy(
                isFallPending = false,

                fallDetectionState =
                    fallDetector.getCurrentState(),

                detectionScore =
                    fallDetector.getCurrentScore(),

                peakMagnitude =
                    fallDetector.getPeakMagnitude()
            )
        }

        NotificationManagerCompat.from(this)
            .cancel(ALERT_NOTIFICATION_ID)

        refreshMonitoringNotification()
    }


    // ==================================================
    // DETENER MONITOREO
    // ==================================================

    private fun stopMonitoring() {
        if (::fallAlertManager.isInitialized) {
            fallAlertManager.reset()
        }

        isMonitoring = false

        monitoringJob?.cancel()

        monitoringJob = null

        accelerometerManager.stopMonitoring()

        releaseWakeLock()

        fallDetector.reset()

        MonitoringRepository.updateState {

            it.copy(
                isMonitoring = false,
                fallDetectionState = FallDetectionState.NORMAL,
                detectionScore = 0,
                peakMagnitude = 0f,
                isFallPending = false
            )
        }

        NotificationManagerCompat.from(this)
            .cancel(ALERT_NOTIFICATION_ID)

        stopForeground(STOP_FOREGROUND_REMOVE)
    }


    // ==================================================
    // WAKE LOCK
    // ==================================================

    private fun acquireWakeLock() {

        if (wakeLock?.isHeld == true) return

        val powerManager =
            getSystemService(POWER_SERVICE) as PowerManager

        wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "SafeFall:MonitoringWakeLock"
        ).apply {

            setReferenceCounted(false)

            acquire()
        }
    }


    private fun releaseWakeLock() {

        wakeLock?.let {

            if (it.isHeld) {
                it.release()
            }
        }

        wakeLock = null
    }


    // ==================================================
    // CANALES DE NOTIFICACIÓN
    // ==================================================

    private fun createNotificationChannels() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val notificationManager =
                getSystemService(
                    NOTIFICATION_SERVICE
                ) as NotificationManager

            val monitoringChannel = NotificationChannel(

                MONITORING_CHANNEL,

                "Monitoreo SafeFall",

                NotificationManager.IMPORTANCE_LOW
            ).apply {

                description =
                    "Estado del monitoreo continuo"
            }

            val alertChannel = NotificationChannel(

                ALERT_CHANNEL,

                "Alertas de posibles caídas",

                NotificationManager.IMPORTANCE_HIGH
            ).apply {

                description =
                    "Notificaciones de posibles incidentes"

                enableVibration(true)

                vibrationPattern = longArrayOf(
                    0, 500, 200, 500
                )
            }

            notificationManager.createNotificationChannel(
                monitoringChannel
            )

            notificationManager.createNotificationChannel(
                alertChannel
            )
        }
    }


    // ==================================================
    // ABRIR APLICACIÓN DESDE NOTIFICACIÓN
    // ==================================================

    private fun createOpenAppIntent(): PendingIntent {

        val intent = Intent(
            this,
            MainActivity::class.java
        ).apply {

            flags =
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
        }

        return PendingIntent.getActivity(

            this,

            0,

            intent,

            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )
    }


    // ==================================================
    // NOTIFICACIÓN PERMANENTE
    // ==================================================

    private fun createMonitoringNotification():
            android.app.Notification {

        val pendingFall =
            MonitoringRepository.uiState.value.isFallPending

        return NotificationCompat.Builder(
            this,
            MONITORING_CHANNEL
        )
            .setSmallIcon(
                android.R.drawable.ic_menu_info_details
            )
            .setContentTitle("SafeFall")
            .setContentText(
                if (pendingFall)
                    "Posible caída pendiente de atención"
                else
                    "Monitoreo de caídas activo"
            )
            .setPriority(
                NotificationCompat.PRIORITY_LOW
            )
            .setCategory(
                NotificationCompat.CATEGORY_SERVICE
            )
            .setContentIntent(
                createOpenAppIntent()
            )
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build()
    }


    private fun refreshMonitoringNotification() {

        val manager =
            getSystemService(
                NOTIFICATION_SERVICE
            ) as NotificationManager

        manager.notify(
            MONITORING_NOTIFICATION_ID,
            createMonitoringNotification()
        )
    }


    // ==================================================
    // NOTIFICACIÓN DE POSIBLE CAÍDA
    // ==================================================

    private fun showFallNotification() {

        refreshMonitoringNotification()

        val manager =
            NotificationManagerCompat.from(this)

        if (!manager.areNotificationsEnabled()) {

            reportError(
                "Las notificaciones están deshabilitadas"
            )

            return
        }

        val notification = NotificationCompat.Builder(
            this,
            ALERT_CHANNEL
        )
            .setSmallIcon(
                android.R.drawable.ic_dialog_alert
            )
            .setContentTitle("Posible caída detectada")
            .setContentText(
                "Abre SafeFall para revisar el incidente."
            )
            .setPriority(
                NotificationCompat.PRIORITY_HIGH
            )
            .setCategory(
                NotificationCompat.CATEGORY_ALARM
            )
            .setContentIntent(
                createOpenAppIntent()
            )
            .setAutoCancel(false)
            .setVibrate(
                longArrayOf(0, 500, 200, 500)
            )
            .build()

        try {

            manager.notify(
                ALERT_NOTIFICATION_ID,
                notification
            )

        } catch (exception: SecurityException) {

            reportError(
                "No se pudo mostrar la notificación de caída"
            )
        }
    }


    private fun reportError(message: String) {

        MonitoringRepository.updateState {

            it.copy(errorMessage = message)
        }
    }


    override fun onDestroy() {

        stopMonitoring()

        serviceScope.cancel()

        super.onDestroy()
    }


    override fun onBind(intent: Intent?): IBinder? {

        return null
    }
}
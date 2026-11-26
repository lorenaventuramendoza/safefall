package com.example.safefall.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.example.safefall.domain.models.AccelerationReading
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class AccelerometerManager(context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    private val accelerometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private var isMonitoring = false

    private val _readings = MutableSharedFlow<AccelerationReading>(extraBufferCapacity = 64)

    val readings = _readings.asSharedFlow()

    fun isAvailable(): Boolean {
        return accelerometer != null
    }

    fun startMonitoring(): Boolean {

        if (isMonitoring) return true

        val sensor = accelerometer ?: return false

        isMonitoring = sensorManager.registerListener(
            this,
            sensor,
            SensorManager.SENSOR_DELAY_GAME
        )

        return isMonitoring
    }

    fun stopMonitoring() {

        if (!isMonitoring) return

        sensorManager.unregisterListener(this)

        isMonitoring = false
    }

    override fun onSensorChanged(event: SensorEvent?) {

        if (event == null || !isMonitoring) return

        if (event.sensor.type != Sensor.TYPE_ACCELEROMETER) return

        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        val reading = AccelerationReading(
            x = x,
            y = y,
            z = z,
            timestamp = event.timestamp
        )

        _readings.tryEmit(reading)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {

    }
}
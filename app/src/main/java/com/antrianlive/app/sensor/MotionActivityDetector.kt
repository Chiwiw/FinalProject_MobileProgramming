package com.antrianlive.app.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.antrianlive.app.domain.ActivityState
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlin.math.sqrt

/**
 * SENSOR 2: Accelerometer.
 * Menghitung variansi magnitudo percepatan per jendela waktu lalu mengklasifikasikan aktivitas.
 * Ambang batas di bawah masih tebakan. Kalibrasi di M4 dengan data rekaman sendiri.
 */
class MotionActivityDetector(context: Context) {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    fun activity(windowMs: Long = 3_000L): Flow<ActivityState> = callbackFlow {
        val sensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (sensor == null) {
            trySend(ActivityState.UNKNOWN)
            close()
            return@callbackFlow
        }
        val window = ArrayList<Float>()
        var windowStart = 0L
        val listener = object : SensorEventListener {
            override fun onSensorChanged(e: SensorEvent) {
                val magnitude = sqrt(e.values[0] * e.values[0] + e.values[1] * e.values[1] + e.values[2] * e.values[2])
                val nowMs = e.timestamp / 1_000_000L
                if (windowStart == 0L) windowStart = nowMs
                window.add(magnitude)
                if (nowMs - windowStart >= windowMs) {
                    val mean = window.average()
                    val variance = window.fold(0.0) { acc, v -> acc + (v - mean) * (v - mean) } / window.size
                    trySend(classify(variance))
                    window.clear()
                    windowStart = nowMs
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)
        awaitClose { sensorManager.unregisterListener(listener) }
    }

    private fun classify(variance: Double): ActivityState = when {
        variance < 0.05 -> ActivityState.STILL
        variance < 1.5 -> ActivityState.QUEUEING // gerak kecil-kecil: khas antrian
        else -> ActivityState.WALKING
    }
}

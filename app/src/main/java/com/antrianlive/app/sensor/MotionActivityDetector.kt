package com.antrianlive.app.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.antrianlive.app.domain.ActivityState
import com.antrianlive.app.domain.MotionReading
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlin.math.sqrt

/**
 * SENSOR 2: Accelerometer.
 * Menghitung variansi magnitudo percepatan per jendela waktu lalu mengklasifikasikan aktivitas.
 * Variansi mentah ikut dikirim karena menjadi fitur model AI (M2).
 */
class MotionActivityDetector(context: Context) {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    val isAvailable: Boolean get() = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null

    fun readings(windowMs: Long = 2_000L): Flow<MotionReading> = callbackFlow {
        val sensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (sensor == null) {
            close(IllegalStateException("Accelerometer tidak tersedia"))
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
                if (nowMs - windowStart >= windowMs && window.size >= 2) {
                    val mean = window.average()
                    val variance = (window.fold(0.0) { acc, v -> acc + (v - mean) * (v - mean) } / window.size).toFloat()
                    trySend(MotionReading(variance, classify(variance)))
                    window.clear()
                    windowStart = nowMs
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)
        awaitClose { sensorManager.unregisterListener(listener) }
    }

    /** Ambang tampilan saja; model M2 belajar langsung dari variansi. */
    private fun classify(variance: Float): ActivityState = when {
        variance < 0.05f -> ActivityState.STILL
        variance < 1.5f -> ActivityState.QUEUEING // gerak kecil-kecil: khas antrian
        else -> ActivityState.WALKING
    }
}

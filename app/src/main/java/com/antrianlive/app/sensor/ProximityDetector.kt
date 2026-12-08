package com.antrianlive.app.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * SENSOR 4: Proximity.
 * Mendeteksi apakah bagian atas layar tertutup (HP di saku, tas, atau digenggam menutupi).
 * Saat tertutup, mikrofon ikut teredam, jadi filter anomali AI menolak jendela tersebut.
 * Banyak HP hanya melapor biner (0 = dekat, maximumRange = jauh).
 */
class ProximityDetector(context: Context) {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    val isAvailable: Boolean get() = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY) != null

    /** true = tertutup. Dikirim setiap kali nilai sensor berubah. */
    fun covered(): Flow<Boolean> = callbackFlow {
        val sensor = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)
        if (sensor == null) {
            close(IllegalStateException("Sensor proximity tidak tersedia"))
            return@callbackFlow
        }
        val listener = object : SensorEventListener {
            override fun onSensorChanged(e: SensorEvent) {
                trySend(e.values[0] < sensor.maximumRange)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL)
        awaitClose { sensorManager.unregisterListener(listener) }
    }
}

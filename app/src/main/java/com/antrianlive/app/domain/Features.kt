package com.antrianlive.app.domain

import kotlin.math.ceil
import kotlin.math.sqrt

/**
 * Ringkasan angka sensor dalam satu jendela waktu (~10 detik).
 * Ini adalah input model AI (M2) dan satu baris dataset latih (M1). Tidak mengandung audio.
 */
data class WindowFeatures(
    val dbMean: Float,
    val dbStd: Float,
    val dbMax: Float,
    val dbP90: Float,
    /** Rata-rata variansi percepatan dari jendela-jendela accelerometer di dalamnya. */
    val accelVar: Float,
    /** Aktivitas yang paling sering muncul di jendela ini. */
    val activity: ActivityState,
    val gpsAccuracyM: Float?,
    val dbReadings: Int,
    val endMs: Long,
    /** Porsi waktu jendela saat sensor proximity tertutup (0..1). Hanya dipakai filter anomali, bukan fitur model. */
    val coveredRatio: Float = 0f,
)

object FeatureExtractor {
    const val WINDOW_MS = 10_000L
    /** Minimal pembacaan dB agar jendela dianggap sah (mikrofon membaca ~4x per detik). */
    const val MIN_DB_READINGS = 8

    fun extract(
        db: List<Float>,
        motion: List<MotionReading>,
        gpsAccuracyM: Float?,
        endMs: Long,
        /** Status proximity yang dicuplik berkala sepanjang jendela (true = tertutup). */
        proximity: List<Boolean> = emptyList(),
    ): WindowFeatures? {
        if (db.size < MIN_DB_READINGS) return null
        val mean = db.average()
        val std = sqrt(db.sumOf { (it - mean) * (it - mean) } / db.size)
        val sorted = db.sorted()
        val p90 = sorted[(ceil(0.9 * sorted.size).toInt() - 1).coerceIn(0, sorted.lastIndex)]
        val accelVar = if (motion.isEmpty()) 0f else motion.map { it.variance }.average().toFloat()
        val activity = motion.groupingBy { it.activity }.eachCount().maxByOrNull { it.value }?.key ?: ActivityState.UNKNOWN
        return WindowFeatures(
            dbMean = mean.toFloat(),
            dbStd = std.toFloat(),
            dbMax = sorted.last(),
            dbP90 = p90,
            accelVar = accelVar,
            activity = activity,
            gpsAccuracyM = gpsAccuracyM,
            dbReadings = db.size,
            endMs = endMs,
            coveredRatio = if (proximity.isEmpty()) 0f else proximity.count { it }.toFloat() / proximity.size,
        )
    }
}

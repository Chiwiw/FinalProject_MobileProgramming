package com.antrianlive.app.domain

import kotlin.math.roundToInt

/**
 * Mengubah satu CrowdSample menjadi skor 0..100.
 * ANGKA DI SINI MASIH TEBAKAN AWAL. Di M4, rekam data sensor sendiri di tempat sepi/ramai
 * lalu kalibrasi QUIET_DB, LOUD_DB, dan bobot aktivitas.
 */
object CrowdScoring {
    const val QUIET_DB = 35f
    const val LOUD_DB = 75f
    private const val W_NOISE = 0.65f
    private const val W_ACTIVITY = 0.35f

    fun scoreOf(sample: CrowdSample): Int {
        val noise = ((sample.noiseDb - QUIET_DB) / (LOUD_DB - QUIET_DB)).coerceIn(0f, 1f)
        val activity = when (sample.activity) {
            ActivityState.STILL -> 0.3f
            ActivityState.WALKING -> 0.6f
            ActivityState.QUEUEING -> 1.0f
            ActivityState.UNKNOWN -> 0.5f
        }
        return ((W_NOISE * noise + W_ACTIVITY * activity) * 100).roundToInt().coerceIn(0, 100)
    }
}

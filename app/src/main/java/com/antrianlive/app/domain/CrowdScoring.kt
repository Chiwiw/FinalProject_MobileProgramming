package com.antrianlive.app.domain

import kotlin.math.roundToInt

/**
 * Skor keramaian berbasis ATURAN (bobot tebakan). Sejak M2 ini adalah:
 * 1. baseline pembanding akurasi model AI (lihat ml/common.py -> rule_baseline), dan
 * 2. cadangan bila model AI gagal dimuat.
 */
object CrowdScoring {
    const val QUIET_DB = 35f
    const val LOUD_DB = 75f
    private const val W_NOISE = 0.65f
    private const val W_ACTIVITY = 0.35f

    fun scoreOf(sample: CrowdSample): Int = scoreOf(sample.noiseDb, sample.activity)

    fun scoreOf(noiseDb: Float, activity: ActivityState): Int {
        val noise = ((noiseDb - QUIET_DB) / (LOUD_DB - QUIET_DB)).coerceIn(0f, 1f)
        val a = when (activity) {
            ActivityState.STILL -> 0.3f
            ActivityState.WALKING -> 0.6f
            ActivityState.QUEUEING -> 1.0f
            ActivityState.UNKNOWN -> 0.5f
        }
        return ((W_NOISE * noise + W_ACTIVITY * a) * 100).roundToInt().coerceIn(0, 100)
    }
}

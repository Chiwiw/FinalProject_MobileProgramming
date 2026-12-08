package com.antrianlive.app.ai

import com.antrianlive.app.domain.ActivityState
import com.antrianlive.app.domain.WindowFeatures
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Filter anomali: menolak jendela sensor yang tidak mencerminkan keramaian, beserta alasannya.
 * Aturan 1–4 identik dengan ml/common.py anomaly_reasons() (dipakai juga saat melatih model).
 * Aturan proximity (HP tertutup) khusus di aplikasi: dataset Python tidak punya kolom proximity.
 * Aturan 5 (pencilan) memakai riwayat sampel yang diterima di tempat yang sama selama sesi ini.
 */
class AnomalyFilter(
    private val historySize: Int = 20,
    private val minHistory: Int = 5,
    private val zThreshold: Float = 2.5f,
    private val minStdDb: Float = 3f,
) {
    private val history = HashMap<String, ArrayDeque<Float>>()

    /** Kosong = diterima (dan dicatat ke riwayat tempat). */
    fun evaluate(f: WindowFeatures, placeId: String?): List<String> {
        val reasons = buildList {
            if (f.coveredRatio >= COVERED_MIN_RATIO) {
                add("HP tertutup (sensor proximity). Mikrofon teredam, data tidak dipakai")
            }
            if (f.dbMean < MIN_DB) add("Suara terlalu redup (${f.dbMean.roundToInt()} dB). Mikrofon tertutup?")
            if (f.dbMax > MAX_DB) add("Suara terlalu keras/terdistorsi (${f.dbMax.roundToInt()} dB)")
            f.gpsAccuracyM?.let { if (it > MAX_GPS_ACCURACY_M) add("Akurasi GPS buruk (±${it.roundToInt()} m)") }
            if (f.activity == ActivityState.STILL && f.dbMax - f.dbP90 > SPIKE_DB) {
                add("Lonjakan suara sesaat (mis. benturan), bukan keramaian")
            }
            // Cadangan untuk HP tanpa sensor proximity: tebak dari gerak + suara.
            if (f.coveredRatio < COVERED_MIN_RATIO && f.activity == ActivityState.WALKING && f.dbMean < POCKET_MAX_DB && f.dbStd < POCKET_MAX_STD) {
                add("HP sepertinya di saku atau tas")
            }
            if (placeId != null) outlierReason(placeId, f.dbMean)?.let { add(it) }
        }
        if (reasons.isEmpty() && placeId != null) {
            val h = history.getOrPut(placeId) { ArrayDeque() }
            h.addLast(f.dbMean)
            if (h.size > historySize) h.removeFirst()
        }
        return reasons
    }

    fun reset() = history.clear()

    private fun outlierReason(placeId: String, db: Float): String? {
        val h = history[placeId] ?: return null
        if (h.size < minHistory) return null
        val mean = h.average().toFloat()
        val std = max(minStdDb, sqrt(h.sumOf { ((it - mean) * (it - mean)).toDouble() } / h.size).toFloat())
        val z = (db - mean) / std
        return if (kotlin.math.abs(z) > zThreshold) {
            "Berbeda jauh dari sampel lain di tempat ini (${db.roundToInt()} dB vs biasanya ${mean.roundToInt()} dB)"
        } else null
    }

    companion object {
        const val MIN_DB = 20f
        const val MAX_DB = 110f
        const val MAX_GPS_ACCURACY_M = 50f
        const val SPIKE_DB = 20f
        const val POCKET_MAX_DB = 30f
        const val POCKET_MAX_STD = 1f
        const val COVERED_MIN_RATIO = 0.5f
    }
}

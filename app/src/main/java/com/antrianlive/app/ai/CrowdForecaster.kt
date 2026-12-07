package com.antrianlive.app.ai

import com.antrianlive.app.domain.BestTimeFinder
import com.antrianlive.app.domain.ForecastPoint
import com.antrianlive.app.domain.ModelInfo
import com.antrianlive.app.domain.Place
import com.antrianlive.app.domain.PlaceCategory
import com.antrianlive.app.domain.PredictionSource
import java.time.LocalDateTime
import kotlin.math.pow
import kotlin.math.roundToInt

/** AI 2: prediksi skor keramaian per jam untuk hari ini. */
interface CrowdForecaster {
    val info: ModelInfo
    /** Tempat yang sama dengan [Place.forecast] diisi prediksi hari ini. */
    fun applyTo(place: Place, now: LocalDateTime): Place

    /** Pola umum skor tempat ini pada jam [now] (tanpa koreksi skor terkini); null jika tidak tahu. */
    fun baseScore(place: Place, now: LocalDateTime): Int?
}

/** Satu pohon regresi hasil ekspor scikit-learn (array node). */
class RegressionTree(
    private val left: IntArray,
    private val right: IntArray,
    private val feature: IntArray,
    private val threshold: DoubleArray,
    private val value: DoubleArray,
) {
    fun predict(x: DoubleArray): Double {
        var node = 0
        while (left[node] != -1) {
            node = if (x[feature[node]] <= threshold[node]) left[node] else right[node]
        }
        return value[node]
    }
}

/**
 * Random Forest (pola umum per jam/hari/kategori) + koreksi skor terkini:
 * prediksi(jam+k) = RF(jam+k) + phi^k * (skor_sekarang - RF(jam_sekarang)).
 * Harus identik dengan ml/train_forecaster.py.
 */
class ForestForecaster(
    private val trees: List<RegressionTree>,
    private val phi: Double,
    private val categories: List<String>,
    private val hours: IntRange,
    override val info: ModelInfo,
) : CrowdForecaster {

    /** Urutan sama dengan FEATURES di Python: hour, dayOfWeek, isWeekend, cat_*. */
    fun featuresOf(hour: Int, dayOfWeek: Int, category: PlaceCategory): DoubleArray =
        DoubleArray(3 + categories.size).also { x ->
            x[0] = hour.toDouble()
            x[1] = dayOfWeek.toDouble()
            x[2] = if (dayOfWeek >= 6) 1.0 else 0.0
            val c = categories.indexOf(category.name)
            if (c >= 0) x[3 + c] = 1.0
        }

    fun predictRaw(x: DoubleArray): Double = trees.sumOf { it.predict(x) } / trees.size

    override fun baseScore(place: Place, now: LocalDateTime): Int? =
        if (now.hour in hours) predictRaw(featuresOf(now.hour, now.dayOfWeek.value, place.category)).roundToInt().coerceIn(0, 100)
        else null

    override fun applyTo(place: Place, now: LocalDateTime): Place {
        val dow = now.dayOfWeek.value
        val nowHour = now.hour
        val base = hours.associateWith { h -> predictRaw(featuresOf(h, dow, place.category)) }
        // Skor terkini hanya dipercaya jika masih segar (≤ 60 menit), tempat sedang buka,
        // dan jam sekarang dalam rentang model.
        val anchor = base[nowHour]?.takeIf { usesLiveScore(place, nowHour) }?.let { place.score - it } ?: 0.0
        val forecast = hours.map { h ->
            val k = h - nowHour
            val v = when {
                k < 0 -> base.getValue(h)
                k == 0 && anchor != 0.0 -> place.score.toDouble()
                else -> base.getValue(h) + phi.pow(k) * anchor
            }
            ForecastPoint(h, v.roundToInt().coerceIn(0, 100))
        }
        return place.copy(forecast = forecast, forecastByModel = true)
    }

    fun maxSelfTestError(vectors: List<Pair<DoubleArray, Double>>): Double =
        vectors.maxOfOrNull { (x, y) -> kotlin.math.abs(predictRaw(x) - y) } ?: 0.0

    companion object {
        const val FRESH_MINUTES = 60

        fun usesLiveScore(place: Place, nowHour: Int): Boolean {
            val open = BestTimeFinder.openRange(place.openHours)
            return place.updatedMinutesAgo <= FRESH_MINUTES && (open == null || nowHour in open)
        }
    }
}

/** Cadangan bila model gagal dimuat: profil contoh bawaan tempat (SeedData). */
class ProfileForecaster : CrowdForecaster {
    override val info = ModelInfo(source = PredictionSource.RULES, name = "Profil contoh")
    override fun applyTo(place: Place, now: LocalDateTime): Place = place
    override fun baseScore(place: Place, now: LocalDateTime): Int? = place.forecast.firstOrNull { it.hour == now.hour }?.score
}

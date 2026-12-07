package com.antrianlive.app.ai

import com.antrianlive.app.domain.CrowdLevel
import com.antrianlive.app.domain.CrowdPrediction
import com.antrianlive.app.domain.CrowdScoring
import com.antrianlive.app.domain.ModelInfo
import com.antrianlive.app.domain.PredictionSource
import com.antrianlive.app.domain.WindowFeatures
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.roundToInt

/** AI 1: klasifikasi keramaian (Sepi / Sedang / Ramai) dari satu jendela fitur sensor. */
interface CrowdClassifier {
    val info: ModelInfo
    fun predict(f: WindowFeatures): CrowdPrediction
}

/**
 * Regresi logistik multinomial hasil latihan di Python (ml/train_classifier.py), dijalankan dengan Kotlin murni.
 * Langkah: fitur mentah -> log1p(accelVar) -> standardisasi -> logit per kelas -> softmax.
 * Harus identik dengan ml/common.py feature_matrix().
 */
class LogisticCrowdClassifier(
    private val classes: List<CrowdLevel>,
    private val mean: DoubleArray,
    private val scale: DoubleArray,
    private val coef: Array<DoubleArray>,
    private val intercept: DoubleArray,
    private val classScore: Map<CrowdLevel, Int>,
    override val info: ModelInfo,
) : CrowdClassifier {

    init {
        require(classes.size == coef.size && classes.size == intercept.size) { "Jumlah kelas tidak cocok" }
        require(coef.all { it.size == FEATURE_COUNT } && mean.size == FEATURE_COUNT && scale.size == FEATURE_COUNT) {
            "Jumlah fitur tidak cocok"
        }
    }

    /** Input mentah: dbMean, dbStd, dbMax, dbP90, accelVar (urutan sama dengan rawFeatures di JSON). */
    fun probabilities(raw: DoubleArray): DoubleArray {
        val z = standardize(raw)
        val logits = DoubleArray(classes.size) { k -> intercept[k] + coef[k].indices.sumOf { j -> coef[k][j] * z[j] } }
        val max = logits.max()
        val exps = logits.map { exp(it - max) }
        val sum = exps.sum()
        return DoubleArray(classes.size) { exps[it] / sum }
    }

    override fun predict(f: WindowFeatures): CrowdPrediction {
        val raw = rawOf(f)
        val p = probabilities(raw)
        val k = p.indices.maxBy { p[it] }
        val level = classes[k]
        val score = classes.indices.sumOf { p[it] * (classScore[classes[it]] ?: 50) }.roundToInt().coerceIn(0, 100)
        return CrowdPrediction(
            level = level,
            score = score,
            confidence = p[k].toFloat(),
            probabilities = classes.indices.associate { classes[it] to p[it].toFloat() },
            reasons = explain(k, standardize(raw), f),
            source = PredictionSource.MODEL,
        )
    }

    private fun standardize(raw: DoubleArray): DoubleArray {
        val x = raw.copyOf()
        x[ACCEL_INDEX] = ln(1.0 + x[ACCEL_INDEX].coerceAtLeast(0.0))
        return DoubleArray(FEATURE_COUNT) { (x[it] - mean[it]) / scale[it] }
    }

    /** Alasan = fitur dengan kontribusi (bobot x nilai terstandar) terbesar ke kelas terpilih. */
    private fun explain(k: Int, z: DoubleArray, f: WindowFeatures): List<String> =
        z.indices
            .map { j -> j to coef[k][j] * z[j] }
            .filter { it.second > 0.15 }
            .sortedByDescending { it.second }
            .take(2)
            .map { (j, _) -> phrase(j, z[j] > 0, f) }
            .ifEmpty { listOf("pola suara dan gerak mirip kondisi ${classes[k].label.lowercase()}") }

    private fun phrase(feature: Int, high: Boolean, f: WindowFeatures): String = when (feature) {
        0 -> if (high) "suara bising (rata-rata ${f.dbMean.roundToInt()} dB)" else "suara tenang (rata-rata ${f.dbMean.roundToInt()} dB)"
        1 -> if (high) "suara naik-turun" else "suara stabil"
        2 -> if (high) "ada suara keras (puncak ${f.dbMax.roundToInt()} dB)" else "tanpa suara keras"
        3 -> if (high) "sering bising (${f.dbP90.roundToInt()} dB)" else "jarang bising"
        else -> if (high) "banyak gerak / mengantri" else "kamu cenderung diam"
    }

    /** Selisih terbesar antara probabilitas Kotlin dan Python pada vektor uji (harus ~0). */
    fun maxSelfTestError(vectors: List<Pair<DoubleArray, DoubleArray>>): Double =
        vectors.maxOfOrNull { (x, expected) ->
            val p = probabilities(x)
            p.indices.maxOf { abs(p[it] - expected[it]) }
        } ?: 0.0

    companion object {
        const val FEATURE_COUNT = 5
        private const val ACCEL_INDEX = 4

        fun rawOf(f: WindowFeatures) = doubleArrayOf(
            f.dbMean.toDouble(), f.dbStd.toDouble(), f.dbMax.toDouble(), f.dbP90.toDouble(), f.accelVar.toDouble(),
        )
    }
}

/** Cadangan bila model gagal dimuat: skor aturan lama, tanpa probabilitas. */
class RuleCrowdClassifier : CrowdClassifier {
    override val info = ModelInfo(source = PredictionSource.RULES, name = "Aturan cadangan")

    override fun predict(f: WindowFeatures): CrowdPrediction {
        val score = CrowdScoring.scoreOf(f.dbMean, f.activity)
        val level = CrowdLevel.fromScore(score)
        return CrowdPrediction(
            level = level,
            score = score,
            confidence = null,
            probabilities = emptyMap(),
            reasons = listOf("rata-rata ${f.dbMean.roundToInt()} dB, ${f.activity.label.lowercase()}"),
            source = PredictionSource.RULES,
        )
    }
}

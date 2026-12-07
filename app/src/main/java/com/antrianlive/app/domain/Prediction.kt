package com.antrianlive.app.domain

enum class PredictionSource { MODEL, RULES }

/** Hasil klasifikasi keramaian satu jendela sensor. */
data class CrowdPrediction(
    val level: CrowdLevel,
    /** Skor 0..100 (rata-rata berbobot probabilitas: Sepi 15, Sedang 50, Ramai 85). */
    val score: Int,
    /** Probabilitas kelas terpilih 0..1. null jika berasal dari aturan (tidak punya probabilitas). */
    val confidence: Float?,
    val probabilities: Map<CrowdLevel, Float>,
    /** Alasan singkat dalam Bahasa Indonesia, fitur paling berpengaruh lebih dulu. */
    val reasons: List<String>,
    val source: PredictionSource,
)

/** Keterangan model yang sedang dipakai, untuk ditampilkan jujur di UI dan slide. */
data class ModelInfo(
    val source: PredictionSource,
    val name: String,
    /** "synthetic" | "real" | "mixed" | null */
    val dataSource: String? = null,
    val accuracy: Float? = null,
    val baselineAccuracy: Float? = null,
    val testWindows: Int? = null,
    val trainedAt: String? = null,
    /** Galat rata-rata model prediksi per jam (skala skor 0..100) dan pembandingnya. */
    val mae: Float? = null,
    val baselineMae: Float? = null,
)

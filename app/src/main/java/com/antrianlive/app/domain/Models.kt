package com.antrianlive.app.domain

enum class CrowdLevel(val label: String) {
    QUIET("Sepi"),
    MODERATE("Sedang"),
    BUSY("Ramai"),
    UNKNOWN("Belum ada data");

    companion object {
        fun fromScore(score: Int?): CrowdLevel = when {
            score == null -> UNKNOWN
            score < 35 -> QUIET
            score < 70 -> MODERATE
            else -> BUSY
        }
    }
}

enum class PlaceCategory(val label: String) {
    CANTEEN("Kantin"),
    LIBRARY("Perpustakaan"),
    LOBBY("Lobi"),
    PARKING("Parkir"),
}

enum class ActivityState(val label: String) {
    STILL("Diam"),
    QUEUEING("Mengantri"),
    WALKING("Berjalan"),
    UNKNOWN("Belum terdeteksi"),
}

/** Skor keramaian 0..100 untuk satu jam (07..21). */
data class ForecastPoint(val hour: Int, val score: Int)

data class Place(
    val id: String,
    val name: String,
    val category: PlaceCategory,
    val latitude: Double,
    val longitude: Double,
    /** Radius geofence (meter). Pengguna dianggap "berada di tempat" jika jaraknya <= radius. */
    val radiusM: Float,
    val openHours: String,
    /** Skor keramaian saat ini 0..100. */
    val score: Int,
    val contributors: Int,
    val updatedMinutesAgo: Int,
    val forecast: List<ForecastPoint>,
    /** true jika [forecast] berasal dari model AI (M3), false jika masih profil contoh. */
    val forecastByModel: Boolean = false,
    /** Diisi saat ditampilkan (bergantung jam sekarang): sedang buka? */
    val isOpen: Boolean = true,
    /** Jam paling sepi dari sekarang s.d. tutup menurut prediksi AI; null jika sudah tutup / belum ada prediksi. */
    val bestHour: Int? = null,
) {
    val level: CrowdLevel get() = CrowdLevel.fromScore(score)
}

/** Satu paket data dari sensor pengguna yang sedang berada di sebuah tempat. */
data class CrowdSample(
    val placeId: String,
    val noiseDb: Float,
    val activity: ActivityState,
    val timestampMs: Long,
    /** Skor dari model AI (M2). null = hitung dengan aturan CrowdScoring. */
    val score: Int? = null,
)

/** Nilai terkini dari 3 sensor (GPS, accelerometer, mikrofon). */
data class SensorSnapshot(
    val latitude: Double? = null,
    val longitude: Double? = null,
    val accuracyM: Float? = null,
    val activity: ActivityState = ActivityState.UNKNOWN,
    /** Variansi magnitudo percepatan (m/s²)² pada jendela ~2 detik terakhir. */
    val accelVariance: Float? = null,
    val noiseDb: Float? = null,
    /** Sensor proximity: true = layar atas tertutup (HP di saku/tas). null = belum ada bacaan. */
    val proximityCovered: Boolean? = null,
)

/** Hasil satu jendela accelerometer (~2 detik). */
data class MotionReading(val variance: Float, val activity: ActivityState)

/** [source] = asal jawaban asisten (mis. "Gemini" atau "Mode offline"), null untuk pesan pengguna. */
data class ChatMessage(val fromUser: Boolean, val text: String, val source: String? = null)

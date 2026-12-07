package com.antrianlive.app.ai

import com.antrianlive.app.domain.BestTime
import com.antrianlive.app.domain.BestTimeFinder
import com.antrianlive.app.domain.CrowdLevel
import com.antrianlive.app.domain.ModelInfo
import com.antrianlive.app.domain.Place
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDateTime

/**
 * Data aplikasi yang boleh dipakai asisten untuk menjawab. Semua angka berasal dari model sendiri (M2, M3):
 * Gemini hanya merangkai jawaban, BUKAN sumber data keramaian.
 */
data class AssistantContext(
    val now: LocalDateTime,
    /** Tempat yang [Place.forecast]-nya sudah diisi model prediksi per jam. */
    val places: List<Place>,
    val classifier: ModelInfo,
    val forecaster: ModelInfo,
) {
    fun bestTime(place: Place): BestTime = BestTimeFinder.find(place.forecast, now.hour, place.openHours)

    fun isOpenNow(place: Place): Boolean = BestTimeFinder.openRange(place.openHours)?.let { now.hour in it } ?: true

    /** JSON ringkas (hemat token) yang dikirim sebagai konteks ke Gemini. */
    fun toJson(): String {
        val root = JSONObject()
        root.put("waktuSekarang", "%s %02d.%02d".format(DAYS[now.dayOfWeek.value - 1], now.hour, now.minute))
        root.put("skalaSkor", "0-100; <35 Sepi, 35-69 Sedang, >=70 Ramai")
        root.put("model", JSONObject().apply {
            put("klasifikasiSensor", modelText(classifier, accuracy = true))
            put("prediksiPerJam", modelText(forecaster, accuracy = false))
        })
        root.put("tempat", JSONArray().apply {
            places.forEach { p ->
                put(JSONObject().apply {
                    put("nama", p.name)
                    put("kategori", p.category.label)
                    put("jamBuka", p.openHours)
                    put("bukaSekarang", isOpenNow(p))
                    put("skorSekarang", p.score)
                    put("level", p.level.label)
                    put("kontributor", p.contributors)
                    put("diperbaruiMenitLalu", p.updatedMinutesAgo)
                    put("prediksiJamKeDepan", JSONObject().apply {
                        p.forecast.filter { it.hour > now.hour }.take(6).forEach { f ->
                            put("%02d".format(f.hour), "${f.score} ${CrowdLevel.fromScore(f.score).label}")
                        }
                    })
                    put("waktuTerbaikHariIni", when (val b = bestTime(p)) {
                        is BestTime.At -> if (b.isNow) "sekarang" else "%02d.00 (skor %d)".format(b.point.hour, b.point.score)
                        BestTime.ClosedToday -> "sudah tutup"
                        BestTime.BeyondForecast -> "masih buka, tapi di luar jam prediksi (07-21)"
                    })
                })
            }
        })
        return root.toString()
    }

    private fun modelText(info: ModelInfo, accuracy: Boolean): String = buildString {
        append(info.name)
        if (accuracy) info.accuracy?.let { append(", akurasi uji ${(it * 100).toInt()}%") }
        else info.mae?.let { append(", galat rata-rata ±${it.toInt()} poin") }
        if (info.dataSource != "real") append(", dilatih dengan data dummy")
    }

    companion object {
        private val DAYS = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")
    }
}

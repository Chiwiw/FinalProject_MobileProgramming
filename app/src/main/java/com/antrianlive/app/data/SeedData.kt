package com.antrianlive.app.data

import com.antrianlive.app.domain.ForecastPoint
import com.antrianlive.app.domain.Place
import com.antrianlive.app.domain.PlaceCategory
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Tempat demo di kampus ITS Sukolilo. Koordinat dari OpenStreetMap (Nominatim).
 * Parkir Motor Teknik Elektro belum bernama di OSM: titiknya di sisi kiri (barat) Jalan Teknik Industri,
 * tepat setelah belok kiri dari Jalan Teknik Mesin (belokan sesudah arah Tower 2 / Titik Nol ITS).
 * Skor & kontributor di bawah hanya cadangan: saat app jalan, skor awal diambil dari model prediksi (AppContainer).
 * Profil jam di bawah dipakai hanya jika model prediksi gagal dimuat.
 */
object SeedData {
    /** Profil keramaian per jam (07..21) dari beberapa puncak (jam, skor). */
    private fun forecastOf(vararg peaks: Pair<Int, Int>): List<ForecastPoint> =
        (7..21).map { h ->
            val v = peaks.maxOf { (ph, ps) -> ps * exp(-((h - ph).toDouble().pow(2)) / (2 * 1.6 * 1.6)) }
            ForecastPoint(h, (v + 8).roundToInt().coerceIn(0, 100))
        }

    val places: List<Place> = listOf(
        Place(
            id = "kantin-biologi", name = "Kantin Biologi",
            category = PlaceCategory.CANTEEN, latitude = -7.2857002, longitude = 112.7942749, radiusM = 50f,
            openHours = "07.00–17.00", score = 82, contributors = 7, updatedMinutesAgo = 2,
            forecast = forecastOf(12 to 90, 18 to 55),
        ),
        Place(
            id = "perpustakaan", name = "Perpustakaan",
            category = PlaceCategory.LIBRARY, latitude = -7.2816154, longitude = 112.7954749, radiusM = 80f,
            openHours = "07.30–20.00", score = 48, contributors = 4, updatedMinutesAgo = 6,
            forecast = forecastOf(10 to 60, 15 to 85),
        ),
        Place(
            id = "lobby-tower2", name = "Lobby Tower 2 ITS",
            category = PlaceCategory.LOBBY, latitude = -7.2852456, longitude = 112.7953424, radiusM = 50f,
            openHours = "06.00–21.00", score = 22, contributors = 2, updatedMinutesAgo = 11,
            forecast = forecastOf(9 to 70, 13 to 80),
        ),
        Place(
            id = "parkir-motor-elektro", name = "Parkir Motor Teknik Elektro",
            category = PlaceCategory.PARKING, latitude = -7.2852000, longitude = 112.7968300, radiusM = 50f,
            openHours = "06.00–21.00", score = 65, contributors = 5, updatedMinutesAgo = 4,
            forecast = forecastOf(8 to 90, 16 to 70),
        ),
        Place(
            id = "kantin-pusat", name = "Kantin Pusat",
            category = PlaceCategory.CANTEEN, latitude = -7.2838362, longitude = 112.7941114, radiusM = 70f,
            openHours = "07.00–16.00", score = 31, contributors = 3, updatedMinutesAgo = 9,
            forecast = forecastOf(12 to 85, 17 to 45),
        ),
    )
}

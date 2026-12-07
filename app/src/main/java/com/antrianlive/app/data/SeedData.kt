package com.antrianlive.app.data

import com.antrianlive.app.domain.ForecastPoint
import com.antrianlive.app.domain.Place
import com.antrianlive.app.domain.PlaceCategory
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Data contoh sekitar kampus ITS Sukolilo.
 * TODO(user): koordinat di bawah hanya perkiraan. Ganti dengan koordinat asli
 * (tekan lama di Google Maps -> salin lat,lng) dan nama tempat yang kamu pakai saat demo.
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
            id = "kantin-informatika", name = "Kantin Teknik Informatika",
            category = PlaceCategory.CANTEEN, latitude = -7.2821, longitude = 112.7950, radiusM = 60f,
            openHours = "07.00–17.00", score = 82, contributors = 7, updatedMinutesAgo = 2,
            forecast = forecastOf(12 to 90, 18 to 55),
        ),
        Place(
            id = "perpustakaan", name = "Perpustakaan Pusat",
            category = PlaceCategory.LIBRARY, latitude = -7.2815, longitude = 112.7960, radiusM = 80f,
            openHours = "07.30–20.00", score = 48, contributors = 4, updatedMinutesAgo = 6,
            forecast = forecastOf(10 to 60, 15 to 85),
        ),
        Place(
            id = "fotokopi", name = "Fotokopi & Print Center",
            category = PlaceCategory.PRINT, latitude = -7.2826, longitude = 112.7944, radiusM = 40f,
            openHours = "08.00–18.00", score = 22, contributors = 2, updatedMinutesAgo = 11,
            forecast = forecastOf(9 to 70, 16 to 80),
        ),
        Place(
            id = "parkir-motor", name = "Parkiran Motor Informatika",
            category = PlaceCategory.PARKING, latitude = -7.2829, longitude = 112.7953, radiusM = 70f,
            openHours = "06.00–21.00", score = 65, contributors = 5, updatedMinutesAgo = 4,
            forecast = forecastOf(8 to 90, 16 to 70),
        ),
        Place(
            id = "kantin-pusat", name = "Kantin Pusat",
            category = PlaceCategory.CANTEEN, latitude = -7.2811, longitude = 112.7942, radiusM = 70f,
            openHours = "07.00–16.00", score = 31, contributors = 3, updatedMinutesAgo = 9,
            forecast = forecastOf(12 to 85, 17 to 45),
        ),
    )
}

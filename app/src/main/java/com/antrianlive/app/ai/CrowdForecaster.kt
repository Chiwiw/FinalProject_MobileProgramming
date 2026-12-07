package com.antrianlive.app.ai

import com.antrianlive.app.domain.ForecastPoint
import com.antrianlive.app.domain.Place

/**
 * Prediksi keramaian. VERSI AWAL: memakai profil per jam yang sudah ada di Place.
 * M6: ganti dengan model sungguhan (regresi / Random Forest hasil latihan di Python,
 * diekspor ke tabel atau TFLite) memakai fitur: jam, hari, kalender akademik, skor terkini.
 */
object CrowdForecaster {
    fun bestHour(place: Place, fromHour: Int): ForecastPoint? =
        place.forecast.filter { it.hour >= fromHour }.minByOrNull { it.score }
}

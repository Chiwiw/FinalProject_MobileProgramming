package com.antrianlive.app.ai

import com.antrianlive.app.domain.BestTime
import com.antrianlive.app.domain.BestTimeFinder
import com.antrianlive.app.domain.CrowdLevel
import com.antrianlive.app.domain.ForecastPoint
import com.antrianlive.app.domain.ModelInfo
import com.antrianlive.app.domain.Place
import com.antrianlive.app.domain.PlaceCategory
import com.antrianlive.app.domain.PredictionSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class ForecastLogicTest {
    /** Pohon tunggal: jam <= 11.5 -> 20, selain itu -> 60. */
    private val forest = ForestForecaster(
        trees = listOf(
            RegressionTree(
                left = intArrayOf(1, -1, -1),
                right = intArrayOf(2, -1, -1),
                feature = intArrayOf(0, -2, -2),
                threshold = doubleArrayOf(11.5, -2.0, -2.0),
                value = doubleArrayOf(40.0, 20.0, 60.0),
            ),
        ),
        phi = 0.5,
        categories = listOf("CANTEEN", "LIBRARY", "LOBBY", "PARKING"),
        hours = 7..21,
        info = ModelInfo(source = PredictionSource.MODEL, name = "test"),
    )

    private fun place(score: Int, minutesAgo: Int, hours: String = "07.00–17.00") = Place(
        id = "p", name = "P", category = PlaceCategory.CANTEEN, latitude = 0.0, longitude = 0.0,
        radiusM = 50f, openHours = hours, score = score, contributors = 1,
        updatedMinutesAgo = minutesAgo, forecast = emptyList(),
    )

    private val tenAm = LocalDateTime.of(2026, 12, 8, 10, 15) // Selasa

    @Test fun liveScoreCorrectionDecaysWithHorizon() {
        val f = forest.applyTo(place(score = 50, minutesAgo = 5), tenAm).forecast.associate { it.hour to it.score }
        assertEquals(50, f[10]) // jam sekarang = skor terkini
        assertEquals(35, f[11]) // 20 + 0.5 * 30
        assertEquals(68, f[12]) // 60 + 0.25 * 30 = 67.5 -> 68
        assertEquals(20, f[9]) // jam lalu tidak dikoreksi
    }

    @Test fun staleOrClosedScoreIsIgnored() {
        val stale = forest.applyTo(place(score = 90, minutesAgo = 120), tenAm).forecast.first { it.hour == 10 }
        assertEquals(20, stale.score)
        val closed = forest.applyTo(place(score = 90, minutesAgo = 1, hours = "12.00–17.00"), tenAm).forecast.first { it.hour == 10 }
        assertEquals(20, closed.score)
    }

    @Test fun openRangeParsesHalfHours() {
        assertEquals(8..19, BestTimeFinder.openRange("07.30–20.00"))
        assertEquals(7..16, BestTimeFinder.openRange("07.00–17.00"))
        assertEquals(null, BestTimeFinder.openRange("24 jam"))
    }

    @Test fun bestTimeOnlyLooksAheadWithinOpeningHours() {
        val fc = listOf(7 to 5, 10 to 50, 11 to 30, 12 to 80, 18 to 1).map { (h, s) -> ForecastPoint(h, s) }
        val best = BestTimeFinder.find(fc, nowHour = 10, openHours = "07.00–17.00")
        assertTrue(best is BestTime.At && best.point.hour == 11 && !best.isNow)
        assertEquals(BestTime.ClosedToday, BestTimeFinder.find(fc, nowHour = 17, openHours = "07.00–17.00"))
        assertEquals(BestTime.BeyondForecast, BestTimeFinder.find(fc, nowHour = 22, openHours = "24 jam"))
        assertTrue(BestTimeFinder.isOpen("24 jam", 2))
        assertEquals(CrowdLevel.QUIET, CrowdLevel.fromScore(30))
    }
}

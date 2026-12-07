package com.antrianlive.app.domain

/** Rekomendasi waktu berkunjung dari prediksi per jam, dengan memperhatikan jam buka. */
sealed interface BestTime {
    /** [point] = jam dengan prediksi paling sepi dari sekarang sampai tutup. [isNow] = sekarang sudah yang terbaik. */
    data class At(val point: ForecastPoint, val isNow: Boolean) : BestTime
    data object ClosedToday : BestTime
    /** Masih buka (mis. 24 jam), tapi jam prediksi model (07–21) sudah lewat. */
    data object BeyondForecast : BestTime
}

object BestTimeFinder {
    /** Jam buka "07.30–20.00" -> (7, 19): jam penuh yang masih buka. null jika format tidak dikenali. */
    fun openRange(openHours: String): IntRange? {
        val m = Regex("""(\d{1,2})[.:](\d{2})\s*[–-]\s*(\d{1,2})[.:](\d{2})""").find(openHours) ?: return null
        val (oh, om, ch, cm) = m.destructured
        val first = oh.toInt() + if (om.toInt() > 0) 1 else 0
        val last = ch.toInt() - if (cm.toInt() == 0) 1 else 0
        return if (first <= last) first..last else null
    }

    /** Format jam tidak dikenali dianggap selalu buka. */
    fun isOpen(openHours: String, hour: Int): Boolean = openRange(openHours)?.let { hour in it } ?: true

    fun find(forecast: List<ForecastPoint>, nowHour: Int, openHours: String): BestTime {
        val open = openRange(openHours)
        val candidates = forecast.filter { it.hour >= nowHour && (open == null || it.hour in open) }
        val best = candidates.minByOrNull { it.score }
            ?: return if (isOpen(openHours, nowHour)) BestTime.BeyondForecast else BestTime.ClosedToday
        return BestTime.At(best, isNow = best.hour == nowHour)
    }
}

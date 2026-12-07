package com.antrianlive.app.ai

import com.antrianlive.app.domain.Place
import com.antrianlive.app.domain.PlaceCategory
import kotlinx.coroutines.delay

interface AssistantClient {
    suspend fun ask(question: String, places: List<Place>): String
}

/**
 * Asisten berbasis aturan supaya UI chat bisa jalan tanpa API key.
 * M6: buat GeminiAssistant yang mengirim data tempat (JSON ringkas) sebagai konteks.
 */
class RuleBasedAssistant : AssistantClient {
    override suspend fun ask(question: String, places: List<Place>): String {
        delay(700)
        val q = question.lowercase()
        val category = when {
            "kantin" in q || "makan" in q -> PlaceCategory.CANTEEN
            "perpus" in q || "belajar" in q -> PlaceCategory.LIBRARY
            "lobi" in q || "lobby" in q || "tower" in q -> PlaceCategory.LOBBY
            "parkir" in q -> PlaceCategory.PARKING
            else -> null
        }
        val best = places.filter { category == null || it.category == category }.minByOrNull { it.score }
            ?: return "Aku belum punya data untuk itu. Coba kontribusi dulu ya."
        return "Saat ini ${best.name} paling lega: ${best.level.label} (skor ${best.score}/100), " +
            "berdasarkan ${best.contributors} kontributor. Buka halaman detail untuk melihat jam terbaik hari ini."
    }
}

package com.antrianlive.app.ai

import android.util.Log
import com.antrianlive.app.domain.BestTime
import com.antrianlive.app.domain.ChatMessage
import com.antrianlive.app.domain.PlaceCategory

/** Jawaban asisten + asal jawabannya (ditampilkan kecil di bawah gelembung chat). */
data class AssistantReply(val text: String, val source: String)

interface AssistantClient {
    suspend fun ask(question: String, context: AssistantContext, history: List<ChatMessage>): AssistantReply
}

/**
 * Coba Gemini dulu. Tanpa key / offline / kuota habis / error -> jawaban berbasis aturan,
 * supaya asisten tetap menjawab saat demo tanpa internet.
 */
class AssistantRouter(
    private val gemini: AssistantClient?,
    private val fallback: AssistantClient,
) : AssistantClient {
    override suspend fun ask(question: String, context: AssistantContext, history: List<ChatMessage>): AssistantReply {
        val g = gemini ?: return fallback.ask(question, context, history)
            .let { it.copy(source = "${it.source} · API key belum diisi") }
        return runCatching { g.ask(question, context, history) }.getOrElse { e ->
            Log.w("Assistant", "Gemini gagal, pakai mode offline", e)
            val why = (e as? GeminiException)?.userReason ?: "tidak terhubung ke internet"
            fallback.ask(question, context, history).let { it.copy(source = "${it.source} · $why") }
        }
    }
}

/** Asisten berbasis aturan: memakai data & prediksi yang sama, tanpa internet. */
class RuleBasedAssistant : AssistantClient {
    override suspend fun ask(question: String, context: AssistantContext, history: List<ChatMessage>): AssistantReply {
        val q = question.lowercase()
        val category = when {
            "kantin" in q || "makan" in q -> PlaceCategory.CANTEEN
            "perpus" in q || "belajar" in q -> PlaceCategory.LIBRARY
            "lobi" in q || "lobby" in q || "tower" in q -> PlaceCategory.LOBBY
            "parkir" in q || "motor" in q -> PlaceCategory.PARKING
            else -> null
        }
        val candidates = context.places.filter { category == null || it.category == category }
        val open = candidates.filter { context.isOpenNow(it) }
        val best = (open.ifEmpty { candidates }).minByOrNull { it.score }
            ?: return AssistantReply("Aku belum punya data untuk itu. Coba kontribusi dulu ya.", SOURCE)
        val text = buildString {
            if (open.isEmpty()) append("Semua ${category?.label?.lowercase() ?: "tempat"} yang aku tahu sedang tutup. ")
            append("${best.name}: ${best.level.label} (skor ${best.score}/100, ${best.contributors} kontributor).")
            when (val b = context.bestTime(best)) {
                is BestTime.At -> append(
                    if (b.isNow) " Sekarang sudah waktu terbaik hari ini."
                    else " Prediksi paling lega hari ini sekitar %02d.00 (skor %d).".format(b.point.hour, b.point.score),
                )
                BestTime.ClosedToday -> if (open.isNotEmpty()) append(" Sebentar lagi tutup, jadi cepat ya.")
                BestTime.BeyondForecast -> append(" Tempat ini buka 24 jam; prediksi per jam tersedia lagi besok mulai 07.00.")
            }
        }
        return AssistantReply(text, SOURCE)
    }

    companion object {
        const val SOURCE = "Mode offline (aturan)"
    }
}

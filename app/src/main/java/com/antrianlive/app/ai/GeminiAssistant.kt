package com.antrianlive.app.ai

import com.antrianlive.app.domain.ChatMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Error Gemini dengan alasan singkat yang boleh ditampilkan ke pengguna. */
class GeminiException(val userReason: String, message: String, val retryable: Boolean) : Exception(message)

/**
 * AI 3 (M4): asisten Gemini lewat REST API (HttpURLConnection + org.json, tanpa dependency tambahan).
 * Gemini diberi data aplikasi (hasil model M2/M3) sebagai konteks dan diminta menjawab HANYA dari data itu.
 * Yang dikirim: pertanyaan + ringkasan tempat. TIDAK ada lokasi pengguna, audio, atau identitas.
 */
class GeminiAssistant(
    private val apiKey: String,
    /** Dicoba berurutan; model berikutnya dipakai bila model sebelumnya sibuk (503/429). */
    private val models: List<String>,
) : AssistantClient {

    override suspend fun ask(question: String, context: AssistantContext, history: List<ChatMessage>): AssistantReply =
        withTimeoutOrNull(TOTAL_TIMEOUT_MS) { askAllModels(question, context, history) }
            ?: throw GeminiException("Gemini terlalu lama menjawab", "timeout", retryable = false)

    private suspend fun askAllModels(question: String, context: AssistantContext, history: List<ChatMessage>): AssistantReply =
        withContext(Dispatchers.IO) {
            val body = requestBody(question, context, history).toString()
            var last: GeminiException? = null
            // Putaran ke-2 hanya jika semua model sibuk: jeda singkat lalu coba sekali lagi.
            for (round in 0 until 2) {
                if (round > 0) delay(RETRY_DELAY_MS)
                for (model in models) {
                    try {
                        return@withContext AssistantReply(call(model, body), "Gemini · $model")
                    } catch (e: GeminiException) {
                        last = e
                        if (!e.retryable) throw e
                    }
                }
            }
            throw last ?: GeminiException("model tidak tersedia", "Tidak ada model", false)
        }

    private fun requestBody(question: String, context: AssistantContext, history: List<ChatMessage>): JSONObject {
        val contents = JSONArray()
        // Riwayat singkat (maks 6 pesan terakhir) supaya pertanyaan lanjutan ("kalau yang itu?") dipahami.
        history.takeLast(MAX_HISTORY).dropWhile { !it.fromUser }.forEach { m ->
            contents.put(content(if (m.fromUser) "user" else "model", m.text))
        }
        contents.put(content("user", question))
        return JSONObject()
            .put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemPrompt(context)))))
            .put("contents", contents)
            .put(
                "generationConfig",
                JSONObject()
                    .put("temperature", 0.3)
                    .put("maxOutputTokens", 2048)
                    // Jawaban pendek tidak butuh "berpikir" panjang: lebih cepat & token tidak habis untuk thinking.
                    .put("thinkingConfig", JSONObject().put("thinkingLevel", "minimal")),
            )
    }

    private fun content(role: String, text: String) =
        JSONObject().put("role", role).put("parts", JSONArray().put(JSONObject().put("text", text)))

    private fun call(model: String, body: String): String {
        val conn = (URL("$BASE/$model:generateContent").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 8_000
            readTimeout = 25_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("x-goog-api-key", apiKey) // di header, bukan di URL, agar tidak tercatat di log
        }
        try {
            conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            if (code != 200) {
                val err = conn.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty().take(300)
                throw when (code) {
                    429 -> GeminiException("kuota Gemini habis", "429 $err", retryable = true)
                    500, 502, 503, 504 -> GeminiException("server Gemini sibuk", "$code $err", retryable = true)
                    401, 403 -> GeminiException("API key tidak valid", "$code $err", retryable = false)
                    // 400 bisa karena key salah (berhenti) atau model tidak mendukung suatu opsi (coba model lain).
                    400 -> if ("API key" in err || "API_KEY" in err) GeminiException("API key tidak valid", "$code $err", retryable = false)
                    else GeminiException("permintaan ditolak Gemini", "$code $err", retryable = true)
                    404 -> GeminiException("model tidak tersedia", "404 $err", retryable = true)
                    else -> GeminiException("Gemini error $code", "$code $err", retryable = false)
                }
            }
            val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
            val candidate = json.optJSONArray("candidates")?.optJSONObject(0)
            val parts = candidate?.optJSONObject("content")?.optJSONArray("parts")
            var text = parts?.let { p ->
                (0 until p.length()).map { p.getJSONObject(it) }
                    .filter { !it.optBoolean("thought") }
                    .joinToString("") { it.optString("text") }
            }?.trim().orEmpty()
            if (candidate?.optString("finishReason") == "MAX_TOKENS") text = cutToLastSentence(text)
            if (text.isEmpty()) throw GeminiException("jawaban Gemini kosong", json.toString().take(300), retryable = true)
            return text
        } finally {
            conn.disconnect()
        }
    }

    companion object {
        private const val BASE = "https://generativelanguage.googleapis.com/v1beta/models"
        private const val MAX_HISTORY = 6
        private const val RETRY_DELAY_MS = 1_500L
        private const val TOTAL_TIMEOUT_MS = 30_000L

        /** Jawaban terpotong: buang kalimat terakhir yang tidak selesai. */
        fun cutToLastSentence(text: String): String {
            val end = text.lastIndexOfAny(charArrayOf('.', '!', '?'))
            return if (end > 0) text.substring(0, end + 1) else text
        }

        fun systemPrompt(context: AssistantContext): String = """
            Kamu asisten aplikasi ANTRIAN-LIVE yang membantu mahasiswa ITS memilih tempat umum di kampus yang tidak ramai.
            Aturan:
            - Jawab HANYA berdasarkan DATA di bawah. Jangan mengarang tempat, angka, atau jam yang tidak ada di data.
            - Jika pertanyaan di luar keramaian tempat-tempat ini, jawab singkat bahwa kamu hanya tahu keramaian tempat di aplikasi.
            - Bahasa Indonesia santai dan ramah, maksimal 3 kalimat, tanpa markdown/bullet.
            - Sebut angka skor/level dan jam terbaik bila relevan. Perhatikan jam buka: jangan sarankan tempat yang sedang tutup.
            - Skor sekarang berasal dari sensor pengguna (mikrofon dB, accelerometer, GPS) yang diolah model klasifikasi;
              prediksi per jam berasal dari model prediksi. Jika ditanya cara kerjanya, jelaskan singkat itu.
            DATA:
            ${context.toJson()}
        """.trimIndent()
    }
}

package com.antrianlive.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antrianlive.app.AppContainer
import com.antrianlive.app.ai.AssistantContext
import com.antrianlive.app.domain.ChatMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class AssistantViewModel(private val c: AppContainer) : ViewModel() {
    private val _messages = MutableStateFlow(
        listOf(ChatMessage(false, "Hai! Tanya aku soal keramaian kantin, perpustakaan, lobby Tower 2, atau parkiran.")),
    )
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _thinking = MutableStateFlow(false)
    val thinking: StateFlow<Boolean> = _thinking.asStateFlow()

    /** true jika key Gemini terpasang (ditampilkan sebagai keterangan di atas chat). */
    val geminiEnabled: Boolean get() = c.geminiEnabled

    fun send(text: String) {
        val q = text.trim()
        if (q.isEmpty() || _thinking.value) return
        val history = _messages.value.drop(1) // tanpa sapaan pembuka
        _messages.update { it + ChatMessage(true, q) }
        _thinking.value = true
        viewModelScope.launch {
            val msg = runCatching { c.assistant.ask(q, buildContext(), history) }
                .map { ChatMessage(false, it.text, it.source) }
                .getOrElse { ChatMessage(false, "Maaf, asisten sedang bermasalah. Coba lagi sebentar lagi.") }
            _messages.update { it + msg }
            _thinking.value = false
        }
    }

    /** Data terbaru: skor tempat + prediksi per jam dari model (M3) + info kedua model. */
    private fun buildContext(): AssistantContext {
        val now = LocalDateTime.now()
        return AssistantContext(
            now = now,
            places = c.placeRepository.places.value.map { c.crowdForecaster.applyTo(it, now) },
            classifier = c.crowdClassifier.info,
            forecaster = c.crowdForecaster.info,
        )
    }
}

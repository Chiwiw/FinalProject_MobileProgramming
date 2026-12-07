package com.antrianlive.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antrianlive.app.AppContainer
import com.antrianlive.app.domain.ChatMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AssistantViewModel(private val c: AppContainer) : ViewModel() {
    private val _messages = MutableStateFlow(
        listOf(ChatMessage(false, "Hai! Tanya aku soal keramaian kantin, perpustakaan, lobby Tower 2, atau parkiran.")),
    )
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _thinking = MutableStateFlow(false)
    val thinking: StateFlow<Boolean> = _thinking.asStateFlow()

    fun send(text: String) {
        val q = text.trim()
        if (q.isEmpty() || _thinking.value) return
        _messages.update { it + ChatMessage(true, q) }
        _thinking.value = true
        viewModelScope.launch {
            val reply = runCatching { c.assistant.ask(q, c.placeRepository.places.value) }
                .getOrElse { "Maaf, asisten sedang bermasalah. Coba lagi sebentar lagi." }
            _messages.update { it + ChatMessage(false, reply) }
            _thinking.value = false
        }
    }
}

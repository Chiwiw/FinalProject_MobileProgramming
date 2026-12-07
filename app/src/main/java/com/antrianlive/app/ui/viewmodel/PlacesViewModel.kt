package com.antrianlive.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antrianlive.app.data.PlaceRepository
import com.antrianlive.app.domain.Place
import com.antrianlive.app.domain.PlaceCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class PlacesViewModel(repo: PlaceRepository) : ViewModel() {
    private val _query = MutableStateFlow("")
    private val _category = MutableStateFlow<PlaceCategory?>(null)
    val query: StateFlow<String> = _query
    val selectedCategory: StateFlow<PlaceCategory?> = _category

    /** Semua tempat (tanpa filter), dipakai halaman detail. */
    val allPlaces: StateFlow<List<Place>> = repo.places

    /** Hasil pencarian + filter, diurutkan dari yang paling sepi. */
    val places: StateFlow<List<Place>> = combine(repo.places, _query, _category) { list, q, cat ->
        list.filter { (cat == null || it.category == cat) && it.name.contains(q.trim(), ignoreCase = true) }
            .sortedBy { it.score }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setQuery(value: String) { _query.value = value }
    fun setCategory(value: PlaceCategory?) { _category.value = value }
}

package com.antrianlive.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antrianlive.app.ai.CrowdForecaster
import com.antrianlive.app.data.PlaceRepository
import com.antrianlive.app.domain.BestTime
import com.antrianlive.app.domain.BestTimeFinder
import com.antrianlive.app.domain.ModelInfo
import com.antrianlive.app.domain.Place
import com.antrianlive.app.domain.PlaceCategory
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDateTime

class PlacesViewModel(
    repo: PlaceRepository,
    private val forecaster: CrowdForecaster,
    private val clock: () -> LocalDateTime = LocalDateTime::now,
) : ViewModel() {
    private val _query = MutableStateFlow("")
    private val _category = MutableStateFlow<PlaceCategory?>(null)
    val query: StateFlow<String> = _query
    val selectedCategory: StateFlow<PlaceCategory?> = _category
    val forecastInfo: ModelInfo get() = forecaster.info

    /** Waktu sekarang, diperbarui tiap menit agar prediksi ikut bergeser saat jam berganti. */
    private val now: Flow<LocalDateTime> = flow {
        while (true) {
            emit(clock())
            delay(60_000)
        }
    }

    /** Semua tempat dengan prediksi per jam hari ini dari model AI (dipakai detail & kontribusi). */
    val allPlaces: StateFlow<List<Place>> = combine(repo.places, now) { list, t -> list.map { enrich(it, t) } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, clock().let { t -> repo.places.value.map { enrich(it, t) } })

    /** Prediksi per jam + status buka + jam terbaik, semuanya untuk waktu [t]. */
    private fun enrich(place: Place, t: LocalDateTime): Place {
        val p = forecaster.applyTo(place, t)
        val best = BestTimeFinder.find(p.forecast, t.hour, p.openHours) as? BestTime.At
        return p.copy(isOpen = BestTimeFinder.isOpen(p.openHours, t.hour), bestHour = best?.point?.hour)
    }

    val currentHour: StateFlow<Int> = now.map { it.hour }
        .stateIn(viewModelScope, SharingStarted.Eagerly, clock().hour)

    /** Hasil pencarian + filter: yang buka dulu, lalu dari yang paling sepi. */
    val places: StateFlow<List<Place>> = combine(allPlaces, _query, _category) { list, q, cat ->
        list.filter { (cat == null || it.category == cat) && it.name.contains(q.trim(), ignoreCase = true) }
            .sortedWith(compareBy({ !it.isOpen }, { it.score }))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun bestTime(place: Place, nowHour: Int): BestTime = BestTimeFinder.find(place.forecast, nowHour, place.openHours)

    fun setQuery(value: String) { _query.value = value }
    fun setCategory(value: PlaceCategory?) { _category.value = value }
}

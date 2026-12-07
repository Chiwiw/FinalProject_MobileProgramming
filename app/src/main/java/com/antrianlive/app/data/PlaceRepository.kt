package com.antrianlive.app.data

import com.antrianlive.app.domain.CrowdSample
import com.antrianlive.app.domain.CrowdScoring
import com.antrianlive.app.domain.Place
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.roundToInt

interface PlaceRepository {
    val places: StateFlow<List<Place>>
    suspend fun submitSample(sample: CrowdSample)
}

/** Data palsu di memori supaya UI bisa dikembangkan sebelum Firebase siap (M5). */
class FakePlaceRepository : PlaceRepository {
    private val _places = MutableStateFlow(SeedData.places)
    override val places: StateFlow<List<Place>> = _places.asStateFlow()

    override suspend fun submitSample(sample: CrowdSample) {
        val s = sample.score ?: CrowdScoring.scoreOf(sample)
        _places.update { list ->
            list.map { p ->
                if (p.id == sample.placeId) {
                    p.copy(
                        score = (p.score * 0.6f + s * 0.4f).roundToInt(),
                        contributors = p.contributors + 1,
                        updatedMinutesAgo = 0,
                    )
                } else p
            }
        }
    }
}

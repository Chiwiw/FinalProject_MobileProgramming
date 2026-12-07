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

/**
 * Data di memori untuk demo (M7: diganti Firestore). [seed] sudah berisi skor awal yang masuk akal
 * untuk jam saat aplikasi dibuka (lihat AppContainer).
 */
class FakePlaceRepository(seed: List<Place> = SeedData.places) : PlaceRepository {
    private val _places = MutableStateFlow(seed)
    override val places: StateFlow<List<Place>> = _places.asStateFlow()

    override suspend fun submitSample(sample: CrowdSample) {
        val s = sample.score ?: CrowdScoring.scoreOf(sample)
        _places.update { list ->
            list.map { p ->
                if (p.id == sample.placeId) {
                    // Sampel baru diberi bobot lebih besar bila data lama sudah basi.
                    val w = if (p.updatedMinutesAgo > STALE_MINUTES) 0.8f else 0.5f
                    p.copy(
                        score = (p.score * (1 - w) + s * w).roundToInt().coerceIn(0, 100),
                        contributors = p.contributors + 1,
                        updatedMinutesAgo = 0,
                    )
                } else p
            }
        }
    }

    private companion object {
        const val STALE_MINUTES = 30
    }
}

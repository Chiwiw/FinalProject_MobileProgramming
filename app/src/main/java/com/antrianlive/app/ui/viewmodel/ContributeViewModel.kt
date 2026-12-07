package com.antrianlive.app.ui.viewmodel

import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antrianlive.app.AppContainer
import com.antrianlive.app.domain.CrowdSample
import com.antrianlive.app.domain.Place
import com.antrianlive.app.domain.SensorSnapshot
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ContributeUiState(
    val sampling: Boolean = false,
    val snapshot: SensorSnapshot = SensorSnapshot(),
    val geoPlace: Place? = null,
    val manualPlace: Place? = null,
    val submittedCount: Int = 0,
) {
    /** Tempat tujuan data: pilihan manual (mode demo) menang atas geofence GPS. */
    val target: Place? get() = manualPlace ?: geoPlace
}

class ContributeViewModel(private val c: AppContainer) : ViewModel() {
    private val _state = MutableStateFlow(ContributeUiState())
    val state: StateFlow<ContributeUiState> = _state.asStateFlow()
    private var job: Job? = null

    /** Pemanggil harus memastikan izin lokasi + mikrofon sudah diberikan. */
    fun startSampling() {
        if (job != null) return
        _state.update { it.copy(sampling = true) }
        job = viewModelScope.launch {
            launch {
                c.locationTracker.updates().collect { loc ->
                    val place = geofencePlace(loc.latitude, loc.longitude)
                    _state.update {
                        it.copy(
                            snapshot = it.snapshot.copy(latitude = loc.latitude, longitude = loc.longitude, accuracyM = loc.accuracy),
                            geoPlace = place,
                        )
                    }
                }
            }
            launch { c.motionDetector.activity().collect { a -> _state.update { it.copy(snapshot = it.snapshot.copy(activity = a)) } } }
            launch { c.noiseMeter.levels().collect { db -> _state.update { it.copy(snapshot = it.snapshot.copy(noiseDb = db)) } } }
        }
    }

    fun stopSampling() {
        job?.cancel()
        job = null
        _state.update { it.copy(sampling = false) }
    }

    /** Mode demo: pilih tempat manual saat tidak sedang berada di lokasi (mis. di rumah atau emulator). */
    fun selectManual(place: Place?) { _state.update { it.copy(manualPlace = place) } }

    fun submit() {
        val s = _state.value
        val target = s.target ?: return
        viewModelScope.launch {
            c.placeRepository.submitSample(
                CrowdSample(target.id, s.snapshot.noiseDb, s.snapshot.activity, System.currentTimeMillis()),
            )
            _state.update { it.copy(submittedCount = it.submittedCount + 1) }
        }
    }

    private fun geofencePlace(lat: Double, lng: Double): Place? {
        val out = FloatArray(1)
        return c.placeRepository.places.value
            .map { p ->
                Location.distanceBetween(lat, lng, p.latitude, p.longitude, out)
                p to out[0]
            }
            .filter { (p, d) -> d <= p.radiusM }
            .minByOrNull { it.second }
            ?.first
    }

    override fun onCleared() { stopSampling() }
}

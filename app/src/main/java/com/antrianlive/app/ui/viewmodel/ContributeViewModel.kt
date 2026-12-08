package com.antrianlive.app.ui.viewmodel

import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antrianlive.app.AppContainer
import com.antrianlive.app.ai.AnomalyFilter
import com.antrianlive.app.domain.CrowdLevel
import com.antrianlive.app.domain.CrowdPrediction
import com.antrianlive.app.domain.ModelInfo
import com.antrianlive.app.domain.CrowdSample
import com.antrianlive.app.domain.FeatureExtractor
import com.antrianlive.app.domain.MotionReading
import com.antrianlive.app.domain.Place
import com.antrianlive.app.domain.SensorSnapshot
import com.antrianlive.app.domain.WindowFeatures
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

/** Tempat terdaftar terdekat dari posisi GPS. */
data class NearestPlace(val place: Place, val distanceM: Float)

data class ContributeUiState(
    val sampling: Boolean = false,
    val snapshot: SensorSnapshot = SensorSnapshot(),
    val geoPlace: Place? = null,
    val nearest: NearestPlace? = null,
    val manualPlace: Place? = null,
    val submittedCount: Int = 0,
    // Status / error per sensor
    val locationEnabled: Boolean = true,
    val gpsError: String? = null,
    val motionError: String? = null,
    val micError: String? = null,
    val proximityError: String? = null,
    // Jendela fitur -> filter anomali -> model AI (M2)
    val windowProgress: Float = 0f,
    val lastWindow: WindowFeatures? = null,
    val prediction: CrowdPrediction? = null,
    /** Alasan penolakan jendela TERAKHIR; null jika jendela terakhir diterima. */
    val lastRejection: List<String>? = null,
    val acceptedWindows: Int = 0,
    val rejectedWindows: Int = 0,
    val modelInfo: ModelInfo? = null,
    // Perekam data latih
    val recordLabel: CrowdLevel? = null,
    val recording: Boolean = false,
    val labelCounts: Map<CrowdLevel, Int> = emptyMap(),
    val savedThisSession: Int = 0,
) {
    /** Tempat tujuan data: pilihan manual (mode demo) menang atas geofence GPS. */
    val target: Place? get() = manualPlace ?: geoPlace
    val totalRecorded: Int get() = labelCounts.values.sum()
}

class ContributeViewModel(private val c: AppContainer) : ViewModel() {
    private val _state = MutableStateFlow(ContributeUiState())
    val state: StateFlow<ContributeUiState> = _state.asStateFlow()

    private var job: Job? = null
    private var resumeOnForeground = false
    private var resumeRecordingOnForeground = false

    // Buffer jendela berjalan. Semua collector berjalan di Main, jadi tidak perlu sinkronisasi.
    private val dbBuffer = ArrayList<Float>()
    private val motionBuffer = ArrayList<MotionReading>()
    /** Status proximity dicuplik tiap 250 ms (sensor hanya melapor saat berubah). */
    private val proximityBuffer = ArrayList<Boolean>()

    private val anomalyFilter = AnomalyFilter()

    init {
        viewModelScope.launch { refreshCounts() }
        _state.update { it.copy(modelInfo = c.crowdClassifier.info) }
    }

    /** Pemanggil harus memastikan izin lokasi + mikrofon sudah diberikan. */
    fun startSampling() {
        if (job != null) return
        dbBuffer.clear()
        motionBuffer.clear()
        proximityBuffer.clear()
        _state.update {
            it.copy(
                sampling = true,
                locationEnabled = c.locationTracker.isLocationEnabled(),
                gpsError = null, motionError = null, micError = null, proximityError = null,
                snapshot = it.snapshot.copy(proximityCovered = null),
                windowProgress = 0f,
                prediction = null, lastRejection = null, acceptedWindows = 0, rejectedWindows = 0,
            )
        }
        job = viewModelScope.launch {
            launch {
                c.locationTracker.updates()
                    .catch { e -> _state.update { it.copy(gpsError = e.message ?: "GPS tidak tersedia") } }
                    .collect { loc -> onLocation(loc) }
            }
            launch {
                c.motionDetector.readings()
                    .catch { e -> _state.update { it.copy(motionError = e.message ?: "Accelerometer tidak tersedia") } }
                    .collect { r ->
                        motionBuffer.add(r)
                        _state.update { it.copy(snapshot = it.snapshot.copy(activity = r.activity, accelVariance = r.variance)) }
                    }
            }
            launch {
                c.noiseMeter.levels()
                    .catch { e -> _state.update { it.copy(micError = e.message ?: "Mikrofon tidak tersedia") } }
                    .collect { db ->
                        // Android membisukan mikrofon (nilai persis 0) saat app tertutup overlay/latar.
                        // Bacaan itu bukan kondisi nyata, jadi tidak boleh masuk jendela fitur / dataset.
                        if (db <= SILENCED_DB) return@collect
                        dbBuffer.add(db)
                        _state.update { it.copy(snapshot = it.snapshot.copy(noiseDb = db)) }
                    }
            }
            launch {
                c.proximityDetector.covered()
                    .catch { e -> _state.update { it.copy(proximityError = e.message ?: "Sensor proximity tidak tersedia") } }
                    .collect { covered -> _state.update { it.copy(snapshot = it.snapshot.copy(proximityCovered = covered)) } }
            }
            launch { runWindows() }
        }
    }

    fun stopSampling() {
        job?.cancel()
        job = null
        dbBuffer.clear()
        motionBuffer.clear()
        proximityBuffer.clear()
        _state.update { it.copy(sampling = false, recording = false, windowProgress = 0f) }
    }

    /** Aplikasi ke latar belakang: matikan sensor (privasi + baterai), ingat untuk dinyalakan lagi. */
    fun onAppBackground() {
        if (!_state.value.sampling) return
        resumeOnForeground = true
        resumeRecordingOnForeground = _state.value.recording
        stopSampling()
    }

    /** Pengguna pindah dari layar Kontribusi: matikan sensor dan jangan nyalakan otomatis. */
    fun onScreenLeft() {
        resumeOnForeground = false
        resumeRecordingOnForeground = false
        stopSampling()
    }

    /** Kembali ke depan: nyalakan lagi jika sebelumnya aktif dan izin masih ada. */
    fun onAppForeground(permissionsGranted: Boolean) {
        if (!resumeOnForeground) return
        resumeOnForeground = false
        if (!permissionsGranted) return
        startSampling()
        if (resumeRecordingOnForeground) _state.update { it.copy(recording = it.recordLabel != null) }
    }

    /** Mode demo: pilih tempat manual saat tidak sedang berada di lokasi (mis. di rumah atau emulator). */
    fun selectManual(place: Place?) { _state.update { it.copy(manualPlace = place) } }

    // ---------- Perekam data latih ----------

    fun selectRecordLabel(label: CrowdLevel) { _state.update { it.copy(recordLabel = label) } }

    fun toggleRecording() {
        val s = _state.value
        if (s.recording) {
            _state.update { it.copy(recording = false) }
        } else if (s.sampling && s.recordLabel != null) {
            _state.update { it.copy(recording = true) }
        }
    }

    fun clearTrainingData() {
        viewModelScope.launch {
            c.trainingStore.clear()
            _state.update { it.copy(labelCounts = emptyMap(), savedThisSession = 0, recording = false) }
        }
    }

    /** File CSV untuk dibagikan, null jika belum ada data. */
    fun trainingFile(): File? = c.trainingStore.file.takeIf { it.exists() && it.length() > 0 }

    // ---------- Kirim sampel ----------

    fun submit() {
        val s = _state.value
        val target = s.target ?: return
        val window = s.lastWindow ?: return
        val prediction = s.prediction ?: return
        viewModelScope.launch {
            c.placeRepository.submitSample(
                CrowdSample(target.id, window.dbMean, window.activity, System.currentTimeMillis(), score = prediction.score),
            )
            _state.update { it.copy(submittedCount = it.submittedCount + 1) }
        }
    }

    // ---------- Internal ----------

    private fun onLocation(loc: Location) {
        val nearest = nearestPlace(loc.latitude, loc.longitude)
        val inside = nearest?.takeIf { it.distanceM <= it.place.radiusM }?.place
        _state.update {
            it.copy(
                snapshot = it.snapshot.copy(latitude = loc.latitude, longitude = loc.longitude, accuracyM = loc.accuracy),
                geoPlace = inside,
                nearest = nearest,
                locationEnabled = true,
            )
        }
    }

    /** Menutup jendela fitur tiap 10 detik; jika perekam aktif, simpan sebagai satu baris dataset. */
    private suspend fun runWindows() {
        var windowStart = System.currentTimeMillis()
        while (kotlinx.coroutines.currentCoroutineContext().isActive) {
            delay(250)
            val now = System.currentTimeMillis()
            val elapsed = now - windowStart
            _state.value.snapshot.proximityCovered?.let { proximityBuffer.add(it) }
            if (elapsed < FeatureExtractor.WINDOW_MS) {
                _state.update { it.copy(windowProgress = elapsed.toFloat() / FeatureExtractor.WINDOW_MS) }
                continue
            }
            val features = FeatureExtractor.extract(
                dbBuffer.toList(), motionBuffer.toList(), _state.value.snapshot.accuracyM, now, proximityBuffer.toList(),
            )
            dbBuffer.clear()
            motionBuffer.clear()
            proximityBuffer.clear()
            windowStart = now
            _state.update { it.copy(windowProgress = 0f, lastWindow = features ?: it.lastWindow) }
            if (features != null) classify(features)
            val s = _state.value
            // Perekam menyimpan SEMUA jendela (mentah); filter anomali yang sama diterapkan lagi saat melatih di Python.
            if (features != null && s.recording && s.recordLabel != null) {
                c.trainingStore.append(s.recordLabel, s.target, features)
                _state.update {
                    it.copy(
                        labelCounts = it.labelCounts + (s.recordLabel to (it.labelCounts[s.recordLabel] ?: 0) + 1),
                        savedThisSession = it.savedThisSession + 1,
                    )
                }
            }
        }
    }

    /** Filter anomali dulu; hanya jendela yang lolos yang diklasifikasi model AI. */
    private fun classify(features: WindowFeatures) {
        val reasons = anomalyFilter.evaluate(features, _state.value.target?.id)
        if (reasons.isNotEmpty()) {
            _state.update { it.copy(lastRejection = reasons, rejectedWindows = it.rejectedWindows + 1) }
            return
        }
        val prediction = c.crowdClassifier.predict(features)
        _state.update {
            it.copy(prediction = prediction, lastRejection = null, acceptedWindows = it.acceptedWindows + 1)
        }
    }

    private suspend fun refreshCounts() {
        val counts = c.trainingStore.counts()
        _state.update { it.copy(labelCounts = counts) }
    }

    private fun nearestPlace(lat: Double, lng: Double): NearestPlace? {
        val out = FloatArray(1)
        return c.placeRepository.places.value
            .map { p ->
                Location.distanceBetween(lat, lng, p.latitude, p.longitude, out)
                NearestPlace(p, out[0])
            }
            .minByOrNull { it.distanceM }
    }

    override fun onCleared() { stopSampling() }

    private companion object {
        const val SILENCED_DB = 0.5f
    }
}

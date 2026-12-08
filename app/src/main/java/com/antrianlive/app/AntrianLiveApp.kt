package com.antrianlive.app

import android.app.Application
import android.content.Context
import com.antrianlive.app.ai.AssistantClient
import com.antrianlive.app.ai.AssistantRouter
import com.antrianlive.app.ai.GeminiAssistant
import com.antrianlive.app.ai.CrowdClassifier
import com.antrianlive.app.ai.CrowdClassifierLoader
import com.antrianlive.app.ai.CrowdForecaster
import com.antrianlive.app.ai.CrowdForecasterLoader
import com.antrianlive.app.ai.RuleBasedAssistant
import com.antrianlive.app.data.FakePlaceRepository
import com.antrianlive.app.data.PlaceRepository
import com.antrianlive.app.data.SeedData
import java.time.LocalDateTime
import com.antrianlive.app.data.TrainingDataStore
import com.antrianlive.app.sensor.LocationTracker
import com.antrianlive.app.sensor.MotionActivityDetector
import com.antrianlive.app.sensor.NoiseLevelMeter
import com.antrianlive.app.sensor.ProximityDetector
import org.osmdroid.config.Configuration
import java.io.File

class AntrianLiveApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        configureOsmdroid()
        container = AppContainer(this)
        // Muat kedua model AI di background sejak awal (lazy + synchronized: layar yang butuh lebih dulu cukup menunggu).
        Thread({ container.crowdForecaster; container.crowdClassifier }, "ai-preload").start()
    }

    /**
     * osmdroid (peta OpenStreetMap): server tile OSM mewajibkan User-Agent yang jelas.
     * Cache tile disimpan di folder cache aplikasi, jadi tidak perlu izin storage.
     */
    private fun configureOsmdroid() {
        val config = Configuration.getInstance()
        config.userAgentValue = packageName
        val base = File(cacheDir, "osmdroid")
        config.osmdroidBasePath = base
        config.osmdroidTileCache = File(base, "tiles")
    }
}

/** Dependency container sederhana (manual DI). Ganti implementasi di sini saat naik milestone. */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    /**
     * Data demo di memori (M7: FirestorePlaceRepository). Skor awal = pola model prediksi untuk jam saat app dibuka
     * + sedikit variasi per tempat, sebagai pengganti kontribusi pengguna lain. Kontribusi asli langsung menimpanya.
     */
    val placeRepository: PlaceRepository by lazy { FakePlaceRepository(demoSeed(LocalDateTime.now())) }

    private fun demoSeed(now: LocalDateTime) = SeedData.places.map { p ->
        val base = crowdForecaster.baseScore(p, now) ?: return@map p
        val jitter = Math.floorMod(p.id.hashCode() + now.hour, 17) - 8
        p.copy(score = (base + jitter).coerceIn(0, 100))
    }

    val locationTracker = LocationTracker(appContext)
    val motionDetector = MotionActivityDetector(appContext)
    val noiseMeter = NoiseLevelMeter()
    val proximityDetector = ProximityDetector(appContext)

    /** AI 1 (M2): model klasifikasi keramaian dari assets, dengan cadangan aturan jika gagal dimuat. */
    val crowdClassifier: CrowdClassifier by lazy { CrowdClassifierLoader.load(appContext) }

    /** AI 2 (M3): prediksi per jam (Random Forest + koreksi skor terkini), cadangan profil contoh. */
    val crowdForecaster: CrowdForecaster by lazy { CrowdForecasterLoader.load(appContext) }

    /** Dataset latih berlabel (M1), sumber data model AI di M2. */
    val trainingStore = TrainingDataStore(File(appContext.filesDir, "training"))

    /** AI 3 (M4): Gemini bila key ada, otomatis jatuh ke asisten aturan saat offline / error. */
    val geminiEnabled: Boolean = BuildConfig.GEMINI_API_KEY.isNotBlank()
    val assistant: AssistantClient = AssistantRouter(
        gemini = if (geminiEnabled) {
            GeminiAssistant(BuildConfig.GEMINI_API_KEY, BuildConfig.GEMINI_MODELS.split(',').map { it.trim() }.filter { it.isNotEmpty() })
        } else null,
        fallback = RuleBasedAssistant(),
    )
}

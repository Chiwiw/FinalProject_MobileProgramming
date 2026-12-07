package com.antrianlive.app

import android.app.Application
import android.content.Context
import com.antrianlive.app.ai.AssistantClient
import com.antrianlive.app.ai.RuleBasedAssistant
import com.antrianlive.app.data.FakePlaceRepository
import com.antrianlive.app.data.PlaceRepository
import com.antrianlive.app.sensor.LocationTracker
import com.antrianlive.app.sensor.MotionActivityDetector
import com.antrianlive.app.sensor.NoiseLevelMeter

class AntrianLiveApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

/** Dependency container sederhana (manual DI). Ganti implementasi di sini saat naik milestone. */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    // M5: ganti dengan FirestorePlaceRepository
    val placeRepository: PlaceRepository = FakePlaceRepository()

    val locationTracker = LocationTracker(appContext)
    val motionDetector = MotionActivityDetector(appContext)
    val noiseMeter = NoiseLevelMeter()

    // M6: ganti dengan GeminiAssistant
    val assistant: AssistantClient = RuleBasedAssistant()
}

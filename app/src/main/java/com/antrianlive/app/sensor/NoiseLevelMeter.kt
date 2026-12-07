package com.antrianlive.app.sensor

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.sqrt

/**
 * SENSOR 3: Mikrofon, HANYA untuk mengukur level suara (dB relatif).
 * PRIVASI: audio tidak pernah disimpan atau dikirim. Buffer ditimpa di tiap putaran dan hanya angka dB yang keluar.
 * Pemanggil WAJIB sudah memegang izin RECORD_AUDIO.
 */
class NoiseLevelMeter {
    @SuppressLint("MissingPermission")
    fun levels(intervalMs: Long = 1_000L): Flow<Float> = flow {
        val sampleRate = 16_000
        val minBuffer = AudioRecord.getMinBufferSize(sampleRate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        val recorder = AudioRecord(
            MediaRecorder.AudioSource.MIC, sampleRate,
            AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT,
            max(minBuffer, sampleRate),
        )
        val buffer = ShortArray(sampleRate / 2)
        try {
            recorder.startRecording()
            while (currentCoroutineContext().isActive) {
                val n = recorder.read(buffer, 0, buffer.size)
                if (n > 0) {
                    var sum = 0.0
                    for (i in 0 until n) sum += buffer[i].toDouble() * buffer[i]
                    val rms = sqrt(sum / n)
                    emit((20 * log10(max(rms, 1.0)) + CALIBRATION_OFFSET).toFloat().coerceIn(0f, 120f))
                }
                delay(intervalMs)
            }
        } finally {
            recorder.stop()
            recorder.release()
        }
    }.flowOn(Dispatchers.IO)

    companion object {
        /** Nilai dB di sini RELATIF (tidak terkalibrasi). Cukup untuk membandingkan sepi vs ramai. */
        const val CALIBRATION_OFFSET = 0f
    }
}

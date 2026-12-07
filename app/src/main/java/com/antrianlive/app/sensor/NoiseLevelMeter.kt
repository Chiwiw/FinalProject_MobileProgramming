package com.antrianlive.app.sensor

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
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
    /** Memancarkan level dB sekitar 4x per detik (tiap blok 250 ms). */
    @SuppressLint("MissingPermission")
    fun levels(): Flow<Float> = flow {
        val sampleRate = 16_000
        val minBuffer = AudioRecord.getMinBufferSize(sampleRate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        if (minBuffer <= 0) throw IllegalStateException("Mikrofon tidak didukung")
        val recorder = AudioRecord(
            MediaRecorder.AudioSource.MIC, sampleRate,
            AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT,
            max(minBuffer, sampleRate),
        )
        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            recorder.release()
            throw IllegalStateException("Mikrofon tidak bisa dibuka")
        }
        val buffer = ShortArray(sampleRate / 4)
        try {
            recorder.startRecording()
            while (currentCoroutineContext().isActive) {
                // read() memblok ~250 ms sampai buffer penuh, jadi tidak perlu delay tambahan.
                val n = recorder.read(buffer, 0, buffer.size)
                if (n > 0) {
                    var sum = 0.0
                    for (i in 0 until n) sum += buffer[i].toDouble() * buffer[i]
                    val rms = sqrt(sum / n)
                    emit((20 * log10(max(rms, 1.0)) + CALIBRATION_OFFSET).toFloat().coerceIn(0f, 120f))
                } else if (n < 0) {
                    throw IllegalStateException("Gagal membaca mikrofon ($n)")
                }
            }
        } finally {
            runCatching { recorder.stop() }
            recorder.release()
            buffer.fill(0)
        }
    }.flowOn(Dispatchers.IO)

    companion object {
        /** Nilai dB di sini RELATIF (tidak terkalibrasi). Cukup untuk membandingkan sepi vs ramai. */
        const val CALIBRATION_OFFSET = 0f
    }
}

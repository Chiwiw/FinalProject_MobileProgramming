package com.antrianlive.app.data

import com.antrianlive.app.domain.CrowdLevel
import com.antrianlive.app.domain.Place
import com.antrianlive.app.domain.WindowFeatures
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.util.Locale

/**
 * Dataset latih berlabel untuk model AI (M2), disimpan sebagai CSV di penyimpanan internal aplikasi.
 * PRIVASI: hanya angka fitur. Tidak ada audio dan tidak ada koordinat lokasi (hanya id tempat + akurasi GPS).
 */
class TrainingDataStore(private val dir: File) {
    private val mutex = Mutex()
    val file: File get() = File(dir, FILE_NAME)

    suspend fun append(label: CrowdLevel, place: Place?, f: WindowFeatures) = withContext(Dispatchers.IO) {
        mutex.withLock {
            dir.mkdirs()
            val isNew = !file.exists() || file.length() == 0L
            val time = Instant.ofEpochMilli(f.endMs).atZone(ZoneId.systemDefault())
            val row = listOf(
                label.name,
                place?.id.orEmpty(),
                place?.category?.name.orEmpty(),
                time.hour.toString(),
                time.dayOfWeek.value.toString(), // 1 = Senin ... 7 = Minggu
                fmt(f.dbMean), fmt(f.dbStd), fmt(f.dbMax), fmt(f.dbP90),
                String.format(Locale.US, "%.5f", f.accelVar),
                f.activity.name,
                f.gpsAccuracyM?.let { fmt(it) }.orEmpty(),
                f.endMs.toString(),
            ).joinToString(",")
            file.appendText((if (isNew) HEADER + "\n" else "") + row + "\n")
        }
    }

    /** Jumlah baris per label, dibaca dari file (dipakai saat aplikasi dibuka ulang). */
    suspend fun counts(): Map<CrowdLevel, Int> = withContext(Dispatchers.IO) {
        mutex.withLock {
            if (!file.exists()) return@withLock emptyMap()
            file.readLines().drop(1)
                .mapNotNull { line -> runCatching { CrowdLevel.valueOf(line.substringBefore(',')) }.getOrNull() }
                .groupingBy { it }.eachCount()
        }
    }

    suspend fun clear() = withContext(Dispatchers.IO) { mutex.withLock { file.delete() } }

    private fun fmt(v: Float) = String.format(Locale.US, "%.2f", v)

    companion object {
        const val FILE_NAME = "crowd_training.csv"
        const val HEADER = "label,placeId,category,hour,dayOfWeek,dbMean,dbStd,dbMax,dbP90,accelVar,activity,gpsAccuracyM,ts"
    }
}

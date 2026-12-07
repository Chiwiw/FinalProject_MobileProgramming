package com.antrianlive.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.filled.AutoAwesome
import com.antrianlive.app.ai.ForestForecaster
import com.antrianlive.app.domain.BestTime
import com.antrianlive.app.domain.CrowdLevel
import com.antrianlive.app.domain.ModelInfo
import com.antrianlive.app.domain.Place
import com.antrianlive.app.ui.components.CrowdBadge
import com.antrianlive.app.ui.components.CrowdGauge
import com.antrianlive.app.ui.components.EmptyState
import com.antrianlive.app.ui.components.ForecastChart
import com.antrianlive.app.ui.theme.color
import kotlin.math.roundToInt

/** Penjelasan singkat asal prediksi, supaya AI-nya bisa dijelaskan (bukan kotak hitam). */
private fun forecastFootnote(place: Place, info: ModelInfo, currentHour: Int): String {
    if (!place.forecastByModel) return "Perkiraan dari profil contoh (model belum dimuat)."
    val parts = mutableListOf("${info.name}: pola jam, hari & jenis tempat")
    val inRange = place.forecast.any { it.hour == currentHour }
    if (inRange && ForestForecaster.usesLiveScore(place, currentHour)) parts += "disesuaikan dengan skor terkini"
    val mae = info.mae
    val base = info.baselineMae
    if (mae != null && base != null) parts += "rata-rata meleset ±${mae.roundToInt()} poin (cara lama ±${base.roundToInt()})"
    if (info.dataSource != "real") parts += "dilatih dengan data dummy"
    return parts.joinToString(" · ")
}

@Composable
private fun BestTimeCard(best: BestTime) {
    val (label, headline, detail) = when (best) {
        is BestTime.ClosedToday -> Triple("Waktu terbaik berkunjung", "Sudah tutup hari ini", "Coba lagi besok saat jam buka.")
        is BestTime.BeyondForecast -> Triple("Waktu terbaik berkunjung", "Buka 24 jam", "Prediksi AI mencakup 07.00–21.00. Sekarang lihat skor live di atas.")
        is BestTime.At -> {
            val level = CrowdLevel.fromScore(best.point.score)
            val hours = "%02d.00–%02d.00".format(best.point.hour, best.point.hour + 1)
            if (best.isNow) Triple("Waktu terbaik berkunjung", "Sekarang!", "Jam ini diprediksi paling sepi sampai tutup ($hours).")
            else Triple("Waktu terbaik berkunjung", hours, "Diprediksi ${level.label.lowercase()} (skor ${best.point.score}).")
        }
    }
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(Icons.Filled.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
            Column {
                Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
                Text(headline, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSecondaryContainer)
                Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
            }
        }
    }
}

@Composable
fun PlaceDetailScreen(
    place: Place?,
    currentHour: Int,
    bestTime: BestTime?,
    forecastInfo: ModelInfo,
    onBack: () -> Unit,
    onContribute: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (place == null) {
        Column(modifier.fillMaxSize().statusBarsPadding()) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali") }
            EmptyState(Icons.Filled.Schedule, "Tempat tidak ditemukan", "Kembali ke daftar lalu pilih tempat lain.")
        }
        return
    }
    val now = currentHour
    val shownLevel = if (place.isOpen) place.level else CrowdLevel.UNKNOWN

    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Box(
            Modifier.fillMaxWidth().background(
                Brush.verticalGradient(listOf(shownLevel.color().copy(alpha = 0.22f), MaterialTheme.colorScheme.background)),
            ),
        ) {
            Column(Modifier.statusBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp)) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali") }
                Text(place.name, style = MaterialTheme.typography.headlineMedium)
                Text(
                    "${place.category.label} • ${place.openHours}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    CrowdGauge(place.score, shownLevel)
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        CrowdBadge(place.level, closed = !place.isOpen)
                        Text(
                            "${place.contributors} kontributor",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            "diperbarui ${place.updatedMinutesAgo} mnt lalu",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            if (place.forecastByModel) "Prediksi AI hari ini" else "Perkiraan hari ini",
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    if (place.forecast.isEmpty()) {
                        Text(
                            "Belum ada prediksi untuk tempat ini.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        ForecastChart(place.forecast, currentHour = now)
                    }
                    Text(
                        forecastFootnote(place, forecastInfo, now),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (bestTime != null) BestTimeCard(bestTime)
            Button(onClick = onContribute, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Icon(Icons.Filled.Sensors, contentDescription = null)
                Spacer(Modifier.padding(start = 8.dp))
                Text("Kontribusi data sekarang")
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Groups, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    "Data berasal dari pengguna yang sedang berada di lokasi dan diperbarui otomatis.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

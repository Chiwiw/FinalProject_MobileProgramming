package com.antrianlive.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.antrianlive.app.domain.ModelInfo
import com.antrianlive.app.domain.PredictionSource
import com.antrianlive.app.ui.theme.AntrianLiveTheme
import kotlin.math.roundToInt

/** Ringkasan kontribusi + "AI di aplikasi ini" (bahan penjelasan saat demo). Stateless. */
@Composable
fun ProfileScreen(
    contributions: Int,
    trainingRows: Int,
    classifier: ModelInfo?,
    forecaster: ModelInfo,
    geminiEnabled: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).statusBarsPadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column {
            Text("Profil", style = MaterialTheme.typography.headlineLarge)
            Text(
                "Kontributor anonim · tanpa akun, tanpa nama",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Icon(Icons.Filled.Star, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column {
                    Text("${contributions * POINTS_PER_SAMPLE} poin", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(
                        when {
                            contributions == 0 -> "Kontribusi pertamamu bernilai $POINTS_PER_SAMPLE poin"
                            else -> "$contributions kontribusi sesi ini · terima kasih!"
                        } + if (trainingRows > 0) " · $trainingRows baris data latih" else "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
        }

        Text("AI di ANTRIAN-LIVE", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
        AiRow(
            icon = Icons.Filled.Psychology,
            title = "1 · Klasifikasi keramaian",
            subtitle = classifier?.name ?: "Memuat model…",
            body = "Tiap 10 detik menebak Sepi/Sedang/Ramai dari level suara (dB), gerakan HP, dan akurasi GPS. " +
                "Sampel janggal ditolak oleh filter anomali.",
            metric = classifier?.let { c ->
                if (c.source == PredictionSource.RULES) "Mode cadangan (aturan)"
                else listOfNotNull(
                    c.accuracy?.let { "Akurasi uji ${(it * 100).roundToInt()}%" },
                    c.baselineAccuracy?.let { "aturan lama ${(it * 100).roundToInt()}%" },
                ).joinToString(" · ")
            },
        )
        AiRow(
            icon = Icons.Filled.Insights,
            title = "2 · Prediksi per jam",
            subtitle = forecaster.name,
            body = "Memperkirakan keramaian tiap jam dari pola jam, hari, dan jenis tempat, lalu menyesuaikan dengan skor terkini " +
                "untuk mencari waktu paling lega.",
            metric = if (forecaster.source == PredictionSource.RULES) "Mode cadangan (profil contoh)"
            else listOfNotNull(
                forecaster.mae?.let { "Meleset rata-rata ±${it.roundToInt()} poin" },
                forecaster.baselineMae?.let { "cara lama ±${it.roundToInt()}" },
            ).joinToString(" · "),
        )
        AiRow(
            icon = Icons.Filled.AutoAwesome,
            title = "3 · Asisten",
            subtitle = if (geminiEnabled) "Gemini" else "Mode offline",
            body = "Menjawab pertanyaan dengan bahasa sehari-hari memakai data dari dua model di atas. " +
                "Tanpa internet, asisten tetap menjawab dengan aturan.",
            metric = if (geminiEnabled) "Aktif · otomatis offline bila gagal" else "Isi GEMINI_API_KEY untuk mengaktifkan",
        )
        if (classifier?.dataSource != "real" || forecaster.dataSource != "real") {
            Text(
                "Catatan: model saat ini dilatih dengan data dummy; angka di atas membuktikan alurnya bekerja, " +
                    "belum akurasi di dunia nyata.",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    "Mikrofon hanya membaca angka desibel, suara tidak pernah direkam atau dikirim. " +
                        "Lokasi hanya dipakai saat sensor kontribusi menyala. Asisten hanya menerima ringkasan tempat.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun AiRow(icon: ImageVector, title: String, subtitle: String, body: String, metric: String?) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) { Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (!metric.isNullOrBlank()) {
                    Text(metric, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

private const val POINTS_PER_SAMPLE = 10

@PreviewLightDark
@Composable
private fun ProfilePreview() {
    AntrianLiveTheme {
        ProfileScreen(
            contributions = 3,
            trainingRows = 42,
            classifier = ModelInfo(PredictionSource.MODEL, "Regresi logistik", "synthetic", 0.87f, 0.75f),
            forecaster = ModelInfo(PredictionSource.MODEL, "Random Forest", "synthetic", mae = 5.9f, baselineMae = 10.6f),
            geminiEnabled = true,
        )
    }
}

package com.antrianlive.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.antrianlive.app.domain.CrowdLevel
import com.antrianlive.app.domain.CrowdPrediction
import com.antrianlive.app.domain.ModelInfo
import com.antrianlive.app.domain.PredictionSource
import com.antrianlive.app.ui.theme.AntrianLiveTheme
import com.antrianlive.app.ui.theme.color
import kotlin.math.roundToInt

/**
 * Hasil model AI secara live: level, keyakinan, probabilitas tiap kelas, alasan,
 * status filter anomali, dan keterangan jujur tentang model (sumber data + akurasi uji).
 */
@Composable
fun AiPredictionCard(
    sensorsOn: Boolean,
    prediction: CrowdPrediction?,
    lastRejection: List<String>?,
    acceptedWindows: Int,
    rejectedWindows: Int,
    windowProgress: Float,
    modelInfo: ModelInfo?,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(16.dp).animateContentSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text("Prediksi AI", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                modelInfo?.let {
                    Text(
                        it.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.small)
                            .background(MaterialTheme.colorScheme.secondaryContainer)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            when {
                !sensorsOn -> Text(
                    "Nyalakan sensor untuk melihat tebakan keramaian dari model, diperbarui tiap 10 detik.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                prediction == null && lastRejection == null -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Mengumpulkan data 10 detik pertama…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    LinearProgressIndicator(
                        progress = { windowProgress },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(MaterialTheme.shapes.small),
                        drawStopIndicator = {},
                    )
                }
                prediction != null -> PredictionBody(prediction)
            }

            AnimatedVisibility(sensorsOn && lastRejection != null) {
                RejectionBox(lastRejection.orEmpty(), hasPrevious = prediction != null)
            }

            if (sensorsOn && acceptedWindows + rejectedWindows > 0) {
                Text(
                    "Filter anomali: $acceptedWindows jendela diterima · $rejectedWindows ditolak",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            modelInfo?.let { ModelFootnote(it) }
        }
    }
}

@Composable
private fun PredictionBody(p: CrowdPrediction) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(14.dp).clip(CircleShape).background(p.level.color()))
            Spacer(Modifier.width(12.dp))
            Text(
                p.level.label,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.End) {
                p.confidence?.let {
                    Text("${(it * 100).roundToInt()}% yakin", style = MaterialTheme.typography.titleMedium)
                }
                Text(
                    "Skor ${p.score}/100",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (p.probabilities.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(CrowdLevel.QUIET, CrowdLevel.MODERATE, CrowdLevel.BUSY).forEach { level ->
                    ProbabilityRow(level, p.probabilities[level] ?: 0f)
                }
            }
        }
        Text(
            "Karena: " + p.reasons.joinToString(" · "),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ProbabilityRow(level: CrowdLevel, value: Float) {
    val animated by animateFloatAsState(value, label = "prob")
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(level.label, style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(56.dp))
        LinearProgressIndicator(
            progress = { animated },
            modifier = Modifier.weight(1f).height(8.dp).clip(MaterialTheme.shapes.small),
            color = level.color(),
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            drawStopIndicator = {},
        )
        Text(
            "${(value * 100).roundToInt()}%",
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.width(48.dp).padding(start = 8.dp),
        )
    }
}

@Composable
private fun RejectionBox(reasons: List<String>, hasPrevious: Boolean) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.errorContainer)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            Icons.Filled.Block, contentDescription = null,
            tint = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.size(20.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                "Sampel terakhir ditolak filter anomali" + if (hasPrevious) " (prediksi di atas dari sampel sebelumnya)" else "",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
            reasons.forEach {
                Text("• $it", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onErrorContainer)
            }
        }
    }
}

@Composable
private fun ModelFootnote(info: ModelInfo) {
    val text = if (info.source == PredictionSource.RULES) {
        "Model AI tidak termuat, sementara memakai aturan cadangan."
    } else {
        val data = when (info.dataSource) {
            "synthetic" -> "data sintetis (dummy)"
            "mixed" -> "data asli + sintetis"
            "real" -> "data rekaman asli"
            else -> "data latih"
        }
        val acc = info.accuracy?.let { a ->
            " · akurasi uji ${(a * 100).roundToInt()}%" +
                (info.baselineAccuracy?.let { b -> " (aturan lama ${(b * 100).roundToInt()}%)" } ?: "")
        }.orEmpty()
        "Dilatih dengan $data$acc"
    }
    Text(text, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@PreviewLightDark
@Composable
private fun AiPredictionCardPreview() {
    AntrianLiveTheme {
        AiPredictionCard(
            sensorsOn = true,
            prediction = CrowdPrediction(
                level = CrowdLevel.BUSY, score = 78, confidence = 0.82f,
                probabilities = mapOf(CrowdLevel.QUIET to 0.03f, CrowdLevel.MODERATE to 0.15f, CrowdLevel.BUSY to 0.82f),
                reasons = listOf("suara bising (rata-rata 67 dB)", "banyak gerak / mengantri"),
                source = PredictionSource.MODEL,
            ),
            lastRejection = listOf("Lonjakan suara sesaat (mis. benturan), bukan keramaian"),
            acceptedWindows = 12, rejectedWindows = 1, windowProgress = 0.4f,
            modelInfo = ModelInfo(PredictionSource.MODEL, "Regresi logistik", "synthetic", 0.87f, 0.75f),
            modifier = Modifier.padding(16.dp),
        )
    }
}

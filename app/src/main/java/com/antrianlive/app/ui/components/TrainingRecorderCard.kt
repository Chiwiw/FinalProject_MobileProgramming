package com.antrianlive.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.antrianlive.app.domain.ActivityState
import com.antrianlive.app.domain.CrowdLevel
import com.antrianlive.app.domain.WindowFeatures
import com.antrianlive.app.ui.theme.AntrianLiveTheme
import com.antrianlive.app.ui.theme.color
import java.util.Locale
import kotlin.math.roundToInt

val TrainingLabels = listOf(CrowdLevel.QUIET, CrowdLevel.MODERATE, CrowdLevel.BUSY)

/**
 * Perekam dataset latih AI: pengguna memberi label kondisi tempat saat ini,
 * setiap jendela 10 detik disimpan sebagai satu baris angka fitur.
 */
@Composable
fun TrainingRecorderCard(
    sensorsOn: Boolean,
    selectedLabel: CrowdLevel?,
    recording: Boolean,
    counts: Map<CrowdLevel, Int>,
    savedThisSession: Int,
    windowProgress: Float,
    lastWindow: WindowFeatures?,
    placeName: String?,
    onSelectLabel: (CrowdLevel) -> Unit,
    onToggleRecording: () -> Unit,
    onExport: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var confirmClear by remember { mutableStateOf(false) }
    val total = counts.values.sum()

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Rekam data latih AI", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Pilih kondisi tempat saat ini, lalu rekam. Tiap 10 detik jadi 1 baris data untuk melatih model.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TrainingLabels.forEach { label ->
                    FilterChip(
                        selected = selectedLabel == label,
                        onClick = { onSelectLabel(label) },
                        enabled = !recording,
                        label = { Text(label.label) },
                        leadingIcon = { Box(Modifier.size(10.dp).clip(CircleShape).background(label.color())) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }

            Text(
                "Tempat: ${placeName ?: "tidak dipilih (boleh, data tetap tersimpan)"}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (recording) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    LinearProgressIndicator(
                        progress = { windowProgress },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(MaterialTheme.shapes.small),
                        drawStopIndicator = {},
                    )
                    Text(
                        "Merekam sebagai \"${selectedLabel?.label}\" · $savedThisSession baris tersimpan sesi ini",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Button(
                onClick = onToggleRecording,
                enabled = recording || (sensorsOn && selectedLabel != null),
                colors = if (recording) {
                    ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error, contentColor = MaterialTheme.colorScheme.onError)
                } else {
                    ButtonDefaults.buttonColors()
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                Icon(if (recording) Icons.Filled.Stop else Icons.Filled.FiberManualRecord, contentDescription = null)
                Text(
                    when {
                        recording -> "Berhenti rekam"
                        !sensorsOn -> "Nyalakan sensor dulu"
                        selectedLabel == null -> "Pilih kondisi dulu"
                        else -> "Mulai rekam"
                    },
                    modifier = Modifier.padding(start = 8.dp),
                )
            }

            lastWindow?.let { w ->
                Text(
                    "Jendela terakhir: rata-rata ${w.dbMean.roundToInt()} dB · puncak ${w.dbMax.roundToInt()} dB · " +
                        "gerak ${String.format(Locale.US, "%.2f", w.accelVar)} · ${w.activity.label}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Text(
                if (total == 0) {
                    "Belum ada data. Target: minimal 50 baris per kondisi."
                } else {
                    "Total $total baris · " + TrainingLabels.joinToString(" · ") { "${it.label} ${counts[it] ?: 0}" }
                },
                style = MaterialTheme.typography.bodyMedium,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = onExport, enabled = total > 0, modifier = Modifier.heightIn(min = 48.dp)) {
                    Icon(Icons.Filled.Share, contentDescription = null)
                    Text("Bagikan CSV", modifier = Modifier.padding(start = 8.dp))
                }
                TextButton(
                    onClick = { confirmClear = true },
                    enabled = total > 0 && !recording,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = null)
                    Text("Hapus", modifier = Modifier.padding(start = 4.dp))
                }
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Hapus semua data latih?") },
            text = { Text("$total baris akan dihapus dari HP ini. Pastikan sudah dibagikan/disalin kalau masih dibutuhkan.") },
            confirmButton = {
                TextButton(onClick = { confirmClear = false; onClear() }) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text("Batal") }
            },
        )
    }
}

@PreviewLightDark
@Composable
private fun TrainingRecorderCardPreview() {
    AntrianLiveTheme {
        TrainingRecorderCard(
            sensorsOn = true,
            selectedLabel = CrowdLevel.MODERATE,
            recording = true,
            counts = mapOf(CrowdLevel.QUIET to 34, CrowdLevel.MODERATE to 12, CrowdLevel.BUSY to 5),
            savedThisSession = 4,
            windowProgress = 0.6f,
            lastWindow = WindowFeatures(54f, 6f, 71f, 63f, 0.12f, ActivityState.QUEUEING, 8f, 40, 0L),
            placeName = "Kantin Pusat",
            onSelectLabel = {}, onToggleRecording = {}, onExport = {}, onClear = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}

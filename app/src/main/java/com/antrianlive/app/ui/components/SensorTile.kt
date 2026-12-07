package com.antrianlive.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.antrianlive.app.ui.theme.AntrianLiveTheme

/**
 * Kartu satu sensor: ikon, nama sensor, nilai besar, keterangan.
 * [error] menggantikan keterangan dengan pesan berwarna error. [extra] untuk visual tambahan (mis. bar dB).
 */
@Composable
fun SensorTile(
    icon: ImageVector,
    title: String,
    value: String,
    caption: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    error: String? = null,
    extra: (@Composable () -> Unit)? = null,
) {
    val iconBg by animateColorAsState(
        when {
            error != null -> MaterialTheme.colorScheme.errorContainer
            active -> MaterialTheme.colorScheme.primaryContainer
            else -> MaterialTheme.colorScheme.surfaceVariant
        },
        label = "sensorIconBg",
    )
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(48.dp).clip(CircleShape).background(iconBg), contentAlignment = Alignment.Center) {
                    Icon(
                        icon, contentDescription = title,
                        tint = when {
                            error != null -> MaterialTheme.colorScheme.onErrorContainer
                            active -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(value, style = MaterialTheme.typography.titleLarge)
                    Text(
                        error ?: caption,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (error != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (extra != null) {
                Spacer(Modifier.height(12.dp))
                extra()
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun SensorTilePreview() {
    AntrianLiveTheme {
        Column(Modifier.padding(16.dp)) {
            SensorTile(Icons.Filled.Mic, "MIKROFON", "62 dB", "Hanya level suara, tanpa rekaman", active = true) {
                NoiseLevelBar(62f)
            }
            Spacer(Modifier.height(12.dp))
            SensorTile(Icons.Filled.Mic, "MIKROFON", "—", "", active = false, error = "Mikrofon tidak bisa dibuka")
        }
    }
}

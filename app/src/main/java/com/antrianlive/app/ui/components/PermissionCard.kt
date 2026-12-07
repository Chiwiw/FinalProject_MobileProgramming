package com.antrianlive.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.antrianlive.app.ui.theme.AntrianLiveTheme

/**
 * Penjelasan izin sensor. [permanentlyDenied] = hanya bisa diubah lewat Pengaturan,
 * jadi tombolnya membuka Pengaturan aplikasi alih-alih dialog izin.
 */
@Composable
fun PermissionCard(
    missing: List<String>,
    permanentlyDenied: Boolean,
    onRequest: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(Icons.Filled.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                Text(
                    "Izin ${missing.joinToString(" dan ")} dibutuhkan",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
            Text(
                if (permanentlyDenied) {
                    "Izin sudah ditolak. Buka Pengaturan > Izin, lalu izinkan ${missing.joinToString(" dan ")} supaya sensor bisa dipakai."
                } else {
                    "Lokasi dipakai untuk tahu kamu sedang di tempat mana. Mikrofon hanya mengukur angka desibel, tanpa merekam suara."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
            Button(
                onClick = if (permanentlyDenied) onOpenSettings else onRequest,
                modifier = Modifier.align(Alignment.End).heightIn(min = 48.dp),
            ) {
                if (permanentlyDenied) {
                    Icon(Icons.Filled.Settings, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                    Text("Buka Pengaturan")
                } else {
                    Text("Izinkan")
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun PermissionCardPreview() {
    AntrianLiveTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PermissionCard(listOf("Lokasi", "Mikrofon"), permanentlyDenied = false, onRequest = {}, onOpenSettings = {})
            PermissionCard(listOf("Mikrofon"), permanentlyDenied = true, onRequest = {}, onOpenSettings = {})
        }
    }
}

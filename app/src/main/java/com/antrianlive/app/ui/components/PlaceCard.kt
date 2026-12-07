package com.antrianlive.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.antrianlive.app.data.SeedData
import com.antrianlive.app.domain.CrowdLevel
import com.antrianlive.app.domain.Place
import com.antrianlive.app.ui.theme.AntrianLiveTheme
import com.antrianlive.app.ui.theme.color

@Composable
fun PlaceCard(place: Place, currentHour: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val accent = if (place.isOpen) place.level.color() else CrowdLevel.UNKNOWN.color()
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(44.dp).clip(CircleShape).background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) { Icon(place.category.icon(), contentDescription = place.category.label, tint = accent) }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(place.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        "${place.category.label} • ${place.openHours}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                CrowdBadge(place.level, closed = !place.isOpen)
            }
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { if (place.isOpen) place.score / 100f else 0f },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                color = accent,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            AiHint(place, currentHour)
        }
    }
}

/** Satu baris ringkas dari prediksi AI: kapan paling lega, atau info tutup. */
@Composable
private fun AiHint(place: Place, currentHour: Int) {
    val best = place.bestHour
    val (icon, text) = when {
        !place.isOpen -> Icons.Filled.NightsStay to "Sedang tutup · buka ${place.openHours}"
        best == null -> Icons.Filled.Sensors to "${place.contributors} kontributor • diperbarui ${place.updatedMinutesAgo} mnt lalu"
        best == currentHour -> Icons.Filled.AutoAwesome to "Prediksi AI: sekarang waktu paling lega"
        else -> Icons.Filled.AutoAwesome to "Prediksi AI: paling lega sekitar %02d.00".format(best)
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
        Text(text, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@PreviewLightDark
@Composable
private fun PlaceCardPreview() {
    AntrianLiveTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PlaceCard(SeedData.places.first().copy(bestHour = 14), currentHour = 10, onClick = {})
            PlaceCard(SeedData.places.last().copy(isOpen = false), currentHour = 21, onClick = {})
        }
    }
}

package com.antrianlive.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.antrianlive.app.domain.Place
import com.antrianlive.app.ui.components.SensorTile
import com.antrianlive.app.ui.viewmodel.ContributeViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContributeScreen(vm: ContributeViewModel, places: List<Place>, modifier: Modifier = Modifier) {
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val required = remember { arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.RECORD_AUDIO) }
    fun hasAll() = required.all { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }
    var granted by remember { mutableStateOf(hasAll()) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        granted = hasAll()
        if (granted) vm.startSampling()
    }
    DisposableEffect(Unit) { onDispose { vm.stopSampling() } }

    val snap = state.snapshot
    Column(
        modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Kontribusi", style = MaterialTheme.typography.headlineLarge)
        Text(
            "Bagikan kondisi sekitarmu secara anonim agar pengguna lain tahu seberapa ramai tempat ini.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Bagikan kondisi sekitar", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(
                        if (state.sampling) "Sensor aktif" else "Sensor mati",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
                Switch(
                    checked = state.sampling,
                    onCheckedChange = { on ->
                        if (!on) vm.stopSampling()
                        else if (granted) vm.startSampling()
                        else launcher.launch(required)
                    },
                )
            }
        }

        SensorTile(
            icon = Icons.Filled.LocationOn, title = "GPS",
            value = if (snap.latitude != null) "%.5f, %.5f".format(snap.latitude, snap.longitude) else "Menunggu sinyal…",
            caption = state.geoPlace?.let { "Berada di ${it.name}" } ?: "Di luar area tempat terdaftar",
            active = state.sampling,
        )
        SensorTile(
            icon = Icons.Filled.Vibration, title = "ACCELEROMETER",
            value = snap.activity.label, caption = "Aktivitas terdeteksi dari gerakan ponsel",
            active = state.sampling,
        )
        SensorTile(
            icon = Icons.Filled.Mic, title = "MIKROFON",
            value = "${snap.noiseDb.roundToInt()} dB", caption = "Hanya level suara, tanpa rekaman",
            active = state.sampling,
        )

        Text("Mode demo (tanpa berada di lokasi)", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(vertical = 4.dp)) {
            items(places, key = { it.id }) { p ->
                FilterChip(
                    selected = state.manualPlace?.id == p.id,
                    onClick = { vm.selectManual(if (state.manualPlace?.id == p.id) null else p) },
                    label = { Text(p.name) },
                )
            }
        }

        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    "Privasi: aplikasi hanya membaca angka level suara (dB). Audio tidak direkam, disimpan, atau dikirim.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Button(
            onClick = vm::submit,
            enabled = state.sampling && state.target != null,
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) {
            Text(state.target?.let { "Kirim data untuk ${it.name}" } ?: "Pilih tempat atau masuk area tempat")
        }
        if (state.submittedCount > 0) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                Text("Terkirim ${state.submittedCount}×. Terima kasih sudah berkontribusi!", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

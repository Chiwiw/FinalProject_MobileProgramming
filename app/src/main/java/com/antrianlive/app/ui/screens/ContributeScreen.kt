package com.antrianlive.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.antrianlive.app.domain.CrowdLevel
import com.antrianlive.app.domain.Place
import com.antrianlive.app.ui.components.AiPredictionCard
import com.antrianlive.app.ui.components.NoiseLevelBar
import com.antrianlive.app.ui.components.PermissionCard
import com.antrianlive.app.ui.components.SensorTile
import com.antrianlive.app.ui.components.TrainingRecorderCard
import com.antrianlive.app.ui.permission.PermissionStatus
import com.antrianlive.app.ui.permission.SensorPermissionState
import com.antrianlive.app.ui.permission.findActivity
import com.antrianlive.app.ui.permission.hasSensorPermissions
import com.antrianlive.app.ui.permission.rememberSensorPermissionState
import com.antrianlive.app.ui.util.shareCsv
import com.antrianlive.app.ui.viewmodel.ContributeUiState
import com.antrianlive.app.ui.viewmodel.ContributeViewModel
import java.util.Locale
import kotlin.math.roundToInt

/** Penghubung ViewModel, izin, dan lifecycle untuk layar Kontribusi. */
@Composable
fun ContributeRoute(vm: ContributeViewModel, places: List<Place>, modifier: Modifier = Modifier) {
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val permission = rememberSensorPermissionState(onGranted = vm::startSampling)

    // Sensor hanya hidup selama layar ini terlihat: berhenti saat app ke latar / pindah tab.
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> vm.onAppBackground()
                Lifecycle.Event.ON_START -> vm.onAppForeground(hasSensorPermissions(context))
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            // Ganti tema / rotasi membuat ulang Activity: perlakukan seperti ke latar sebentar, bukan keluar layar.
            if (context.findActivity()?.isChangingConfigurations == true) vm.onAppBackground() else vm.onScreenLeft()
        }
    }

    ContributeScreen(
        state = state,
        places = places,
        permission = permission,
        onToggleSampling = { on ->
            when {
                !on -> vm.stopSampling()
                permission.granted -> vm.startSampling()
                permission.status == PermissionStatus.PERMANENTLY_DENIED -> permission.openSettings()
                else -> permission.request()
            }
        },
        onSelectManual = vm::selectManual,
        onSelectLabel = vm::selectRecordLabel,
        onToggleRecording = vm::toggleRecording,
        onExport = {
            val file = vm.trainingFile()
            if (file != null) shareCsv(context, file, "Dataset ANTRIAN-LIVE")
            else Toast.makeText(context, "Belum ada data untuk dibagikan", Toast.LENGTH_SHORT).show()
        },
        onClear = vm::clearTrainingData,
        onSubmit = vm::submit,
        modifier = modifier,
    )
}

@Composable
fun ContributeScreen(
    state: ContributeUiState,
    places: List<Place>,
    permission: SensorPermissionState,
    onToggleSampling: (Boolean) -> Unit,
    onSelectManual: (Place?) -> Unit,
    onSelectLabel: (CrowdLevel) -> Unit,
    onToggleRecording: () -> Unit,
    onExport: () -> Unit,
    onClear: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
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

        if (permission.status == PermissionStatus.SHOW_RATIONALE || permission.status == PermissionStatus.PERMANENTLY_DENIED) {
            PermissionCard(
                missing = permission.missing,
                permanentlyDenied = permission.status == PermissionStatus.PERMANENTLY_DENIED,
                onRequest = permission.request,
                onOpenSettings = permission.openSettings,
            )
        }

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
                        if (state.sampling) "Sensor aktif · berhenti otomatis saat kamu keluar layar" else "Sensor mati",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
                Switch(
                    checked = state.sampling,
                    onCheckedChange = onToggleSampling,
                    modifier = Modifier.semantics { contentDescription = "Bagikan kondisi sekitar" },
                )
            }
        }

        SensorTile(
            icon = Icons.Filled.LocationOn, title = "GPS",
            value = if (snap.latitude != null) String.format(Locale.US, "%.5f, %.5f", snap.latitude, snap.longitude)
            else if (state.sampling) "Menunggu sinyal…" else "—",
            caption = gpsCaption(state),
            active = state.sampling,
            error = when {
                !state.sampling -> null
                state.gpsError != null -> state.gpsError
                !state.locationEnabled -> "Lokasi HP mati. Nyalakan di pengaturan cepat."
                else -> null
            },
        )
        SensorTile(
            icon = Icons.Filled.Vibration, title = "ACCELEROMETER",
            value = if (state.sampling) snap.activity.label else "—",
            caption = snap.accelVariance?.takeIf { state.sampling }
                ?.let { "Variansi gerak ${String.format(Locale.US, "%.3f", it)} (m/s²)²" }
                ?: "Mendeteksi diam / mengantri / berjalan",
            active = state.sampling,
            error = state.motionError.takeIf { state.sampling },
        )
        SensorTile(
            icon = Icons.Filled.Mic, title = "MIKROFON",
            value = snap.noiseDb?.takeIf { state.sampling }?.let { "${it.roundToInt()} dB" } ?: "—",
            caption = "Hanya level suara, tanpa rekaman",
            active = state.sampling,
            error = state.micError.takeIf { state.sampling },
            extra = if (state.sampling && state.micError == null) {
                { NoiseLevelBar(snap.noiseDb) }
            } else null,
        )
        SensorTile(
            icon = Icons.Filled.Sensors, title = "PROXIMITY",
            value = when {
                !state.sampling -> "—"
                snap.proximityCovered == true -> "Tertutup"
                snap.proximityCovered == false -> "Terbuka"
                else -> "Menunggu bacaan…"
            },
            caption = if (state.sampling && snap.proximityCovered == true) "HP di saku? Data teredam akan ditolak AI"
            else "Mendeteksi HP di saku atau tas",
            active = state.sampling,
            error = state.proximityError.takeIf { state.sampling },
        )

        AiPredictionCard(
            sensorsOn = state.sampling,
            prediction = state.prediction,
            lastRejection = state.lastRejection,
            acceptedWindows = state.acceptedWindows,
            rejectedWindows = state.rejectedWindows,
            windowProgress = state.windowProgress,
            modelInfo = state.modelInfo,
        )

        TrainingRecorderCard(
            sensorsOn = state.sampling,
            selectedLabel = state.recordLabel,
            recording = state.recording,
            counts = state.labelCounts,
            savedThisSession = state.savedThisSession,
            windowProgress = state.windowProgress,
            lastWindow = state.lastWindow,
            placeName = state.target?.name,
            onSelectLabel = onSelectLabel,
            onToggleRecording = onToggleRecording,
            onExport = onExport,
            onClear = onClear,
        )

        Text("Mode demo (tanpa berada di lokasi)", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(vertical = 4.dp)) {
            items(places, key = { it.id }) { p ->
                FilterChip(
                    selected = state.manualPlace?.id == p.id,
                    onClick = { onSelectManual(if (state.manualPlace?.id == p.id) null else p) },
                    label = { Text(p.name) },
                    modifier = Modifier.heightIn(min = 48.dp),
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
                    "Privasi: aplikasi hanya membaca angka level suara (dB). Audio tidak direkam, disimpan, atau dikirim. " +
                        "Data latih hanya berisi angka, tanpa koordinat lokasi.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Button(
            onClick = onSubmit,
            enabled = state.sampling && state.target != null && state.prediction != null,
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
        ) {
            Text(
                when {
                    state.target == null -> "Pilih tempat atau masuk area tempat"
                    state.sampling && state.prediction == null -> "Menunggu prediksi AI…"
                    else -> "Kirim data untuk ${state.target!!.name}"
                },
            )
        }
        if (state.submittedCount > 0) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                Text("Terkirim ${state.submittedCount}×. Terima kasih sudah berkontribusi!", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

private fun gpsCaption(state: ContributeUiState): String {
    if (!state.sampling) return "Mendeteksi tempat yang sedang kamu kunjungi"
    val acc = state.snapshot.accuracyM?.let { "Akurasi ±${it.roundToInt()} m · " }.orEmpty()
    return acc + when {
        state.geoPlace != null -> "Berada di ${state.geoPlace.name}"
        state.nearest != null -> "Di luar area · terdekat ${state.nearest.place.name} (${formatDistance(state.nearest.distanceM)})"
        else -> "Di luar area tempat terdaftar"
    }
}

private fun formatDistance(m: Float): String =
    if (m < 1000) "${m.roundToInt()} m" else String.format(Locale.US, "%.1f km", m / 1000)

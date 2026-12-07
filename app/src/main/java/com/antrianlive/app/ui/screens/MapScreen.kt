package com.antrianlive.app.ui.screens

import android.annotation.SuppressLint
import android.view.MotionEvent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.filter
import kotlin.math.abs
import kotlin.math.max
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.antrianlive.app.domain.CrowdLevel
import com.antrianlive.app.domain.Place
import com.antrianlive.app.domain.PlaceCategory
import com.antrianlive.app.ui.components.CategoryChips
import com.antrianlive.app.ui.components.DarkTileFilter
import com.antrianlive.app.ui.components.LiveDot
import com.antrianlive.app.ui.components.PlaceCard
import com.antrianlive.app.ui.components.crowdMarkerDrawable
import com.antrianlive.app.ui.theme.color
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.infowindow.InfoWindow
import org.osmdroid.views.overlay.infowindow.MarkerInfoWindow

/** Titik tengah kelima tempat demo (Perpustakaan s.d. Kantin Biologi). */
private val CampusCenter = GeoPoint(-7.2838, 112.7950)
private const val DEFAULT_ZOOM = 16.0

@Composable
fun MapScreen(
    places: List<Place>,
    currentHour: Int,
    selectedCategory: PlaceCategory?,
    onCategorySelected: (PlaceCategory?) -> Unit,
    onPlaceClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnPlaceClick by rememberUpdatedState(onPlaceClick)

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val strokeArgb = MaterialTheme.colorScheme.surface.toArgb()
    val levelArgb = CrowdLevel.entries.associateWith { it.color().toArgb() }

    // Tempat yang sedang disorot: sinkron antara kartu carousel, marker, dan kamera peta.
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()
    val currentPlaces by rememberUpdatedState(places)

    // Posisi kamera disimpan supaya tidak reset saat kembali dari Detail.
    var savedCamera by rememberSaveable { mutableStateOf(doubleArrayOf(CampusCenter.latitude, CampusCenter.longitude, DEFAULT_ZOOM)) }

    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            isTilesScaledToDpi = true
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            minZoomLevel = 5.0
            maxZoomLevel = 19.0
            controller.setZoom(savedCamera[2])
            controller.setCenter(GeoPoint(savedCamera[0], savedCamera[1]))
        }
    }

    // Hubungkan lifecycle MapView dengan layar, lepaskan saat keluar agar tidak bocor.
    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            val center = mapView.mapCenter
            savedCamera = doubleArrayOf(center.latitude, center.longitude, mapView.zoomLevelDouble)
            lifecycleOwner.lifecycle.removeObserver(observer)
            InfoWindow.closeAllInfoWindowsOn(mapView)
            mapView.onPause()
            mapView.onDetach()
        }
    }

    // Geser carousel -> kartu yang paling dekat ke tengah jadi tempat terpilih.
    LaunchedEffect(listState) {
        snapshotFlow { listState.isScrollInProgress }.filter { !it }.collect {
            val info = listState.layoutInfo
            val center = (info.viewportStartOffset + info.viewportEndOffset) / 2
            val nearest = info.visibleItemsInfo.minByOrNull { abs(it.offset + it.size / 2 - center) } ?: return@collect
            if (listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0 && selectedId == null) return@collect
            currentPlaces.getOrNull(nearest.index)?.let { selectedId = it.id }
        }
    }
    // Tempat terpilih berubah (dari carousel atau marker) -> kamera beranimasi + kartu ikut bergeser.
    // Kunci hanya selectedId: pembaruan skor tiap menit tidak boleh menarik kamera kembali.
    LaunchedEffect(selectedId) {
        val list = currentPlaces
        val idx = list.indexOfFirst { it.id == selectedId }
        if (idx < 0) return@LaunchedEffect
        val p = list[idx]
        mapView.controller.animateTo(GeoPoint(p.latitude, p.longitude), max(mapView.zoomLevelDouble, 17.0), 600L)
        if (listState.layoutInfo.visibleItemsInfo.none { it.index == idx && it.offset >= 0 }) listState.animateScrollToItem(idx)
    }

    Box(modifier.fillMaxSize()) {
        AndroidView(
            factory = { mapView },
            modifier = Modifier.fillMaxSize(),
            update = { map ->
                map.overlayManager.tilesOverlay.setColorFilter(if (isDark) DarkTileFilter else null)
                val markerKey = MarkerKey(places, isDark, selectedId)
                if (map.tag != markerKey) {
                    map.tag = markerKey
                    renderMarkers(
                        map, places, selectedId, levelArgb, strokeArgb,
                        onSelect = { selectedId = it },
                        onOpenDetail = { currentOnPlaceClick(it) },
                    )
                }
            },
        )

        Column(Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 12.dp)) {
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 6.dp,
                modifier = Modifier.padding(horizontal = 16.dp),
            ) {
                Row(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    LiveDot()
                    Spacer(Modifier.width(8.dp))
                    Text("ANTRIAN-LIVE", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.width(8.dp))
                    Text("keramaian sekarang", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.padding(top = 8.dp))
            CategoryChips(selectedCategory, onCategorySelected)
        }

        Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(bottom = 16.dp)) {
            // Atribusi wajib lisensi OpenStreetMap (ODbL).
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                modifier = Modifier.align(Alignment.End).padding(end = 16.dp, bottom = 8.dp),
            ) {
                Text(
                    "© OpenStreetMap contributors",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
            if (places.isEmpty()) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Belum ada tempat di kategori ini", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Pilih kategori lain atau ketuk lagi chip yang aktif untuk melihat semua.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                LazyRow(
                    state = listState,
                    flingBehavior = rememberSnapFlingBehavior(listState),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(places, key = { it.id }) { p ->
                        PlaceCard(p, currentHour, onClick = { onPlaceClick(p.id) }, modifier = Modifier.width(300.dp))
                    }
                }
            }
        }
    }
}

private data class MarkerKey(val places: List<Place>, val isDark: Boolean, val selectedId: String?)

/**
 * Ganti semua marker sesuai daftar tempat. Marker terpilih lebih besar dan menampilkan info.
 * Ketuk marker: pilih (kamera + carousel ikut); ketuk info / marker terpilih: buka detail.
 */
private fun renderMarkers(
    map: MapView,
    places: List<Place>,
    selectedId: String?,
    levelArgb: Map<CrowdLevel, Int>,
    strokeArgb: Int,
    onSelect: (String) -> Unit,
    onOpenDetail: (String) -> Unit,
) {
    InfoWindow.closeAllInfoWindowsOn(map)
    map.overlays.removeAll { it is Marker }
    var selectedMarker: Marker? = null
    places.forEach { p ->
        val selected = p.id == selectedId
        val level = if (p.isOpen) p.level else CrowdLevel.UNKNOWN
        val marker = Marker(map).apply {
            position = GeoPoint(p.latitude, p.longitude)
            title = p.name
            snippet = (if (p.isOpen) "${p.level.label} • skor ${p.score}" else "Tutup • buka ${p.openHours}") + " • ketuk untuk detail"
            icon = crowdMarkerDrawable(map.context, levelArgb.getValue(level), strokeArgb, sizeDp = if (selected) 38 else 28)
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
            infoWindow = PlaceInfoWindow(map) { onOpenDetail(p.id) }
            setOnMarkerClickListener { _, _ ->
                if (selected) onOpenDetail(p.id) else onSelect(p.id)
                true
            }
        }
        map.overlays.add(marker)
        if (selected) selectedMarker = marker
    }
    selectedMarker?.showInfoWindow()
    map.invalidate()
}

/** Bubble info bawaan osmdroid, tapi ketukan membuka detail (bukan sekadar menutup). */
private class PlaceInfoWindow(map: MapView, private val onClick: () -> Unit) :
    MarkerInfoWindow(org.osmdroid.library.R.layout.bonuspack_bubble, map) {
    @SuppressLint("ClickableViewAccessibility")
    override fun onOpen(item: Any?) {
        super.onOpen(item)
        mView.setOnTouchListener { _, e ->
            if (e.action == MotionEvent.ACTION_UP) onClick()
            true
        }
    }
}

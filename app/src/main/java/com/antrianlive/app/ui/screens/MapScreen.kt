package com.antrianlive.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.antrianlive.app.domain.CrowdLevel
import com.antrianlive.app.domain.Place
import com.antrianlive.app.domain.PlaceCategory
import com.antrianlive.app.ui.components.CategoryChips
import com.antrianlive.app.ui.components.LiveDot
import com.antrianlive.app.ui.components.PlaceCard
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState

private val CampusCenter = LatLng(-7.2819, 112.7948)

private fun CrowdLevel.markerHue(): Float = when (this) {
    CrowdLevel.QUIET -> BitmapDescriptorFactory.HUE_GREEN
    CrowdLevel.MODERATE -> BitmapDescriptorFactory.HUE_ORANGE
    CrowdLevel.BUSY -> BitmapDescriptorFactory.HUE_RED
    CrowdLevel.UNKNOWN -> BitmapDescriptorFactory.HUE_AZURE
}

@Composable
fun MapScreen(
    places: List<Place>,
    selectedCategory: PlaceCategory?,
    onCategorySelected: (PlaceCategory?) -> Unit,
    onPlaceClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val camera = rememberCameraPositionState { position = CameraPosition.fromLatLngZoom(CampusCenter, 16f) }

    Box(modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = camera,
            uiSettings = MapUiSettings(zoomControlsEnabled = false, mapToolbarEnabled = false),
            contentPadding = PaddingValues(top = 120.dp, bottom = 190.dp),
        ) {
            places.forEach { p ->
                key(p.id) {
                    val markerState = rememberMarkerState(position = LatLng(p.latitude, p.longitude))
                    Marker(
                        state = markerState,
                        title = p.name,
                        snippet = "${p.level.label} • skor ${p.score}",
                        icon = BitmapDescriptorFactory.defaultMarker(p.level.markerHue()),
                        onInfoWindowClick = { onPlaceClick(p.id) },
                    )
                }
            }
        }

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

        LazyRow(
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(places, key = { it.id }) { p ->
                PlaceCard(p, onClick = { onPlaceClick(p.id) }, modifier = Modifier.width(300.dp))
            }
        }
    }
}

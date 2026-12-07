package com.antrianlive.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.antrianlive.app.domain.Place
import com.antrianlive.app.domain.PlaceCategory
import com.antrianlive.app.ui.components.CategoryChips
import com.antrianlive.app.ui.components.EmptyState
import com.antrianlive.app.ui.components.PlaceCard

@Composable
fun PlaceListScreen(
    places: List<Place>,
    currentHour: Int,
    query: String,
    onQueryChange: (String) -> Unit,
    selectedCategory: PlaceCategory?,
    onCategorySelected: (PlaceCategory?) -> Unit,
    onPlaceClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Tempat", style = MaterialTheme.typography.headlineLarge)
                Text(
                    "Yang buka di atas, diurutkan dari yang paling sepi",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("Cari kantin, perpustakaan, …") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = MaterialTheme.shapes.extraLarge,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            )
        }
        item { CategoryChips(selectedCategory, onCategorySelected) }
        if (places.isEmpty()) {
            item {
                EmptyState(Icons.Filled.Search, "Tidak ada hasil", "Coba kata kunci lain atau hapus filter kategori.")
            }
        } else {
            items(places, key = { it.id }) { p ->
                PlaceCard(p, currentHour, onClick = { onPlaceClick(p.id) }, modifier = Modifier.padding(horizontal = 16.dp))
            }
        }
    }
}

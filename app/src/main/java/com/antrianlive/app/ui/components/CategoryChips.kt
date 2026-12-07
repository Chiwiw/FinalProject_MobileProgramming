package com.antrianlive.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.antrianlive.app.domain.PlaceCategory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryChips(selected: PlaceCategory?, onSelected: (PlaceCategory?) -> Unit, modifier: Modifier = Modifier) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
    ) {
        item {
            FilterChip(selected = selected == null, onClick = { onSelected(null) }, label = { Text("Semua") })
        }
        items(PlaceCategory.entries.toList()) { c ->
            FilterChip(
                selected = selected == c,
                onClick = { onSelected(if (selected == c) null else c) },
                label = { Text(c.label) },
                leadingIcon = { Icon(c.icon(), contentDescription = null, modifier = Modifier.size(18.dp)) },
            )
        }
    }
}

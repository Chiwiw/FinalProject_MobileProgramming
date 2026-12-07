package com.antrianlive.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalLibrary
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.ui.graphics.vector.ImageVector
import com.antrianlive.app.domain.PlaceCategory

fun PlaceCategory.icon(): ImageVector = when (this) {
    PlaceCategory.CANTEEN -> Icons.Filled.Restaurant
    PlaceCategory.LIBRARY -> Icons.Filled.LocalLibrary
    PlaceCategory.LOBBY -> Icons.Filled.Apartment
    PlaceCategory.PARKING -> Icons.Filled.LocalParking
}

package com.antrianlive.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalLibrary
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.ui.graphics.vector.ImageVector
import com.antrianlive.app.domain.PlaceCategory

fun PlaceCategory.icon(): ImageVector = when (this) {
    PlaceCategory.CANTEEN -> Icons.Filled.Restaurant
    PlaceCategory.LIBRARY -> Icons.Filled.LocalLibrary
    PlaceCategory.PRINT -> Icons.Filled.Print
    PlaceCategory.PARKING -> Icons.Filled.LocalParking
}

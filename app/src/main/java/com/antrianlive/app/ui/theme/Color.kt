package com.antrianlive.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.antrianlive.app.domain.CrowdLevel

val CrowdQuiet = Color(0xFF16A34A)
val CrowdModerate = Color(0xFFF59E0B)
val CrowdBusy = Color(0xFFEF4444)

val LightColors = lightColorScheme(
    primary = Color(0xFF4F46E5),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0E7FF),
    onPrimaryContainer = Color(0xFF1E1B4B),
    secondary = Color(0xFF0D9488),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCFBF1),
    onSecondaryContainer = Color(0xFF042F2E),
    background = Color(0xFFF6F7FB),
    onBackground = Color(0xFF0F172A),
    surface = Color.White,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE9EDF5),
    onSurfaceVariant = Color(0xFF516074),
    outline = Color(0xFFCBD5E1),
)

val DarkColors = darkColorScheme(
    primary = Color(0xFF818CF8),
    onPrimary = Color(0xFF1E1B4B),
    primaryContainer = Color(0xFF312E81),
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = Color(0xFF2DD4BF),
    onSecondary = Color(0xFF042F2E),
    secondaryContainer = Color(0xFF134E4A),
    onSecondaryContainer = Color(0xFFCCFBF1),
    background = Color(0xFF0B1020),
    onBackground = Color(0xFFE2E8F0),
    surface = Color(0xFF131A33),
    onSurface = Color(0xFFE2E8F0),
    surfaceVariant = Color(0xFF1D2648),
    onSurfaceVariant = Color(0xFF9AA8C0),
    outline = Color(0xFF334155),
)

/** Satu-satunya tempat warna status keramaian didefinisikan. Jangan hardcode warna di screen. */
@Composable
fun CrowdLevel.color(): Color = when (this) {
    CrowdLevel.QUIET -> CrowdQuiet
    CrowdLevel.MODERATE -> CrowdModerate
    CrowdLevel.BUSY -> CrowdBusy
    CrowdLevel.UNKNOWN -> MaterialTheme.colorScheme.outline
}

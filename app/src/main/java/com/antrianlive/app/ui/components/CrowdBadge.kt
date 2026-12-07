package com.antrianlive.app.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.antrianlive.app.domain.CrowdLevel
import com.antrianlive.app.ui.theme.AntrianLiveTheme
import com.antrianlive.app.ui.theme.CrowdQuiet
import com.antrianlive.app.ui.theme.color

@Composable
fun CrowdBadge(level: CrowdLevel, modifier: Modifier = Modifier, closed: Boolean = false) {
    val c = if (closed) CrowdLevel.UNKNOWN.color() else level.color()
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(c.copy(alpha = 0.14f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(c))
        Spacer(Modifier.width(6.dp))
        Text(if (closed) "Tutup" else level.label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}

/** Titik berkedip penanda data "live". */
@Composable
fun LiveDot(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "live")
    val alpha by transition.animateFloat(
        initialValue = 0.35f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "alpha",
    )
    Box(modifier.size(8.dp).clip(CircleShape).background(CrowdQuiet.copy(alpha = alpha)))
}

@PreviewLightDark
@Composable
private fun CrowdBadgePreview() {
    AntrianLiveTheme {
        Row {
            CrowdLevel.entries.forEach { CrowdBadge(it, Modifier.padding(4.dp)) }
            CrowdBadge(CrowdLevel.QUIET, Modifier.padding(4.dp), closed = true)
        }
    }
}

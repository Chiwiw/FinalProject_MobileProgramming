package com.antrianlive.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.antrianlive.app.domain.CrowdLevel
import com.antrianlive.app.ui.theme.AntrianLiveTheme
import com.antrianlive.app.ui.theme.color

private const val BAR_MIN_DB = 20f
private const val BAR_MAX_DB = 90f

/** Bar level suara live. Warna hanya petunjuk visual (bukan hasil model): tenang / sedang / bising. */
@Composable
fun NoiseLevelBar(db: Float?, modifier: Modifier = Modifier) {
    val fraction = db?.let { ((it - BAR_MIN_DB) / (BAR_MAX_DB - BAR_MIN_DB)).coerceIn(0f, 1f) } ?: 0f
    val animated by animateFloatAsState(fraction, tween(220), label = "noiseBar")
    val level = when {
        db == null -> CrowdLevel.UNKNOWN
        db < 45f -> CrowdLevel.QUIET
        db < 65f -> CrowdLevel.MODERATE
        else -> CrowdLevel.BUSY
    }
    val barColor by animateColorAsState(level.color(), label = "noiseBarColor")
    Column(modifier.fillMaxWidth()) {
        LinearProgressIndicator(
            progress = { animated },
            modifier = Modifier.fillMaxWidth().height(10.dp).clip(MaterialTheme.shapes.small),
            color = barColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap = StrokeCap.Round,
            drawStopIndicator = {},
        )
        Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Tenang", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Bising", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@PreviewLightDark
@Composable
private fun NoiseLevelBarPreview() {
    AntrianLiveTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            NoiseLevelBar(38f)
            NoiseLevelBar(58f)
            NoiseLevelBar(78f)
        }
    }
}

package com.antrianlive.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antrianlive.app.domain.CrowdLevel
import com.antrianlive.app.domain.ForecastPoint
import com.antrianlive.app.ui.theme.color

/** Diagram batang prediksi per jam. Batang jam sekarang ditonjolkan, jam lain dibuat lebih transparan. */
@Composable
fun ForecastChart(points: List<ForecastPoint>, currentHour: Int, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().height(140.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        points.forEach { p ->
            val isNow = p.hour == currentHour
            val color = CrowdLevel.fromScore(p.score).color()
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height((p.score.coerceAtLeast(6) * 0.9f).dp)
                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                        .background(color.copy(alpha = if (isNow) 1f else 0.45f)),
                )
                Text(
                    text = if (isNow || p.hour % 3 == 0) "${p.hour}" else "",
                    fontSize = 10.sp,
                    color = if (isNow) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}

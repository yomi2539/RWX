package io.github.mods.areacontrol

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.rwx.mod.api.RgbaColor

@Composable
internal fun AreaControlWindow(state: AreaHudState?) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (state == null || state.zones.isEmpty()) {
            Text("No active area control match", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            Text("Victory at ${state.scoreLimit} points", style = MaterialTheme.typography.titleMedium)
            state.scores.forEach { score -> AreaScorePanel(score, state.scoreLimit) }
            Text("Zones", style = MaterialTheme.typography.titleSmall)
            state.zones.forEach { zone -> AreaZonePanel(zone) }
        }
    }
}

@Composable
private fun AreaScorePanel(score: ScoreView, scoreLimit: Int) {
    val color = score.color.composeColor()
    Surface(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.7f)),
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${score.label}: ${score.score} / $scoreLimit", Modifier.weight(1f), color = color,
                    style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
            LinearProgressIndicator(
                progress = { (score.score.toFloat() / scoreLimit).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                color = color,
            )
            if (score.members.isNotEmpty()) {
                Text(
                    score.members.joinToString(", "), color = color.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun AreaZonePanel(zone: ZoneView) {
    val color = if (zone.contested) Color(0xFFFFCD48) else zone.color.composeColor()
    val progressColor = if (zone.contested) color else zone.targetColor.composeColor()
    Surface(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.6f)),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                if (zone.contested) "${zone.id} !" else zone.id, Modifier.width(140.dp), color = color,
                style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            LinearProgressIndicator(
                progress = { zone.progress },
                modifier = Modifier.weight(1f).padding(vertical = 4.dp),
                color = progressColor,
            )
            Text(
                if (zone.contested) "Contested" else "${zone.owner} ${(zone.progress * 100f).toInt()}%",
                color = color, style = MaterialTheme.typography.bodyMedium, maxLines = 1,
            )
        }
    }
}

private fun RgbaColor.composeColor() = Color(red / 255f, green / 255f, blue / 255f, alpha / 255f)

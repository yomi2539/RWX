package io.github.mods.areacontrol

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.rwx.mod.api.RgbaColor

@Composable
internal fun AreaControlHud(state: AreaHudState) {
    if (state.zones.isEmpty()) return
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val compact = maxWidth < 560.dp || maxHeight < 420.dp
        val padding = if (compact) 6.dp else 8.dp
        val scoreWidth = if (compact) 96.dp else 110.dp
        val zoneWidth = if (compact) 76.dp else 92.dp
        val expandedMembers = remember { mutableStateMapOf<String, Boolean>() }
        Box(Modifier.fillMaxSize().padding(padding)) {
            Surface(
                Modifier.align(Alignment.TopCenter).widthIn(min = if (compact) 150.dp else 180.dp, max = 560.dp),
                shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    Modifier.padding(horizontal = if (compact) 8.dp else 12.dp, vertical = if (compact) 6.dp else 8.dp),
                    verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        state.scores.forEach { score ->
                            Column {
                                Text(
                                    "${score.label}: ${score.score} / ${state.scoreLimit}",
                                    color = score.color.composeColor(),
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1
                                )
                                if (score.members.isNotEmpty()) {
                                    val expanded = expandedMembers[score.label] == true
                                    Text(
                                        "×${score.members.size} ${if (expanded) "▾" else "▸"}",
                                        color = score.color.composeColor().copy(alpha = 0.82f),
                                        style = MaterialTheme.typography.labelSmall, maxLines = 1,
                                        modifier = Modifier.width(scoreWidth).clickable {
                                            expandedMembers[score.label] = !expanded
                                        })
                                    if (expanded) {
                                        score.members.forEach { member ->
                                            Text(
                                                member,
                                                color = score.color.composeColor().copy(alpha = 0.82f),
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.width(scoreWidth)
                                            )
                                        }
                                    }
                                }
                                LinearProgressIndicator(
                                    progress = { (score.score.toFloat() / state.scoreLimit).coerceIn(0f, 1f) },
                                    modifier = Modifier.width(scoreWidth).height(3.dp),
                                    color = score.color.composeColor()
                                )
                            }
                        }
                    }
                    if (compact) {
                        Row(
                            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            state.zones.forEach { zone -> AreaZoneChip(zone, Modifier.width(zoneWidth)) }
                        }
                    } else {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            state.zones.forEach { zone -> AreaZoneChip(zone, Modifier.weight(1f)) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AreaZoneChip(zone: ZoneView, modifier: Modifier) {
    val color = if (zone.contested) Color(0xFFFFCD48) else zone.color.composeColor()
    val progressColor = if (zone.contested) color else zone.targetColor.composeColor()
    Surface(
        modifier, shape = RoundedCornerShape(4.dp), color = color.copy(alpha = 0.18f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.8f))
    ) {
        Column(
            Modifier.padding(horizontal = 4.dp, vertical = 3.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                if (zone.contested) "${zone.id} !" else zone.id, color = color,
                style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            LinearProgressIndicator(
                progress = { zone.progress },
                modifier = Modifier.fillMaxWidth().height(2.dp),
                color = progressColor
            )
        }
    }
}

private fun RgbaColor.composeColor() = Color(red / 255f, green / 255f, blue / 255f, alpha / 255f)

package io.github.rwx.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.rwx.i18n.I18n
import io.github.rwx.session.BattleRoomPlayerSnapshot
import io.github.rwx.ui.Corners
import io.github.rwx.ui.Layout
import io.github.rwx.ui.LocalColorScheme
import io.github.rwx.ui.Spacing
import io.github.rwx.ui.model.BattleRoomTeamColors
import io.github.rwx.ui.style.Checkbox
import io.github.rwx.ui.style.stylePanelShape

@Composable
fun PlayerTableHeader(
    modifier: Modifier = Modifier,
    multiSelect: Boolean = false,
) {
    val palette = LocalColorScheme.current.palette
    Row(
        modifier.fillMaxWidth()
            .background(palette.surfaceRaised, stylePanelShape(RoundedCornerShape(Corners.sm)))
            .border(1.dp, palette.borderSubtle, stylePanelShape(RoundedCornerShape(Corners.sm)))
            .padding(Spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (multiSelect) Spacer(Modifier.width(24.dp + Spacing.sm))
        Text(I18n.battleroom.heading.name(), Modifier.weight(0.45f), style = MaterialTheme.typography.labelLarge)
        Text(I18n.battleroom.heading.spawn(), Modifier.weight(0.16f), style = MaterialTheme.typography.labelLarge)
        Text(I18n.battleroom.heading.team(), Modifier.weight(0.19f), style = MaterialTheme.typography.labelLarge)
        Text(I18n.battleroom.heading.ping(), Modifier.weight(0.20f), style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun PlayerTableRow(
    player: BattleRoomPlayerSnapshot,
    modifier: Modifier = Modifier,
    multiSelect: Boolean = false,
    selected: Boolean = false,
    statusDescription: String? = null,
    interactionModifier: Modifier = Modifier,
    animatePress: Boolean = false,
) {
    val palette = LocalColorScheme.current.palette
    val shape = stylePanelShape(RoundedCornerShape(Corners.sm))
    val nameColor = if (player.isSpectator || !player.isReady) palette.textDisabled
    else teamColor(player.nameColorIndex, palette.textPrimary)
    val base = if (multiSelect && selected) palette.primaryContainer else palette.surfaceSunken
    Row(
        modifier.fillMaxWidth()
            .heightIn(min = if (multiSelect) Layout.barMinHeight else Layout.compactBarMinHeight)
            .background(base, shape)
            .border(1.dp, palette.borderSubtle, shape)
            .then(
                if (statusDescription != null) Modifier.semantics { stateDescription = statusDescription }
                else Modifier
            )
            .then(interactionModifier)
            .padding(Spacing.sm)
            .pressScale(animatePress),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (multiSelect) {
            Checkbox(selected, onCheckedChange = null, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(Spacing.sm))
        }
        Text(player.name, Modifier.weight(0.45f), color = nameColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(
            player.spawnLabel,
            Modifier.weight(0.16f),
            color = if (player.isSpectator) palette.textDisabled
            else teamColor(player.spawnColorIndex, palette.textSecondary),
        )
        Text(
            player.teamLabel,
            Modifier.weight(0.19f),
            color = if (player.isSpectator) palette.textDisabled
            else teamColor(player.teamColorIndex, palette.textSecondary),
        )
        Text(
            player.pingLabel,
            Modifier.weight(0.20f),
            color = if (player.isSpectator) palette.textDisabled else palette.textSecondary,
        )
    }
}

private fun teamColor(index: Int, fallback: Color): Color =
    BattleRoomTeamColors.colorFor(index, fallback)

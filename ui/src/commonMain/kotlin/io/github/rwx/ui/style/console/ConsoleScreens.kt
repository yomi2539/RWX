package io.github.rwx.ui.style.console

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.rwx.AppMetadata
import io.github.rwx.app.AppAction
import io.github.rwx.i18n.I18n
import io.github.rwx.ui.LocalColorScheme
import io.github.rwx.ui.component.AssetIcon
import io.github.rwx.ui.component.GameMapPreviewImage
import io.github.rwx.ui.component.GradientText
import io.github.rwx.ui.component.MapPreviewImage
import io.github.rwx.ui.generated.resources.*
import io.github.rwx.ui.model.MainMenuAction
import io.github.rwx.ui.model.MainMenuItem
import io.github.rwx.ui.model.MainMenuOverview
import io.github.rwx.ui.style.*
import org.jetbrains.compose.resources.DrawableResource

@Composable
internal fun MainMenu(context: UiScreenContext) {
    val state = context.state
    val p = LocalColorScheme.current.palette
    val items = state.mainMenuItems.filterNot { it.action == MainMenuAction.About || it.action == MainMenuAction.Exit }
    val footer = state.mainMenuItems.filter { it.action == MainMenuAction.About || it.action == MainMenuAction.Exit }
    val tools = items.filter { it.action == MainMenuAction.Mods || it.action == MainMenuAction.ResourceBrowser || it.action == MainMenuAction.Settings }
    val operations = items.filterNot { it.action == MainMenuAction.Continue || it in tools }
    val menuOrder = operations + tools
    val background = if (state.menuBackgroundVisible) Color.Transparent else p.surfaceBase

    BoxWithConstraints(Modifier.fillMaxSize().background(background).testTag("console-main-menu")) {
        val wide = (maxWidth >= 900.dp && maxHeight >= 560.dp) || (maxWidth > maxHeight && maxWidth >= 600.dp)
        val compact = maxHeight < 420.dp
        val tight = maxHeight < 280.dp
        val margin = if (tight) 8.dp else if (compact) 12.dp else if (maxWidth < 600.dp) 20.dp else 32.dp
        val menuWidth = if (maxWidth < 760.dp) 280.dp else 380.dp
        Column(
            Modifier.widthIn(max = 1440.dp).fillMaxSize().align(Alignment.Center).padding(margin),
            verticalArrangement = Arrangement.spacedBy(if (tight) 8.dp else if (compact) 12.dp else 20.dp),
        ) {
            MainMenuHeader(compact)
            Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                Column(
                    if (wide) Modifier.width(menuWidth).fillMaxHeight() else Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(if (tight) 8.dp else 12.dp),
                ) {
                    Column(
                        Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp),
                    ) {
                        ItemGroup(I18n.mainmenu.operations(), operations, menuOrder, context, compact)
                        ItemGroup(I18n.mainmenu.toolsAndSettings(), tools, menuOrder, context, compact)
                        if (!wide && state.mainMenuOverview != null) {
                            OverviewPanel(state.mainMenuOverview, context, Modifier.fillMaxWidth(), compact = true)
                        }
                    }
                }
                if (wide) OverviewPanel(state.mainMenuOverview ?: MainMenuOverview(), context, Modifier.weight(1f))
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (wide) {
                    Box(Modifier.size(8.dp).background(p.primary, CutCornerShape(2.dp)))
                    Text(LocalColorScheme.current.displayName, Modifier.weight(1f), color = p.textSecondary,
                        style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                footer.forEach { item ->
                    TextButton(
                        onClick = { context.dispatch(AppAction.Menu(item.action)) },
                        modifier = Modifier.then(if (!wide) Modifier.weight(1f) else Modifier)
                            .testTag("main-menu-${item.action.name}"),
                    ) {
                        AssetIcon(item.action.menuIcon, 20.dp, LocalContentColor.current)
                        Spacer(Modifier.width(8.dp))
                        Text(item.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
private fun MainMenuHeader(compact: Boolean) {
    val p = LocalColorScheme.current.palette
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(Modifier.width(if (compact) 100.dp else 148.dp).height(if (compact) 32.dp else 48.dp)) {
                GradientText("RWX", Modifier.testTag("main-menu-title"),
                    fontSize = if (compact) 28.sp else 38.sp, startColor = p.secondary, endColor = p.primary)
            }
            if (!compact) Text(AppMetadata.APP_NAME, color = p.textSecondary,
                style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun ItemGroup(title: String, items: List<MainMenuItem>, commands: List<MainMenuItem>,
                      context: UiScreenContext, compact: Boolean) {
    if (items.isEmpty()) return
    val p = LocalColorScheme.current.palette
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, color = p.textSecondary, style = MaterialTheme.typography.labelSmall)
            Box(Modifier.weight(1f).height(1.dp).background(p.borderSubtle))
        }
        items.forEach { Item(commands.indexOf(it) + 1, it, context, compact) }
    }
}

@Composable
private fun Item(number: Int, item: MainMenuItem, context: UiScreenContext, compact: Boolean) {
    val content: @Composable RowScope.() -> Unit = {
        val color = LocalContentColor.current
        AssetIcon(
            item.action.menuIcon,
            if (compact) 22.dp else 26.dp,
            color,
            Modifier.testTag("main-menu-icon-${item.action.name}")
        )
        Spacer(Modifier.width(12.dp))
        Text(
            item.label, Modifier.weight(1f), maxLines = 2, overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium
        )
        Spacer(Modifier.width(12.dp))
        Text(
            number.toString().padStart(2, '0'), color = color.copy(alpha = 0.55f),
            fontFamily = FontFamily.Monospace, fontSize = 11.sp
        )
    }
    val modifier = Modifier.fillMaxWidth().heightIn(min = if (compact) 48.dp else 56.dp)
        .testTag("main-menu-${item.action.name}")
    val onClick = { context.dispatch(AppAction.Menu(item.action)) }
    val padding = PaddingValues(horizontal = 16.dp, vertical = if (compact) 6.dp else 10.dp)
    OutlinedButton(onClick, modifier, contentPadding = padding, content = content)
}

@Composable
private fun OverviewPanel(overview: MainMenuOverview, context: UiScreenContext, modifier: Modifier, compact: Boolean = false) {
    val p = LocalColorScheme.current.palette
    Surface(modifier, color = p.surfaceSunken) {
        Column(Modifier.fillMaxWidth().then(if (!compact) Modifier.verticalScroll(rememberScrollState()) else Modifier)
            .padding(if (compact) 16.dp else 24.dp).testTag("main-menu-overview"),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            OverviewHeading(I18n.mainmenu.overview.currentGame(), MainMenuAction.Continue)
            val game = overview.game
            if (game == null) {
                Text(I18n.mainmenu.overview.noGame(), color = p.textSecondary,
                    style = MaterialTheme.typography.bodyMedium)
            } else {
                Box(Modifier.fillMaxWidth().height(if (compact) 140.dp else 180.dp).background(p.surfaceBase)) {
                    val preview = game.preview
                    if (preview != null) GameMapPreviewImage(preview, game.mapName)
                    else MapPreviewImage(game.mapPath?.takeIf { it.endsWith(".tmx", ignoreCase = true) }
                        ?.dropLast(4)?.plus("_map.png"), overview.revision, Modifier.fillMaxSize(), mapPath = game.mapPath)
                }
                Text(game.mapName.ifBlank { I18n.mainmenu.overview.currentMap() }, color = p.textPrimary,
                    style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(I18n.mainmenu.overview.elapsed() + "  ${game.elapsedSeconds / 60}:${(game.elapsedSeconds % 60).toString().padStart(2, '0')}",
                    color = p.textSecondary, style = MaterialTheme.typography.bodySmall)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button({ context.dispatch(AppAction.Menu(MainMenuAction.Continue)) },
                        Modifier.weight(1f).testTag("overview-resume")) {
                        Text(I18n.mainmenu.`continue`())
                    }
                    OutlinedButton({ context.dispatch(AppAction.DiscardGame) },
                        Modifier.weight(1f).testTag("overview-discard")) {
                        Text(I18n.mainmenu.overview.discardGame(), color = p.danger)
                    }
                }
            }
            OverviewDivider()
            OverviewHeading(I18n.mainmenu.overview.recentReplays(), MainMenuAction.WatchReplay)
            if (overview.recentReplays.isEmpty()) {
                Text(I18n.mainmenu.overview.noReplays(), color = p.textSecondary,
                    style = MaterialTheme.typography.bodySmall)
            }
            overview.recentReplays.forEach { replay ->
                OutlinedButton({ context.dispatch(AppAction.MenuReplay(overview.revision, replay.replayName)) },
                    Modifier.fillMaxWidth().testTag("overview-replay:${replay.replayName}")) {
                    AssetIcon(MainMenuAction.WatchReplay.menuIcon, 22.dp, LocalContentColor.current)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            replay.displayName, maxLines = 2, overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            "${replay.modifiedAt} · ${replay.sizeLabel}", color = p.textSecondary,
                            style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OverviewHeading(title: String, action: MainMenuAction) {
    val p = LocalColorScheme.current.palette
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        AssetIcon(action.menuIcon, 20.dp, p.primary)
        Text(title, color = p.primary, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun OverviewDivider() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(LocalColorScheme.current.palette.borderSubtle))
}

internal val MainMenuAction.menuIcon: DrawableResource
    get() = when (this) {
        MainMenuAction.Continue -> Res.drawable.`continue`
        MainMenuAction.SinglePlayer -> Res.drawable.map
        MainMenuAction.WatchReplay -> Res.drawable.replay
        MainMenuAction.Sandbox -> Res.drawable.sandbox
        MainMenuAction.Multiplayer, MainMenuAction.P2PMultiplayer -> Res.drawable.multiplayer
        MainMenuAction.Settings -> Res.drawable.settings
        MainMenuAction.Mods -> Res.drawable.mods
        MainMenuAction.ResourceBrowser -> Res.drawable.search
        MainMenuAction.About -> Res.drawable.help
        MainMenuAction.Exit -> Res.drawable.exit
    }
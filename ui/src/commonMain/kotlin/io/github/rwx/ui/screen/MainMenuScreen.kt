package io.github.rwx.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.rwx.AppMetadata
import io.github.rwx.app.AppAction
import io.github.rwx.ui.*
import io.github.rwx.ui.component.GradientText
import io.github.rwx.ui.model.MainMenuAction
import io.github.rwx.ui.model.MainMenuItem
import io.github.rwx.ui.model.MainMenuOverview
import io.github.rwx.ui.style.UiScreenContext
import io.github.rwx.ui.style.console.MainMenu

/** The host fallback uses the same default menu as the selected tactical style. */
@Composable
fun MainMenuScreen(
    items: List<MainMenuItem>,
    colorSchemeId: ColorSchemeId = ColorSchemeRegistry.defaultSchemeId,
    menuBackgroundVisible: Boolean = false,
    enableAnimations: Boolean = true,
    overview: MainMenuOverview? = null,
    onReplayAction: (Long, String) -> Unit = { _, _ -> },
    onMenuAction: (MainMenuAction) -> Unit = {},
    onDiscardGame: () -> Unit = {},
) {
    val scheme = ColorSchemeRegistry.schemeFor(colorSchemeId).withOverlayOpacity(LocalOverlayOpacity.current)
    CompositionLocalProvider(LocalColorScheme provides scheme) {
        MainMenu(UiScreenContext(
            state = AppUiState(screen = AppScreen.MainMenu, composeEnabled = true, mainMenuItems = items,
                mainMenuOverview = overview, colorSchemeId = colorSchemeId, enableAnimations = enableAnimations,
                menuBackgroundVisible = menuBackgroundVisible),
            dispatch = { action ->
                when (action) {
                    is AppAction.Menu -> onMenuAction(action.action)
                    is AppAction.MenuReplay -> onReplayAction(action.revision, action.replayName)
                    AppAction.DiscardGame -> onDiscardGame()
                    else -> Unit
                }
            },
            defaultContent = {},
        ))
    }
}

@Composable
internal fun MainMenuHeader(
    contentWidth: Dp,
    scheme: Scheme,
    isShortLandscape: Boolean,
) {
    // Title with gradient
    Box(
        modifier = Modifier
            .width(contentWidth)
            .height(if (isShortLandscape) 88.dp else 128.dp)
            .padding(bottom = Spacing.xs)
    ) {
        GradientText(
            text = "RWX",
            fontSize = if (isShortLandscape) 64.sp else Fonts.displayTitle,
            startColor = scheme.palette.secondary,
            endColor = scheme.palette.primary,
            textAlign = TextAlign.Center
        )
    }

    // Subtitle
    Text(
        text = AppMetadata.APP_NAME,
        modifier = Modifier
            .width(contentWidth)
            .padding(bottom = if (isShortLandscape) Spacing.sm else Spacing.xl),
        fontSize = Fonts.bodySmall,
        color = scheme.palette.textSecondary,
        textAlign = TextAlign.Center
    )
}

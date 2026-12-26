package io.github.rwx.app

import io.github.rwx.ui.model.*

internal sealed interface AppCommand {
    data class Menu(val action: MainMenuAction) : AppCommand
    data class MenuReplay(val replay: ReplayEntry) : AppCommand
    data object DiscardGame : AppCommand
    data class LevelSelect(val action: LevelSelectAction) : AppCommand
    data class ReplaySelect(val action: ReplaySelectAction) : AppCommand
    data class Settings(val action: SettingsAction) : AppCommand
    data class Multiplayer(val action: MultiplayerAction) : AppCommand
    data class BattleRoom(val action: BattleRoomAction) : AppCommand
    data class Mods(val action: ModsAction) : AppCommand
    data class ResourceBrowser(val action: ResourceBrowserAction) : AppCommand
}

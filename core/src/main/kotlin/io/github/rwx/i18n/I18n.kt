package io.github.rwx.i18n

// Auto-generated file - Do not modify
object I18n : I18nCatalog() {
    object battleroom {
        val addAI = I18nText("battleroom.addAI")

        object admin {
            val addAiFailed = I18nText("battleroom.admin.addAiFailed")

            val addAiRequires = I18nText("battleroom.admin.addAiRequires")

            val applyOptionsFailed = I18nText("battleroom.admin.applyOptionsFailed")

            val applyPlayerFailed = I18nText("battleroom.admin.applyPlayerFailed")

            val chatFailed = I18nText("battleroom.admin.chatFailed")

            val chatRequires = I18nText("battleroom.admin.chatRequires")

            val kick = I18nText("battleroom.admin.kick")

            val kickFailed = I18nText("battleroom.admin.kickFailed")

            val optionsHint = I18nText("battleroom.admin.optionsHint")

            val optionsRequires = I18nText("battleroom.admin.optionsRequires")

            val playerHint = I18nText("battleroom.admin.playerHint")

            val playerRequires = I18nText("battleroom.admin.playerRequires")

            val playerTitle = I18nText("battleroom.admin.playerTitle")

            val removeAi = I18nText("battleroom.admin.removeAi")

        }

        object batch {
            val clear = I18nText("battleroom.batch.clear")

            val failed = I18nText("battleroom.batch.failed")

            val remove = I18nText("battleroom.batch.remove")

            val removeHint = I18nText("battleroom.batch.removeHint")

            val requiresHost = I18nText("battleroom.batch.requiresHost")

            val roomDefault = I18nText("battleroom.batch.roomDefault")

            val select = I18nText("battleroom.batch.select")

            val selectAll = I18nText("battleroom.batch.selectAll")

            val selected = I18nText("battleroom.batch.selected")

            val setTeam = I18nText("battleroom.batch.setTeam")

        }

        val changeTeam = I18nText("battleroom.changeTeam")

        val chat = I18nText("battleroom.chat")

        val close = I18nText("battleroom.close")

        val emptyChat = I18nText("battleroom.emptyChat")

        object flag {
            val mods = I18nText("battleroom.flag.mods")

            val password = I18nText("battleroom.flag.password")

        }

        object heading {
            val name = I18nText("battleroom.heading.name")

            val ping = I18nText("battleroom.heading.ping")

            val spawn = I18nText("battleroom.heading.spawn")

            val team = I18nText("battleroom.heading.team")

        }

        val host = I18nText("battleroom.host")

        val noPlayers = I18nText("battleroom.noPlayers")

        object options : I18nNode("battleroom.options") {
            object ai {
                val easy = I18nText("battleroom.options.ai.easy")

                val hard = I18nText("battleroom.options.ai.hard")

                val impossible = I18nText("battleroom.options.ai.impossible")

                val medium = I18nText("battleroom.options.ai.medium")

                val veryEasy = I18nText("battleroom.options.ai.veryEasy")

                val veryHard = I18nText("battleroom.options.ai.veryHard")

            }

            val aiDifficulty = I18nText("battleroom.options.aiDifficulty")

            val auto = I18nText("battleroom.options.auto")

            object compat {
                val originalBlocked = I18nText("battleroom.options.compat.originalBlocked")

                val p2pEnabled = I18nText("battleroom.options.compat.p2pEnabled")

                val singlePlayer = I18nText("battleroom.options.compat.singlePlayer")

            }

            object detail {
                val fixedAlly = I18nText("battleroom.options.detail.fixedAlly")

                val fog = I18nText("battleroom.options.detail.fog")

                val income = I18nText("battleroom.options.detail.income")

                val noNukes = I18nText("battleroom.options.detail.noNukes")

                val requiredMods = I18nText("battleroom.options.detail.requiredMods")

                val roomLocked = I18nText("battleroom.options.detail.roomLocked")

                val sharedControl = I18nText("battleroom.options.detail.sharedControl")

                val startingCredits = I18nText("battleroom.options.detail.startingCredits")

                val startingUnits = I18nText("battleroom.options.detail.startingUnits")

            }

            object fog : I18nNode("battleroom.options.fog") {
                val basic = I18nText("battleroom.options.fog.basic")

                val los = I18nText("battleroom.options.fog.los")

                val none = I18nText("battleroom.options.fog.none")

            }

            val income = I18nText("battleroom.options.income")

            val maxPlayers = I18nText("battleroom.options.maxPlayers")

            val overrideAiDifficulty = I18nText("battleroom.options.overrideAiDifficulty")

            val overrideStartingUnits = I18nText("battleroom.options.overrideStartingUnits")

            val revealedMap = I18nText("battleroom.options.revealedMap")

            val serverFallback = I18nText("battleroom.options.serverFallback")

            val spawnPoint = I18nText("battleroom.options.spawnPoint")

            val startingCredits = I18nText("battleroom.options.startingCredits")

            val startingUnits = I18nText("battleroom.options.startingUnits")

            object team {
                val allVs2 = I18nText("battleroom.options.team.allVs2")

                val allVsAI = I18nText("battleroom.options.team.allVsAI")

                val ffa = I18nText("battleroom.options.team.ffa")

                val noChange = I18nText("battleroom.options.team.noChange")

                val random = I18nText("battleroom.options.team.random")

                val sides2 = I18nText("battleroom.options.team.sides2")

                val sides3 = I18nText("battleroom.options.team.sides3")

                val spectators = I18nText("battleroom.options.team.spectators")

            }

            val teamLayout = I18nText("battleroom.options.teamLayout")

            object toggle {
                val allowSpectators = I18nText("battleroom.options.toggle.allowSpectators")

                val fixedAlly = I18nText("battleroom.options.toggle.fixedAlly")

                val lockRoom = I18nText("battleroom.options.toggle.lockRoom")

                val noNukes = I18nText("battleroom.options.toggle.noNukes")

                val sharedControl = I18nText("battleroom.options.toggle.sharedControl")

                val teamLock = I18nText("battleroom.options.toggle.teamLock")

            }

            object units {
                val custom = I18nText("battleroom.options.units.custom")

                val engineers3 = I18nText("battleroom.options.units.engineers3")

                val engineersNoCC = I18nText("battleroom.options.units.engineersNoCC")

                val normal = I18nText("battleroom.options.units.normal")

                val smallArmy = I18nText("battleroom.options.units.smallArmy")

                val spider = I18nText("battleroom.options.units.spider")

            }

        }

        val players = I18nText("battleroom.players")

        val ready = I18nText("battleroom.ready")

        val send = I18nText("battleroom.send")

        val sendMessage = I18nText("battleroom.sendMessage")

        val spectator = I18nText("battleroom.spectator")

        val start = I18nText("battleroom.start")

        object status {
            val ai = I18nText("battleroom.status.ai")

            val notReady = I18nText("battleroom.status.notReady")

            val ready = I18nText("battleroom.status.ready")

            val spectator = I18nText("battleroom.status.spectator")

            val you = I18nText("battleroom.status.you")

        }

        val title = I18nText("battleroom.title")

        val unableToStartGame = I18nText("battleroom.unableToStartGame")

        val unavailable = I18nText("battleroom.unavailable")

        val waiting = I18nText("battleroom.waiting")

    }

    object common {
        val actionUnavailable = I18nText("common.actionUnavailable")

        val back = I18nText("common.back")

        val cancel = I18nText("common.cancel")

        val close = I18nText("common.close")

        val join = I18nText("common.join")

        val no = I18nText("common.no")

        val noPreview = I18nText("common.noPreview")

        val ok = I18nText("common.ok")

        val required = I18nText("common.required")

        val retry = I18nText("common.retry")

        val save = I18nText("common.save")

        val unknown = I18nText("common.unknown")

    }

    object gamestart {
        val message = I18nText("gamestart.message")

        val startNew = I18nText("gamestart.startNew")

        val title = I18nText("gamestart.title")

    }

    object ingame {
        object chat {
            val empty = I18nText("ingame.chat.empty")

            val hint = I18nText("ingame.chat.hint")

            val teamChat = I18nText("ingame.chat.teamChat")

        }

        object exit {
            val message = I18nText("ingame.exit.message")

        }

        object export {
            val hint = I18nText("ingame.export.hint")

            val message = I18nText("ingame.export.message")

            val title = I18nText("ingame.export.title")

        }

        object players {
            val empty = I18nText("ingame.players.empty")

        }

        object save {
            val hint = I18nText("ingame.save.hint")

            val message = I18nText("ingame.save.message")

            val title = I18nText("ingame.save.title")

        }

    }

    object levelselect {
        object compatibility {
            val p2p = I18nText("levelselect.compatibility.p2p")

            val singlePlayer = I18nText("levelselect.compatibility.singlePlayer")

        }

        val emptyNoMatch = I18nText("levelselect.emptyNoMatch")

        val emptySavedGames = I18nText("levelselect.emptySavedGames")

        object filter {
            val all = I18nText("levelselect.filter.all")

            val mapType = I18nText("levelselect.filter.mapType")

            val rwxModes = I18nText("levelselect.filter.rwxModes")

        }

        val loadError = I18nText("levelselect.loadError")

        val players = I18nText("levelselect.players")

        val scenario = I18nText("levelselect.scenario")

        val searchHint = I18nText("levelselect.searchHint")

        object sort {
            val default = I18nText("levelselect.sort.default")

            val name = I18nText("levelselect.sort.name")

            val players = I18nText("levelselect.sort.players")

            val title = I18nText("levelselect.sort.title")

        }

    }

    object loading {
        val loading = I18nText("loading.loading")

    }

    object mainmenu {
        object about : I18nNode("mainmenu.about") {
            val github = I18nText("mainmenu.about.github")

            val license = I18nText("mainmenu.about.license")

            val licenseValue = I18nText("mainmenu.about.licenseValue")

            val message = I18nText("mainmenu.about.message")

            val openLinkFailed = I18nText("mainmenu.about.openLinkFailed")

            val qq = I18nText("mainmenu.about.qq")

            val title = I18nText("mainmenu.about.title")

            val version = I18nText("mainmenu.about.version")

            val versionCheckValue = I18nText("mainmenu.about.versionCheckValue")

        }

        val `continue` = I18nText("mainmenu.continue")

        val exit = I18nText("mainmenu.exit")

        val help = I18nText("mainmenu.help")

        val mods = I18nText("mainmenu.mods")

        val multiplayer = I18nText("mainmenu.multiplayer")

        val operations = I18nText("mainmenu.operations")

        object overview {
            val currentGame = I18nText("mainmenu.overview.currentGame")

            val currentMap = I18nText("mainmenu.overview.currentMap")

            val discardGame = I18nText("mainmenu.overview.discardGame")

            val discardGameConfirm = I18nText("mainmenu.overview.discardGameConfirm")

            val elapsed = I18nText("mainmenu.overview.elapsed")

            val noGame = I18nText("mainmenu.overview.noGame")

            val noReplays = I18nText("mainmenu.overview.noReplays")

            val recentReplays = I18nText("mainmenu.overview.recentReplays")

        }

        val p2pMultiplayer = I18nText("mainmenu.p2pMultiplayer")

        val resourceBrowser = I18nText("mainmenu.resourceBrowser")

        val settings = I18nText("mainmenu.settings")

        val singlePlayer = I18nText("mainmenu.singlePlayer")

        val toolsAndSettings = I18nText("mainmenu.toolsAndSettings")

        val watchReplay = I18nText("mainmenu.watchReplay")

    }

    object mapload {
        val message = I18nText("mapload.message")

        val title = I18nText("mapload.title")

    }

    object modWindow {
        val back = I18nText("modWindow.back")

        val emptyMessage = I18nText("modWindow.emptyMessage")

        val emptyTitle = I18nText("modWindow.emptyTitle")

    }

    object modimport {
        val chooseFile = I18nText("modimport.chooseFile")

        val chooseTitle = I18nText("modimport.chooseTitle")

        val message = I18nText("modimport.message")

        val title = I18nText("modimport.title")

    }

    object mods {
        val apply = I18nText("mods.apply")

        val back = I18nText("mods.back")

        object delete : I18nNode("mods.delete") {
            val failed = I18nText("mods.delete.failed")

        }

        val description = I18nText("mods.description")

        val disable = I18nText("mods.disable")

        val disableAll = I18nText("mods.disableAll")

        val disabled = I18nText("mods.disabled")

        val empty = I18nText("mods.empty")

        val enable = I18nText("mods.enable")

        val enabled = I18nText("mods.enabled")

        val error = I18nText("mods.error")

        val filter = I18nText("mods.filter")

        val importFile = I18nText("mods.importFile")

        val more = I18nText("mods.more")

        object reload : I18nNode("mods.reload") {
            val done = I18nText("mods.reload.done")

            val failed = I18nText("mods.reload.failed")

            val message = I18nText("mods.reload.message")

            val title = I18nText("mods.reload.title")

        }

        val settings = I18nText("mods.settings")

        val title = I18nText("mods.title")

    }

    object multiplayer {
        val configurePlayerName = I18nText("multiplayer.configurePlayerName")

        val connectingTo = I18nText("multiplayer.connectingTo")

        object heading {
            val host = I18nText("multiplayer.heading.host")

            val map = I18nText("multiplayer.heading.map")

            val players = I18nText("multiplayer.heading.players")

            val state = I18nText("multiplayer.heading.state")

            val transport = I18nText("multiplayer.heading.transport")

            val version = I18nText("multiplayer.heading.version")

        }

        val hostFailed = I18nText("multiplayer.hostFailed")

        val hostGame = I18nText("multiplayer.hostGame")

        val hostGameInfo = I18nText("multiplayer.hostGameInfo")

        val hostP2pGameInfo = I18nText("multiplayer.hostP2pGameInfo")

        val hostPassword = I18nText("multiplayer.hostPassword")

        val hostPasswordHint = I18nText("multiplayer.hostPasswordHint")

        val hostStartP2p = I18nText("multiplayer.hostStartP2p")

        val hostStartPrivate = I18nText("multiplayer.hostStartPrivate")

        val hostStartPublic = I18nText("multiplayer.hostStartPublic")

        val hostUseMods = I18nText("multiplayer.hostUseMods")

        val joinLastGame = I18nText("multiplayer.joinLastGame")

        val joinP2pRoom = I18nText("multiplayer.joinP2pRoom")

        val joinP2pRoomInput = I18nText("multiplayer.joinP2pRoomInput")

        val joinServer = I18nText("multiplayer.joinServer")

        val joinServerHint = I18nText("multiplayer.joinServerHint")

        val joinServerInput = I18nText("multiplayer.joinServerInput")

        val joinServerQuestion = I18nText("multiplayer.joinServerQuestion")

        val joiningRoom = I18nText("multiplayer.joiningRoom")

        val lobbySettings = I18nText("multiplayer.lobbySettings")

        val missingJoinInput = I18nText("multiplayer.missingJoinInput")

        val missingPlayerName = I18nText("multiplayer.missingPlayerName")

        object modTransfer {
            val busy = I18nText("multiplayer.modTransfer.busy")

            val checking = I18nText("multiplayer.modTransfer.checking")

            val connecting = I18nText("multiplayer.modTransfer.connecting")

            val downloading = I18nText("multiplayer.modTransfer.downloading")

            val failed = I18nText("multiplayer.modTransfer.failed")

            val hosting = I18nText("multiplayer.modTransfer.hosting")

            val joinPrepared = I18nText("multiplayer.modTransfer.joinPrepared")

            val loading = I18nText("multiplayer.modTransfer.loading")

            val manual = I18nText("multiplayer.modTransfer.manual")

            val password = I18nText("multiplayer.modTransfer.password")

            val recovery = I18nText("multiplayer.modTransfer.recovery")

            val restoring = I18nText("multiplayer.modTransfer.restoring")

            val share = I18nText("multiplayer.modTransfer.share")

            val title = I18nText("multiplayer.modTransfer.title")

            val trust = I18nText("multiplayer.modTransfer.trust")

            val trustTitle = I18nText("multiplayer.modTransfer.trustTitle")

            val waiting = I18nText("multiplayer.modTransfer.waiting")

        }

        val noRooms = I18nText("multiplayer.noRooms")

        val p2pRoomIdHint = I18nText("multiplayer.p2pRoomIdHint")

        val playerNameHint = I18nText("multiplayer.playerNameHint")

        val playerNamePrompt = I18nText("multiplayer.playerNamePrompt")

        object roomInfo {
            val host = I18nText("multiplayer.roomInfo.host")

            val map = I18nText("multiplayer.roomInfo.map")

            val mods = I18nText("multiplayer.roomInfo.mods")

            val password = I18nText("multiplayer.roomInfo.password")

            val players = I18nText("multiplayer.roomInfo.players")

            val state = I18nText("multiplayer.roomInfo.state")

            val transport = I18nText("multiplayer.roomInfo.transport")

            val version = I18nText("multiplayer.roomInfo.version")

        }

        val roomNoLongerListed = I18nText("multiplayer.roomNoLongerListed")

        val searching = I18nText("multiplayer.searching")

        object state {
            val unknown = I18nText("multiplayer.state.unknown")

        }

        val unableToJoinP2pRoom = I18nText("multiplayer.unableToJoinP2pRoom")

        val unableToJoinServer = I18nText("multiplayer.unableToJoinServer")

        val unknown = I18nText("multiplayer.unknown")

    }

    object pausemenu {
        val chat = I18nText("pausemenu.chat")

        val exitGame = I18nText("pausemenu.exitGame")

        val players = I18nText("pausemenu.players")

        val resume = I18nText("pausemenu.resume")

        val save = I18nText("pausemenu.save")

        val settings = I18nText("pausemenu.settings")

        val surrender = I18nText("pausemenu.surrender")

    }

    object replay {
        val empty = I18nText("replay.empty")

        val filter = I18nText("replay.filter")

        val noMatches = I18nText("replay.noMatches")

        val searchHint = I18nText("replay.searchHint")

        val title = I18nText("replay.title")

        val unknownSize = I18nText("replay.unknownSize")

        val unknownTime = I18nText("replay.unknownTime")

    }

    object resourcebrowser {
        val author = I18nText("resourcebrowser.author")

        val back = I18nText("resourcebrowser.back")

        val download = I18nText("resourcebrowser.download")

        val downloadDone = I18nText("resourcebrowser.downloadDone")

        val downloadDoneMessage = I18nText("resourcebrowser.downloadDoneMessage")

        val downloadFailed = I18nText("resourcebrowser.downloadFailed")

        val downloadMapPackMessage = I18nText("resourcebrowser.downloadMapPackMessage")

        val downloading = I18nText("resourcebrowser.downloading")

        val downloads = I18nText("resourcebrowser.downloads")

        val empty = I18nText("resourcebrowser.empty")

        val failed = I18nText("resourcebrowser.failed")

        val loading = I18nText("resourcebrowser.loading")

        val missingDownloadUrl = I18nText("resourcebrowser.missingDownloadUrl")

        val `open` = I18nText("resourcebrowser.open")

        val refresh = I18nText("resourcebrowser.refresh")

        val search = I18nText("resourcebrowser.search")

        val searchHint = I18nText("resourcebrowser.searchHint")

        val sourceRtsBox = I18nText("resourcebrowser.sourceRtsBox")

        val sourceSearch = I18nText("resourcebrowser.sourceSearch")

        val sourceSteamWorkshop = I18nText("resourcebrowser.sourceSteamWorkshop")

        val sourceWeekly = I18nText("resourcebrowser.sourceWeekly")

        val title = I18nText("resourcebrowser.title")

        val typeMap = I18nText("resourcebrowser.typeMap")

        val typeMod = I18nText("resourcebrowser.typeMod")

        val version = I18nText("resourcebrowser.version")

    }

    object settings {
        object audio {
            val enableSounds = I18nText("settings.audio.enableSounds")

            val gameVolume = I18nText("settings.audio.gameVolume")

            val interfaceVolume = I18nText("settings.audio.interfaceVolume")

            val masterVolume = I18nText("settings.audio.masterVolume")

            val musicVolume = I18nText("settings.audio.musicVolume")

        }

        val current = I18nText("settings.current")

        object display {
            val batterySaving = I18nText("settings.display.batterySaving")

            val desktopRenderBackend = I18nText("settings.display.desktopRenderBackend")

            val desktopRenderBackendSkia = I18nText("settings.display.desktopRenderBackendSkia")

            val desktopRenderBackendSlick = I18nText("settings.display.desktopRenderBackendSlick")

            val edgeScrollSpeed = I18nText("settings.display.edgeScrollSpeed")

            val experimentalAndroidOpenGlRenderer = I18nText("settings.display.experimentalAndroidOpenGlRenderer")

            val fullscreen = I18nText("settings.display.fullscreen")

            val highRefreshRate = I18nText("settings.display.highRefreshRate")

            val renderClouds = I18nText("settings.display.renderClouds")

            val renderDoubleScale = I18nText("settings.display.renderDoubleScale")

            val renderMapAtmosphere = I18nText("settings.display.renderMapAtmosphere")

            val scrollSpeed = I18nText("settings.display.scrollSpeed")

            val shaderEffects = I18nText("settings.display.shaderEffects")

            val showBackgroundBattleDemo = I18nText("settings.display.showBackgroundBattleDemo")

            val showFps = I18nText("settings.display.showFps")

            val showHpChanges = I18nText("settings.display.showHpChanges")

            val showUnitHp = I18nText("settings.display.showUnitHp")

            val showUnitIcons = I18nText("settings.display.showUnitIcons")

            val showWarLogOnScreen = I18nText("settings.display.showWarLogOnScreen")

            val showWaypoints = I18nText("settings.display.showWaypoints")

            val showZoomButton = I18nText("settings.display.showZoomButton")

            val softFogFading = I18nText("settings.display.softFogFading")

            val teamShaders = I18nText("settings.display.teamShaders")

            val uiRenderScale = I18nText("settings.display.uiRenderScale")

            val useMinimapAllyColors = I18nText("settings.display.useMinimapAllyColors")

            val vsync = I18nText("settings.display.vsync")

        }

        object gameplay {
            val autosaving = I18nText("settings.gameplay.autosaving")

            val doubleClickToAttackMove = I18nText("settings.gameplay.doubleClickToAttackMove")

            val quickRally = I18nText("settings.gameplay.quickRally")

            val replaysShowRecordedChat = I18nText("settings.gameplay.replaysShowRecordedChat")

            val saveMultiplayerReplays = I18nText("settings.gameplay.saveMultiplayerReplays")

            val showChatAndPingShortcuts = I18nText("settings.gameplay.showChatAndPingShortcuts")

            val showMapPingsOnBattlefield = I18nText("settings.gameplay.showMapPingsOnBattlefield")

            val showMapPingsOnMinimap = I18nText("settings.gameplay.showMapPingsOnMinimap")

            val showPlayerChatInGame = I18nText("settings.gameplay.showPlayerChatInGame")

            val smartSelection = I18nText("settings.gameplay.smartSelection")

            val udpInMultiplayer = I18nText("settings.gameplay.udpInMultiplayer")

        }

        object `interface` {
            val classicInterface = I18nText("settings.interface.classicInterface")

            val forceEnglish = I18nText("settings.interface.forceEnglish")

            val gestureZoom = I18nText("settings.interface.gestureZoom")

            val immersiveFullScreen = I18nText("settings.interface.immersiveFullScreen")

            val keyboardSupport = I18nText("settings.interface.keyboardSupport")

            val mouseCapture = I18nText("settings.interface.mouseCapture")

            val mouseSupport = I18nText("settings.interface.mouseSupport")

            val sendReports = I18nText("settings.interface.sendReports")

            val showUnitGroups = I18nText("settings.interface.showUnitGroups")

            val unlockedScreenRotation = I18nText("settings.interface.unlockedScreenRotation")

            val useCircleSelect = I18nText("settings.interface.useCircleSelect")

        }

        object keybindings {
            object category {
                val general = I18nText("settings.keybindings.category.general")

            }

            val clear = I18nText("settings.keybindings.clear")

            val conflict = I18nText("settings.keybindings.conflict")

            val hint = I18nText("settings.keybindings.hint")

            val none = I18nText("settings.keybindings.none")

            val pressKey = I18nText("settings.keybindings.pressKey")

            val pressKeyFor = I18nText("settings.keybindings.pressKeyFor")

            val primary = I18nText("settings.keybindings.primary")

            val secondary = I18nText("settings.keybindings.secondary")

        }

        object language {
            val label = I18nText("settings.language.label")

        }

        object pages {
            val audio = I18nText("settings.pages.audio")

            val display = I18nText("settings.pages.display")

            val gameplay = I18nText("settings.pages.gameplay")

            val keybindings = I18nText("settings.pages.keybindings")

            val theme = I18nText("settings.pages.theme")

        }

        object storage {
            val `external` = I18nText("settings.storage.external")

            val `internal` = I18nText("settings.storage.internal")

            val location = I18nText("settings.storage.location")

            val restartRequired = I18nText("settings.storage.restartRequired")

        }

        object theme {
            val colorScheme = I18nText("settings.theme.colorScheme")

            val enableAnimations = I18nText("settings.theme.enableAnimations")

            val overlayOpacity = I18nText("settings.theme.overlayOpacity")

            val uiStyle = I18nText("settings.theme.uiStyle")

        }

    }

    object singleplayer {
        val back = I18nText("singleplayer.back")

        val campaign = I18nText("singleplayer.campaign")

        val challenge = I18nText("singleplayer.challenge")

        val customMaps = I18nText("singleplayer.customMaps")

        val loadSave = I18nText("singleplayer.loadSave")

        val sandbox = I18nText("singleplayer.sandbox")

        val skirmish = I18nText("singleplayer.skirmish")

        val survival = I18nText("singleplayer.survival")

    }

    object steam {
        val createFailed = I18nText("steam.createFailed")

        val inviteFriends = I18nText("steam.inviteFriends")

        val inviteMessage = I18nText("steam.inviteMessage")

        val inviteRequiresHost = I18nText("steam.inviteRequiresHost")

        val inviteTitle = I18nText("steam.inviteTitle")

        val joinFailed = I18nText("steam.joinFailed")

        val operationFailed = I18nText("steam.operationFailed")

        val title = I18nText("steam.title")

        val unavailable = I18nText("steam.unavailable")

    }

    object update {
        val availableMessage = I18nText("update.availableMessage")

        val availableTitle = I18nText("update.availableTitle")

        val checkingMessage = I18nText("update.checkingMessage")

        val checkingTitle = I18nText("update.checkingTitle")

        val failedMessage = I18nText("update.failedMessage")

        val failedTitle = I18nText("update.failedTitle")

        val latestMessage = I18nText("update.latestMessage")

        val latestTitle = I18nText("update.latestTitle")

        val noReleaseNotes = I18nText("update.noReleaseNotes")

        val openRelease = I18nText("update.openRelease")

        val prerelease = I18nText("update.prerelease")

        val publishedAt = I18nText("update.publishedAt")

        val releasePage = I18nText("update.releasePage")

    }

}

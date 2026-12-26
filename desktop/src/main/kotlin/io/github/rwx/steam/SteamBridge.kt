package io.github.rwx.steam

import com.codedisaster.steamworks.SteamAPI
import com.codedisaster.steamworks.SteamLibraryLoader
import com.corrodinggames.rts.gameFramework.steam.DisabledSteamEngine
import io.github.rwx.logger
import java.io.IOException
import java.io.InputStream
import java.lang.foreign.Arena
import java.lang.foreign.FunctionDescriptor
import java.lang.foreign.Linker
import java.lang.foreign.ValueLayout
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption

internal typealias ResourceReader = (String) -> InputStream?
internal typealias NativeLoader = (String) -> Unit
internal typealias TempDirFactory = () -> Path

internal object SteamNativeExtractor {
    fun resourceNames(osName: String, arch: String): List<String> {
        val os = osName.lowercase()
        val is64 = arch.lowercase().contains("64")
        return when {
            os.contains("win") && is64 -> listOf("steam_api64.dll", "steamworks4j64.dll")
            os.contains("win") -> listOf("steam_api.dll", "steamworks4j.dll")
            os.contains("mac") || os.contains("darwin") -> listOf("libsteam_api.dylib", "libsteamworks4j.dylib")
            else -> listOf("libsteam_api.so", "libsteamworks4j.so")
        }
    }

    fun extractAndLoad(
        osName: String = System.getProperty("os.name", ""),
        arch: String = System.getProperty("os.arch", ""),
        openResource: ResourceReader = { name -> SteamworksBackend::class.java.getResourceAsStream("/$name") },
        systemLoad: NativeLoader = System::load,
        createTempDir: TempDirFactory = { Files.createTempDirectory("steamworks4j") },
    ): Boolean =
        try {
            val names = resourceNames(osName, arch)
            val dir = createTempDir()
            val paths = names.map { name ->
                val stream = openResource(name) ?: throw IOException("Missing native resource: $name")
                val target = dir.resolve(name)
                stream.use { input -> Files.copy(input, target, StandardCopyOption.REPLACE_EXISTING) }
                target.toFile().deleteOnExit()
                target.toAbsolutePath().toString()
            }
            paths.forEach { systemLoad(it) }
            true
        } catch (_: Throwable) {
            false
        }
}

interface SteamBackend {
    fun loadAndInit(): Boolean
    fun pump()
    fun shutdown()
}

class SteamworksBackend(
    private val openResource: ResourceReader = { name -> SteamworksBackend::class.java.getResourceAsStream("/$name") },
    private val systemLoad: NativeLoader = System::load,
    private val createTempDir: TempDirFactory = { Files.createTempDirectory("steamworks4j") },
) : SteamBackend {
    private val loader = Loader()

    override fun loadAndInit(): Boolean =
        try {
            if (!SteamAPI.loadLibraries(loader)) return false
            SteamAPI.initEx() == SteamAPI.InitResult.OK
        } catch (_: Throwable) {
            false
        }

    override fun pump() {
        try {
            SteamAPI.runCallbacks()
        } catch (_: Throwable) {
        }
    }

    override fun shutdown() {
        try {
            SteamAPI.shutdown()
        } catch (_: Throwable) {
        }
    }

    private inner class Loader : SteamLibraryLoader {
        @Volatile
        private var loaded = false

        override fun loadLibrary(libraryName: String): Boolean {
            try {
                synchronized(this) {
                    if (loaded) return true
                    val ok = SteamNativeExtractor.extractAndLoad(
                        openResource = openResource,
                        systemLoad = systemLoad,
                        createTempDir = createTempDir,
                    )
                    if (ok) loaded = true
                    return ok
                }
            } catch (_: Throwable) {
                return false
            }
        }
    }
}

class SteamBridge(
    private val backend: SteamBackend = SteamworksBackend(),
    private val env: (String) -> String? = System::getenv,
) {
    private var lobbyEngine: SteamLobbyEngine? = null
    var enabled: Boolean = false
        private set

    @Synchronized
    fun init(noSteam: Boolean): Boolean {
        if (enabled) return true
        if (noSteam) return false
        if (env(NO_STEAM_ENV) == "1") return false
        setSteamAppIdEnv()
        enabled =
            try {
                backend.loadAndInit()
            } catch (_: Throwable) {
                false
            }
        if (enabled && backend is SteamworksBackend) {
            runCatching { SteamLobbyEngine() }.onSuccess { engine ->
                lobbyEngine = engine
                DisabledSteamEngine.instance = engine
            }.onFailure { error ->
                logger.warn(error) { "Unable to initialize Steam multiplayer" }
            }
        }
        return enabled
    }

    private fun setSteamAppIdEnv() {
        runCatching {
            Arena.ofConfined().use { arena ->
                val linker = Linker.nativeLinker()
                val lookup = linker.defaultLookup()
                val name = arena.allocateFrom("SteamAppId")
                val value = arena.allocateFrom(STEAM_APP_ID.toString())
                if (System.getProperty("os.name", "").lowercase().contains("win")) {
                    val symbol = lookup.findOrThrow("_putenv_s")
                    linker.downcallHandle(
                        symbol,
                        FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.ADDRESS),
                    ).invoke(name, value)
                } else {
                    val symbol = lookup.findOrThrow("setenv")
                    linker.downcallHandle(
                        symbol,
                        FunctionDescriptor.of(
                            ValueLayout.JAVA_INT,
                            ValueLayout.ADDRESS,
                            ValueLayout.ADDRESS,
                            ValueLayout.JAVA_INT,
                        ),
                    ).invoke(name, value, 1)
                }
            }
        }
    }

    @Synchronized
    fun pump() {
        if (!enabled) return
        try {
            backend.pump()
            lobbyEngine?.pump()
        } catch (_: Throwable) {
        }
    }

    @Synchronized
    fun shutdown() {
        if (!enabled) return
        try {
            lobbyEngine?.dispose()
        } catch (_: Throwable) {
        } finally {
            if (DisabledSteamEngine.instance === lobbyEngine) DisabledSteamEngine.instance = DisabledSteamEngine()
            lobbyEngine = null
            enabled = false
            try {
                backend.shutdown()
            } catch (_: Throwable) {
            }
        }
    }

    companion object {

        const val STEAM_APP_ID = 647960
        const val NO_STEAM_ENV = "RWX_NO_STEAM"
    }
}

package com.corrodinggames.rts.gameFramework.effects

import com.corrodinggames.rts.game.map.MapTile
import com.corrodinggames.rts.game.map.TileMap
import com.corrodinggames.rts.gameFramework.GameEngine
import com.corrodinggames.rts.gameFramework.graphics.GamePaint
import io.github.rwx.RENDER_MAP_ATMOSPHERE
import io.github.rwx.render.canvas.Paint
import java.util.Locale
import java.util.Random
import kotlin.math.PI
import kotlin.math.sin

internal enum class MapAtmosphere { NONE, SNOW, EMBERS }

internal fun detectMapAtmosphere(map: TileMap?): MapAtmosphere {
    val ids = map?.groundLayer?.tileIds ?: return MapAtmosphere.NONE
    val tiles = map.uniqueTiles ?: return MapAtmosphere.NONE
    val terrainTypes = ByteArray(tiles.size) { index ->
        val tile = tiles[index]
        when {
            tile == null -> 0
            tile.isLava -> 2
            isColdTile(tile) -> 1
            else -> 0
        }
    }
    var groundTiles = 0
    var snowTiles = 0
    var lavaTiles = 0
    ids.forEach { id ->
        val index = id.toInt()
        if (index <= 0 || index >= tiles.size || tiles[index] == null) return@forEach
        groundTiles++
        when (terrainTypes[index].toInt()) {
            1 -> snowTiles++
            2 -> lavaTiles++
        }
    }
    if (groundTiles == 0) return MapAtmosphere.NONE
    return when {
        lavaTiles.toDouble() / groundTiles >= LAVA_TILE_THRESHOLD -> MapAtmosphere.EMBERS
        snowTiles.toDouble() / groundTiles >= SNOW_TILE_THRESHOLD -> MapAtmosphere.SNOW
        else -> MapAtmosphere.NONE
    }
}

internal const val SNOW_TILE_THRESHOLD = 0.20
internal const val LAVA_TILE_THRESHOLD = 0.01

internal fun atmosphereSpeedMultiplier(gameTimeMillis: Int): Float {
    val elapsed = gameTimeMillis.coerceAtLeast(0).toFloat()
    return 1f + 2f * elapsed / (elapsed + 600_000f)
}

private val coldTerrain = Regex("(^|[^a-z])(snow|ice)([^a-z]|$)")

private fun isColdTile(tile: MapTile): Boolean {
    val tileset = tile.tileset ?: return false
    val properties = tileset.getPropertiesByTileId(tileset.firstGid + tile.tilesetLocalIndex)
    if (properties != null && (properties.containsKey("snow") || properties.containsKey("ice"))) return true
    return listOf(tileset.imageKey, tileset.tilesetSource).any { name ->
        name != null && coldTerrain.containsMatchIn(name.lowercase(Locale.ROOT))
    }
}

internal class MapAtmosphereRenderer {
    private class Particle {
        var x = 0f
        var y = 0f
        var phase = 0f
        var drift = 0f
        var swaySpeed = 0f
        var radius = 0f
        var speed = 0f
        var opacity = 0
    }

    private val random = Random()
    private val particles = arrayOfNulls<Particle>(MAX_SNOW_PARTICLES)
    private val paint = GamePaint().apply {
        a(true)
        a(Paint.Style.FILL)
    }
    private var atmosphere = MapAtmosphere.NONE
    private var particleCount = 0

    fun setMap(map: TileMap?) {
        reset()
        atmosphere = detectMapAtmosphere(map)
    }

    fun reset() {
        atmosphere = MapAtmosphere.NONE
        particleCount = 0
    }

    fun update(engine: GameEngine, delta: Float) {
        if (!prepareParticles(engine) || !delta.isFinite() || delta <= 0f) return
        // Menu background battles keep the pause flag while their simulation runs.
        if (engine.isGamePaused && !engine.isMenuBackgroundMap) return
        val step = delta.coerceAtMost(4f) * atmosphereSpeedMultiplier(engine.gameTimeMillis)
        val scale = particleScale(engine)
        val width = engine.screenClipRect.width().toFloat()
        val height = engine.screenClipRect.height().toFloat()
        val margin = 12f * scale / height
        for (index in 0 until particleCount) {
            val particle = particles[index]!!
            particle.phase = (particle.phase + step * particle.swaySpeed) % FULL_TURN
            val sway = if (atmosphere == MapAtmosphere.SNOW) particle.speed * 0.15f else 0.35f
            particle.x += (particle.drift + sin(particle.phase) * sway) * step * scale / width
            particle.y += particle.speed * step * scale / height
            if (particle.x < 0f) particle.x += 1f
            else if (particle.x > 1f) particle.x -= 1f
            if (particle.y > 1f + margin || particle.y < -margin) {
                spawn(particle, fillScreen = false)
                particle.y = if (atmosphere == MapAtmosphere.SNOW) -margin else 1f + margin
            }
        }
    }

    fun draw(engine: GameEngine) {
        if (!prepareParticles(engine)) return
        val graphics = engine.renderGraphicsEngine
        val scale = particleScale(engine)
        val width = engine.screenClipRect.width().toFloat()
        val height = engine.screenClipRect.height().toFloat()
        graphics.i()
        try {
            graphics.a(engine.screenClipRect)
            for (index in 0 until particleCount) {
                val particle = particles[index]!!
                val x = engine.screenClipRect.a + particle.x * width
                val y = engine.screenClipRect.b + particle.y * height
                val radius = particle.radius * scale
                val edgeFade = (minOf(particle.y, 1f - particle.y) * 12f).coerceIn(0f, 1f)
                if (atmosphere == MapAtmosphere.SNOW) {
                    val alpha = (particle.opacity * edgeFade).toInt()
                    paint.a(alpha / 5, 210, 232, 255)
                    graphics.a(x, y, radius * 1.8f, paint)
                    paint.a(alpha, 240, 248, 255)
                    graphics.a(x, y, radius, paint)
                } else {
                    val flicker = 0.65f + 0.35f * sin(particle.phase)
                    val alpha = (particle.opacity * edgeFade * flicker).toInt()
                    paint.a(alpha / 6, 255, 76, 12)
                    graphics.a(x, y, radius * 3.2f, paint)
                    paint.a(alpha / 3, 255, 136, 30)
                    graphics.a(x, y, radius * 1.7f, paint)
                    paint.a(alpha, 255, 205, 105)
                    graphics.a(x, y, radius, paint)
                }
            }
        } finally {
            graphics.j()
        }
    }

    private fun prepareParticles(engine: GameEngine): Boolean {
        if (GameEngine.isHeadlessMode || !engine.hasLoadedLevel || engine.tileMap == null
            || !RENDER_MAP_ATMOSPHERE || atmosphere == MapAtmosphere.NONE || engine.screenClipRect.isEmpty()
        ) {
            particleCount = 0
            return false
        }
        val scale = particleScale(engine)
        val maximum = if (atmosphere == MapAtmosphere.SNOW) MAX_SNOW_PARTICLES else MAX_EMBER_PARTICLES
        val area = engine.screenClipRect.width().toFloat() * engine.screenClipRect.height() / (scale * scale)
        var desired = (area / 9000f).toInt().coerceIn(24, maximum)
        if (!engine.settingsEngine.highGraphics || engine.settingsEngine.batterySaving) desired /= 2
        for (index in particleCount until desired) {
            val particle = particles[index] ?: Particle().also { particles[index] = it }
            spawn(particle, fillScreen = true)
        }
        particleCount = desired
        return true
    }

    private fun particleScale(engine: GameEngine): Float = engine.screenScale.coerceIn(0.75f, 2f)

    private fun spawn(particle: Particle, fillScreen: Boolean) {
        particle.x = random.nextFloat()
        particle.y = if (fillScreen) random.nextFloat() else if (atmosphere == MapAtmosphere.SNOW) 0f else 1f
        particle.phase = random.nextFloat() * FULL_TURN
        particle.drift = random.nextFloat() * 0.4f - 0.1f
        particle.swaySpeed = 0.012f + random.nextFloat() * 0.025f
        if (atmosphere == MapAtmosphere.SNOW) {
            particle.radius = 0.8f + random.nextFloat() * 1.8f
            particle.speed = 0.45f + random.nextFloat() * 1.25f
            particle.drift = particle.speed * (0.65f + random.nextFloat() * 0.3f)
            particle.opacity = 90 + random.nextInt(100)
        } else {
            particle.radius = 0.6f + random.nextFloat() * 1.3f
            particle.speed = -(0.35f + random.nextFloat() * 1.1f)
            particle.opacity = 120 + random.nextInt(100)
            particle.swaySpeed *= 3f
        }
    }

    private companion object {
        const val MAX_SNOW_PARTICLES = 160
        const val MAX_EMBER_PARTICLES = 90
        const val FULL_TURN = (PI * 2.0).toFloat()
    }
}

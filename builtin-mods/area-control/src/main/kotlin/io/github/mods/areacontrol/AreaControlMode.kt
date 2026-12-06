package io.github.mods.areacontrol

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.rwx.mod.api.*
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream

class AreaControlMode(private val context: GameModeContext, state: ByteArray? = null) : GameMode {
    private val api get() = context.api
    internal val zones = mutableListOf<Zone>()
    private val scores = sortedMapOf<Int, Int>()
    private val milestones = mutableMapOf<Int, Int>()
    var scoreLimit = context.mapProperties["area_control_score_limit"]?.toIntOrNull()
        ?: if (context.mapProperties["area_control_score_limit"] == null) if (context.editor) 180 else 500 else error("Invalid score limit")
        private set
    private var announced = false
    private var ended = false
    private var winner = -1
    private var edited = false
    var hudState by mutableStateOf(AreaHudState(scoreLimit, emptyList(), emptyList(), false))
        private set
    internal var onDisposed: (() -> Unit)? = null
    override val active get() = zones.isNotEmpty()

    init {
        require(scoreLimit > 0) { "Score limit must be greater than zero" }
        if (state != null) restore(state)
        else {
            val interval = seconds(context.mapProperties, "area_control_score_interval", 5f) * 60f
            context.objects.filter { it.type.equals(ZONE_TYPE, true) }
                .forEach { zones += Zone(ZoneRules.parse(it, interval)) }
            require(context.editor || zones.isNotEmpty()) { "Area Control requires at least one control zone" }
            require(zones.map { it.rules.id }.distinct().size == zones.size) { "Zone names must be unique" }
            zones.filter { it.owner >= 0 }.forEach { scores.putIfAbsent(it.owner, 0) }
        }
        publishHud()
    }

    override fun update(deltaTicks: Float) {
        require(deltaTicks.isFinite() && deltaTicks >= 0f) { "Tick delta must be finite and non-negative" }
        if (ended || !active) return
        if (!announced) {
            announced = true; message("Area Control active: hold zones to reach $scoreLimit", true)
        }
        val teams = api.game.teams().associateBy { it.teamId }
        val units = api.unitWorld.presence().filter {
            it.alive && it.orderable && !it.excludedFromDefeat && !it.transported && !it.attached && teams[it.teamId]?.spectator == false
        }
        for (zone in zones) {
            val weights = sortedMapOf<Int, Float>()
            for (unit in units) {
                if (zone.rules.groundOnly && unit.airborne || !zone.rules.contains(
                        unit.position.x,
                        unit.position.y
                    )
                ) continue
                val alliance = teams.getValue(unit.teamId).allyGroup
                if (alliance < 0) continue
                weights[alliance] = ((weights[alliance] ?: 0f) + 1f).coerceAtMost(zone.rules.maxWeight)
            }
            val contested = weights.size > 1
            if (contested && !zone.contested) message("Zone ${zone.rules.id} contested", true)
            zone.contested = contested
            if (contested) continue
            val present = weights.entries.singleOrNull()
            if (present != null) capture(zone, present.key, present.value, deltaTicks)
            else if (zone.owner >= 0) {
                zone.target = -1; zone.capture = zone.rules.captureTicks
            }
            if (zone.owner >= 0 && zone.rules.scoreRate > 0) {
                zone.scoreTimer -= deltaTicks
                while (zone.scoreTimer <= 0f) {
                    zone.scoreTimer += zone.rules.scoreInterval
                    addScore(zone.owner, zone.rules.scoreRate)
                    if (ended) break
                }
            }
            if (ended) break
        }
        publishHud()
    }

    private fun capture(zone: Zone, alliance: Int, weight: Float, delta: Float) {
        val id = zone.rules.id
        if (zone.owner == alliance) {
            zone.target = -1; zone.capture = zone.rules.captureTicks; return
        }
        if (zone.owner >= 0) {
            if (zone.target != alliance) message("${label(alliance)} is attacking zone $id")
            zone.target = alliance
            zone.capture -= delta * weight * zone.rules.captureTicks / zone.rules.neutralizeTicks
            if (zone.capture <= 0f) {
                zone.owner = -1; zone.capture = 0f; zone.scoreTimer = zone.rules.scoreInterval
                scores.putIfAbsent(alliance, 0)
                message("Zone $id neutralized by ${label(alliance)}", true)
            }
            return
        }
        if (zone.target != alliance) {
            zone.target = alliance; zone.capture = 0f; message("${label(alliance)} is capturing zone $id")
        }
        zone.capture += delta * weight
        if (zone.capture >= zone.rules.captureTicks) {
            zone.owner = alliance; zone.target = -1; zone.capture = zone.rules.captureTicks; zone.scoreTimer =
                zone.rules.scoreInterval
            scores.putIfAbsent(alliance, 0)
            message("${label(alliance)} captured zone $id", true)
        }
    }

    private fun addScore(alliance: Int, amount: Int) {
        val score = (scores[alliance] ?: 0).toLong().plus(amount).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        scores[alliance] = score
        val milestone = when {
            score.toLong() * 10 >= scoreLimit.toLong() * 9 -> 90; score.toLong() * 4 >= scoreLimit.toLong() * 3 -> 75; score.toLong() * 2 >= scoreLimit -> 50; else -> 0
        }
        if (milestone > (milestones[alliance] ?: 0)) {
            milestones[alliance] = milestone
            message(
                "${label(alliance)} ${if (milestone >= 75) "is close to victory" else "is leading"} ($score/$scoreLimit)",
                milestone >= 75
            )
        }
        if (score >= scoreLimit) {
            ended = true; winner = alliance
            message("${label(alliance)} wins by area control", true)
            api.game.endMatch(alliance)
        }
    }

    fun score(alliance: Int): Int = scores[alliance] ?: 0
    internal fun label(alliance: Int): String = if (alliance < 0) "Neutral" else api.game.teams()
        .firstOrNull { !it.spectator && it.allyGroup == alliance }?.displayName ?: "Player ${alliance + 1}"

    private fun teamLetter(alliance: Int): String =
        if (alliance in 0..25) ('A'.code + alliance).toChar().toString() else "-"

    internal fun color(alliance: Int, alpha: Int = 255): RgbaColor {
        val color = api.game.teams().firstOrNull { !it.spectator && it.allyGroup == alliance }?.color
            ?: when (alliance) {
                0 -> RgbaColor(76, 175, 80); 1 -> RgbaColor(230, 69, 69); 2 -> RgbaColor(92, 138, 237); 3 -> RgbaColor(
                    226,
                    197,
                    65
                )

                4 -> RgbaColor(70, 197, 197); 5 -> RgbaColor(238, 241, 244); 6 -> RgbaColor(
                    138,
                    143,
                    150
                ); 7 -> RgbaColor(230, 103, 176)
                8 -> RgbaColor(232, 146, 60); 9 -> RgbaColor(155, 107, 208); else -> RgbaColor(88, 88, 88)
            }
        return color.copy(alpha = alpha)
    }

    private fun message(text: String, priority: Boolean = false) =
        api.ui.showGameMessage(LocalizedText.literal(text), priority, if (priority) 270 else 180)

    private fun publishHud() {
        val membersByAlliance = api.game.teams().filter { !it.spectator }.groupBy { it.allyGroup }
            .mapValues { (_, group) -> group.map { it.displayName } }
        val alliances = (scores.keys + zones.flatMap { listOf(it.owner, it.target) } + membersByAlliance.keys)
            .filter { it >= 0 }.toSortedSet()
        if (alliances.isEmpty()) api.game.localTeam()?.takeUnless { it.spectator }?.let { alliances += it.allyGroup }
        hudState = AreaHudState(scoreLimit, alliances.map {
            ScoreView(
                it,
                teamLetter(it),
                membersByAlliance[it].orEmpty().ifEmpty { listOf(label(it)) },
                score(it),
                color(it)
            )
        }, zones.map { zone ->
            val primary = if (zone.owner >= 0) zone.owner else zone.target
            ZoneView(
                zone.rules.id, label(zone.owner), color(primary), color(if (zone.target >= 0) zone.target else primary),
                if (zone.target >= 0) (zone.capture / zone.rules.captureTicks).coerceIn(
                    0f,
                    1f
                ) else if (zone.owner >= 0) 1f else 0f, zone.contested
            )
        }, ended)
    }

    internal fun zoneAt(x: Float, y: Float) = zones.indexOfLast { it.rules.contains(x, y) }
    internal fun addZone(data: MapObjectData) {
        require(zones.none { it.rules.id == data.id }) { "Zone name already exists" }
        zones += Zone(ZoneRules.parse(data, 180f)); changed()
    }

    internal fun replaceZone(index: Int, data: MapObjectData, newScoreLimit: Int) {
        require(newScoreLimit > 0) { "Victory score must be greater than zero" }
        require(
            zones.withIndex().none { it.index != index && it.value.rules.id == data.id }) { "Zone name already exists" }
        val replacement = Zone(ZoneRules.parse(data, 180f))
        zones[index] = replacement; scoreLimit = newScoreLimit; changed()
    }

    internal fun removeZone(index: Int) {
        zones.removeAt(index); changed()
    }

    private fun changed() {
        edited = true; api.maps.updateGameModeMap(checkNotNull(editorData())); publishHud()
    }

    override fun editorData(): GameModeMapData? {
        if (!active && !edited) return null
        return GameModeMapData(
            zones.map { it.rules.toObject() }, mapOf(
                "game_mode" to if (active) MODE_ID else null,
                "type" to "skirmish", "area_control_score_limit" to if (active) scoreLimit.toString() else null,
                "area_control_score_interval" to if (active) "3" else null
            )
        )
    }

    override fun renderWorld(context: GameModeRenderContext, canvas: RenderCanvas) = drawZones(context, canvas)
    override fun dispose() {
        onDisposed?.invoke()
    }

    override fun snapshot(): ByteArray = ByteArrayOutputStream().also { buffer ->
        DataOutputStream(buffer).use { out ->
            out.writeInt(2); out.writeInt(scoreLimit); out.writeBoolean(ended); out.writeInt(winner); out.writeBoolean(
            announced
        ); out.writeBoolean(edited)
            out.writeInt(scores.size); scores.forEach { (alliance, score) -> out.writeInt(alliance); out.writeInt(score) }
            out.writeInt(zones.size)
            zones.forEach {
                out.writeObject(it.rules.toObject()); out.writeInt(it.owner); out.writeInt(it.target); out.writeFloat(
                it.capture
            ); out.writeFloat(it.scoreTimer); out.writeBoolean(it.contested)
            }
        }
    }.toByteArray()

    private fun restore(bytes: ByteArray) {
        DataInputStream(ByteArrayInputStream(bytes)).use { input ->
            require(input.readInt() == 2) { "Unsupported Area Control snapshot" }
            scoreLimit = input.readInt().also { require(it > 0) }
            ended = input.readBoolean(); winner = input.readInt(); announced = input.readBoolean(); edited =
            input.readBoolean()
            repeat(input.readInt().also { require(it in 0..10_000) }) {
                val alliance = input.readInt();
                val score = input.readInt()
                require(alliance >= 0 && score >= 0); scores[alliance] = score
            }
            repeat(input.readInt().also { require(it in 0..10_000) }) {
                val data = input.readObject(); require(data.type == ZONE_TYPE)
                zones += Zone(ZoneRules.parse(data, 180f)).apply {
                    owner = input.readInt(); target = input.readInt(); capture = input.readFloat(); scoreTimer =
                    input.readFloat(); contested = input.readBoolean()
                    require(owner >= -1 && target >= -1 && capture.isFinite() && scoreTimer.isFinite())
                }
            }
            require(input.available() == 0) { "Unexpected Area Control snapshot data" }
        }
    }
}

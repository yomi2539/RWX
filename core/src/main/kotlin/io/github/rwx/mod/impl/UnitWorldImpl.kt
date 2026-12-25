package io.github.rwx.mod.impl

import com.corrodinggames.rts.game.PlayerTeam
import com.corrodinggames.rts.game.units.BaseUnit
import com.corrodinggames.rts.game.units.OrderableUnit
import com.corrodinggames.rts.game.units.UnitMovementType
import com.corrodinggames.rts.game.units.custom.CustomUnit
import com.corrodinggames.rts.game.units.custom.CustomUnitConfig
import com.corrodinggames.rts.game.units.custom.logic.CustomAction
import com.corrodinggames.rts.game.units.g.SpecialActionBlockEffect
import com.corrodinggames.rts.gameFramework.GameEngine
import io.github.rwx.mod.api.*
import io.github.rwx.mod.isJvmModSimulationAllowed
import java.util.*

internal class UnitWorldImpl(
    private val backend: UnitWorldBackend = EngineUnitWorldBackend(),
) : UnitWorld {
    fun activate(nativeUnits: Map<String, CustomUnitConfig>) {
        (backend as? EngineUnitWorldBackend)?.activate(nativeUnits)
    }

    override fun state(ref: UnitRuntimeRef): UnitRuntimeState? =
        backend.states(includeDestroyed = false).firstOrNull { it.ref.instanceId == ref.instanceId }

    override fun query(query: UnitQuery): List<UnitRuntimeState> {
        val radiusSquared = query.radius?.let { it * it }
        return backend.states(query).asSequence()
            .filter { state -> query.teamId == null || state.ref.teamId == query.teamId }
            .filter { state ->
                query.definitionIds.isEmpty() || state.ref.definitionId in query.definitionIds
            }
            .filter { state ->
                (val x, val y) = query.center ?: return@filter true
                val limit = radiusSquared ?: return@filter true
                val dx = state.position.x - x
                val dy = state.position.y - y
                dx * dx + dy * dy <= limit
            }
            .sortedBy { it.ref.instanceId }
            .toList()
    }

    override fun presence(query: UnitQuery): List<UnitPresence> = backend.presence(query).sortedBy { it.instanceId }

    override fun teleport(ref: UnitRuntimeRef, destination: WorldPosition): Boolean {
        if (!isJvmModSimulationAllowed()) return false
        return backend.teleport(ref.instanceId, destination)
    }

    override fun spawn(request: UnitSpawnRequest): UnitRuntimeRef? {
        if (!isJvmModSimulationAllowed()) return null
        return backend.spawn(request)
    }

    override fun update(ref: UnitRuntimeRef, update: UnitRuntimeUpdate): Boolean {
        if (!isJvmModSimulationAllowed()) return false
        return backend.update(ref.instanceId, update)
    }

    internal fun selectedUnits(): List<UnitRuntimeState> = backend.selectedStates()
}

internal interface UnitWorldBackend {
    fun states(includeDestroyed: Boolean): List<UnitRuntimeState>
    fun states(query: UnitQuery): List<UnitRuntimeState> = states(query.includeDestroyed)
    fun presence(query: UnitQuery): List<UnitPresence> = states(query).map {
        UnitPresence(
            it.ref.instanceId, it.ref.teamId, it.position, it.alive, it.orderable,
            it.excludedFromDefeat, it.transported, it.attached, it.airborne
        )
    }
    fun selectedStates(): List<UnitRuntimeState> = emptyList()
    fun teleport(instanceId: Long, destination: WorldPosition): Boolean
    fun spawn(request: UnitSpawnRequest): UnitRuntimeRef?
    fun update(instanceId: Long, update: UnitRuntimeUpdate): Boolean
}

private class EngineUnitWorldBackend : UnitWorldBackend {
    private val definitionIds = IdentityHashMap<CustomUnitConfig, String>()
    private val nativeUnits = linkedMapOf<String, CustomUnitConfig>()

    fun activate(nativeUnits: Map<String, CustomUnitConfig>) {
        definitionIds.clear()
        this.nativeUnits.clear()
        this.nativeUnits.putAll(nativeUnits)
        nativeUnits.forEach { [definitionId, nativeType] -> definitionIds[nativeType] = definitionId }
    }

    override fun states(includeDestroyed: Boolean): List<UnitRuntimeState> {
        val liveUnits = BaseUnit.bE
        val units = liveUnits.getElements()
        return buildList(liveUnits.size) {
            for (index in liveUnits.indices) {
                val unit = units[index] ?: continue
                if (includeDestroyed || !unit.isDestroyed) add(unit.toRuntimeState())
            }
        }
    }

    override fun states(query: UnitQuery): List<UnitRuntimeState> {
        val radiusSquared = query.radius?.let { it * it }
        val liveUnits = BaseUnit.bE
        val units = liveUnits.getElements()
        return buildList {
            for (index in liveUnits.indices) {
                val unit = units[index] ?: continue
                if (!query.includeDestroyed && unit.isDestroyed) continue
                if (query.teamId != null && unit.team?.teamId != query.teamId) continue
                if (query.definitionIds.isNotEmpty() && unit.modDefinitionId() !in query.definitionIds) continue
                if (radiusSquared != null) {
                    (val x, val y) = requireNotNull(query.center)
                    val dx = unit.posX - x
                    val dy = unit.posY - y
                    if (dx * dx + dy * dy > radiusSquared) continue
                }
                add(unit.toRuntimeState())
            }
        }
    }

    override fun selectedStates(): List<UnitRuntimeState> {
        val selectedUnits = GameEngine.getInstance().gameUI?.selectedUnitsList ?: return emptyList()
        val units = selectedUnits.getElements()
        return buildList(selectedUnits.size) {
            for (index in selectedUnits.indices) {
                val unit = units[index] ?: continue
                if (unit.isSelected && !unit.isDestroyed) add(unit.toRuntimeState())
            }
        }
    }

    override fun presence(query: UnitQuery): List<UnitPresence> {
        val units = BaseUnit.bE.getElements()
        val count = BaseUnit.bE.size
        val radiusSquared = query.radius?.let { it * it }
        return buildList {
            for (index in 0 until count) {
                val unit = units[index] ?: continue
                if (!query.includeDestroyed && unit.isDestroyed) continue
                if (query.teamId != null && unit.team?.teamId != query.teamId) continue
                if (query.definitionIds.isNotEmpty() && unit.modDefinitionId() !in query.definitionIds) continue
                if (radiusSquared != null) {
                    (val x, val y) = checkNotNull(query.center)
                    val dx = unit.posX - x
                    val dy = unit.posY - y
                    if (dx * dx + dy * dy > radiusSquared) continue
                }
                add(
                    UnitPresence(
                        unit.objectId,
                        unit.team?.teamId ?: -1,
                        WorldPosition(unit.posX, unit.posY, unit.posZ),
                        !unit.isDead && unit.isAlive,
                        unit is OrderableUnit,
                        unit.isExcludedFromDefeatCheck,
                        unit.transportContainer != null,
                        unit.parentEntity != null,
                        unit.getMovementType() == UnitMovementType.AIR
                    )
                )
            }
        }
    }

    override fun teleport(instanceId: Long, destination: WorldPosition): Boolean {
        val liveUnits = BaseUnit.bE
        val units = liveUnits.getElements()
        for (index in liveUnits.indices) {
            val unit = units[index] ?: continue
            if (unit.objectId != instanceId || unit.isDestroyed) continue
            unit.posZ = destination.height
            unit.teleportTo(destination.x, destination.y)
            return true
        }
        return false
    }

    override fun spawn(request: UnitSpawnRequest): UnitRuntimeRef? {
        val nativeType = nativeUnits[request.unitId] ?: return null
        val team = PlayerTeam.getTeamByIndex(request.teamId) ?: return null
        val unit = nativeType.createUnitInstance()
        unit.posX = request.position.x
        unit.posY = request.position.y
        unit.posZ = request.position.height
        unit.setRotation(request.rotationDegrees)
        request.initialHealth?.let { unit.currentHealth = it.coerceAtMost(unit.maxHealth) }
        unit.buildProgress = request.constructionProgress
        unit.paidBuildProgress = request.constructionProgress
        unit.setUnitTeam(team)
        unit.setCommandTargetUnit(null)
        if (unit is OrderableUnit) {
            unit.clearObjectsInFootprint()
            if (unit.isBuildingUnit) GameEngine.getInstance().pathfindingEngine.updateCostsForUnit(unit)
        }
        PlayerTeam.activateUnitForTeam(unit)
        return UnitRuntimeRef(
            instanceId = unit.objectId,
            definitionId = request.unitId,
            teamId = request.teamId,
        )
    }

    override fun update(instanceId: Long, update: UnitRuntimeUpdate): Boolean {
        val unit = findLiveUnit(instanceId) ?: return false
        update.health?.let { unit.currentHealth = it.coerceAtMost(unit.maxHealth) }
        update.constructionProgress?.let { progress ->
            unit.setBuildProgress(progress)
            unit.paidBuildProgress = progress
        }
        return true
    }

    private fun findLiveUnit(instanceId: Long): BaseUnit? {
        val liveUnits = BaseUnit.bE
        val units = liveUnits.getElements()
        for (index in liveUnits.indices) {
            val unit = units[index] ?: continue
            if (unit.objectId == instanceId && !unit.isDestroyed) return unit
        }
        return null
    }

    private fun BaseUnit.toRuntimeState(): UnitRuntimeState {
        val definitionId = modDefinitionId()
        val unitType = getUnitType()
        val orderableUnit = this as? OrderableUnit
        val availableActions = orderableUnit?.toAvailableActions().orEmpty()
        return UnitRuntimeState(
            ref = UnitRuntimeRef(
                instanceId = objectId,
                definitionId = definitionId,
                teamId = team?.teamId ?: -1,
            ),
            position = WorldPosition(posX, posY, posZ),
            rotationDegrees = rotationSpeed,
            typeId = unitType.getUnitTypeId(),
            health = currentHealth,
            maxHealth = maxHealth,
            shield = shield,
            maxShield = unitEnergyMax,
            energy = currentEnergy,
            maxEnergy = orderableUnit?.maxEnergy ?: 0f,
            armor = (this as? CustomUnit)?.y?.armour ?: unitArmor,
            constructionProgress = buildProgress,
            radius = radius,
            destroyed = isDestroyed,
            orderable = orderableUnit != null,
            alive = isAlive,
            excludedFromDefeat = isExcludedFromDefeatCheck,
            transported = transportContainer != null,
            attached = parentEntity != null,
            airborne = getMovementType() == UnitMovementType.AIR,
            canMove = getMovementType() != UnitMovementType.NONE,
            canAttack = canAttack(),
            isBuilding = unitType.isBuildingUnit(),
            isBuilder = availableActions.any(UnitAvailableAction::unitTypeIsBuilding),
            isFactory = availableActions.any { (val unitTypeId, val unitTypeIsBuilding) -> unitTypeId != null && !unitTypeIsBuilding },
            currentTargetId = attackTargetUnit?.objectId,
            tags = tags?.tags
                ?.map { nativeTag -> nativeTag.toString() }
                ?.toSet()
                .orEmpty(),
            availableActions = availableActions,
        )
    }

    private fun BaseUnit.modDefinitionId(): String? =
        (this as? CustomUnit)?.let { definitionIds[it.unitConfig] }

    private fun OrderableUnit.toAvailableActions(): List<UnitAvailableAction> =
        availableActions.map { action ->
            val unitType = action.attachedUnitType ?: action.getUnitType()
            val cooldown = SpecialActionBlockEffect.findEffect(this, action.actionId)
            val cooldownRemainingTicks = cooldown?.remainingTime?.coerceAtLeast(0) ?: 0
            UnitAvailableAction(
                actionId = action.getActionIdString(),
                displayName = runCatching { action.getDisplayName() }.getOrNull(),
                actionType = runCatching { action.getActionType().name }.getOrNull(),
                unitTypeId = unitType?.getUnitTypeId(),
                unitTypeIsBuilding = unitType?.isBuildingUnit() ?: false,
                queueSize = action.queueSize,
                available = cooldownRemainingTicks == 0 && !action.isNotAvailable(this) && action.isEnabled(this),
                queued = action.isQueuable,
                active = action.isActivated(this),
                stockpileCount = (action as? CustomAction)
                    ?.takeIf { it.actionDef.displayRemainingStockpile }
                    ?.getActiveCount(this, true)
                    ?.coerceAtLeast(0),
                cooldownRemainingTicks = cooldownRemainingTicks,
                cooldownRemainingFraction = cooldown?.getRemainingFraction()?.coerceIn(0f, 1f) ?: 0f,
            )
        }
}

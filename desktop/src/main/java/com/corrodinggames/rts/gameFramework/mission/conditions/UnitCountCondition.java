package com.corrodinggames.rts.gameFramework.mission.conditions;

import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.map.MapLoadException;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.OrderableUnit;
import com.corrodinggames.rts.game.units.UnitType;
import com.corrodinggames.rts.game.units.UnitTypeEnum;
import com.corrodinggames.rts.game.units.custom.AnimationTag;
import com.corrodinggames.rts.game.units.custom.ConfigParseException;
import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.mission.MapTrigger;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.n.a.c */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/n/a/c.class */
public class UnitCountCondition extends TriggerCondition {
    /* JADX INFO: renamed from: a */
    Integer maxCount;

    /* JADX INFO: renamed from: b */
    Integer minCount;

    /* JADX INFO: renamed from: c */
    PlayerTeam teamFilter;

    /* JADX INFO: renamed from: d */
    UnitType unitTypeFilter;

    /* JADX INFO: renamed from: e */
    boolean requireBuilding;

    /* JADX INFO: renamed from: f */
    boolean requireIdle;

    /* JADX INFO: renamed from: g */
    boolean requireUpgradedBuilding;

    /* JADX INFO: renamed from: h */
    boolean requireAirUnit;

    /* JADX INFO: renamed from: i */
    boolean requireNoAttacking;

    /* JADX INFO: renamed from: j */
    boolean requireMobile;

    /* JADX INFO: renamed from: k */
    int requiredUpgradeLevel;

    /* JADX INFO: renamed from: l */
    boolean requireCanAttack;

    /* JADX INFO: renamed from: m */
    boolean requireAntiAir;

    /* JADX INFO: renamed from: n */
    boolean requireNotTransporting;

    /* JADX INFO: renamed from: o */
    AnimationTag requiredTag;

    /* JADX INFO: renamed from: p */
    boolean requireAlive;

    /* JADX INFO: renamed from: d */
    public static UnitCountCondition create(MapTrigger mapTrigger) throws MapLoadException {
        UnitCountCondition unitCountCondition = new UnitCountCondition();
        unitCountCondition.maxCount = mapTrigger.getInteger("maxUnits");
        int i = 1;
        if (unitCountCondition.maxCount != null) {
            i = 0;
        }
        unitCountCondition.minCount = Integer.valueOf(mapTrigger.getInt("minUnits", i));
        unitCountCondition.teamFilter = mapTrigger.getTeam();
        UnitType unitTypeByName = null;
        String strB = mapTrigger.getDescription("unitType");
        if (strB != null) {
            unitTypeByName = UnitTypeEnum.getUnitTypeByName(strB);
            if (unitTypeByName == null) {
                mapTrigger.reportError("Cound not find unitType:" + strB);
            }
        }
        unitCountCondition.unitTypeFilter = unitTypeByName;
        unitCountCondition.requireBuilding = mapTrigger.getBooleanWithFallback("onlybuildings", "onlyBuildings", false);
        unitCountCondition.requireUpgradedBuilding = mapTrigger.getBoolean("onlyMainBuildings", false);
        unitCountCondition.requireAirUnit = mapTrigger.getBoolean("onlyOnResourcePool", false);
        unitCountCondition.requireIdle = mapTrigger.getBooleanWithFallback("onlyidle", "onlyIdle", false);
        unitCountCondition.requiredUpgradeLevel = mapTrigger.getInt("onlyTechLevel", -1);
        unitCountCondition.requireMobile = mapTrigger.getBoolean("onlyBuilders", false);
        unitCountCondition.requireNoAttacking = mapTrigger.getBoolean("onlyEmptyQueue", false);
        unitCountCondition.requireCanAttack = mapTrigger.getBoolean("onlyAttack", false);
        unitCountCondition.requireAntiAir = mapTrigger.getBoolean("onlyAttackAir", false);
        unitCountCondition.requireNotTransporting = mapTrigger.getBoolean("onlyIfEmpty", false);
        String strB2 = mapTrigger.getDescription("onlyWithTag");
        if (strB2 != null && !strB2.equals(VariableScope.nullOrMissingString)) {
            try {
                unitCountCondition.requiredTag = AnimationTag.parseSingle(strB2);
            } catch (ConfigParseException e) {
                throw new MapLoadException(e.getMessage());
            }
        }
        unitCountCondition.requireAlive = mapTrigger.getBoolean("includeIncomplete", false);
        return unitCountCondition;
    }

    @Override // com.corrodinggames.rts.gameFramework.mission.conditions.TriggerCondition
    /* JADX INFO: renamed from: b */
    public boolean isMet(MapTrigger mapTrigger) {
        return checkCount(mapTrigger);
    }

    /* JADX INFO: renamed from: e */
    public boolean checkCount(MapTrigger mapTrigger) {
        int i = 0;
        BaseUnit[] baseUnitArrA = BaseUnit.bE.getElements();
        int size = BaseUnit.bE.size();
        for (int i2 = 0; i2 < size; i2++) {
            BaseUnit baseUnit = baseUnitArrA[i2];
            if ((this.teamFilter == null || baseUnit.team == this.teamFilter) && (baseUnit instanceof OrderableUnit) && baseUnit.transportContainer == null && mapTrigger.containsUnit(baseUnit) && (this.unitTypeFilter == null || baseUnit.getUnitType() == this.unitTypeFilter)) {
                OrderableUnit orderableUnit = (OrderableUnit) baseUnit;
                if ((this.requireAlive || baseUnit.isAlive()) && ((!this.requireCanAttack || baseUnit.canAttack()) && ((!this.requireAntiAir || (baseUnit.canAttack() && orderableUnit.canAttackFlyingUnits())) && ((!this.requireBuilding || baseUnit.isBuildingUnit()) && ((!this.requireUpgradedBuilding || (baseUnit.isBuildingUnit() && baseUnit.canBuildUnits())) && ((!this.requireAirUnit || baseUnit.getUnitType().placeOnlyOnResourcePool()) && ((!this.requireMobile || baseUnit.canMove()) && ((!this.requireIdle || orderableUnit.hasNoCurrentWaypoint()) && ((!this.requireNoAttacking || orderableUnit.getQueuedActionCount((AnimationTag) null) <= 0) && ((this.requiredUpgradeLevel == -1 || baseUnit.getUpgradeLevel() == this.requiredUpgradeLevel) && ((this.requiredTag == null || AnimationTag.containsTag(this.requiredTag, baseUnit.getTags())) && (!this.requireNotTransporting || orderableUnit.getTransportedUnitCount() <= 0)))))))))))) {
                    i++;
                }
            }
        }
        if (i >= this.minCount.intValue()) {
            if (this.maxCount == null || i <= this.maxCount.intValue()) {
                return true;
            }
            return false;
        }
        return false;
    }
}

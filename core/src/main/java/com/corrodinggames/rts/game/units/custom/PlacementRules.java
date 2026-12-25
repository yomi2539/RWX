package com.corrodinggames.rts.game.units.custom;

import com.corrodinggames.rts.game.map.TileMap;
import com.corrodinggames.rts.game.units.OrderableUnit;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.utility.FastArrayList;
import com.corrodinggames.rts.gameFramework.utility.IniFile;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.be */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/be.class */
public final class PlacementRules {
    /* JADX INFO: renamed from: a */
    FastArrayList<AnimationTag> groups = new FastArrayList();
    /* JADX INFO: renamed from: b */
    FastArrayList<UnitSearchRule> rules = new FastArrayList();
    /* JADX INFO: renamed from: c */
    boolean hasUnitPositionRules;
    /* JADX INFO: renamed from: d */
    boolean hasTileRules;
    /* JADX INFO: renamed from: e */
    public static final UnitCountCallback unitCountCallback = new UnitCountCallback();

    /* JADX INFO: renamed from: a */
    public static PlacementRules load(CustomUnitConfig customUnitConfig, IniFile iniFile) throws ConfigParseException {
        PlacementRules placementRules = new PlacementRules();
        placementRules.parse(customUnitConfig, iniFile);
        if (placementRules.rules.size() == 0) {
            return null;
        }
        for (AnimationTag animationTag : placementRules.groups) {
            if (animationTag != null) {
                int i = 0;
                UnitSearchRule unitSearchRule = null;
                for (UnitSearchRule unitSearchRule2 : placementRules.rules) {
                    if (unitSearchRule2.groupTag == animationTag) {
                        i++;
                        unitSearchRule = unitSearchRule2;
                    }
                }
                if (i == 1) {
                    customUnitConfig.logWarningToMod("[placementRule_" + unitSearchRule.name + "]anyRuleInGroup: No other rule with this same group name found");
                }
            }
        }
        return placementRules;
    }

    /* JADX INFO: renamed from: b */
    public void parse(CustomUnitConfig customUnitConfig, IniFile iniFile) throws ConfigParseException {
        for (String str : iniFile.getSectionsStartingWith("placementRule_")) {
            String strSubstring = str.substring("placementRule_".length());
            UnitSearchRule unitSearchRule = new UnitSearchRule();
            unitSearchRule.name = strSubstring;
            unitSearchRule.parse(customUnitConfig, iniFile, str);
            if (unitSearchRule.isEnabled()) {
                if (!this.groups.contains(unitSearchRule.groupTag)) {
                    this.groups.add(unitSearchRule.groupTag);
                }
                if (unitSearchRule.blocksPlacement) {
                    if (!unitSearchRule.checkEachTile) {
                        this.hasUnitPositionRules = true;
                    } else {
                        this.hasTileRules = true;
                    }
                }
                this.rules.add(unitSearchRule);
            }
        }
    }

    /* JADX INFO: renamed from: a */
    public String checkUnitPosition(OrderableUnit orderableUnit, float f, float f2) {
        if (!this.hasUnitPositionRules) {
            return null;
        }
        return evaluate(orderableUnit, f, f2);
    }

    /* JADX INFO: renamed from: a */
    public String checkTile(final OrderableUnit y, final int integer2, final int integer3) {
        if (!this.hasTileRules) {
            return null;
        }
        final TileMap tileMap = GameEngine.getInstance().tileMap;
        tileMap.setCursorTileIndexFromTileIndexCentered(integer2, integer3);
        return this.evaluate(y, (float) tileMap.cursorTileX, (float) tileMap.cursorTileY);
    }

    /* JADX INFO: renamed from: b */
    public String evaluate(OrderableUnit orderableUnit, float f, float f2) {
        boolean z;
        for (AnimationTag animationTag : this.groups) {
            boolean z2 = false;
            boolean z3 = false;
            UnitSearchRule unitSearchRule = null;
            for (UnitSearchRule unitSearchRule2 : this.rules) {
                if (unitSearchRule2.groupTag == animationTag && unitSearchRule2.blocksPlacement) {
                    if (!matchesRule(orderableUnit, unitSearchRule2, f, f2)) {
                        if (unitSearchRule == null) {
                            unitSearchRule = unitSearchRule2;
                        }
                        z3 = true;
                    } else {
                        z2 = true;
                    }
                }
            }
            if (animationTag == null) {
                z = !z3;
            } else {
                z = z2;
            }
            if (!z && unitSearchRule != null) {
                if (unitSearchRule.cannotPlaceMessage != null) {
                    return unitSearchRule.cannotPlaceMessage.resolveText();
                }
                return "{0}";
            }
        }
        return null;
    }

    /* JADX INFO: renamed from: a */
    private static boolean matchesRule(OrderableUnit orderableUnit, UnitSearchRule unitSearchRule, float f, float f2) {
        unitCountCallback.searchX = f + unitSearchRule.searchOffsetX;
        unitCountCallback.searchY = f2 + unitSearchRule.searchOffsetY;
        unitCountCallback.rule = unitSearchRule;
        unitCountCallback.count = 0;
        GameEngine.getInstance().unitSpatialIndex.queryCircleWithFilter(unitCountCallback.searchX, unitCountCallback.searchY, unitSearchRule.searchDistance, orderableUnit, 0.0f, unitCountCallback);
        if (unitCountCallback.count >= unitSearchRule.minCount && unitCountCallback.count <= unitSearchRule.maxCount) {
            return true;
        }
        return false;
    }
}

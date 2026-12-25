package com.corrodinggames.rts.game.units;

import com.corrodinggames.rts.gameFramework.GameEngine;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.o */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/o.class */
public enum EditorUnitTypeFilter {
    land { // from class: com.corrodinggames.rts.game.units.o.1

        @Override // com.corrodinggames.rts.game.units.EditorUnitTypeFilter
        /* JADX INFO: renamed from: a */
        public boolean matches(UnitType unitType) {
            if (unitType == null) {
                return false;
            }
            BaseUnit baseUnitCanAttack = BaseUnit.getPrototypeForUnitType(unitType);
            return (baseUnitCanAttack.isBio() || unitType.isBuildingUnit() || baseUnitCanAttack.getMovementType() == UnitMovementType.AIR || baseUnitCanAttack.getMovementType() == UnitMovementType.WATER) ? false : true;
        }
    },
    air { // from class: com.corrodinggames.rts.game.units.o.2

        @Override // com.corrodinggames.rts.game.units.EditorUnitTypeFilter
        /* JADX INFO: renamed from: a */
        public boolean matches(UnitType unitType) {
            if (unitType == null) {
                return false;
            }
            BaseUnit baseUnitCanAttack = BaseUnit.getPrototypeForUnitType(unitType);
            return (baseUnitCanAttack.isBio() || unitType.isBuildingUnit() || baseUnitCanAttack.getMovementType() != UnitMovementType.AIR) ? false : true;
        }
    },
    sea { // from class: com.corrodinggames.rts.game.units.o.3

        @Override // com.corrodinggames.rts.game.units.EditorUnitTypeFilter
        /* JADX INFO: renamed from: a */
        public boolean matches(UnitType unitType) {
            if (unitType == null) {
                return false;
            }
            BaseUnit baseUnitCanAttack = BaseUnit.getPrototypeForUnitType(unitType);
            return (baseUnitCanAttack.isBio() || unitType.isBuildingUnit() || baseUnitCanAttack.getMovementType() != UnitMovementType.WATER) ? false : true;
        }
    },
    buildings { // from class: com.corrodinggames.rts.game.units.o.4

        @Override // com.corrodinggames.rts.game.units.EditorUnitTypeFilter
        /* JADX INFO: renamed from: a */
        public boolean matches(UnitType unitType) {
            return (unitType == null || BaseUnit.getPrototypeForUnitType(unitType).isBio() || !unitType.isBuildingUnit()) ? false : true;
        }
    },
    bio { // from class: com.corrodinggames.rts.game.units.o.5

        @Override // com.corrodinggames.rts.game.units.EditorUnitTypeFilter
        /* JADX INFO: renamed from: a */
        public boolean matches(UnitType unitType) {
            if (unitType == null) {
                return false;
            }
            return BaseUnit.getPrototypeForUnitType(unitType).isBio();
        }
    };

    /* JADX INFO: renamed from: a */
    public abstract boolean matches(UnitType unitType);

    /* JADX INFO: renamed from: a */
    public String getFilterName() {
        return name();
    }

    /* JADX INFO: renamed from: a */
    public EditorUnitTypeFilter cycleFilter(boolean z) {
        if (!z) {
            return jumpBy(1, 0);
        }
        return jumpBy(-1, 0);
    }

    /* JADX INFO: renamed from: a */
    public EditorUnitTypeFilter jumpBy(int i, int i2) {
        int iOrdinal = (ordinal() + i) % values().length;
        if (iOrdinal < 0) {
            iOrdinal += values().length;
        }
        EditorUnitTypeFilter editorUnitTypeFilterA = values()[iOrdinal];
        if (!editorUnitTypeFilterA.isEnabled()) {
            if (i2 > 30) {
                GameEngine.log("jumpBy recursion limit hit");
                return editorUnitTypeFilterA;
            }
            editorUnitTypeFilterA = editorUnitTypeFilterA.jumpBy(i, i2 + 1);
        }
        return editorUnitTypeFilterA;
    }

    /* JADX INFO: renamed from: b */
    public boolean isEnabled() {
        return true;
    }
}

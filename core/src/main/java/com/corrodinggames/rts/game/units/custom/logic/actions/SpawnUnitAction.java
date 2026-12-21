package com.corrodinggames.rts.game.units.custom.logic.actions;

import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.actions.AbstractUnitAction;
import com.corrodinggames.rts.game.units.custom.ConfigParseException;
import com.corrodinggames.rts.game.units.custom.CustomUnit;
import com.corrodinggames.rts.game.units.custom.CustomUnitConfig;
import com.corrodinggames.rts.game.units.custom.UnitSpawner;
import com.corrodinggames.rts.game.units.custom.logic.CustomActionDef;
import com.corrodinggames.rts.game.units.custom.logic.LogicAction;
import com.corrodinggames.rts.gameFramework.utility.FastArrayList;
import com.corrodinggames.rts.gameFramework.utility.IniFile;
import io.github.rwx.geometry.PointF;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.a.a.k */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/a/a/k.class */
public class SpawnUnitAction extends LogicAction {

    /* JADX INFO: renamed from: a */
    public UnitSpawner produceUnits;

    /* JADX INFO: renamed from: b */
    public UnitSpawner spawnUnits;

    /* JADX INFO: renamed from: a */
    public static void loadAction(CustomUnitConfig customUnitConfig, IniFile iniFile, String str, String str2, CustomActionDef customActionDef, String str3, boolean z) throws ConfigParseException {
        UnitSpawner unitSpawnerA = UnitSpawner.load(customUnitConfig, iniFile, str, str2 + "produceUnits");
        if (!unitSpawnerA.isEmpty()) {
            SpawnUnitAction spawnUnitAction = new SpawnUnitAction();
            spawnUnitAction.produceUnits = unitSpawnerA;
            customActionDef.logicActions.add(spawnUnitAction);
        }
        UnitSpawner unitSpawnerA2 = UnitSpawner.load(customUnitConfig, iniFile, str, str2 + "spawnUnits");
        if (!unitSpawnerA2.isEmpty()) {
            SpawnUnitAction spawnUnitAction2 = new SpawnUnitAction();
            spawnUnitAction2.spawnUnits = unitSpawnerA2;
            customActionDef.logicActions.add(spawnUnitAction2);
        }
    }

    @Override // com.corrodinggames.rts.game.units.custom.logic.LogicAction
    /* JADX INFO: renamed from: a */
    public boolean doAction(CustomUnit customUnit, AbstractUnitAction abstractUnitAction, PointF pointF, BaseUnit baseUnit, int i) {
        if (this.produceUnits != null) {
            FastArrayList<BaseUnit> fastArrayList = new FastArrayList();
            this.produceUnits.spawn(fastArrayList, customUnit.team, (BaseUnit) customUnit, false);
            for (BaseUnit baseUnit2 : fastArrayList) {
                customUnit.ejectUnit(baseUnit2);
                customUnit.finalizeUnitExit(baseUnit2);
            }
        }
        if (this.spawnUnits != null) {
            this.spawnUnits.spawn(customUnit.posX, customUnit.posY, customUnit.posZ, customUnit.rotationSpeed, customUnit.team, false, customUnit);
            return true;
        }
        return true;
    }
}

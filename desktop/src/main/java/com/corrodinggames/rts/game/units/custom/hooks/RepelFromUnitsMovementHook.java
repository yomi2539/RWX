package com.corrodinggames.rts.game.units.custom.hooks;

import com.corrodinggames.rts.game.units.custom.AnimationSet;
import com.corrodinggames.rts.game.units.custom.AnimationTag;
import com.corrodinggames.rts.game.units.custom.CustomUnit;
import com.corrodinggames.rts.game.units.custom.CustomUnitConfig;
import com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean;
import com.corrodinggames.rts.gameFramework.utility.IniFile;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.b.j */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/b/j.class */
public class RepelFromUnitsMovementHook extends CustomUnitRenderHook {
    /* JADX INFO: renamed from: a */
    LogicBoolean enabled;
    /* JADX INFO: renamed from: b */
    float speed;
    /* JADX INFO: renamed from: c */
    float maxSpeed;
    /* JADX INFO: renamed from: d */
    AnimationSet otherUnitTag;
    /* JADX INFO: renamed from: e */
    boolean onlySameTeam;

    /* JADX INFO: renamed from: a */
    public static void load(CustomUnitConfig customUnitConfig, IniFile iniFile) {
        if (iniFile.isSectionNotEmpty("movement_repelFromUnits")) {
            RepelFromUnitsMovementHook repelFromUnitsMovementHook = new RepelFromUnitsMovementHook();
            repelFromUnitsMovementHook.parse(customUnitConfig, iniFile, "movement_repelFromUnits", "movement_repelFromUnits");
            if (!LogicBoolean.isStaticFalse(repelFromUnitsMovementHook.enabled)) {
                customUnitConfig.addOnCreateListener(repelFromUnitsMovementHook);
            }
        }
    }

    /* JADX INFO: renamed from: a */
    public void parse(CustomUnitConfig customUnitConfig, IniFile iniFile, String str, String str2) {
        this.enabled = iniFile.getLogicBoolean(customUnitConfig, str, "enabled");
        this.speed = iniFile.getFloatStrictRaw(str, "speed");
        this.maxSpeed = iniFile.getFloat(str, "maxSpeed", Float.valueOf(5.0f)).floatValue();
        this.otherUnitTag = AnimationTag.parse(iniFile.getString(str, "otherUnitHasTag", (String) null), (AnimationSet) null);
        this.onlySameTeam = iniFile.getBoolean(str, "onlySameTeam", (Boolean) false).booleanValue();
    }

    @Override // com.corrodinggames.rts.game.units.custom.hooks.CustomUnitRenderHook
    /* JADX INFO: renamed from: b */
    public void onUpdateActive(CustomUnit customUnit, float f) {
        if (!this.enabled.read(customUnit)) {
        }
    }
}

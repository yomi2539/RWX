package com.corrodinggames.rts.game.units.custom;

import com.corrodinggames.rts.game.units.UnitType;
import com.corrodinggames.rts.gameFramework.GameEngine;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.v */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/v.class */
public class UnitTypeReference {

    /* JADX INFO: renamed from: a */
    String configKey;

    /* JADX INFO: renamed from: b */
    String sectionName;

    /* JADX INFO: renamed from: c */
    String unitTypeName;

    /* JADX INFO: renamed from: d */
    UnitType unitType;
    /* JADX INFO: renamed from: e */
    boolean presetUnitType;
    /* JADX INFO: renamed from: f */
    public boolean showUnitRefHint;

    /* JADX INFO: renamed from: a */
    public void validate() throws ConfigParseException {
        if (!this.presetUnitType) {
            this.unitType = CustomUnitConfig.getUnitTypeByName(this.unitTypeName);
            if (this.unitType == null) {
                GameEngine.log("AllUnitTypes: " + CustomUnitConfig.getAllUnitAndTriggerNames());
                if (this.showUnitRefHint) {
                    throw new ConfigParseException("Could not find unit type:" + this.unitTypeName + " used on:" + this.configKey + " in section:" + this.sectionName + " (Note: Prefix with 'unitref' if not using a unit type here)");
                }
                throw new ConfigParseException("Could not find unit type:" + this.unitTypeName + " used on:" + this.configKey + " in section:" + this.sectionName);
            }
        }
    }

    /* JADX INFO: renamed from: b */
    public void resolveReferences() throws ConfigParseException {
    }

    /* JADX INFO: renamed from: c */
    public UnitType getUnitType() {
        return this.unitType;
    }

    /* JADX INFO: renamed from: d */
    public String getDisplayName() {
        if (this.presetUnitType) {
            if (this.unitType != null) {
                return this.unitType.getUnitTypeDescriptionShort();
            }
            return "(Error: known type is null)";
        }
        return this.unitTypeName;
    }
}

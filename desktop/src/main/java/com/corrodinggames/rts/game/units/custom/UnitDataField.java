package com.corrodinggames.rts.game.units.custom;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.ax */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/ax.class */
public abstract class UnitDataField extends CustomUnitDataField {
    /* JADX INFO: renamed from: a */
    public abstract double getValue(CustomUnit customUnit);

    /* JADX INFO: renamed from: b */
    public abstract void setCustomUnitValue(CustomUnit customUnit, double d);

    public UnitDataField(int i, String str) {
        super(i, str);
    }

    @Override // com.corrodinggames.rts.game.units.custom.CustomUnitDataField
    /* JADX INFO: renamed from: a */
    public double getValue(CustomUnit customUnit, UnitStats unitStats) {
        return getValue(customUnit);
    }

    @Override // com.corrodinggames.rts.game.units.custom.CustomUnitDataField
    /* JADX INFO: renamed from: a */
    public void setValue(CustomUnit customUnit, double d) {
        customUnit.ensureOwnUnitStats();
        setCustomUnitValue(customUnit, d);
    }

    @Override // com.corrodinggames.rts.game.units.custom.CustomUnitDataField
    /* JADX INFO: renamed from: b */
    public boolean isStoredOnCustomUnit() {
        return true;
    }
}

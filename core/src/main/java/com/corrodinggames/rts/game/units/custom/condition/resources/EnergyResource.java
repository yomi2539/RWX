package com.corrodinggames.rts.game.units.custom.condition.resources;

import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.custom.LocaleString;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.e.a.d */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/e/a/d.class */
public class EnergyResource extends AbstractResource {
    public EnergyResource() {
        this.builtIn = true;
        this.global = true;
        this.name = "energy";
        this.displayName = LocaleString.fromRawText("energy");
    }

    @Override // com.corrodinggames.rts.game.units.custom.resources.Resource
    /* JADX INFO: renamed from: a */
    public double getAmount(BaseUnit baseUnit) {
        return baseUnit.currentEnergy;
    }

    @Override // com.corrodinggames.rts.game.units.custom.resources.Resource
    /* JADX INFO: renamed from: a */
    public void setAmount(BaseUnit baseUnit, double d) {
        baseUnit.currentEnergy = (float) d;
    }

    @Override // com.corrodinggames.rts.game.units.custom.resources.Resource
    /* JADX INFO: renamed from: b */
    public void addAmount(BaseUnit baseUnit, double d) {
        baseUnit.currentEnergy = (float) (((double) baseUnit.currentEnergy) + d);
    }
}

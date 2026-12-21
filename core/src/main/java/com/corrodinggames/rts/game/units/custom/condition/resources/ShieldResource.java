package com.corrodinggames.rts.game.units.custom.condition.resources;

import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.custom.LocaleString;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.e.a.f */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/e/a/f.class */
public class ShieldResource extends AbstractResource {
    public ShieldResource() {
        this.builtIn = true;
        this.global = true;
        this.name = "shield";
        this.displayName = LocaleString.fromRawText("shield");
    }

    @Override // com.corrodinggames.rts.game.units.custom.resources.Resource
    /* JADX INFO: renamed from: a */
    public double getAmount(BaseUnit baseUnit) {
        return baseUnit.shield;
    }

    @Override // com.corrodinggames.rts.game.units.custom.resources.Resource
    /* JADX INFO: renamed from: a */
    public void setAmount(BaseUnit baseUnit, double d) {
        baseUnit.shield = (float) d;
    }

    @Override // com.corrodinggames.rts.game.units.custom.resources.Resource
    /* JADX INFO: renamed from: b */
    public void addAmount(BaseUnit baseUnit, double d) {
        baseUnit.shield = (float) (((double) baseUnit.shield) + d);
    }
}

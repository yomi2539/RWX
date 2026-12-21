package com.corrodinggames.rts.game.units.custom.condition.resources;

import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.custom.LocaleString;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.e.a.b */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/e/a/b.class */
public class AmmoResource extends AbstractResource {
    public AmmoResource() {
        this.builtIn = true;
        this.global = true;
        this.name = "ammo";
        this.displayName = LocaleString.fromRawText("ammo");
    }

    @Override // com.corrodinggames.rts.game.units.custom.resources.Resource
    /* JADX INFO: renamed from: a */
    public double getAmount(BaseUnit baseUnit) {
        return baseUnit.ammo;
    }

    @Override // com.corrodinggames.rts.game.units.custom.resources.Resource
    /* JADX INFO: renamed from: a */
    public void setAmount(BaseUnit baseUnit, double d) {
        baseUnit.ammo = (int) d;
    }

    @Override // com.corrodinggames.rts.game.units.custom.resources.Resource
    /* JADX INFO: renamed from: b */
    public void addAmount(BaseUnit baseUnit, double d) {
        baseUnit.ammo = (int) (((double) baseUnit.ammo) + d);
    }
}

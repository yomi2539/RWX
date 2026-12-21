package com.corrodinggames.rts.game.units.custom.condition.resources;

import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.custom.LocaleString;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.e.a.e */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/e/a/e.class */
public class HpResource extends AbstractResource {
    public HpResource() {
        this.builtIn = true;
        this.global = true;
        this.name = "hp";
        this.displayName = LocaleString.fromRawText("hp");
    }

    @Override // com.corrodinggames.rts.game.units.custom.resources.Resource
    /* JADX INFO: renamed from: a */
    public double getAmount(BaseUnit baseUnit) {
        return baseUnit.currentHealth;
    }

    @Override // com.corrodinggames.rts.game.units.custom.resources.Resource
    /* JADX INFO: renamed from: a */
    public void setAmount(BaseUnit baseUnit, double d) {
        baseUnit.setHealth((float) d);
    }

    @Override // com.corrodinggames.rts.game.units.custom.resources.Resource
    /* JADX INFO: renamed from: b */
    public void addAmount(BaseUnit baseUnit, double d) {
        baseUnit.setHealth(baseUnit.currentHealth + ((float) d));
    }
}

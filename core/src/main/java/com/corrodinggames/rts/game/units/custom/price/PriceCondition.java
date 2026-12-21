package com.corrodinggames.rts.game.units.custom.price;

import com.corrodinggames.rts.game.units.BaseUnit;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.d.a */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/d/a.class */
public abstract class PriceCondition {
    /* JADX INFO: renamed from: a */
    public abstract void pay(BaseUnit baseUnit);

    /* JADX INFO: renamed from: b */
    public abstract boolean canAfford(BaseUnit baseUnit);

    /* JADX INFO: renamed from: a */
    public abstract void payScaled(BaseUnit baseUnit, double d);

    /* JADX INFO: renamed from: b */
    public abstract boolean canAffordScaled(BaseUnit baseUnit, double d);

    /* JADX INFO: renamed from: c */
    public boolean tryPay(BaseUnit baseUnit) {
        if (canAfford(baseUnit)) {
            pay(baseUnit);
            return true;
        }
        return false;
    }

    /* JADX INFO: renamed from: c */
    public boolean tryPayScaled(BaseUnit baseUnit, double d) {
        if (canAffordScaled(baseUnit, d)) {
            payScaled(baseUnit, d);
            return true;
        }
        return false;
    }
}

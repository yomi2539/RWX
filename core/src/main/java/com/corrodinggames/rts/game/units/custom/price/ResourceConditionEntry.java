package com.corrodinggames.rts.game.units.custom.price;

import com.corrodinggames.rts.game.units.custom.condition.resources.Resource;
import com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.d.d */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/d/d.class */
class ResourceConditionEntry {
    /* JADX INFO: renamed from: a */
    public final Resource resource;
    /* JADX INFO: renamed from: b */
    public double amount;
    /* JADX INFO: renamed from: c */
    public LogicBoolean amountLogic;

    public ResourceConditionEntry(Resource resource, LogicBoolean logicBoolean) {
        this.resource = resource;
        if (this.amountLogic instanceof LogicBoolean.StaticValueBoolean) {
            this.amount = ((LogicBoolean.StaticValueBoolean) this.amountLogic).getStaticValue();
        } else {
            this.amountLogic = logicBoolean;
        }
    }
}
